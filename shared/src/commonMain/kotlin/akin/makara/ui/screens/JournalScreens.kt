package akin.makara.ui.screens

import akin.makara.AppState
import akin.makara.LocalApp
import akin.makara.Route
import akin.makara.Source
import akin.makara.Tab
import akin.makara.ads.LocalAds
import akin.makara.i18n.LocalStrings
import akin.makara.isoDate
import akin.makara.model.Title
import akin.makara.ui.parts.Choice
import akin.makara.ui.parts.Empty
import akin.makara.ui.parts.Gutter
import akin.makara.ui.parts.IconAction
import akin.makara.ui.parts.Poster
import akin.makara.ui.parts.PrimaryButton
import akin.makara.ui.parts.QuietButton
import akin.makara.ui.parts.Stars
import akin.makara.ui.parts.TextAction
import akin.makara.ui.parts.TitleRow
import akin.makara.ui.parts.TopBar
import akin.makara.ui.theme.Icons
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalType
import akin.makara.ui.theme.Shape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private enum class Page { WATCHLIST, WATCHED, DECISIONS, LISTS, STATS }

@Composable
fun JournalScreen(onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val ads = LocalAds.current
  var page by rememberSaveable { mutableStateOf(Page.WATCHLIST) }
  Column(Modifier.fillMaxSize()) {
    Row(Modifier.fillMaxWidth().padding(start = Gutter, end = 8.dp, top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
      Text(s.tabJournal, Modifier.weight(1f).semantics { heading() }, style = LocalType.current.hero, color = c.ink)
      IconAction(Icons.gear, s.settings, { app.open(Route.Settings) })
    }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Gutter, vertical = 12.dp), Arrangement.spacedBy(8.dp)) {
      listOf(Page.WATCHLIST to s.watchlist, Page.WATCHED to s.watched, Page.DECISIONS to s.decisions, Page.LISTS to s.lists, Page.STATS to s.stats)
        .forEach { (p, label) -> Choice(label, page == p, { page = p }, Modifier.testTag("journal_${p.name.lowercase()}")) }
    }
    Box(Modifier.weight(1f)) {
      when (page) {
        Page.WATCHLIST -> Watchlist(onOpen)
        Page.WATCHED -> WatchedPage(onOpen)
        Page.DECISIONS -> Decisions(onOpen)
        Page.LISTS -> Lists()
        Page.STATS -> Stats()
      }
    }
    if (ads.enabled && !app.user.adsRemoved) ads.Banner(Modifier.fillMaxWidth())
  }
}

@Composable
private fun Watchlist(onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current
  val items = app.catalog!!.list(app.user.watchlist)
  if (items.isEmpty()) return Empty(s.watchlistEmpty, s.watchlistEmptyBody, action = s.tabDiscover, onAction = { app.select(Tab.DISCOVER) })
  LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
    item { PrimaryButton(s.spinList, { app.spinFrom(Source.Watchlist) }, Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(bottom = 8.dp), Icons.reel) }
    items(items, key = { it.id }) { t ->
      TitleRow(t, app.english, { onOpen(t) }, Modifier.animateItem()) { IconAction(Icons.eye, s.markWatched, { undoable(app, s.watchedAlready) { app.setWatched(t.id) } }, tint = c.accentText) }
    }
  }
}

private fun undoable(app: AppState, text: String, action: () -> Unit) {
  val before = app.user
  action()
  app.message = AppState.Message(text) { app.restoreUser(before) }
}

@Composable
private fun WatchedPage(onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current
  val items = app.user.watched.mapNotNull { w -> app.catalog!![w.id]?.let { it to w } }
  if (items.isEmpty()) return Empty(s.watchedEmpty, s.watchedEmptyBody, action = s.search, onAction = { app.open(Route.Search) })
  LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
    items(items, key = { it.first.id }) { (t, w) ->
      TitleRow(t, app.english, { onOpen(t) }, detail = w.note.ifBlank { s.date(isoDate(w.at)) }) { if (w.stars > 0) Stars(w.stars, null, size = 15.dp) }
    }
  }
}

@Composable
private fun Decisions(onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current
  val items = app.user.decisions.mapNotNull { d -> app.catalog!![d.id]?.let { it to d } }
  if (items.isEmpty()) return Empty(s.decisionsEmpty, s.decisionsEmptyBody, action = s.tabSpin, onAction = { app.select(Tab.SPIN) })
  LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
    items(items, key = { "${it.second.at}${it.first.id}" }) { (t, d) ->
      TitleRow(t, app.english, { onOpen(t) }, Modifier.animateItem(), "${s.date(isoDate(d.at))} · ${s.via(d.via)}") {
        IconAction(Icons.trash, s.delete, { undoable(app, s.delete) { app.removeDecision(d) } }, tint = c.muted)
      }
    }
  }
}

