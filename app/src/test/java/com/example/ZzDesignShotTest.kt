package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.example.data.local.ThemePreferences
import com.example.data.repository.MovieRepository
import com.example.data.repository.RoomRepository
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

// GEÇİCİ görsel kontrol testi — iş bitince silinecek.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
class ZzDesignShotTest {
  @get:Rule val rule = createAndroidComposeRule<MainActivity>()
  private val prefix = System.getProperty("shotPrefix") ?: "s"

  private fun shot(name: String) {
    rule.mainClock.advanceTimeBy(1500)
    rule.waitForIdle()
    val v = rule.activity.window.decorView
    val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
    v.draw(Canvas(bmp))
    val dir = File("build/design-shots").apply { mkdirs() }
    File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
  }

  private fun tapIf(tag: String) {
    if (rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) rule.onNodeWithTag(tag).performClick()
  }

  @Test fun shots() {
    ThemePreferences.setDarkMode(true)
    RoomRepository.recordSavedDecision(MovieRepository.allMovies[12], "Karar Çarkı")
    rule.mainClock.advanceTimeBy(3000)
    shot("a1-home")
    rule.onNodeWithTag("home_screen_list").performScrollToNode(hasTestTag("solo_mode_button"))
    shot("a2-home-mid")
    tapIf("bottom_nav_upcoming"); shot("b-upcoming")
    tapIf("bottom_nav_popular"); shot("c-popular")
    tapIf("bottom_nav_series"); shot("d-series")
    tapIf("bottom_nav_forum"); shot("e-forum")
    tapIf("bottom_nav_home")
    rule.onNodeWithTag("home_screen_list").performScrollToNode(hasTestTag("home_spin_filters_button"))
    rule.onNodeWithTag("home_spin_filters_button").performClick()
    rule.waitForIdle()
    rule.onNodeWithTag("filter_screen_list").performScrollToNode(hasTestTag("launch_wheel_button"))
    shot("f-filter")
    rule.onNodeWithTag("launch_wheel_button").performClick()
    shot("g-wheel")
    rule.onNodeWithTag("spin_wheel_button").performScrollTo().performClick()
    rule.mainClock.advanceTimeBy(9000)
    shot("h-result")
    tapIf("reveal_close_button")
    shot("i-after")
  }
}
