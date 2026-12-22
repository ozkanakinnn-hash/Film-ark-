package akin.makara.ui.screens

import akin.makara.AppState
import akin.makara.LocalApp
import akin.makara.Route
import akin.makara.i18n.LocalStrings
import akin.makara.model.Title
import akin.makara.model.Via
import akin.makara.platform.Haptic
import akin.makara.ui.parts.IconAction
import akin.makara.ui.parts.Poster
import akin.makara.ui.parts.PrimaryButton
import akin.makara.ui.parts.QuietButton
import akin.makara.ui.theme.Icons
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalReduceMotion
import akin.makara.ui.theme.LocalType
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

/** Karar anı: makaranın tepesindeki pencere büyüyerek ekranı kaplar. */
@Composable
fun ResultScreen(route: Route.Result) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  val t = app.catalog?.get(route.id) ?: return
  val calm = LocalReduceMotion.current
  var opened by rememberSaveable { mutableStateOf(false) }
  val open = remember { Animatable(if (calm || opened) 1f else 0f) }
  LaunchedEffect(Unit) { open.animateTo(1f, tween(620, easing = FastOutSlowInEasing)); opened = true }
  var decided by rememberSaveable { mutableStateOf(false) }
  var sharing by remember { mutableStateOf(false) }

  Box(Modifier.fillMaxSize().background(c.bg)) {
    Box(
      Modifier.fillMaxSize().drawWithContent {
        if (open.value >= 1f) drawContent() else {
          val from = Offset(size.width / 2, size.height * 0.42f)
          val r = size.width * 0.13f + hypot(size.width / 2, size.height * 0.58f) * open.value
          clipPath(Path().apply { addOval(Rect(from, r)) }) { this@drawWithContent.drawContent() }
        }
      }.background(c.bg),
    ) {
      Poster(t, app.english, Modifier.fillMaxWidth().align(Alignment.TopCenter).fillMaxSize().padding(bottom = 210.dp), 780)
      Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.bg.copy(alpha = 0.55f), 0.14f to c.bg.copy(alpha = 0f))))
      Row(Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp), Arrangement.SpaceBetween) {
        RoundIcon { IconAction(Icons.close, s.close, { app.resetVetoRight(); app.back() }, Modifier.testTag("result_close")) }
        RoundIcon { IconAction(Icons.share, s.share, { sharing = true }, Modifier.testTag("result_share")) }
      }
      // Karartma yazının boyuna uyar; büyük yazı ayarında da okunur kalır
      val fade = with(LocalDensity.current) { 150.dp.toPx() }
      Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Brush.verticalGradient(0f to c.bg.copy(alpha = 0f), 0.65f to c.bg.copy(alpha = 0.88f), 1f to c.bg, endY = fade)).padding(top = 104.dp).padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp)) {
        Text(if (decided) s.decided else if (route.via == Via.DUEL) s.champion else if (t.isSeries) s.tonightSeries else s.tonight, style = type.bodyStrong, color = c.accentText)
        Text(t.name(app.english), Modifier.padding(top = 2.dp).testTag("result_title").semantics { heading() }, style = type.hero, color = c.ink, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Text(s.meta(t), Modifier.padding(top = 6.dp), style = type.body, color = c.ink)
        val why = app.reasons(t, s)
        if (why.isNotEmpty()) Text(why.joinToString(", ").replaceFirstChar { it.uppercaseChar() } + ".", style = type.small, color = c.muted)
        Spacer(Modifier.height(16.dp))
        if (!decided) PrimaryButton(s.watchThis, { app.decide(t.id, route.via); decided = true; app.haptic(Haptic.THUD) }, Modifier.fillMaxWidth().testTag("result_accept"), Icons.check)
        else PrimaryButton(s.share, { sharing = true }, Modifier.fillMaxWidth(), Icons.share)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
          if (t.trailerKey(app.english) != null) QuietButton(s.trailer, { app.trailer(t) }, Modifier.weight(1f), Icons.play)
          QuietButton(s.about, { app.open(Route.Detail(t.id)) }, Modifier.weight(1f))
        }
        if (!decided && route.via == Via.REEL) {
          if (!app.vetoUsed) QuietButton(s.veto, { vetoAndReturn(app, t) }, Modifier.fillMaxWidth().padding(top = 10.dp).testTag("result_veto"), Icons.veto, tint = c.signal)
          else Text(s.vetoUsed, Modifier.fillMaxWidth().padding(top = 14.dp), style = type.small, color = c.muted)
        }
      }
    }
  }
  if (sharing) ShareSheet(t) { sharing = false }
}

private fun vetoAndReturn(app: AppState, t: Title) { app.haptic(Haptic.THUD); app.veto(t); app.back() }

@Composable
fun RoundIcon(content: @Composable () -> Unit) = Box(Modifier.clip(CircleShape).background(LocalPalette.current.bg.copy(alpha = 0.72f))) { content() }
