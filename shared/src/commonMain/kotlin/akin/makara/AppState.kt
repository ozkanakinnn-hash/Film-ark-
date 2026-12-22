package akin.makara

import akin.makara.ads.AdProvider
import akin.makara.ads.InterstitialGate
import akin.makara.data.Backup
import akin.makara.data.CatalogRepository
import akin.makara.data.UserStore
import akin.makara.logic.SearchIndex
import akin.makara.logic.Taste
import akin.makara.logic.pickWeighted
import akin.makara.logic.pool
import akin.makara.logic.recommend
import akin.makara.logic.sample
import akin.makara.logic.similar
import akin.makara.model.Catalog
import akin.makara.model.Decision
import akin.makara.model.Filters
import akin.makara.model.PLATFORMS
import akin.makara.model.Settings
import akin.makara.model.Title
import akin.makara.model.UserList
import akin.makara.model.UserState
import akin.makara.model.Via
import akin.makara.model.Watched
import akin.makara.platform.Haptic
import akin.makara.platform.Platform
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

enum class Tab { SPIN, DISCOVER, TOGETHER, JOURNAL }

/** Makaranın nereden beslendiği. */
sealed interface Source {
  data object All : Source
  data object Watchlist : Source
  data object Worst : Source
  data class Custom(val key: String) : Source
  /** Keşfet'teki bir koleksiyon ya da platform */
  data class Titles(val label: String, val ids: List<String>) : Source
}

sealed interface Route {
  data class Detail(val id: String) : Route
  data class Grid(val label: String, val ids: List<String>, val note: String? = null) : Route
  data class ListPage(val key: String) : Route
  data class Result(val id: String, val via: Via) : Route
  data object Search : Route
  data object Settings : Route
  data object Duel : Route
  data object Match : Route
}

