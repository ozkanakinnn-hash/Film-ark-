package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CinemaPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val marqueeGold: Color,
    val marqueeGoldDark: Color,
    val velvetCrimson: Color,
    val rosePremiere: Color,
    val filmTeal: Color,
    val emeraldTicket: Color,
    val vetoRed: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val calloutSurface: Color,
    val selectedChipFill: Color,
    val onAccentTeal: Color,
    val onAccentCrimson: Color
)

/**
 * Koyu Tema — "Neon Sinema": #09090D salon zemini, tek ana vurgu neon fuşya (#B51F4B ailesi),
 * koyu bordo (#65152D) ve derin petrol mavisi (#123A3B) yalnızca ışık/gradyan katmanlarında.
 * (Token adları tarihsel: `marqueeGold` = ana vurgu.) Kaynak: branding/neon-paket/KULLANIM_NOTLARI.txt
 */
val DarkCinemaPalette = CinemaPalette(
    isDark = true,
    background = Color(0xFF09090D),
    surface = Color(0xFF131117),
    surfaceVariant = Color(0xFF1C171F),
    border = Color(0xFF2C2129),
    // Küçük metinde okunabilsin diye vurgu, #B51F4B'nin parlak neon tonu (zeminle kontrast ≈ 5:1)
    marqueeGold = Color(0xFFE8336A),
    marqueeGoldDark = Color(0xFFB51F4B),
    velvetCrimson = Color(0xFFB51F4B),
    rosePremiere = Color(0xFFFF5C8A),
    filmTeal = Color(0xFF3CC7C0),
    emeraldTicket = Color(0xFF22C55E),
    vetoRed = Color(0xFFEF4444),
    textPrimary = Color(0xFFF4F0ED),
    textSecondary = Color(0xFF9B9699),
    textMuted = Color(0xFF6F6A6D),
    heroGradientStart = Color(0xFF3A0E1C),
    heroGradientEnd = Color(0xFF0C1A1B),
    calloutSurface = Color(0xFF16121A),
    selectedChipFill = Color(0xFF3A0F1E),
    onAccentTeal = Color(0xFF041F1C),
    onAccentCrimson = Color(0xFFFFFFFF)
)

/**
 * Açık Tema — "Neon Matine": sıcak kırık beyaz zemin, koyu fuşya vurgu, bordo ve petrol yardımcı tonlar.
 */
val LightCinemaPalette = CinemaPalette(
    isDark = false,
    background = Color(0xFFF7F2F1),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF0E4E7),
    border = Color(0xFFDCC9CE),
    marqueeGold = Color(0xFFB51F4B),
    marqueeGoldDark = Color(0xFF8E1739),
    velvetCrimson = Color(0xFF65152D),
    rosePremiere = Color(0xFFC2185B),
    filmTeal = Color(0xFF123A3B),
    emeraldTicket = Color(0xFF15803D),
    vetoRed = Color(0xFFDC2626),
    textPrimary = Color(0xFF16121A),
    textSecondary = Color(0xFF575056),
    textMuted = Color(0xFF7A7278),
    heroGradientStart = Color(0xFFF8DDE5),
    heroGradientEnd = Color(0xFFDDEBEA),
    calloutSurface = Color(0xFFF3E9EC),
    selectedChipFill = Color(0xFFF8DDE5),
    onAccentTeal = Color(0xFFFFFFFF),
    onAccentCrimson = Color(0xFFFFFFFF)
)

val LocalCinemaPalette = staticCompositionLocalOf { DarkCinemaPalette }

object CinemaTheme {
    val colors: CinemaPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalCinemaPalette.current
}

// Theme-reactive semantic color getters so all screens automatically support Light & Dark modes
val CinemaBackground: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.background

val CinemaSurface: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.surface

val CinemaSurfaceVariant: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.surfaceVariant

val CinemaBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.border

val PopcornGold: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.marqueeGold

val PopcornGoldDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.marqueeGoldDark

val NeonPurple: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.velvetCrimson

val NeonPink: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.rosePremiere

val ElectricCyan: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.filmTeal

val EmeraldGreen: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.emeraldTicket

val VetoRed: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.vetoRed

val TextPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.textPrimary

val TextSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.textSecondary

val TextMuted: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCinemaPalette.current.textMuted

// Cinematic Wheel slice colors (warm Hollywood film-grade palette)
val WheelColors = listOf(
    Color(0xFFB91C1C), // Velvet Theater Red
    Color(0xFFD97706), // Marquee Amber Gold
    Color(0xFF0F766E), // Hollywood Teal
    Color(0xFF9F1239), // Burgundy Premiere
    Color(0xFF15803D), // Emerald Ticket
    Color(0xFF1D4ED8), // Midnight IMAX Blue
    Color(0xFFC2410C), // Tungsten Burnt Orange
    Color(0xFF334155), // Noir Slate
    Color(0xFFCA8A04), // Oscar Brass
    Color(0xFF0E7490)  // Deep Cyan Grade
)
