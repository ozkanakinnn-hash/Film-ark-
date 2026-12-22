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
    surface = Color(0xFF171116),
    surfaceVariant = Color(0xFF21171E),
    border = Color(0xFF2C2129),
    // Küçük metinde okunabilsin diye vurgu, #B51F4B'nin parlak neon tonu (#E92769, zeminle kontrast ≈ 4.9:1)
    marqueeGold = Color(0xFFE92769),
    marqueeGoldDark = Color(0xFFB51F4B),
    velvetCrimson = Color(0xFFB51F4B),
    rosePremiere = Color(0xFFFF5C8A),
    filmTeal = Color(0xFF32C5BE),
    // Onay rengi paletteki turkuaz (yeşil kullanılmaz)
    emeraldTicket = Color(0xFF32C5BE),
    vetoRed = Color(0xFFEF4444),
    textPrimary = Color(0xFFF4F0ED),
    textSecondary = Color(0xFFAAA2A8),
    textMuted = Color(0xFF7D767B),
    heroGradientStart = Color(0xFF3A0E1C),
    heroGradientEnd = Color(0xFF0C1A1B),
    calloutSurface = Color(0xFF171116),
    selectedChipFill = Color(0xFF3A0F1E),
    onAccentTeal = Color(0xFF041F1C),
    onAccentCrimson = Color(0xFFFFFFFF)
)

/**
 * Açık tema kaldırıldı (tek tasarım kimliği: Neon Sinema). Eski çağrılar için takma ad.
 */
val LightCinemaPalette = DarkCinemaPalette

/** Neon Sinema marka tonları (KULLANIM_NOTLARI.txt). Sabit marka renkleri gerektiğinde bunları kullan. */
object NeonBrand {
    val Noir = Color(0xFF09090D)
    val Bordo = Color(0xFF65152D)
    /** Koyu bordo: derin arka plan ışıkları ve bölüm zeminleri. */
    val DeepBordo = Color(0xFF401020)
    val Fuchsia = Color(0xFFB51F4B)
    /** Küçük metin/ince çizgi için fuşyanın parlak neon tonu. */
    val FuchsiaGlow = Color(0xFFE92769)
    val Petrol = Color(0xFF123A3B)
    val PetrolGlow = Color(0xFF32C5BE)
    val Title = Color(0xFFF4F0ED)
    val Secondary = Color(0xFFAAA2A8)
    /** Yıldız/puan simgesi (yalnızca puan göstergesi). */
    val Star = Color(0xFFF5B83D)
    /** Kart zemini. */
    val Card = Color(0xFF171116)
    /** Turkuaz vurgu (SOLDAKİ, onay). */
    val Turquoise = Color(0xFF32C5BE)
    /** Silme / veto / hata. */
    val Danger = Color(0xFFEF4444)
    /** Kırmızı zemin üstündeki açık metin. */
    val DangerSoft = Color(0xFFFCA5A5)
}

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

// Çark dilimi yedek renkleri (afiş yüklenemezse): neon bordo / petrol / fuşya ailesi
val WheelColors = listOf(
    Color(0xFF65152D),
    Color(0xFF123A3B),
    Color(0xFFB51F4B),
    Color(0xFF2A0F1B),
    Color(0xFF0F2425),
    Color(0xFF8E1739),
    Color(0xFF1B4D4E),
    Color(0xFF3A0E1C),
    Color(0xFF7A1A36),
    Color(0xFF163F40)
)