class AppState(
  val platform: Platform,
  private val repo: CatalogRepository,
  private val store: UserStore,
  private val ads: AdProvider,
  private val scope: CoroutineScope,
  private val now: () -> Long,
  val random: Random = Random.Default,
  private val worker: CoroutineDispatcher = Dispatchers.Default,
) {
  var user by mutableStateOf(store.load()); private set
  var catalog by mutableStateOf<Catalog?>(null); private set
  var loadFailed by mutableStateOf(false); private set
  var tab by mutableStateOf(Tab.SPIN); private set
  val stack = mutableStateListOf<Route>()
  var source by mutableStateOf<Source>(Source.All)
  var vetoUsed by mutableStateOf(false); private set
  var message by mutableStateOf<Message?>(null)

  /** Kısa bildirim; [undo] varsa "Geri al" gösterilir. */
  class Message(val text: String, val undo: (() -> Unit)? = null)

  private val gate = InterstitialGate(now())
  private var search: SearchIndex? = null

  val english: Boolean get() = (user.settings.language ?: platform.languageCode) != "tr"
  val region: String get() = user.settings.region ?: if (platform.regionCode == "TR" || !english) "TR" else "US"

  val taste by derivedStateOf { catalog?.let { Taste(user, it) } }

  /** Seçilen bölgede gerçekten yapımı olan platformlar. */
  val platformsHere: List<String> by derivedStateOf {
    val counts = HashMap<String, Int>()
    catalog?.spinnable?.forEach { t -> t.platformsIn(region).forEach { counts[it] = (counts[it] ?: 0) + 1 } }
    PLATFORMS.keys.filter { (counts[it] ?: 0) >= 3 }
  }

  val reelPool: List<Title> by derivedStateOf {
    val c = catalog ?: return@derivedStateOf emptyList()
    when (val s = source) {
      Source.All -> pool(c.spinnable, user.filters, region, user)
      Source.Worst -> c.list(c.sections.worst)
      Source.Watchlist -> c.list(user.watchlist).filter { it.date <= c.today }
      is Source.Custom -> c.list(user.lists.firstOrNull { it.key == s.key }?.ids.orEmpty())
      is Source.Titles -> c.list(s.ids).filter { it.date <= c.today }
    }
  }
  val suggestions: List<Title> by derivedStateOf { catalog?.let { recommend(it, user, taste!!) }.orEmpty() }

  fun load() {
    loadFailed = false
    scope.launch {
      try {
        val c = withContext(worker) { repo.local() }
        use(c)
        withContext(worker) { repo.refresh(c) }?.let(::use)
      } catch (e: CancellationException) { throw e } catch (e: Exception) { if (catalog == null) loadFailed = true }
    }
  }

  private fun use(c: Catalog) { search = null; catalog = c }

  suspend fun find(query: String): List<Title> = withContext(worker) {
    (search ?: SearchIndex(catalog?.file?.items.orEmpty()).also { search = it }).find(query)
  }

  // --- Gezinme ---
  fun open(r: Route) { if (stack.lastOrNull() != r) stack.add(r) }
  fun back(): Boolean = when {
    stack.isNotEmpty() -> { stack.removeAt(stack.lastIndex); true }
    tab != Tab.SPIN -> { tab = Tab.SPIN; true }
    else -> false
  }
  fun select(t: Tab) {
    if (t == tab) return
    tab = t
    // Tek geçiş reklamı noktası: sekme değişimi. Makara'ya dönerken gösterme, karar anı başlıyor.
    if (ads.enabled && t != Tab.SPIN && gate.mayShow(now(), user) && ads.showInterstitial()) gate.onShown(now())
  }
  fun spinFrom(s: Source) { source = s; stack.clear(); tab = Tab.SPIN }

  // --- Kullanıcı verisi ---
  private fun change(f: (UserState) -> UserState) { user = f(user); store.save(user) }

  fun settings(f: (Settings) -> Settings) = change { it.copy(settings = f(it.settings)) }
  fun filters(f: (Filters) -> Filters) { source = Source.All; change { it.copy(filters = f(it.filters)) } }
  fun resetFilters() = filters { Filters() }
  fun setFavorites(g: Set<String>) = change { it.copy(favoriteGenres = g) }
  fun resetVeto() = change { it.copy(vetoed = emptyMap()) }
  fun finishOnboarding(platforms: Set<String>) =
    change { it.copy(settings = it.settings.copy(onboarded = true), filters = it.filters.copy(platforms = platforms)) }

  fun inWatchlist(id: String) = id in user.watchlist
  fun toggleWatchlist(id: String) = change { it.copy(watchlist = if (id in it.watchlist) it.watchlist - id else listOf(id) + it.watchlist) }
  fun watched(id: String): Watched? = user.watched.firstOrNull { it.id == id }

  fun setWatched(id: String, stars: Int = watched(id)?.stars ?: 0, note: String = watched(id)?.note.orEmpty()) = change { u ->
    val old = u.watched.firstOrNull { it.id == id }
    val entry = Watched(id, old?.at ?: now(), stars, note.take(1000))
    u.copy(watched = if (old == null) listOf(entry) + u.watched else u.watched.map { if (it.id == id) entry else it }, watchlist = u.watchlist - id)
  }
  fun removeWatched(id: String) = change { it.copy(watched = it.watched.filterNot { w -> w.id == id }) }
  fun removeDecision(d: Decision) = change { it.copy(decisions = it.decisions - d) }
  fun restoreUser(previous: UserState) = change { previous }

  fun createList(name: String, first: String? = null) =
    change { it.copy(lists = it.lists + UserList("l${now()}-${it.lists.size}", name.trim().take(40), listOfNotNull(first))) }
  fun toggleInList(key: String, id: String) =
    change { u -> u.copy(lists = u.lists.map { if (it.key != key) it else it.copy(ids = if (id in it.ids) it.ids - id else it.ids + id) }) }
  fun deleteList(key: String) {
    if (source == Source.Custom(key)) source = Source.All
    change { it.copy(lists = it.lists.filterNot { l -> l.key == key }) }
  }

  // --- Karar ---
  fun draw(exclude: Set<String> = emptySet()): Title? = taste?.let { pickWeighted(reelPool, it, random, exclude) }
  fun contenders(n: Int): List<Title> = catalog?.let { c -> sample(pool(c.spinnable, user.filters, region, user), n, taste!!, random) }.orEmpty()

  fun decide(id: String, via: Via) {
    change { it.copy(decisions = listOf(Decision(id, now(), via)) + it.decisions) }
    vetoUsed = false
  }

  /** Veto: türün ağırlığını düşürür ve yeniden çevirmeye izin verir. Karar başına bir kez. */
  fun veto(t: Title) {
    val g = t.genres.firstOrNull() ?: return
    vetoUsed = true
    change { it.copy(vetoed = it.vetoed + (g to ((it.vetoed[g] ?: 0) + 1).coerceAtMost(4))) }
  }
  fun resetVetoRight() { vetoUsed = false }

  fun similarTo(t: Title) = catalog?.let { similar(t, it) }.orEmpty()

  /** Sonuçtaki "neden bu?" satırı: yalnız gerçekten geçerli nedenler. */
  fun reasons(t: Title, s: akin.makara.i18n.Strings): List<String> = listOfNotNull(
    t.platformsIn(region).let { here -> here.firstOrNull { it in user.filters.platforms } ?: here.firstOrNull() }?.let { s.whyPlatform(PLATFORMS[it] ?: it) },
    t.genres.firstOrNull { it in user.favoriteGenres }?.let { s.whyGenre(s.genre(it).lowercase()) },
    t.shownRating?.takeIf { it >= 7 }?.let { s.whyRating(s.rating(it)) },
  )

  // --- Yedek ---
  fun exportBackup() = platform.exportBackup("makara-yedek-${catalog?.today ?: "0"}.json", Backup.export(user))
  fun importBackup(s: akin.makara.i18n.Strings) = platform.importBackup { text ->
    val merged = text?.let { Backup.restore(it, user) }
    if (merged != null) change { merged }
    message = Message(if (merged != null) s.restored else s.restoreFailed)
  }

  fun haptic(h: Haptic) { if (user.settings.haptics) platform.haptic(h) }
  fun trailer(t: Title) { t.trailerKey(english)?.let { platform.openUrl("https://www.youtube.com/watch?v=$it") } }
}
