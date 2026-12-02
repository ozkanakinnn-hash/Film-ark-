package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkCinemaPalette.marqueeGold,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF65152D),
    onPrimaryContainer = Color(0xFFFFD9E2),
    secondary = DarkCinemaPalette.velvetCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3A0E1C),
    onSecondaryContainer = Color(0xFFFFD9DF),
    tertiary = DarkCinemaPalette.filmTeal,
    onTertiary = Color(0xFF04221F),
    tertiaryContainer = Color(0xFF123A3B),
    onTertiaryContainer = Color(0xFFA8F5EC),
    background = DarkCinemaPalette.background,
    onBackground = DarkCinemaPalette.textPrimary,
    surface = DarkCinemaPalette.surface,
    onSurface = DarkCinemaPalette.textPrimary,
    surfaceVariant = DarkCinemaPalette.surfaceVariant,
    onSurfaceVariant = DarkCinemaPalette.textSecondary,
    outline = DarkCinemaPalette.border,
    error = DarkCinemaPalette.vetoRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    // Tek tasarım kimliği: her zaman Neon Sinema koyu tema (beyaz/açık ekran yok)
    val palette = DarkCinemaPalette
    val colorScheme = DarkColorScheme
    val wheelVisualTheme = WheelThemeManager.resolveWheelTheme(
        palette = palette,
        colorScheme = colorScheme
    )

    CompositionLocalProvider(
        LocalCinemaPalette provides palette,
        LocalWheelVisualTheme provides wheelVisualTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = CinemaShapes,
            content = content
        )
    }
}
