@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package akin.makara.ui.screens

import akin.makara.LocalApp
import akin.makara.Route
import akin.makara.Source
import akin.makara.i18n.LocalStrings
import akin.makara.logic.sample
import akin.makara.model.ALL_GENRES
import akin.makara.model.Filters
import akin.makara.model.Kind
import akin.makara.model.Mood
import akin.makara.model.PLATFORMS
import akin.makara.model.Via
import akin.makara.platform.Haptic
import akin.makara.ui.parts.Choice
import akin.makara.ui.parts.Empty
import akin.makara.ui.parts.Gutter
import akin.makara.ui.parts.IconAction
import akin.makara.ui.parts.PrimaryButton
import akin.makara.ui.parts.Reel
import akin.makara.ui.parts.ReelState
import akin.makara.ui.parts.SLOTS
import akin.makara.ui.parts.SpinPlan
import akin.makara.ui.parts.TextAction
import akin.makara.ui.theme.Icons
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalType
import akin.makara.ui.theme.Shape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp

private enum class Sheet { KIND, MOOD, TIME, PLATFORM, MORE }

/** Ana ekran: doldurulan cümle süzgeçtir, makara karar verir. */
@Composable
fun SpinScreen() {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  var sheet by remember { mutableStateOf<Sheet?>(null) }
  val pool = app.reelPool
  val reel = remember { ReelState(emptyList()) }
  LaunchedEffect(pool) {
    // Beğeni/veto gibi küçük değişikliklerde makara yerinde kalsın; havuzda olmayan varsa yenile
    if (!reel.spinning && pool.isNotEmpty()) {
      val ids = pool.mapTo(HashSet()) { it.id }
      if (reel.slots.size < SLOTS || reel.slots.any { it.id !in ids }) reel.slots = fill(sample(pool, SLOTS, app.taste!!, app.random))
    }
  }

  BoxWithConstraints(Modifier.fillMaxSize()) { val tall = maxHeight
  // Uzun ekranda cümle üstte, makara ortada, kaynaklar altta; kısa ekranda kayar
  Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).heightIn(min = tall), Arrangement.SpaceBetween) {
    Column {
    Row(Modifier.fillMaxWidth().padding(start = Gutter, end = 8.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
      Text("MAKARA", Modifier.weight(1f), style = type.section, color = c.accentText)
      IconAction(Icons.search, s.search, { app.open(Route.Search) }, Modifier.testTag("home_search"))
      IconAction(Icons.gear, s.settings, { app.open(Route.Settings) }, Modifier.testTag("home_settings"))
    }
    if (app.source == Source.All) Sentence(app.user.filters) { sheet = it }
    else SourceHead()
    }

    if (pool.isEmpty()) {
      Empty(s.poolEmptyTitle, s.poolEmptyBody, action = if (app.source == Source.All) s.resetFilters else s.sourceAll,
        onAction = { if (app.source == Source.All) app.resetFilters() else app.source = Source.All })
    } else if (reel.slots.size == SLOTS) {
      Box(Modifier.fillMaxWidth().padding(top = 26.dp), Alignment.Center) {
        Reel(
          reel, app.english, if (reel.spinning) s.spinning else s.spin, enabled = true,
          onSpin = {
            app.draw(exclude = reel.slots.take(1).mapTo(HashSet()) { it.id })?.let { winner ->
              val extra = sample(pool.filter { it.id != winner.id }, 12, app.taste!!, app.random).ifEmpty { listOf(winner) }
              reel.plan = SpinPlan(reel.slots, extra, winner, turns = 5)
            }
          },
          onTick = { app.haptic(Haptic.TICK) },
          onStop = { app.haptic(Haptic.THUD); app.open(Route.Result(it.id, Via.REEL)) },
          modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 400.dp).fillMaxWidth(),
        )
      }
    }
    Column(Modifier.padding(bottom = 18.dp)) {
      if (pool.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(start = Gutter, end = 8.dp, top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(s.poolCount(pool.size), Modifier.weight(1f).testTag("pool_count"), style = type.small, color = c.muted)
        if (app.source == Source.All) TextAction(s.moreFilters + (app.user.filters.extraCount.takeIf { it > 0 }?.let { " ($it)" } ?: ""), { sheet = Sheet.MORE }, Modifier.testTag("more_filters"))
      }
      Sources()
    }
  }
  }

  sheet?.let { which ->
    ModalBottomSheet({ sheet = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = c.surface, contentColor = c.ink) {
      FilterSheet(which) { sheet = null }
    }
  }
}

