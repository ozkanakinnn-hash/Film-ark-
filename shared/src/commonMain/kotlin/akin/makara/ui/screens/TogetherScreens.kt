package akin.makara.ui.screens

import akin.makara.AppState
import akin.makara.LocalApp
import akin.makara.Route
import akin.makara.i18n.LocalStrings
import akin.makara.logic.Bracket
import akin.makara.model.Title
import akin.makara.model.Via
import akin.makara.platform.Haptic
import akin.makara.ui.parts.Empty
import akin.makara.ui.parts.Gutter
import akin.makara.ui.parts.Perforation
import akin.makara.ui.parts.Poster
import akin.makara.ui.parts.PosterCard
import akin.makara.ui.parts.PrimaryButton
import akin.makara.ui.parts.QuietButton
import akin.makara.ui.parts.TextAction
import akin.makara.ui.parts.TopBar
import akin.makara.ui.theme.Icons
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalReduceMotion
import akin.makara.ui.theme.LocalType
import akin.makara.ui.theme.Shape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

const val MATCH_CARDS = 12

@Composable
fun TogetherScreen() {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  val deck = remember(app.catalog) { app.contenders(4) }
  Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Gutter)) {
    Text(s.togetherTitle, Modifier.padding(top = 14.dp, bottom = 16.dp).semantics { heading() }, style = type.hero, color = c.ink)
    ModeCard(s.duel, s.duelBody, { app.open(Route.Duel) }, "mode_duel") {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { deck.take(2).forEach { Poster(it, app.english, Modifier.width(78.dp).aspectRatio(2f / 3f).clip(Shape.frame), 185) } }
    }
    Spacer(Modifier.height(14.dp))
    ModeCard(s.match, s.matchBody, { app.open(Route.Match) }, "mode_match") {
      Box(Modifier.size(150.dp, 124.dp), Alignment.Center) {
        deck.drop(2).forEachIndexed { i, t -> Poster(t, app.english, Modifier.padding(start = if (i == 0) 0.dp else 52.dp, end = if (i == 0) 52.dp else 0.dp).width(76.dp).rotate(if (i == 0) -9f else 9f).aspectRatio(2f / 3f).clip(Shape.frame), 185) }
      }
    }
    Text(s.usesFilters, Modifier.padding(vertical = 18.dp), style = type.small, color = c.muted)
  }
}

@Composable
private fun ModeCard(title: String, body: String, onClick: () -> Unit, tag: String, art: @Composable () -> Unit) {
  val c = LocalPalette.current; val type = LocalType.current
  Column(Modifier.fillMaxWidth().clip(Shape.panel).background(c.surface).clickable(role = Role.Button, onClick = onClick).padding(18.dp).testTag(tag)) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Bottom) {
      Text(title, Modifier.weight(1f), style = type.hero, color = c.accentText); art()
    }
    Text(body, Modifier.padding(top = 12.dp), style = type.body, color = c.ink)
  }
}

