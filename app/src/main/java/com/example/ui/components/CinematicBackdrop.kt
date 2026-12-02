package com.example.ui.components

import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.local.LocalReduceMotion
import com.example.ui.theme.CinemaTheme
import com.example.ui.theme.CinemaMotion
import com.example.ui.theme.NeonBrand
import kotlin.random.Random

/**
 * Tüm ekranların arkasındaki "Neon Sinema" ortam katmanı (paket: 05 film şeridi ve arka plan):
 * - Sol üstte koyu bordo (#65152D) ışık, sağ altta derin petrol (#123A3B) ışık,
 * - Ortadan geçen ince fuşya projektör huzmesi,
 * - Kenar vinyeti ve çok hafif statik film greni.
 * Işık geçişleri: [sceneKey] (ekran) değişince ışık kaynakları yeni konumlarına 900 ms'de süzülür —
 * sonlu bir animasyon; sürekli parlayan/dönen bir şey yok. Azaltılmış harekette anında yer değiştirir.
 */
@Composable
fun CinematicBackdrop(
    modifier: Modifier = Modifier,
    sceneKey: Any? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = CinemaTheme.colors
    val reduce = LocalReduceMotion.current
    val grain = remember {
        val rnd = Random(42)
        List(260) { Triple(rnd.nextFloat(), rnd.nextFloat(), rnd.nextFloat()) }
    }
    // Ekrana göre ışık konumları (kesir olarak); her ekran biraz farklı bir "sahne ışığı" alır
    val seed = ((sceneKey as? Enum<*>)?.ordinal ?: sceneKey?.hashCode() ?: 0).let { if (it < 0) -it else it }
    val bordoTarget = Offset(0.05f + (seed % 5) * 0.06f, 0.02f + (seed % 3) * 0.05f)
    val petrolTarget = Offset(0.95f - (seed % 4) * 0.06f, 0.88f - (seed % 3) * 0.06f)
    val spec = tween<Offset>(if (reduce) 0 else 900, easing = CinemaMotion.EmphasizedDecelerate)
    val bordo by animateOffsetAsState(bordoTarget, spec, label = "backdrop_bordo")
    val petrol by animateOffsetAsState(petrolTarget, spec, label = "backdrop_petrol")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bc = Offset(w * bordo.x, h * bordo.y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonBrand.Bordo.copy(alpha = 0.55f), NeonBrand.Bordo.copy(alpha = 0.12f), Color.Transparent),
                    center = bc,
                    radius = w * 1.0f
                ),
                radius = w * 1.0f,
                center = bc
            )
            val pc = Offset(w * petrol.x, h * petrol.y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonBrand.Petrol.copy(alpha = 0.60f), NeonBrand.Petrol.copy(alpha = 0.14f), Color.Transparent),
                    center = pc,
                    radius = w * 0.95f
                ),
                radius = w * 0.95f,
                center = pc
            )
            // İnce fuşya projektör huzmesi (bordo ışıktan aşağı doğru)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, NeonBrand.Fuchsia.copy(alpha = 0.06f), Color.Transparent),
                    start = Offset(bc.x, bc.y),
                    end = Offset(w * 0.9f, h * 0.55f)
                )
            )
            // Vinyet
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f)),
                    center = Offset(w / 2f, h * 0.45f),
                    radius = maxOf(w, h) * 0.85f
                )
            )
            // Film greni
            grain.forEach { (x, y, a) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.016f + a * 0.028f),
                    radius = 0.6f + a * 1.1f,
                    center = Offset(x * w, y * h)
                )
            }
        }
        content()
    }
}
