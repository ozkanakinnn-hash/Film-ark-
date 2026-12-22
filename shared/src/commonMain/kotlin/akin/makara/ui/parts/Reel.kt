package akin.makara.ui.parts

import akin.makara.model.Title
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalReduceMotion
import akin.makara.ui.theme.LocalType
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

const val SLOTS = 6
private const val STEP = 360f / SLOTS

/**
 * Bir dönüşün planı. Pencereler makaranın altından geçerken içlerindeki afiş değişir; böylece 6 pencereli makara
 * bütün havuzu taşır. Son turda imlecin altına tam olarak [winner] gelir.
 */
class SpinPlan(start: List<Title>, private val fillers: List<Title>, val winner: Title, val turns: Int) {
  private val before = start
  /** 0 → [total] derece; kazanan [slot]'ta durur. */
  val slot = (0 until SLOTS).first { it == WINNER_SLOT }
  val total = turns * 360f + (360f - slot * STEP)
  private val last = List(SLOTS) { if (it == slot) winner else fillers[it % fillers.size] }

  /** Pencerenin en alttan (180°) kaçıncı geçişi. */
  fun crossings(i: Int, rotation: Float): Int = floor((i * STEP + rotation - 180f) / 360f).toInt() + 1
  private fun base(i: Int) = crossings(i, 0f)

  fun titleAt(i: Int, rotation: Float): Title {
    val n = crossings(i, rotation) - base(i)
    return when {
      n <= 0 -> before[i]
      n >= crossings(i, total) - base(i) -> last[i]
      else -> fillers[(i * 5 + n) % fillers.size]
    }
  }

  /** Durunca pencerelerin yeni sırası: kazanan tepede (0). */
  fun settled(): List<Title> = List(SLOTS) { titleAt((it + slot) % SLOTS, total) }

  companion object { private const val WINNER_SLOT = 2 }
}

@Stable
class ReelState(initial: List<Title>) {
  var slots by mutableStateOf(initial)
  var plan by mutableStateOf<SpinPlan?>(null)
  val rotation = Animatable(0f)
  val spinning get() = plan != null
}

/** Uygulamanın imzası: pencerelerinde afişler olan sarı film makarası. */
@Composable
fun Reel(
  state: ReelState, english: Boolean, label: String, enabled: Boolean, onSpin: () -> Unit, onTick: () -> Unit, onStop: (Title) -> Unit,
  modifier: Modifier = Modifier,
) {
  val c = LocalPalette.current
  val calm = LocalReduceMotion.current
  val plan = state.plan
  LaunchedEffect(plan) {
    if (plan == null) return@LaunchedEffect
    if (!calm) {
      state.rotation.snapTo(0f)
      var tick = 0
      state.rotation.animateTo(plan.total, tween(4200, easing = CubicBezierEasing(0.18f, 0.55f, 0.12f, 1f))) {
        val now = floor((value + STEP / 2) / STEP).toInt()
        if (now != tick) { tick = now; onTick() }
      }
    }
    state.slots = plan.settled()
    state.rotation.snapTo(0f)
    state.plan = null
    onStop(plan.winner)
  }

  BoxWithConstraints(modifier.aspectRatio(1f), Alignment.Center) {
    val d: Dp = maxWidth
    val ring = d * 0.325f
    val hole = d * 0.272f
    Box(Modifier.fillMaxSize().shadow(18.dp, CircleShape, clip = false).graphicsLayer { rotationZ = state.rotation.value }) {
      Canvas(Modifier.fillMaxSize()) {
        val r = size.minDimension / 2
        drawCircle(c.lampShade, r)
        drawCircle(c.lamp, r * 0.965f)
        // Kenardaki çentikler dönüşü okunur kılar
        repeat(36) {
          val a = (it * 10 * PI / 180).toFloat()
          drawLine(c.lampShade, center + Offset(cos(a), sin(a)) * (r * 0.965f), center + Offset(cos(a), sin(a)) * (r * 0.935f), r * 0.012f)
        }
        // Pencereler arasındaki perçinler
        repeat(SLOTS) {
          val a = ((it * STEP + STEP / 2) * PI / 180).toFloat()
          drawCircle(c.lampShade, r * 0.026f, center + Offset(cos(a - (PI / 2).toFloat()), sin(a - (PI / 2).toFloat())) * (r * 0.845f))
        }
      }
      for (i in 0 until SLOTS) key(i) {
        val t by remember(plan, state.slots) { derivedStateOf { plan?.titleAt(i, state.rotation.value) ?: state.slots[i] } }
        val a = (i * STEP * PI / 180).toFloat()
        Box(
          Modifier.align(Alignment.Center).offset(ring * sin(a), -ring * cos(a)).size(hole)
            .graphicsLayer { rotationZ = i * STEP }.clip(CircleShape).background(c.bg),
        ) { Poster(t, english, Modifier.fillMaxSize(), 342) }
      }
    }
    // Göbek: çevirme düğmesi
    Box(
      Modifier.size(d * 0.33f).clip(CircleShape).background(c.bg).clickable(enabled && !state.spinning, role = Role.Button, onClick = onSpin).testTag("spin"),
      Alignment.Center,
    ) { Text(label, style = if (state.spinning) LocalType.current.section else LocalType.current.title, color = if (enabled) c.ink else c.muted, textAlign = TextAlign.Center) }
    // İmleç
    Canvas(Modifier.align(Alignment.TopCenter).offset(y = (-10).dp).size(d * 0.085f, d * 0.1f)) {
      val p = Path().apply { moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2, size.height); close() }
      drawPath(p, c.signal)
    }
  }
}

/** Film kenarındaki perforasyon; düello ve paylaşım kartında kare ayırıcı. */
@Composable
fun Perforation(modifier: Modifier = Modifier, vertical: Boolean = false) {
  val c = LocalPalette.current
  Canvas(modifier) {
    if (vertical) {
      val h = size.width * 0.55f; val step = h * 1.9f
      val n = (size.height / step).toInt(); val lead = (size.height - (n - 1) * step - h) / 2
      repeat(n) { drawRoundRect(c.line, Offset(size.width * 0.2f, lead + it * step), Size(size.width * 0.6f, h), androidx.compose.ui.geometry.CornerRadius(h * 0.25f)) }
      return@Canvas
    }
    val w = size.height * 0.55f; val step = w * 1.9f
    val n = ceil(size.width / step).toInt()
    val lead = (size.width - (n - 1) * step - w) / 2
    repeat(n) { drawRoundRect(c.line, Offset(lead + it * step, size.height * 0.2f), Size(w, size.height * 0.6f), androidx.compose.ui.geometry.CornerRadius(w * 0.25f)) }
  }
}
