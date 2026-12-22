@file:OptIn(ExperimentalComposeUiApi::class)

package akin.makara

import akin.makara.ads.AdProvider
import akin.makara.ads.LocalAds
import akin.makara.data.CatalogRepository
import akin.makara.data.UserStore
import akin.makara.i18n.LocalStrings
import akin.makara.i18n.Strings
import akin.makara.model.Title
import akin.makara.platform.Platform
import akin.makara.ui.parts.Empty
import akin.makara.ui.screens.DetailScreen
import akin.makara.ui.screens.DiscoverScreen
import akin.makara.ui.screens.DuelScreen
import akin.makara.ui.screens.GridScreen
import akin.makara.ui.screens.JournalScreen
import akin.makara.ui.screens.ListScreen
import akin.makara.ui.screens.MatchScreen
import akin.makara.ui.screens.OnboardingScreen
import akin.makara.ui.screens.ResultScreen
import akin.makara.ui.screens.SearchScreen
import akin.makara.ui.screens.SettingsScreen
import akin.makara.ui.screens.SpinScreen
import akin.makara.ui.screens.TogetherScreen
import akin.makara.ui.theme.Icons
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalType
import akin.makara.ui.theme.MakaraTheme
import akin.makara.ui.theme.Shape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

val LocalApp = staticCompositionLocalOf<AppState> { error("AppState yok") }

@OptIn(ExperimentalTime::class)
fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

@OptIn(ExperimentalTime::class)
fun isoDate(millis: Long): String = kotlin.time.Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()

/** Üretimdeki durum nesnesi; testler AppState'i doğrudan kurar. */
fun createAppState(platform: Platform, ads: AdProvider, http: HttpClient, scope: CoroutineScope): AppState {
  val repo = CatalogRepository(platform.files, http, ::nowMillis, { isoDate(nowMillis()) })
  return AppState(platform, repo, UserStore(platform.files, scope), ads, scope, ::nowMillis)
}

/** iOS girişi (Android durumu Activity dışında saklar). */
@Composable
fun MakaraApp(platform: Platform, ads: AdProvider) {
  val scope = rememberCoroutineScope()
  val http = remember { CatalogRepository.client() }
  val app = remember { createAppState(platform, ads, http, scope).also { it.load() } }
  MakaraRoot(app, ads, http)
}

@Composable
fun MakaraRoot(app: AppState, ads: AdProvider, http: HttpClient? = null) {
  if (http != null) setSingletonImageLoaderFactory { ctx ->
    ImageLoader.Builder(ctx).components { add(KtorNetworkFetcherFactory(http)) }.crossfade(true).build()
  }
  val settings = app.user.settings
  CompositionLocalProvider(LocalApp provides app, LocalAds provides ads, LocalStrings provides remember(app.english) { Strings(app.english) }) {
    MakaraTheme(settings.dark ?: isSystemInDarkTheme(), settings.reduceMotion) {
      Box(Modifier.fillMaxSize().background(LocalPalette.current.bg), Alignment.TopCenter) {
        val s = LocalStrings.current
        when {
          app.loadFailed -> Empty(s.loadFailed, "", Modifier.align(Alignment.Center), s.retry, app::load)
          app.catalog == null -> Loading()
          !settings.onboarded -> OnboardingScreen()
          else -> { LaunchedEffect(Unit) { ads.start() }; Shell() }
        }
        Snack(Modifier.align(Alignment.BottomCenter))
      }
    }
  }
}

@Composable
private fun Loading() {
  val turn by rememberInfiniteTransition().animateFloat(0f, 360f, infiniteRepeatable(tween(2400, easing = LinearEasing)))
  val c = LocalPalette.current
  Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
    Icon(Icons.reel, null, Modifier.size(72.dp).rotate(if (akin.makara.ui.theme.LocalReduceMotion.current) 0f else turn), c.accentText)
    Text(LocalStrings.current.loading, Modifier.padding(top = 16.dp), style = LocalType.current.body, color = c.muted)
  }
}

