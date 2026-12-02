package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalReduceMotion
import com.example.data.model.Movie
import com.example.ui.theme.NeonBrand
import kotlin.math.cos
import kotlin.math.sin

/*
 * "Neon Sinema" efekt yapı taşları. Hepsi gerçek Compose animasyonu ya da çizimidir (statik resim değil),
 * blur kullanmaz (eski cihazlarda pahalı) ve "Animasyonları azalt" açıkken hareketi kapatır.
 */

/**
 * Glow: önemli düğmelerin arkasında katmanlı neon ışıma. Blur yerine azalan opaklıkta
 * yuvarlak dikdörtgen halkalar çizilir. Basılıyken ışıma güçlenir.
 */
fun Modifier.neonGlow(
    color: Color = NeonBrand.Fuchsia,
    cornerRadius: Dp = 18.dp,
    spread: Dp = 10.dp,
    interactionSource: MutableInteractionSource? = null,
    enabled: Boolean = true
): Modifier = if (!enabled) this else composed {
    val pressed = interactionSource?.collectIsPressedAsState()?.value ?: false
    val strength by animateFloatAsState(if (pressed) 1.45f else 1f, tween(180), label = "neon_glow")
    drawBehind {
        val layers = 5
        val spreadPx = spread.toPx()
        for (i in layers downTo 1) {
            val grow = spreadPx * i / layers
            drawRoundRect(
                color = color.copy(alpha = (0.085f * strength * (layers - i + 1) / layers).coerceAtMost(0.5f)),
                topLeft = Offset(-grow, -grow),
                size = Size(size.width + grow * 2, size.height + grow * 2),
                cornerRadius = CornerRadius(cornerRadius.toPx() + grow)
            )
        }
    }
}

/**
 * Zoom: afişe dokununca 180 ms'de 1.00 → 1.035 büyüme (bırakınca geri). Azaltılmış harekette kapalı.
 * Aynı [interactionSource] tıklanabilir öğeye de verilmelidir.
 */
fun Modifier.posterZoom(interactionSource: MutableInteractionSource): Modifier = composed {
    val reduce = LocalReduceMotion.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduce) 1.035f else 1f,
        animationSpec = tween(180),
        label = "poster_zoom"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Parallax: kaydırılabilir bir alanda katmanı kaydırma miktarının bir kesriyle ters yönde kaydırır.
 * [scrollProvider] her karede okunur (yalnız çizim aşamasında, yeniden kompozisyon yok).
 */
fun Modifier.parallax(scrollProvider: () -> Int, factor: Float = 0.35f): Modifier = composed {
    val reduce = LocalReduceMotion.current
    graphicsLayer {
        if (!reduce) translationY = scrollProvider() * factor
    }
}

/**
 * Afişin baskın rengini çıkarır (detay sayfasında atmosfer için). Ek kütüphane yok: Coil önbellekten
 * 32 px'lik küçük bir kopya ister, doygun pikselleri ağırlıklı ortalar. Yüklenemezse [fallback].
 */
@Composable
fun rememberPosterAccent(movie: Movie, fallback: Color = NeonBrand.Fuchsia): Color {
    val context = LocalContext.current
    var accent by remember(movie.id) { mutableStateOf(fallback) }
    LaunchedEffect(movie.id) {
        val url = movie.resolvedPosterUrl() ?: return@LaunchedEffect
        val request = coil.request.ImageRequest.Builder(context)
            .data(url)
            .size(32)
            .allowHardware(false)
            .build()
        val result = runCatching { coil.Coil.imageLoader(context).execute(request) }.getOrNull()
        val bitmap = ((result as? coil.request.SuccessResult)?.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
            ?: return@LaunchedEffect
        dominantColor(bitmap)?.let { accent = it }
    }
    return accent
}

internal fun dominantColor(bitmap: android.graphics.Bitmap): Color? {
    var r = 0.0; var g = 0.0; var b = 0.0; var weight = 0.0
    val hsv = FloatArray(3)
    val stepX = (bitmap.width / 24).coerceAtLeast(1)
    val stepY = (bitmap.height / 24).coerceAtLeast(1)
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            val p = bitmap.getPixel(x, y)
            android.graphics.Color.colorToHSV(p, hsv)
            // Doygun ve ne çok karanlık ne çok parlak pikseller atmosferi belirler
            val w = (hsv[1] * hsv[1]) * (if (hsv[2] in 0.18f..0.95f) 1f else 0.1f)
            r += android.graphics.Color.red(p) * w
            g += android.graphics.Color.green(p) * w
            b += android.graphics.Color.blue(p) * w
            weight += w
            x += stepX
        }
        y += stepY
    }
    if (weight < 0.5) return null
    val c = android.graphics.Color.rgb((r / weight).toInt(), (g / weight).toInt(), (b / weight).toInt())
    // Koyu temada okunabilir kalsın: parlaklığı 0.45–0.8 bandına çek
    android.graphics.Color.colorToHSV(c, hsv)
    hsv[2] = hsv[2].coerceIn(0.45f, 0.8f)
    hsv[1] = hsv[1].coerceAtLeast(0.35f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

/**
 * Yükleme göstergesi: dönen neon film makarası (5 delik + göbek). Azaltılmış harekette durur.
 */
@Composable
fun NeonReelLoader(modifier: Modifier = Modifier, color: Color = NeonBrand.FuchsiaGlow, spinning: Boolean = true) {
    val reduce = LocalReduceMotion.current
    val angle = if (reduce || !spinning) 0f else {
        val t = rememberInfiniteTransition(label = "reel_loader")
        t.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
            label = "reel_angle"
        ).value
    }
    Canvas(modifier) {
        val r = size.minDimension / 2f
        val c = center
        rotate(angle, c) {
            drawCircle(color.copy(alpha = 0.18f), radius = r, center = c)
            drawCircle(color, radius = r * 0.92f, center = c, style = Stroke(width = r * 0.1f))
            for (i in 0 until 5) {
                val a = Math.toRadians(i * 72.0 - 90.0)
                drawCircle(
                    color = color.copy(alpha = 0.85f),
                    radius = r * 0.2f,
                    center = Offset(c.x + (r * 0.52f * cos(a)).toFloat(), c.y + (r * 0.52f * sin(a)).toFloat()),
                    style = Stroke(width = r * 0.08f)
                )
            }
            drawCircle(color, radius = r * 0.12f, center = c)
        }
    }
}

/** Afiş çerçevesi: üstte fuşya, altta petrol tonlu ince neon kenar fırçası. */
val NeonPosterFrame: Brush
    get() = Brush.verticalGradient(
        listOf(NeonBrand.FuchsiaGlow.copy(alpha = 0.55f), Color(0x22FFFFFF), NeonBrand.PetrolGlow.copy(alpha = 0.35f))
    )
