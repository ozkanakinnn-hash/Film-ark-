package akin.makara

import akin.makara.ads.AdProvider
import akin.makara.ads.InterstitialGate
import akin.makara.data.AppJson
import akin.makara.data.Backup
import akin.makara.data.CatalogRepository
import akin.makara.data.UserStore
import akin.makara.i18n.Strings
import akin.makara.logic.Bracket
import akin.makara.logic.SearchIndex
import akin.makara.logic.Taste
import akin.makara.logic.fold
import akin.makara.logic.pickWeighted
import akin.makara.logic.pool
import akin.makara.logic.recommend
import akin.makara.logic.sample
import akin.makara.logic.similar
import akin.makara.model.Catalog
import akin.makara.model.CatalogFile
import akin.makara.model.Decision
import akin.makara.model.Filters
import akin.makara.model.Kind
import akin.makara.model.Mood
import akin.makara.model.Title
import akin.makara.model.UserList
import akin.makara.model.UserState
import akin.makara.model.Via
import akin.makara.model.Watched
import akin.makara.ui.parts.SLOTS
import akin.makara.ui.parts.SpinPlan
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LogicTest {
  private val cat = Real.catalog
  private val none = UserState()

  @Test fun `katalog büyük, geçerli ve bölümleri dolu`() {
    assertTrue(Catalog.isValid(Real.file))
    assertTrue(cat.spinnable.size > 3000)
    assertTrue(cat.list(cat.sections.trendingMovies).size >= 15)
    assertTrue(cat.spinnable.none { it.date > cat.today })
    assertTrue(cat.spinnable.none { it.id in cat.sections.worst })
  }

  @Test fun `süzgeçler gerçekten uygulanır`() {
    val f = Filters(Kind.MOVIE, Mood.SCARED, maxMins = 120, platforms = setOf("netflix"), minRating = 6.0, fromYear = 2000)
    val p = pool(cat.spinnable, f, "TR", none)
    assertTrue(p.isNotEmpty())
    assertTrue(p.all { !it.isSeries && "horror" in it.genres && it.mins!! <= 120 && "netflix" in it.platformsIn("TR") && it.rating >= 6 && it.year >= 2000 })
    val seen = p.first().id
    assertTrue(pool(cat.spinnable, f, "TR", UserState(watched = listOf(Watched(seen, 1)))).none { it.id == seen })
  }

  @Test fun `her ruh hâli ve tür için yeterli aday var`() {
    for (m in Mood.entries) for (k in Kind.entries) assertTrue("$m $k", pool(cat.spinnable, Filters(k, m), "TR", none).size >= 20)
  }

  @Test fun `zevk ağırlığı seçim sıklığını değiştirir ama kimseyi dışlamaz`() {
    val small = cat.spinnable.filter { it.genres.first() == "horror" }.take(20) + cat.spinnable.filter { it.genres.first() == "comedy" && "horror" !in it.genres }.take(20)
    fun share(u: UserState): Double { val t = Taste(u, cat); val r = Random(1); return (1..4000).count { "horror" in pickWeighted(small, t, r)!!.genres.take(2) } / 4000.0 }
    val plain = share(none)
    assertTrue(plain in 0.4..0.6)
    assertTrue(share(UserState(favoriteGenres = setOf("horror"))) > plain + 0.1)
    val vetoed = share(UserState(vetoed = mapOf("horror" to 4)))
    assertTrue(vetoed < plain - 0.1 && vetoed > 0.05)
  }

  @Test fun `seçim boş havuzda null, dışlama tek yapımda gevşer`() {
    val t = Taste(none, cat); val one = cat.spinnable.take(1)
    assertNull(pickWeighted(emptyList(), t, Random(1)))
    assertEquals(one[0], pickWeighted(one, t, Random(1), setOf(one[0].id)))
    assertEquals(10, sample(cat.spinnable, 10, t, Random(2)).map { it.id }.toSet().size)
  }

  @Test fun `makara her zaman kazananda durur ve başlangıçta sıçramaz`() {
    val r = Random(5)
    repeat(200) {
      val s = cat.spinnable.shuffled(r).take(SLOTS + 13)
      val start = s.take(SLOTS); val winner = s.last()
      val p = SpinPlan(start, s.subList(SLOTS, SLOTS + 1 + r.nextInt(12)), winner, 5)
      for (i in 0 until SLOTS) assertEquals(start[i], p.titleAt(i, 0f))
      assertEquals(winner, p.settled()[0])
      assertEquals(0f, (p.slot * 60f + p.total) % 360f, 0.01f)
      // Üst yarıdaki (görünen) pencerenin içeriği değişmez; yalnız en altta değişir
      for (i in 0 until SLOTS) { var last = p.titleAt(i, 0f); var a = 0f
        while (a < p.total) { a += 1f; val now = p.titleAt(i, a); if (now != last) assertTrue(((i * 60 + a) % 360) in 179f..182f); last = now } }
    }
  }

  @Test fun `arama Türkçe karakterden bağımsız ve kişileri de bulur`() {
    assertEquals("igdir sucuk", fold("IĞDIR Şuçük"))
    assertEquals("istanbul", fold("İstanbul"))
    val ix = SearchIndex(cat.file.items)
    assertTrue(ix.find("esaretin bedeli").first().title.startsWith("Esaretin"))
    assertTrue(ix.find("ESARETİN BED").isNotEmpty())
    assertTrue(ix.find("shawshank").isNotEmpty())
    assertTrue(ix.find("nolan").any { t -> t.makers.any { "Nolan" in it } })
    assertTrue(ix.find("x").isEmpty())
  }

  @Test fun `düello sekizden bire yedi maçta iner`() {
    var b = Bracket(cat.spinnable.take(8)); var n = 0
    while (b.champion == null) { b = b.choose(b.pair!!.second); n++ }
    assertEquals(7, n); assertEquals(cat.spinnable[7], b.champion)
    assertNull(Bracket.sizeFor(1)); assertEquals(4, Bracket.sizeFor(7))
  }

  @Test fun `benzerler ve öneriler anlamlı`() {
    val t = cat.spinnable.first { it.title.startsWith("Esaretin") }
    val s = similar(t, cat)
    assertEquals(12, s.size); assertTrue(s.none { it.id == t.id || it.isSeries })
    assertTrue(recommend(cat, none, Taste(none, cat)).isEmpty())
    val u = UserState(favoriteGenres = setOf("horror"), watchlist = listOf("t1"))
    assertTrue(recommend(cat, u, Taste(u, cat)).count { "horror" in it.genres } >= 15)
  }

  @Test fun `yedek geri gelir, birleştirir, hiçbir şeyi silmez`() {
    val a = UserState(watchlist = listOf("t1", "t2"), watched = listOf(Watched("t3", 10, 4, "iyi")), decisions = listOf(Decision("t3", 10)), lists = listOf(UserList("k", "Kış", listOf("t1"))), adsRemoved = true)
    val text = Backup.export(a)
    assertFalse("reklamsız hakkı yedekle taşınmaz", Backup.restore(text, none)!!.adsRemoved)
    assertEquals(a.copy(adsRemoved = false), Backup.restore(text, none))
    val merged = Backup.restore(text, UserState(watchlist = listOf("t9"), lists = listOf(UserList("k", "Kış", listOf("t5")))))!!
    assertEquals(listOf("t9", "t1", "t2"), merged.watchlist); assertEquals(listOf("t5", "t1"), merged.lists.single().ids)
    assertEquals(merged, Backup.restore(text, merged))
  }

  @Test fun `bozuk ve yabancı yedekler reddedilir, kimlikler süzülür`() {
    for (bad in listOf("", "{}", "[1]", "null", "{\"format\":\"baska\"}", "{\"format\":\"makara-backup\",\"version\":9,\"data\":{}}", "x".repeat(5_000_001))) assertNull(Backup.restore(bad, none))
    val evil = "{\"format\":\"makara-backup\",\"version\":1,\"data\":{\"watchlist\":[\"../../x\",\"t5\"],\"watched\":[{\"id\":\"tv7\",\"at\":1,\"stars\":99}]}}"
    val r = Backup.restore(evil, none)!!
    assertEquals(listOf("t5"), r.watchlist); assertEquals(5, r.watched.single().stars)
  }

  @Test fun `eski Ne İzlesek yedeği okunur`() {
    val old = """{"format":"ne-izlesek-backup","version":1,"watchLaterIds":["t278"],"favoriteIds":["t13"],
      "watchedMovies":[{"movieId":"t13","title":"Forrest Gump","watchedAtMillis":5,"userRating":0,"personalNote":"harika"},{"movieId":"tv1396","watchedAtMillis":6,"userRating":4}],
      "savedDecisions":[{"id":"x","movieId":"t13","mode":"Karar Çarkı","selectedAtMillis":7}],
      "customLists":[{"id":"l1","name":"Kış","movieIdsCsv":"t13, t278","isPreset":false},{"id":"p","name":"Hazır","movieIdsCsv":"t1","isPreset":true}]}"""
    val r = Backup.restore(old, none)!!
    assertEquals(listOf("t278"), r.watchlist)
    assertEquals(Watched("t13", 5, 5, "harika"), r.watched.first { it.id == "t13" })
    assertEquals(Decision("t13", 7, Via.REEL), r.decisions.single())
    assertEquals(listOf("t13", "t278"), r.lists.single().ids)
  }

  @Test fun `bozuk kullanıcı dosyası uygulamayı çökertmez ve kenara konur`() = runTest {
    val f = MemoryFiles().apply { write(UserStore.FILE, "{bozuk") }
    assertEquals(UserState(), UserStore(f, backgroundScope).load())
    assertEquals("{bozuk", f.map["${UserStore.FILE}.bozuk"])
  }

  private fun http(body: String, status: HttpStatusCode = HttpStatusCode.OK, seen: MutableList<String?> = mutableListOf()) =
    HttpClient(MockEngine { seen += it.headers[HttpHeaders.IfNoneMatch]; respond(body, status, headersOf(HttpHeaders.ETag, "\"a\"")) }) { expectSuccess = false }

  @Test fun `uzaktan katalog yalnız geçerli ve daha yeniyse alınır`() = runTest {
    val files = MemoryFiles()
    val newer = AppJson.encodeToString(CatalogFile.serializer(), Real.file.copy(generatedAt = "2030-01-01"))
    var now = NOW
    fun repo(c: HttpClient) = CatalogRepository(files, c, { now }, { "2030-01-02" }) { Real.text }
    assertEquals("2030-01-01", repo(http(newer)).refresh(cat)!!.file.generatedAt)
    assertEquals("indirilen katalog sonraki açılışta kullanılır", "2030-01-01", repo(offline()).local().file.generatedAt)
    val seen = mutableListOf<String?>()
    assertNull("12 saat dolmadan yeniden sormaz", repo(http(newer, seen = seen)).refresh(cat)); assertTrue(seen.isEmpty())
    now += 13 * 3600_000L
    assertNull(repo(http("", HttpStatusCode.NotModified, seen)).refresh(cat)); assertEquals(listOf("\"a\""), seen.toList())
  }

  @Test fun `kötü uzaktan katalog reddedilir`() = runTest {
    val evil = Real.file.items.toMutableList().also { it[0] = it[0].copy(poster = "https://kotu.example/x.jpg") }
    val bodies = listOf("<html>", "{}", AppJson.encodeToString(CatalogFile.serializer(), Real.file.copy(generatedAt = "2030-01-01", items = evil)),
      AppJson.encodeToString(CatalogFile.serializer(), Real.file.copy(generatedAt = "2030-01-01", items = Real.file.items.take(10))))
    for (b in bodies) { val f = MemoryFiles(); assertNull(CatalogRepository(f, http(b), { NOW }, { "2030-01-02" }) { Real.text }.refresh(cat)); assertNull(f.map["catalog.json"]) }
  }

  @Test fun `veto bir kez kullanılır, karar verince yenilenir`() {
    val app = appState(); val t = app.draw()!!
    app.veto(t); assertTrue(app.vetoUsed); assertEquals(1, app.user.vetoed[t.genres.first()])
    app.decide(t.id, Via.REEL); assertFalse(app.vetoUsed); assertEquals(t.id, app.user.decisions.single().id)
  }

  @Test fun `izledim listeden düşürür, puan sonradan değişir, tarih korunur`() {
    val app = appState(user = UserState(watchlist = listOf("t278")))
    app.setWatched("t278"); assertTrue(app.user.watchlist.isEmpty())
    app.setWatched("t278", 5, "not"); assertEquals(Watched("t278", NOW, 5, "not"), app.user.watched.single())
  }

  @Test fun `kaynaklar doğru havuzu verir, silinen liste kaynağı sıfırlar`() {
    val app = appState()
    app.createList("Kış", "t278"); val key = app.user.lists.single().key
    app.spinFrom(Source.Custom(key)); assertEquals(listOf("t278"), app.reelPool.map { it.id })
    app.deleteList(key); assertEquals(Source.All, app.source)
    app.spinFrom(Source.Worst); assertTrue(app.reelPool.size >= 20)
    app.spinFrom(Source.Titles("x", app.catalog!!.sections.upcoming)); assertTrue("vizyona girmemiş film çevrilmez", app.reelPool.all { it.date <= app.catalog!!.today })
  }

  @Test fun `platform listesinde yalnız bölgede yapımı olanlar var`() {
    val app = appState(); assertTrue("netflix" in app.platformsHere); assertFalse("hulu" in app.platformsHere)
    app.settings { it.copy(region = "US") }; assertTrue("hulu" in app.platformsHere); assertFalse("tod" in app.platformsHere)
  }

  private class CountingAds : AdProvider {
    var shown = 0
    override val enabled = true
    override fun start() = Unit
    @Composable override fun Banner(modifier: Modifier) = Unit
    @Composable override fun Native(modifier: Modifier) = Unit
    override fun showInterstitial(): Boolean { shown++; return true }
    override val privacyOptions: (() -> Unit)? = null
  }

  @Test fun `geçiş reklamı kuralları`() {
    val two = UserState(decisions = listOf(Decision("t1", 1), Decision("t2", 2))); val m = 60_000L
    val g = InterstitialGate(0)
    assertFalse("açılışta yok", g.mayShow(m, two)); assertFalse("yeni kullanıcıya yok", g.mayShow(5 * m, UserState()))
    assertFalse("satın alana yok", g.mayShow(5 * m, two.copy(adsRemoved = true)))
    assertTrue(g.mayShow(5 * m, two)); g.onShown(5 * m)
    assertFalse(g.mayShow(14 * m, two)); assertTrue(g.mayShow(15 * m, two)); g.onShown(15 * m)
    assertFalse("oturumda en çok iki", g.mayShow(99 * m, two))
  }

  @Test fun `reklam makaraya dönerken ve karar ekranında çıkmaz`() {
    var now = NOW; val ads = CountingAds()
    val app = appState(user = UserState(decisions = listOf(Decision("t1", 1), Decision("t2", 2))), ads = ads, now = { now })
    now += 20 * 60_000L
    app.open(Route.Result("t278", Via.REEL)); app.back(); app.decide("t278", Via.REEL); assertEquals(0, ads.shown)
    app.select(Tab.JOURNAL); assertEquals(1, ads.shown)
    now += 20 * 60_000L; app.select(Tab.SPIN); assertEquals(1, ads.shown)
  }

  @Test fun `metin biçimleri`() {
    val tr = Strings(false); val en = Strings(true)
    assertEquals("1.243", tr.number(1243)); assertEquals("12,345", en.number(12345)); assertEquals("999", tr.number(999)); assertEquals("1.000.000", tr.number(1000000))
    assertEquals("7,9", tr.rating(7.9)); assertEquals("8.0", en.rating(8.0))
    assertEquals("2 sa 5 dk", tr.duration(125)); assertEquals("45m", en.duration(45)); assertEquals("22 Ara 2026", tr.date("2026-12-22")); assertEquals("bozuk", tr.date("bozuk"))
  }

  @Test fun `gerekçe yalnız doğru olanı söyler`() {
    val app = appState(user = UserState(favoriteGenres = setOf("drama")))
    val t = Title("t5", "X", date = "2020-01-01", rating = 6.0, votes = 100, genres = listOf("comedy"))
    assertTrue(app.reasons(t, Strings(false)).isEmpty())
    assertNotNull(app.reasons(t.copy(genres = listOf("drama")), Strings(false)).single())
  }
}
