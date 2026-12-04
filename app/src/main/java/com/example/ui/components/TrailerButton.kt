package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Resmi fragman uygulama içinde bir pencerede, YouTube'un RESMİ gömülü oynatıcısıyla oynatılır
 * ([TrailerPlayerActivity]); gömmeye kapalı videolar için pencerede "YouTube'da Aç" yedeği vardır.
 *
 * YouTube API Hizmetleri koşulları: oynatıcı değiştirilmez (logo, reklam, kontroller gizlenmez),
 * en az 200x200 boyutundadır, video indirilmez/arka planda oynatılmaz, yalnızca kullanıcı dokununca yüklenir.
 * Gizlilik dostu youtube-nocookie.com alanı kullanılır. API anahtarı gerekmez.
 */
object TrailerLauncher {
    private val KEY = Regex("^[A-Za-z0-9_-]{6,20}$")

    /** Gömülü oynatıcı adresi (anahtar doğrulanmazsa null). */
    fun embedUrl(trailerKey: String): String? =
        if (KEY.matches(trailerKey)) {
            "https://www.youtube-nocookie.com/embed/$trailerKey?autoplay=1&playsinline=1&rel=0"
        } else {
            null
        }

    fun youtubeUrl(trailerKey: String): String = "https://www.youtube.com/watch?v=$trailerKey"

    fun open(context: Context, trailerKey: String): Boolean = runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl(trailerKey))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.isSuccess
}

@Composable
fun TrailerButton(
    movie: Movie,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") accent: Color = Color(0xFFB51F4B)
) {
    val key = movie.trailerKey ?: return
    val context = LocalContext.current
    NoirPrimaryButton(
        text = "Fragmanı izle",
        icon = Icons.Default.PlayArrow,
        onClick = {
            // Uygulama içi pencere; açılamazsa YouTube'a düşer
            runCatching { context.startActivity(TrailerPlayerActivity.intent(context, movie.title, key)) }
                .onFailure { TrailerLauncher.open(context, key) }
        },
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Fragmanı izle, uygulama içinde açılır" }
            .testTag("trailer_button")
    )
}
