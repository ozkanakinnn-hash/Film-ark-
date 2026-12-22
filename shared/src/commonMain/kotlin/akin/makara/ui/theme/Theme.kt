package akin.makara.ui.theme

import akin.makara.platform.SystemBars
import akin.makara.resources.Res
import akin.makara.resources.sofia_400
import akin.makara.resources.sofia_600
import akin.makara.resources.sofia_700
import akin.makara.resources.sofia_xcond_700
import akin.makara.resources.sofia_xcond_800
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font

/**
 * Renkler sinemanın kendi malzemesinden: Yeşilçam'ın çam yeşili zemin, film kenarı baskısının sarısı (makara),
 * vizyon biletinin domates kırmızısı (yalnızca veto, imleç ve uyarı).
 */
@Immutable
data class Palette(
  val bg: Color, val surface: Color, val raised: Color, val line: Color,
  val ink: Color, val muted: Color,
  val lamp: Color, val onLamp: Color, val lampShade: Color,
  /** Zemin üstünde okunabilen vurgu yazısı */
  val accentText: Color,
  val signal: Color, val onSignal: Color,
  val dark: Boolean,
)

val DarkPalette = Palette(
  bg = Color(0xFF0C211B), surface = Color(0xFF143129), raised = Color(0xFF1E4438), line = Color(0xFF2F5A4B),
  ink = Color(0xFFF3F1E2), muted = Color(0xFFA3BFB2),
  lamp = Color(0xFFFFC42E), onLamp = Color(0xFF1E1702), lampShade = Color(0xFFD99C0B),
  accentText = Color(0xFFFFCF52), signal = Color(0xFFFF6B4A), onSignal = Color(0xFF2A0A02), dark = true,
)
val LightPalette = Palette(
  bg = Color(0xFFE6EFE4), surface = Color(0xFFF9FCF6), raised = Color(0xFFD5E3D5), line = Color(0xFFB4C9B8),
  ink = Color(0xFF0F2A21), muted = Color(0xFF486357),
  lamp = Color(0xFFFFC42E), onLamp = Color(0xFF1E1702), lampShade = Color(0xFFD99C0B),
  accentText = Color(0xFF0B6146), signal = Color(0xFFC63A1C), onSignal = Color(0xFFFFFFFF), dark = false,
)

@Immutable
data class Type(
  val hero: TextStyle, val title: TextStyle, val section: TextStyle, val name: TextStyle,
  val body: TextStyle, val bodyStrong: TextStyle, val small: TextStyle, val label: TextStyle,
)

val LocalPalette = staticCompositionLocalOf { DarkPalette }
val LocalType = staticCompositionLocalOf<Type> { error("Tema yok") }
val LocalReduceMotion = staticCompositionLocalOf { false }

object Shape {
  /** Film karesi: az yuvarlak */
  val frame = RoundedCornerShape(6.dp)
  val control = RoundedCornerShape(14.dp)
  val panel = RoundedCornerShape(20.dp)
  val pill = RoundedCornerShape(50)
}

@Composable
fun MakaraTheme(dark: Boolean, reduceMotion: Boolean, content: @Composable () -> Unit) {
  val c = if (dark) DarkPalette else LightPalette
  val display = FontFamily(Font(Res.font.sofia_xcond_700, FontWeight.Bold), Font(Res.font.sofia_xcond_800, FontWeight.ExtraBold))
  val text = FontFamily(Font(Res.font.sofia_400, FontWeight.Normal), Font(Res.font.sofia_600, FontWeight.SemiBold), Font(Res.font.sofia_700, FontWeight.Bold))
  val type = Type(
    hero = TextStyle(fontFamily = display, fontWeight = FontWeight.ExtraBold, fontSize = 48.sp, lineHeight = 46.sp),
    title = TextStyle(fontFamily = display, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, lineHeight = 35.sp),
    section = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 28.sp),
    name = TextStyle(fontFamily = text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 19.sp),
    body = TextStyle(fontFamily = text, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyStrong = TextStyle(fontFamily = text, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
    small = TextStyle(fontFamily = text, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 19.sp),
    label = TextStyle(fontFamily = text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 16.sp),
  )
  val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
    primary = c.lamp, onPrimary = c.onLamp, background = c.bg, onBackground = c.ink, surface = c.surface, onSurface = c.ink,
    surfaceVariant = c.raised, onSurfaceVariant = c.muted, outline = c.line, error = c.signal, onError = c.onSignal,
    surfaceContainerLow = c.surface, surfaceContainer = c.surface, surfaceContainerHigh = c.surface, surfaceContainerHighest = c.raised,
    secondaryContainer = c.lamp, onSecondaryContainer = c.onLamp,
  )
  SystemBars(dark)
  CompositionLocalProvider(LocalPalette provides c, LocalType provides type, LocalReduceMotion provides reduceMotion) {
    MaterialTheme(
      colorScheme = scheme,
      typography = Typography().let { d ->
        d.copy(bodyLarge = type.body, bodyMedium = type.small, titleLarge = type.section, labelLarge = type.bodyStrong, headlineSmall = type.section)
      },
      content = content,
    )
  }
}
