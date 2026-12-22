package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonBrand
import com.example.ui.theme.NeonTokens

/**
 * Ortak durum ekranları: boş liste, hata, yükleniyor. Bütün listeler aynı görünümü kullanır.
 */

@Composable
fun NeonEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Movie,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    NeonStateBox(modifier.testTag("neon_empty_state")) {
        Icon(icon, contentDescription = null, tint = NeonBrand.FuchsiaGlow, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = NeonBrand.Title, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, fontSize = NeonTokens.TextBody, color = NeonBrand.Secondary, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            NoirSecondaryButton(text = actionLabel, onClick = onAction, contentColor = NeonBrand.FuchsiaGlow)
        }
    }
}

@Composable
fun NeonErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    NeonEmptyState(
        title = "Bir şeyler ters gitti",
        message = message,
        icon = Icons.Outlined.CloudOff,
        actionLabel = if (onRetry != null) "Tekrar dene" else null,
        onAction = onRetry,
        modifier = modifier.testTag("neon_error_state")
    )
}

@Composable
fun NeonLoadingState(modifier: Modifier = Modifier, message: String = "Yükleniyor…") {
    NeonStateBox(modifier.testTag("neon_loading_state")) {
        NeonReelLoader(modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(12.dp))
        Text(message, fontSize = NeonTokens.TextBody, color = NeonBrand.Secondary)
    }
}

/** Kontrollü cam panel: yarı saydam kart zemini + ince ışık kenarı (blur yok). */
@Composable
fun NeonGlassPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .background(
                Brush.verticalGradient(listOf(NeonBrand.Card.copy(alpha = 0.86f), NeonBrand.Noir.copy(alpha = 0.78f))),
                NeonTokens.ShapeLarge
            )
            .border(
                1.dp,
                Brush.verticalGradient(listOf(NeonBrand.Title.copy(alpha = 0.14f), NeonBrand.FuchsiaGlow.copy(alpha = 0.18f))),
                NeonTokens.ShapeLarge
            )
            .padding(NeonTokens.InnerPadding),
        content = content
    )
}

@Composable
private fun NeonStateBox(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier = modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, content = content)
    }
}
