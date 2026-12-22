package akin.makara.ui.parts

import akin.makara.ui.theme.LocalPalette
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Uygulama simgesindeki makara (tools/make_icons.py ile aynı oranlar). Tepedeki pencere seçilen filmdir. */
@Composable
fun Logo(modifier: Modifier = Modifier) {
  val c = LocalPalette.current
  Canvas(modifier) {
    val r = size.minDimension / 2
    drawCircle(c.lamp, r)
    repeat(5) {
      val a = ((it * 72 - 90) * PI / 180).toFloat()
      drawCircle(if (it == 0) c.signal else c.bg, r * 0.255f, center + Offset(cos(a), sin(a)) * (r * 0.6f))
    }
    drawCircle(c.bg, r * 0.13f)
  }
}