@Composable
private fun Shell() {
  val app = LocalApp.current
  val c = LocalPalette.current
  val saved = rememberSaveableStateHolder()
  BackHandler(app.stack.isNotEmpty() || app.tab != Tab.SPIN) { app.back() }
  Column(Modifier.fillMaxSize()) {
    val calm = app.user.settings.reduceMotion
    AnimatedContent(
      app.stack.size to (app.stack.lastOrNull() ?: app.tab), Modifier.weight(1f).fillMaxWidth(),
      transitionSpec = {
        val deeper = targetState.first > initialState.first
        when {
          calm || targetState.first == initialState.first || targetState.second is Route.Result -> fadeIn(tween(160)) togetherWith fadeOut(tween(120))
          deeper -> (fadeIn(tween(200)) + slideInVertically(tween(260)) { it / 14 }) togetherWith fadeOut(tween(120))
          else -> fadeIn(tween(160)) togetherWith (fadeOut(tween(160)) + slideOutVertically(tween(220)) { it / 14 })
        }
      },
      contentAlignment = Alignment.TopCenter,
    ) { (depth, place) ->
      saved.SaveableStateProvider("$depth-$place") {
        // Ayrıntı ve sonuç ekranları durum çubuğunun altına uzanır, diğerleri uzanmaz
        val full = place is Route.Detail || place is Route.Result
        Box(Modifier.fillMaxSize().background(c.bg).then(if (full) Modifier else Modifier.windowInsetsPadding(WindowInsets.statusBars)), Alignment.TopCenter) {
          Box(Modifier.widthIn(max = 640.dp).fillMaxSize()) { Place(place) }
        }
      }
    }
    if (app.stack.isEmpty()) Tabs()
  }
}

@Composable
private fun Place(place: Any) {
  val app = LocalApp.current
  val open: (Title) -> Unit = { app.open(Route.Detail(it.id)) }
  when (place) {
    Tab.SPIN -> SpinScreen()
    Tab.DISCOVER -> DiscoverScreen(open)
    Tab.TOGETHER -> TogetherScreen()
    Tab.JOURNAL -> JournalScreen(open)
    is Route.Detail -> DetailScreen(place.id, open)
    is Route.Grid -> GridScreen(place, open)
    is Route.ListPage -> ListScreen(place.key, open)
    is Route.Result -> ResultScreen(place)
    Route.Search -> SearchScreen(open)
    Route.Settings -> SettingsScreen()
    Route.Duel -> DuelScreen()
    Route.Match -> MatchScreen()
  }
}

@Composable
private fun Tabs() {
  val app = LocalApp.current; val c = LocalPalette.current; val s = LocalStrings.current
  Box(Modifier.fillMaxWidth().background(c.surface).navigationBarsPadding(), Alignment.Center) {
    Row(Modifier.widthIn(max = 640.dp).fillMaxWidth().height(64.dp).selectableGroup()) {
      listOf(Triple(Tab.SPIN, Icons.reel, s.tabSpin), Triple(Tab.DISCOVER, Icons.compass, s.tabDiscover), Triple(Tab.TOGETHER, Icons.pair, s.tabTogether), Triple(Tab.JOURNAL, Icons.book, s.tabJournal))
        .forEach { (tab, icon, label) ->
          val on = app.tab == tab
          Column(
            Modifier.weight(1f).fillMaxHeight().selectable(on, role = Role.Tab) { app.select(tab) }.testTag("tab_${tab.name.lowercase()}"),
            Arrangement.Center, Alignment.CenterHorizontally,
          ) {
            Box(Modifier.clip(Shape.pill).background(if (on) c.lamp else c.surface).padding(horizontal = 18.dp, vertical = 4.dp)) {
              Icon(icon, null, Modifier.size(22.dp), if (on) c.onLamp else c.muted)
            }
            Text(label, Modifier.padding(top = 3.dp), style = LocalType.current.label, color = if (on) c.ink else c.muted, maxLines = 1)
          }
        }
    }
  }
}

@Composable
private fun Snack(modifier: Modifier) {
  val app = LocalApp.current; val c = LocalPalette.current; val s = LocalStrings.current
  val m = app.message ?: return
  LaunchedEffect(m) { delay(if (m.undo != null) 5000 else 3000); if (app.message === m) app.message = null }
  Row(
    modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(start = 16.dp, end = 16.dp, bottom = 80.dp).widthIn(max = 520.dp).fillMaxWidth()
      .clip(Shape.control).background(c.ink).padding(start = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(m.text, Modifier.weight(1f).padding(vertical = 14.dp, horizontal = 2.dp), style = LocalType.current.name, color = c.bg)
    if (m.undo != null) akin.makara.ui.parts.TextAction(s.undo, { m.undo.invoke(); app.message = null }, color = if (c.dark) c.bg else c.lamp)
  }
}
