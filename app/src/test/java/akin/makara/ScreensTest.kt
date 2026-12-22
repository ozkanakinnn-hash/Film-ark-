package akin.makara

import akin.makara.ads.NoAds
import akin.makara.model.Kind
import akin.makara.model.Mood
import akin.makara.model.Settings
import akin.makara.model.UserState
import akin.makara.model.Via
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Uygulamanın uçtan uca akışları (gerçek katalog, sahte platform). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h860dp-xhdpi")
class ScreensTest {
  @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
  private val platform = FakePlatform()
  private lateinit var app: AppState

  @Before fun resources() = initResources()

  private fun launch(user: UserState = UserState(settings = Settings(onboarded = true, language = "tr", dark = true, reduceMotion = true))) {
    app = appState(platform, user)
    rule.setContent { MakaraRoot(app, NoAds) }
    rule.waitForIdle()
  }
  private fun tap(tag: String) { rule.onNodeWithTag(tag).performClick(); rule.waitForIdle() }

  @Test fun `ilk kullanım zevk ve platformu kaydeder`() {
    launch(UserState(settings = Settings(language = "tr", reduceMotion = true)))
    tap("onboarding_next"); tap("genre_horror"); tap("onboarding_next"); tap("platform_netflix"); tap("onboarding_next")
    rule.onNodeWithTag("sentence").assertIsDisplayed()
    assertEquals(setOf("horror"), app.user.favoriteGenres); assertEquals(setOf("netflix"), app.user.filters.platforms); assertTrue(app.user.settings.onboarded)
  }

  @Test fun `çevir, veto et, yeniden çevir, karar ver`() {
    launch()
    tap("spin")
    val first = (app.stack.last() as Route.Result).id
    tap("result_veto"); assertTrue(app.stack.isEmpty())
    tap("spin")
    val second = (app.stack.last() as Route.Result).id
    assertTrue(first != second)
    rule.onNodeWithTag("result_veto").assertDoesNotExist()
    tap("result_accept"); assertEquals(second, app.user.decisions.single().id)
    tap("result_close"); rule.onNodeWithTag("sentence").assertIsDisplayed()
  }

  @Test fun `cümle süzgeci havuzu daraltır, boş havuzda çıkış yolu var`() {
    launch()
    val all = app.reelPool.size
    rule.runOnIdle { app.filters { it.copy(kind = Kind.MOVIE, mood = Mood.LAUGH, maxMins = 90) } }
    rule.waitForIdle(); assertTrue(app.reelPool.size in 1 until all)
    rule.onNodeWithText("film", substring = true).assertExists()
    rule.runOnIdle { app.filters { it.copy(genres = setOf("war"), minRating = 8.0, fromYear = 2025) } }
    rule.onNodeWithText("Makara boş kaldı").assertIsDisplayed()
    rule.onNodeWithText("Süzgeçleri sıfırla").performClick(); rule.waitForIdle(); assertEquals(all, app.reelPool.size)
  }

  @Test fun `diğer süzgeçler paneli çalışır`() {
    launch(); rule.onNodeWithTag("more_filters").performScrollTo().performClick(); rule.waitForIdle()
    tap("genre_western"); assertEquals(setOf("western"), app.user.filters.genres)
  }

  @Test fun `arama, ayrıntı, izlenecek, izledim, not`() {
    launch(); tap("home_search")
    rule.onNodeWithTag("search_field").performTextInput("esaretin bedeli")
    rule.mainClock.advanceTimeBy(500); rule.waitForIdle()
    tap("row_t278"); tap("toggle_watchlist"); assertEquals(listOf("t278"), app.user.watchlist)
    tap("mark_watched"); tap("star_5"); rule.onNodeWithTag("note_field").performTextInput("Umut"); tap("save_rating")
    val w = app.user.watched.single(); assertEquals(5, w.stars); assertEquals("Umut", w.note); assertTrue(app.user.watchlist.isEmpty())
  }