@Composable
private fun Lists() {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  var naming by remember { mutableStateOf(false) }
  if (app.user.lists.isEmpty()) Empty(s.listsEmpty, s.listsEmptyBody, action = s.newList, onAction = { naming = true })
  else LazyColumn(contentPadding = PaddingValues(Gutter, 0.dp, Gutter, 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    items(app.user.lists, key = { it.key }) { l ->
      Row(Modifier.fillMaxWidth().clip(Shape.panel).background(c.surface).clickable(role = Role.Button) { app.open(Route.ListPage(l.key)) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(l.name, style = type.section, color = c.ink); Text(s.titleCount(l.ids.size), style = type.small, color = c.muted) }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { app.catalog!!.list(l.ids.take(3)).forEach { Poster(it, app.english, Modifier.width(44.dp).aspectRatio(2f / 3f).clip(Shape.frame), 92) } }
      }
    }
    item { QuietButton(s.newList, { naming = true }, Modifier.fillMaxWidth(), Icons.plus) }
  }
  if (naming) {
    var name by remember { mutableStateOf("") }
    val add = { if (name.isNotBlank()) { app.createList(name); naming = false } }
    AlertDialog({ naming = false }, confirmButton = { TextAction(s.save, add) }, dismissButton = { TextAction(s.cancel, { naming = false }) },
      title = { Text(s.newList) }, text = { Field(name, { name = it.take(40) }, s.listName, onDone = add) }, containerColor = c.surface, titleContentColor = c.ink)
  }
}

@Composable
fun ListScreen(key: String, onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current
  val list = app.user.lists.firstOrNull { it.key == key } ?: return
  val items = app.catalog!!.list(list.ids)
  var asking by remember { mutableStateOf(false) }
  Column(Modifier.fillMaxSize()) {
    TopBar(list.name, { app.back() }) { IconAction(Icons.trash, s.deleteList, { asking = true }) }
    if (items.isEmpty()) Empty(s.listEmpty, s.listEmptyBody, action = s.search, onAction = { app.open(Route.Search) })
    else {
      LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp)) {
        items(items, key = { it.id }) { t -> TitleRow(t, app.english, { onOpen(t) }, Modifier.animateItem()) { IconAction(Icons.close, s.delete, { undoable(app, s.delete) { app.toggleInList(key, t.id) } }, tint = c.muted) } }
      }
      Box(Modifier.background(c.surface).padding(horizontal = Gutter, vertical = 12.dp).navigationBarsPadding()) { PrimaryButton(s.spinList, { app.spinFrom(Source.Custom(key)) }, Modifier.fillMaxWidth(), Icons.reel) }
    }
  }
  if (asking) AlertDialog({ asking = false }, containerColor = c.surface, titleContentColor = c.ink, textContentColor = c.ink,
    confirmButton = { TextAction(s.delete, { asking = false; app.back(); app.deleteList(key) }, color = c.signal) }, dismissButton = { TextAction(s.cancel, { asking = false }) },
    title = { Text(s.deleteList) }, text = { Text(s.deleteListAsk(list.name)) })
}

@Composable
private fun Stats() {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  val seen = app.user.watched.mapNotNull { w -> app.catalog!![w.id]?.let { it to w } }
  if (seen.isEmpty()) return Empty(s.statsEmpty, s.statsEmptyBody)
  // Dizilerde kaç bölüm izlendiği bilinmediği için süre yalnız filmlerden toplanır
  val hours = seen.filter { !it.first.isSeries }.sumOf { it.first.mins ?: 0 } / 60
  val genres = seen.flatMap { it.first.genres.take(2) }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(6)
  Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Gutter)) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.spacedBy(20.dp)) {
      listOf(seen.size to s.statWatched, hours to s.statHours, app.user.decisions.size to s.statDecisions).forEach { (n, label) ->
        Column(Modifier.weight(1f)) { Text(s.number(n), style = type.hero, color = c.accentText); Text(label, style = type.small, color = c.muted) }
      }
    }
    Label(s.topGenres)
    genres.forEach { (g, n) -> Bar(s.genre(g), n, genres.first().value) }
    if (seen.any { it.second.stars > 0 }) {
      Label(s.yourStars)
      val by = (5 downTo 1).map { k -> k to seen.count { it.second.stars == k } }
      by.forEach { (k, n) -> Bar(s.stars(k), n, by.maxOf { it.second }) }
    }
    Spacer(Modifier.height(28.dp))
  }
}

@Composable
private fun Bar(label: String, n: Int, max: Int) {
  val c = LocalPalette.current; val type = LocalType.current
  Row(Modifier.fillMaxWidth().height(34.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
    Text(label, Modifier.width(104.dp), style = type.small, color = c.ink, maxLines = 1)
    Box(Modifier.weight(1f).height(16.dp)) { if (n > 0) Box(Modifier.fillMaxHeight().fillMaxWidth(n / max.toFloat()).clip(Shape.frame).background(if (c.dark) c.lamp else c.accentText)) }
    Text("$n", Modifier.width(34.dp).padding(start = 10.dp), style = type.bodyStrong, color = c.ink)
  }
}