/** Altıdan az yapım varsa pencereleri tekrarla doldurur. */
private fun <T> fill(list: List<T>): List<T> = List(SLOTS) { list[it % list.size] }

@Composable
private fun Sentence(f: Filters, onPick: (Sheet) -> Unit) {
  val s = LocalStrings.current; val c = LocalPalette.current
  val platforms = f.platforms.mapNotNull { PLATFORMS[it] }.let { if (it.size > 2) it.take(2).joinToString(", ") + " +${it.size - 2}" else it.joinToString(", ") }.ifEmpty { s.anyPlatform }
  val link = TextLinkStyles(SpanStyle(color = c.accentText, textDecoration = TextDecoration.Underline))
  val text = buildAnnotatedString {
    fun part(before: String, word: String, after: String, sheet: Sheet) {
      append(before)
      withLink(LinkAnnotation.Clickable(sheet.name, link) { onPick(sheet) }) { append(word) }
      append(after)
    }
    part(s.s1a, s.kindWord(f.kind), s.s1b, Sheet.KIND)
    part(s.s2a, s.moodWord(f.mood), s.s2b, Sheet.MOOD)
    part(s.s3a, s.timeWord(f.maxMins), s.s3b, Sheet.TIME)
    part(s.s4a, platforms, s.s4b, Sheet.PLATFORM)
  }
  Text(text, Modifier.padding(horizontal = Gutter).padding(top = 4.dp).testTag("sentence"), style = LocalType.current.title, color = c.ink)
}

@Composable
private fun SourceHead() {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current
  val label = when (val src = app.source) {
    Source.All -> s.sourceAll; Source.Watchlist -> s.sourceWatchlist; Source.Worst -> s.sourceWorst
    is Source.Custom -> app.user.lists.firstOrNull { it.key == src.key }?.name.orEmpty(); is Source.Titles -> src.label
  }
  Column(Modifier.padding(horizontal = Gutter, vertical = 4.dp)) {
    Text(label, Modifier.semantics { heading() }, style = LocalType.current.hero, color = c.ink)
    if (app.source == Source.Worst) Text(s.worstNote, style = LocalType.current.body, color = c.muted)
  }
}

@Composable
private fun Sources() {
  val app = LocalApp.current; val s = LocalStrings.current
  Row(Modifier.fillMaxWidth().padding(top = 6.dp).horizontalScroll(rememberScrollState()).padding(horizontal = Gutter), Arrangement.spacedBy(8.dp)) {
    val src = app.source
    Choice(s.sourceAll, src == Source.All, { app.source = Source.All })
    if (src is Source.Titles) Choice(src.label, true, {})
    if (app.user.watchlist.isNotEmpty()) Choice(s.sourceWatchlist, src == Source.Watchlist, { app.source = Source.Watchlist })
    Choice(s.sourceWorst, src == Source.Worst, { app.source = Source.Worst }, Modifier.testTag("source_worst"))
    app.user.lists.filter { it.ids.isNotEmpty() }.forEach { l -> Choice(l.name, src == Source.Custom(l.key), { app.source = Source.Custom(l.key) }) }
  }
}

