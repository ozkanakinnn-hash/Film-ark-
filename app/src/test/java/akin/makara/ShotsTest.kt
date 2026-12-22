@file:OptIn(coil3.annotation.DelicateCoilApi::class)

package akin.makara

import akin.makara.ads.NoAds
import akin.makara.model.Decision
import akin.makara.model.Filters
import akin.makara.model.Kind
import akin.makara.model.Mood
import akin.makara.model.Settings
import akin.makara.model.UserList
import akin.makara.model.UserState
import akin.makara.model.Via
import akin.makara.model.Watched
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.Uri
import coil3.decode.DataSource
import coil3.decode.ImageSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import coil3.request.Options
import coil3.request.allowHardware
import coil3.imageDecoderEnabled
import kotlinx.coroutines.Dispatchers
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.net.URI

/**
 * Ekran görüntüleri; mağaza görselleri de buradan üretilir. Yalnızca SHOTS=klasör ortam değişkeniyle çalışır:
 *   SHOTS=/tmp/shots SHOT_LANG=en ./gradlew :app:testCleanDebugUnitTest --tests '*ShotsTest'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w440dp-h956dp-xxhdpi")
class ShotsTest {
  @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
  private val out = System.getenv("SHOTS")
  private val lang = System.getenv("SHOT_LANG") ?: "tr"
  private lateinit var app: AppState

  /** Afişleri eşzamanlı indirir ve diskte saklar; böylece kare çizilirken hepsi hazırdır. */
  private class Disk(private val url: String) : Fetcher {
    override suspend fun fetch(): FetchResult {
      val f = File(System.getProperty("java.io.tmpdir"), "makara-img/" + url.substringAfter("/t/p/").replace('/', '_'))
      if (!f.exists()) { f.parentFile!!.mkdirs(); URI(url).toURL().openStream().use { i -> f.outputStream().use(i::copyTo) } }
      return SourceFetchResult(ImageSource(f.toOkioPath(), FileSystem.SYSTEM), null, DataSource.DISK)
    }
  }

  @Before fun setUp() {
    assumeTrue(out != null)
    initResources()
    SingletonImageLoader.setUnsafe { ctx ->
      ImageLoader.Builder(ctx).coroutineContext(Dispatchers.Unconfined).allowHardware(false).imageDecoderEnabled(false)
        .components { add(Fetcher.Factory<Uri> { data, _: Options, _ -> Disk(data.toString()) }) }.build()
    }
  }

  private val day = 86_400_000L
  private val demo get() = UserState(
    settings = Settings(onboarded = true, language = lang, dark = true, reduceMotion = true, region = if (lang == "tr") "TR" else "US"),
    favoriteGenres = setOf("scifi", "thriller"),
    watchlist = listOf("t157336", "t693134", "tv95396", "t496243", "t120467"),
    watched = listOf(Watched("t278", NOW - day, 5), Watched("t27205", NOW - 3 * day, 5), Watched("tv1396", NOW - 5 * day, 5), Watched("t680", NOW - 9 * day, 4), Watched("t603", NOW - 12 * day, 4),
      Watched("t155", NOW - 20 * day, 5), Watched("t807", NOW - 21 * day, 4), Watched("t194", NOW - 30 * day, 3)),
    decisions = listOf(Decision("t278", NOW - day), Decision("t27205", NOW - 3 * day, Via.DUEL), Decision("t194", NOW - 30 * day, Via.MATCH)),
    lists = listOf(UserList("a", if (lang == "tr") "Kış geceleri" else "Winter nights", listOf("t129", "t120", "t671", "t11"))),
  )

  /** Görüntülerde tanınan yapımlar çıksın */
  private val known = Filters(Kind.MOVIE, minRating = 8.0, fromYear = 2000)

  private fun launch(user: UserState = demo, seed: Int = 11) { app = appState(FakePlatform(), user, seed = seed); rule.setContent { MakaraRoot(app, NoAds) }; settle() }
  private fun settle() { rule.waitForIdle(); rule.mainClock.advanceTimeBy(1200); rule.waitForIdle() }
  private fun go(block: () -> Unit) { rule.runOnIdle(block); settle() }
  private fun tap(tag: String) { rule.onNodeWithTag(tag).performClick(); settle() }

  private fun shot(name: String) {
    settle()
    // Alt paneller ayrı penceredir: bütün pencereleri sırayla çiz
    val global = Class.forName("android.view.WindowManagerGlobal")
    @Suppress("UNCHECKED_CAST") val views = global.getDeclaredField("mViews").apply { isAccessible = true }.get(global.getMethod("getInstance").invoke(null)) as List<View>
    val base = views.first()
    val bmp = Bitmap.createBitmap(base.width, base.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    rule.runOnUiThread { views.forEachIndexed { i, v -> if (i > 0) canvas.drawARGB(110, 0, 0, 0); v.draw(canvas) } }
    File(out!!, "$name-$lang.png").also { it.parentFile!!.mkdirs() }.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
  }

  @Test fun spin() { launch(); shot("01-makara"); go { app.open(Route.Result("t157336", Via.REEL)) }; shot("02-sonuc") }
  @Test fun discover() { launch(); go { app.select(Tab.DISCOVER) }; shot("03-kesfet"); go { app.open(Route.Detail("t27205")) }; shot("04-ayrinti") }
  @Test fun together() { launch(demo.copy(filters = known.copy(genres = setOf("animation"), minRating = 7.5))); go { app.select(Tab.TOGETHER) }; shot("05-birlikte"); tap("mode_duel"); shot("06-duello") }
  @Test fun match() { launch(demo.copy(filters = known), seed = 21); go { app.open(Route.Match) }; tap("match_ready"); shot("07-eslesme") }
  @Test fun journal() { launch(); go { app.select(Tab.JOURNAL) }; shot("08-defter"); tap("journal_stats"); shot("09-ozet"); tap("journal_lists"); shot("10-listeler") }
  @Test fun light() {
    launch(demo.copy(settings = demo.settings.copy(dark = false), filters = Filters(Kind.MOVIE, Mood.LAUGH, 120, setOf("netflix", "prime")))); shot("11-makara-acik")
    go { app.select(Tab.DISCOVER) }; shot("12-kesfet-acik"); go { app.open(Route.Settings) }; shot("13-ayarlar-acik")
  }
  @Test fun welcome() { launch(UserState(settings = Settings(language = lang, dark = true, reduceMotion = true))); shot("14-ilk"); tap("onboarding_next"); shot("15-turler") }
  @Test fun sheet() { launch(); rule.onNodeWithTag("more_filters").performClick(); shot("16-suzgec") }
  @Test fun share() { launch(); go { app.open(Route.Result("t157336", Via.REEL)) }; tap("result_share"); shot("17-paylas") }
  @Test fun search() { launch(); tap("home_search"); rule.onNodeWithTag("search_field").performTextInput("nolan"); settle(); shot("18-arama") }
  @Test @Config(qualifiers = "w320dp-h568dp-xhdpi", fontScale = 1.3f) fun small() { launch(); shot("19-kucuk-makara"); go { app.open(Route.Result("t157336", Via.REEL)) }; shot("20-kucuk-sonuc"); go { app.open(Route.Duel) }; shot("21-kucuk-duello") }
}