  @Test fun `liste oluştur ve çevir`() {
    launch(); rule.runOnIdle { app.open(Route.Detail("t278")) }; rule.waitForIdle()
    rule.onNodeWithTag("add_to_list").performScrollTo().performClick(); rule.waitForIdle()
    rule.onNodeWithTag("list_name").performTextInput("Kış filmleri"); tap("save_list")
    assertEquals("Kış filmleri", app.user.lists.single().name)
    rule.runOnIdle { app.spinFrom(Source.Custom(app.user.lists.single().key)) }; rule.waitForIdle()
    tap("spin"); assertEquals(Route.Result("t278", Via.REEL), app.stack.last())
  }

  @Test fun `düello şampiyona kadar gider ve geri dönünce düelloda takılmaz`() {
    launch(); tap("tab_together"); tap("mode_duel")
    repeat(7) { tap("duel_0"); rule.mainClock.advanceTimeBy(700); rule.waitForIdle() }
    assertEquals(Via.DUEL, (app.stack.single() as Route.Result).via)
  }

  @Test fun `eşleşme yalnız iki kişinin de seçtiğini gösterir`() {
    launch(); tap("tab_together"); tap("mode_match"); tap("match_ready")
    repeat(12) { tap(if (it < 5) "match_like" else "match_pass") }
    tap("match_ready"); repeat(12) { tap(if (it in 3..8) "match_like" else "match_pass") }
    rule.onNodeWithText("2 ortak seçim").assertIsDisplayed()
  }

  @Test fun `keşfet rafları ve koleksiyonu çevirme`() {
    launch(); tap("tab_discover")
    rule.onNodeWithTag("discover").performScrollToNode(hasText("Türkiye'den"))
    rule.onNodeWithText("Türkiye'den").assertIsDisplayed()
    rule.runOnIdle { app.open(Route.Grid("Netflix", app.catalog!!.spinnable.take(30).map { it.id })) }; rule.waitForIdle()
    tap("spin_these"); assertTrue(app.source is Source.Titles); rule.onNodeWithTag("spin").assertExists()
  }

  @Test fun `defterin bütün sayfaları boşken yol gösterir`() {
    launch(); tap("tab_journal")
    for ((p, t) in listOf("watchlist" to "İzlenecek listen boş", "watched" to "Henüz film işaretlemedin", "decisions" to "Henüz karar yok", "lists" to "Kendi makaranı kur", "stats" to "Özet için veri yok")) {
      rule.onNodeWithTag("journal_$p").performScrollTo().performClick(); rule.waitForIdle(); rule.onNodeWithText(t).assertIsDisplayed()
    }
  }

  @Test fun `dil hemen değişir, yedek alınır ve bozuk yedek anlatılır`() {
    launch(); tap("home_settings"); tap("lang_en")
    rule.onNodeWithText("Settings").assertIsDisplayed(); rule.onAllNodesWithText("Ayarlar").assertCountEquals(0)
    rule.onNodeWithTag("backup").performScrollTo().performClick(); assertNotNull(platform.exported)
    platform.toImport = "bozuk"; rule.onNodeWithTag("restore").performScrollTo().performClick(); rule.waitForIdle()
    rule.onNodeWithText("This isn't a Makara backup. Choose another file.").assertIsDisplayed()
  }

  @Test fun `paketin içindeki katalog okunabilir`() {
    val text = kotlinx.coroutines.runBlocking { akin.makara.resources.Res.readBytes("files/catalog.json").decodeToString() }
    assertTrue(text.startsWith("{\"format\": \"makara-catalog\""))
  }

  @Test fun `geri tuşu sırayla kapatır, kökte sisteme bırakır`() {
    launch(); tap("tab_journal")
    rule.runOnIdle { app.open(Route.Detail("t278")) }; rule.waitForIdle()
    rule.runOnIdle { rule.activity.onBackPressedDispatcher.onBackPressed() }; rule.waitForIdle(); assertTrue(app.stack.isEmpty())
    rule.runOnIdle { rule.activity.onBackPressedDispatcher.onBackPressed() }; rule.waitForIdle(); assertEquals(Tab.SPIN, app.tab)
    assertFalse(rule.activity.onBackPressedDispatcher.hasEnabledCallbacks())
  }
}