@Composable
private fun FilterSheet(which: Sheet, onClose: () -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  val f = app.user.filters
  Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Gutter).navigationBarsPadding().padding(bottom = 16.dp)) {
    val title = when (which) { Sheet.KIND -> s.pickKind; Sheet.MOOD -> s.pickMood; Sheet.TIME -> s.pickTime; Sheet.PLATFORM -> s.pickPlatform; Sheet.MORE -> s.moreFilters }
    Text(title, Modifier.semantics { heading() }, style = type.title, color = c.ink)
    Spacer(Modifier.height(16.dp))
    fun once(change: (Filters) -> Filters) { app.filters(change); onClose() }
    when (which) {
      Sheet.KIND -> Kind.entries.forEach { k -> Option(s.kindWord(k), f.kind == k) { once { it.copy(kind = k) } } }
      Sheet.MOOD -> Mood.entries.forEach { m -> Option(s.moodWord(m), f.mood == m) { once { it.copy(mood = m) } } }
      Sheet.TIME -> {
        listOf(null, 45, 90, 120, 180).forEach { m -> Option(s.timeWord(m), f.maxMins == m) { once { it.copy(maxMins = m) } } }
        Text(s.timeNote, Modifier.padding(top = 8.dp), style = type.small, color = c.muted)
      }
      Sheet.PLATFORM -> {
        PlatformPicker(f.platforms) { p -> app.filters { it.copy(platforms = p) } }
        Spacer(Modifier.height(20.dp)); PrimaryButton(s.done, onClose, Modifier.fillMaxWidth())
      }
      Sheet.MORE -> {
        Label(s.genres); GenrePicker(f.genres) { g -> app.filters { it.copy(genres = g) } }
        Label(s.sinceYear)
        Wrap { listOf(null, 2025, 2020, 2010, 2000).forEach { y -> Choice(y?.let(s::since) ?: s.any, f.fromYear == y, { app.filters { it.copy(fromYear = y) } }) } }
        Label(s.minRating)
        Wrap { listOf(null, 6.0, 7.0, 8.0).forEach { r -> Choice(r?.let { s.rating(it) + "+" } ?: s.any, f.minRating == r, { app.filters { it.copy(minRating = r) } }) } }
        ToggleRow(s.hideWatched, f.hideWatched, Modifier.padding(top = 12.dp)) { v -> app.filters { it.copy(hideWatched = v) } }
        Spacer(Modifier.height(12.dp)); PrimaryButton(s.done, onClose, Modifier.fillMaxWidth())
        TextAction(s.resetFilters, { app.resetFilters(); onClose() }, Modifier.align(Alignment.CenterHorizontally))
      }
    }
  }
}

@Composable
private fun Option(text: String, selected: Boolean, onClick: () -> Unit) {
  val c = LocalPalette.current
  Text(
    text.replaceFirstChar { if (it == 'i' && !LocalStrings.current.english) 'İ' else it.uppercaseChar() },
    Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(Shape.control).background(if (selected) c.lamp else c.surface)
      .clickable(role = Role.RadioButton, onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
    style = LocalType.current.section, color = if (selected) c.onLamp else c.ink,
  )
}

@Composable
fun Label(text: String) = Text(text, Modifier.padding(top = 18.dp, bottom = 10.dp).semantics { heading() }, style = LocalType.current.bodyStrong, color = LocalPalette.current.ink)

@Composable
fun Wrap(content: @Composable () -> Unit) = FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }

@Composable
fun GenrePicker(selected: Set<String>, onChange: (Set<String>) -> Unit) {
  val s = LocalStrings.current
  Wrap { ALL_GENRES.forEach { g -> Choice(s.genre(g), g in selected, { onChange(if (g in selected) selected - g else selected + g) }, Modifier.testTag("genre_$g")) } }
}

@Composable
fun PlatformPicker(selected: Set<String>, onChange: (Set<String>) -> Unit) {
  val app = LocalApp.current
  Wrap { app.platformsHere.forEach { p -> Choice(PLATFORMS.getValue(p), p in selected, { onChange(if (p in selected) selected - p else selected + p) }, Modifier.testTag("platform_$p")) } }
}

@Composable
fun ToggleRow(text: String, on: Boolean, modifier: Modifier = Modifier, onChange: (Boolean) -> Unit) {
  val c = LocalPalette.current
  Row(modifier.fillMaxWidth().toggleable(on, role = Role.Switch, onValueChange = onChange).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
    Text(text, Modifier.weight(1f), style = LocalType.current.body, color = c.ink)
    Switch(on, null, colors = SwitchDefaults.colors(checkedTrackColor = c.lamp, checkedThumbColor = c.onLamp, uncheckedTrackColor = c.raised, uncheckedThumbColor = c.muted, uncheckedBorderColor = c.line))
  }
}