@Composable
fun DuelScreen() {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  var bracket by remember { mutableStateOf(newDuel(app)) }
  Column(Modifier.fillMaxSize().navigationBarsPadding()) {
    TopBar(s.duel, { app.back() })
    val b = bracket
    val pair = b?.pair
    if (b == null) Empty(s.notEnough, "")
    else if (pair != null) {
      Row(Modifier.fillMaxWidth().padding(horizontal = Gutter), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(s.roundName(b.round.size), style = type.title, color = c.ink)
        Text(s.matchOf(b.index + 1, b.matches), style = type.bodyStrong, color = c.muted)
      }
      Text(s.tapFavourite, Modifier.padding(horizontal = Gutter).padding(bottom = 10.dp), style = type.body, color = c.muted)
      val calm = LocalReduceMotion.current
      AnimatedContent(b, Modifier.weight(1f), transitionSpec = {
        if (calm) fadeIn() togetherWith fadeOut() else (slideInHorizontally(tween(320)) { it } + fadeIn()) togetherWith (slideOutHorizontally(tween(320)) { -it } + fadeOut())
      }) { shown ->
        // Dikey film şeridinde alt alta iki kare; afişler kırpılmadan büyük görünür
        Row(Modifier.fillMaxSize().background(c.surface).padding(horizontal = 6.dp)) {
          Perforation(Modifier.fillMaxHeight().width(20.dp), vertical = true)
          Column(Modifier.weight(1f).padding(horizontal = 6.dp, vertical = 10.dp), Arrangement.spacedBy(10.dp)) {
            shown.pair?.toList()?.forEachIndexed { i, t ->
              Contender(t, Modifier.weight(1f).testTag("duel_$i")) {
                app.haptic(Haptic.TICK)
                if (shown == bracket) {
                  val next = shown.choose(t)
                  // Şampiyonda düello ekranı kapanır, yerine sonuç gelir
                  if (next.champion != null) { app.haptic(Haptic.THUD); app.back(); app.open(Route.Result(t.id, Via.DUEL)) } else bracket = next
                }
              }
            }
          }
          Perforation(Modifier.fillMaxHeight().width(20.dp), vertical = true)
        }
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}

private fun newDuel(app: AppState): Bracket? {
  val c = app.contenders(8)
  return Bracket.sizeFor(c.size)?.let { Bracket(c.take(it)) }
}

@Composable
private fun Contender(t: Title, modifier: Modifier, onClick: () -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  Row(modifier.fillMaxWidth().clip(Shape.frame).background(c.raised).clickable(role = Role.Button, onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
    Poster(t, app.english, Modifier.fillMaxHeight().aspectRatio(2f / 3f, matchHeightConstraintsFirst = true), 500)
    Column(Modifier.weight(1f).padding(12.dp)) {
      Text(t.name(app.english), style = type.section, color = c.ink, maxLines = 4, overflow = TextOverflow.Ellipsis)
      Text(s.meta(t), Modifier.padding(top = 4.dp), style = type.small, color = c.muted, maxLines = 4, overflow = TextOverflow.Ellipsis)
    }
  }
}

private enum class Phase { READY1, PICK1, READY2, PICK2, RESULT }

@Composable
fun MatchScreen() {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  var deck by remember { mutableStateOf(app.contenders(MATCH_CARDS)) }
  var phase by remember { mutableStateOf(Phase.READY1) }
  var index by remember { mutableStateOf(0) }
  var first by remember { mutableStateOf(emptySet<String>()) }
  var second by remember { mutableStateOf(emptySet<String>()) }
  fun restart() { deck = app.contenders(MATCH_CARDS); phase = Phase.READY1; index = 0; first = emptySet(); second = emptySet() }

  Column(Modifier.fillMaxSize().navigationBarsPadding()) {
    TopBar(s.match, { app.back() })
    if (deck.size < 4) { Empty(s.notEnough, ""); return@Column }
    when (phase) {
      Phase.READY1, Phase.READY2 -> {
        val n = if (phase == Phase.READY1) 1 else 2
        Column(Modifier.fillMaxSize().padding(horizontal = Gutter), Arrangement.Center, Alignment.CenterHorizontally) {
          Text(if (n == 1) s.player(1) else s.passTo(2), style = type.hero, color = c.ink, textAlign = TextAlign.Center)
          Text(if (n == 1) s.matchBody else s.passBody, Modifier.padding(top = 10.dp, bottom = 26.dp), style = type.body, color = c.muted, textAlign = TextAlign.Center)
          PrimaryButton(s.ready, { index = 0; phase = if (n == 1) Phase.PICK1 else Phase.PICK2 }, Modifier.testTag("match_ready"))
        }
      }
      Phase.PICK1, Phase.PICK2 -> {
        val t = deck[index]
        fun answer(liked: Boolean) {
          app.haptic(Haptic.TICK)
          if (liked) { if (phase == Phase.PICK1) first = first + t.id else second = second + t.id }
          if (index < deck.lastIndex) index++ else phase = if (phase == Phase.PICK1) Phase.READY2 else Phase.RESULT
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = Gutter), Arrangement.SpaceBetween) {
          Text(s.player(if (phase == Phase.PICK1) 1 else 2), style = type.section, color = c.ink)
          Text(s.matchOf(index + 1, deck.size), style = type.bodyStrong, color = c.muted)
        }
        Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = Gutter, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
          Box(Modifier.weight(1f), Alignment.Center) { Poster(t, app.english, Modifier.aspectRatio(2f / 3f, matchHeightConstraintsFirst = true).clip(Shape.panel), 500) }
          Text(t.name(app.english), Modifier.padding(top = 12.dp), style = type.title, color = c.ink, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
          Text(s.meta(t), style = type.small, color = c.muted, textAlign = TextAlign.Center)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 14.dp), Arrangement.spacedBy(10.dp)) {
          QuietButton(s.pass, { answer(false) }, Modifier.weight(1f).height(56.dp).testTag("match_pass"), Icons.close)
          PrimaryButton(s.like, { answer(true) }, Modifier.weight(1f).height(56.dp).testTag("match_like"), Icons.check)
        }
      }
      Phase.RESULT -> {
        val both = deck.filter { it.id in first && it.id in second }
        if (both.isEmpty()) Empty(s.matches(0), s.noMatchBody, action = s.again, onAction = ::restart)
        else {
          Text(s.matches(both.size), Modifier.padding(horizontal = Gutter).testTag("match_result"), style = type.hero, color = c.ink)
          Text(s.matchHint, Modifier.padding(horizontal = Gutter, vertical = 6.dp), style = type.body, color = c.muted)
          LazyVerticalGrid(GridCells.Adaptive(130.dp), Modifier.weight(1f), contentPadding = PaddingValues(Gutter), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            items(both, key = { it.id }) { PosterCard(it, app.english, { app.open(Route.Result(it.id, Via.MATCH)) }) }
          }
          Row(Modifier.padding(horizontal = Gutter, vertical = 12.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            PrimaryButton(if (both.size > 1) s.spin else s.watchThis, {
              if (both.size > 1) app.spinFrom(akin.makara.Source.Titles(s.match, both.map { it.id })) else app.open(Route.Result(both[0].id, Via.MATCH))
            }, Modifier.weight(1f), Icons.reel)
            TextAction(s.again, ::restart)
          }
        }
      }
    }
  }
}
