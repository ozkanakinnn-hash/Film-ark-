package akin.makara.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** 24×24 çizgi simgeler. Bir kısmı Lucide'den (ISC lisansı), makara Makara'ya özgü. */
object Icons {
  val reel = icon("M2.5 12a9.5 9.5 0 1 0 19 0a9.5 9.5 0 1 0-19 0", "M10.4 12a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0-3.2 0", "M10 6.6a2 2 0 1 0 4 0a2 2 0 1 0-4 0", "M10 17.4a2 2 0 1 0 4 0a2 2 0 1 0-4 0", "M15.4 12a2 2 0 1 0 4 0a2 2 0 1 0-4 0", "M4.6 12a2 2 0 1 0 4 0a2 2 0 1 0-4 0")
  val compass = icon("M2.5 12a9.5 9.5 0 1 0 19 0a9.5 9.5 0 1 0-19 0", "M15.8 8.2l-2.2 5.4l-5.4 2.2l2.2-5.4z")
  val pair = icon("M4 5h6.5v14H4z", "M13.5 5H20v14h-6.5z")
  val book = icon("M4 19.5v-15A2.5 2.5 0 0 1 6.5 2H20v20H6.5a2.5 2.5 0 0 1 0-5H20", "M9 7h6")
  val search = icon("M4 11a7 7 0 1 0 14 0a7 7 0 1 0-14 0", "M21 21l-4.9-4.9")
  val gear = icon("M10.40 5.08L10.58 2.51L13.42 2.51L13.60 5.08L15.76 5.98L17.71 4.28L19.72 6.29L18.02 8.24L18.92 10.40L21.49 10.58L21.49 13.42L18.92 13.60L18.02 15.76L19.72 17.71L17.71 19.72L15.76 18.02L13.60 18.92L13.42 21.49L10.58 21.49L10.40 18.92L8.24 18.02L6.29 19.72L4.28 17.71L5.98 15.76L5.08 13.60L2.51 13.42L2.51 10.58L5.08 10.40L5.98 8.24L4.28 6.29L6.29 4.28L8.24 5.98z", "M9 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0")
  val back = icon("M19 12H5", "M12 19l-7-7l7-7")
  val close = icon("M18 6L6 18", "M6 6l12 12")
  val chevron = icon("M9 6l6 6l-6 6")
  val check = icon("M20 6L9 17l-5-5")
  val plus = icon("M12 5v14", "M5 12h14")
  val bookmark = icon("M18 21l-6-4.2L6 21V5a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2z")
  val bookmarkFull = icon("M18 21l-6-4.2L6 21V5a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2z", fill = true)
  val eye = icon("M2 12s3.6-7 10-7s10 7 10 7s-3.6 7-10 7S2 12 2 12z", "M9 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0")
  val play = icon("M7 4.5v15l12-7.5z", fill = true)
  val share = icon("M12 15V3", "M7.5 7.5L12 3l4.500 4.500", "M5 12v7a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-7")
  val veto = icon("M2.500 12a9.500 9.500 0 1 0 19 0a9.500 9.500 0 1 0-19 0", "M5.300 5.300l13.400 13.400")
  val star = icon("M12 2.800l2.900 5.900l6.500 0.900l-4.700 4.600l1.100 6.500L12 17.600l-5.800 3.100l1.100-6.500L2.600 9.600l6.500-0.900z")
  val starFull = icon("M12 2.800l2.900 5.900l6.500 0.900l-4.700 4.600l1.100 6.500L12 17.600l-5.800 3.100l1.100-6.500L2.600 9.600l6.500-0.900z", fill = true)
  val trash = icon("M4 7h16", "M9 7V4h6v3", "M6 7l1 14h10l1-14", "M10 11v6", "M14 11v6")
  val list = icon("M9 6h12", "M9 12h12", "M9 18h12", "M4 6h0.01", "M4 12h0.01", "M4 18h0.01")

  private fun icon(vararg paths: String, fill: Boolean = false): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f).apply {
      paths.forEach {
        addPath(
          PathParser().parsePathString(it).toNodes(), fill = if (fill) SolidColor(Color.Black) else null, stroke = SolidColor(Color.Black),
          strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
        )
      }
    }.build()
}
