package com.example

import android.content.Intent
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.MovieRepository
import com.example.ui.components.TrailerButton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

/** Fragman uygulama içine gömülmez: düğme YouTube'u ACTION_VIEW ile açar (proje kuralı). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TrailerLauncherRobolectricTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun trailerButton_opensYoutubeExternally() {
        val movie = MovieRepository.allMovies.first { it.trailerKey != null }
        rule.setContent { TrailerButton(movie = movie) }
        rule.onNodeWithTag("trailer_button").performClick()
        rule.waitForIdle()
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val started = Shadows.shadowOf(app).nextStartedActivity
        assertNotNull(started)
        assertEquals(Intent.ACTION_VIEW, started.action)
        assertTrue(started.dataString!!.startsWith("https://www.youtube.com/watch?v=${movie.trailerKey}"))
    }
}
