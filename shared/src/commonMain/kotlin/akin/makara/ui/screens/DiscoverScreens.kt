package akin.makara.ui.screens

import akin.makara.LocalApp
import akin.makara.Route
import akin.makara.Source
import akin.makara.ads.LocalAds
import akin.makara.i18n.LocalStrings
import akin.makara.model.PLATFORMS
import akin.makara.model.Title
import akin.makara.model.posterUrl
import akin.makara.ui.parts.Choice
import akin.makara.ui.parts.Empty
import akin.makara.ui.parts.Gutter
import akin.makara.ui.parts.PosterCard
import akin.makara.ui.parts.PrimaryButton
import akin.makara.ui.parts.Rail
import akin.makara.ui.parts.SectionHead
import akin.makara.ui.parts.TitleRow
import akin.makara.ui.parts.TopBar
import akin.makara.ui.theme.Icons
import akin.makara.ui.theme.DarkPalette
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay

private class Shelf(val title: String, val items: List<Title>, val note: String? = null, val caption: ((Title) -> String)? = null)

@Composable
fun DiscoverScreen(onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val ads = LocalAds.current
  val cat = app.catalog ?: return
  val lead = remember(cat) { cat.list(cat.sections.trendingMovies).firstOrNull { it.backdrop != null && it.date <= cat.today } }
  val shelves = remember(cat, app.english, app.suggestions) {
    val byRating = cat.spinnable.sortedByDescending { it.rating }
    val sec = cat.sections
    listOf(
      Shelf(s.trendingMovies, cat.list(sec.trendingMovies).filter { it.id != lead?.id }),
      Shelf(s.forYou, app.suggestions),
      Shelf(s.trendingSeries, cat.list(sec.trendingSeries)),
      Shelf(s.inTheaters, cat.list(sec.inTheaters).filter { it.date <= cat.today }),
      Shelf(s.upcoming, cat.list(sec.upcoming).filter { it.date > cat.today }.sortedBy { it.date }) { s.date(it.date) },
      Shelf(s.hiddenGems, byRating.filter { it.votes in 100..1500 && it.rating >= 7.4 }.take(60).shuffled(kotlin.random.Random(cat.today.hashCode())), s.hiddenGemsNote),
      Shelf(s.shortOnes, byRating.filter { !it.isSeries && (it.mins ?: 999) in 60..90 && it.votes >= 500 }.take(60)),
      Shelf(s.turkish, byRating.filter { it.lang == "tr" && it.votes >= 60 }.take(60)),
      Shelf(s.classics, byRating.filter { it.year in 1920..1995 && it.votes >= 2000 }.take(60)),
      Shelf(s.worst, cat.list(sec.worst), s.worstNote),
    ).filter { it.items.size >= 4 }
  }
  LazyColumn(Modifier.fillMaxSize().testTag("discover"), contentPadding = PaddingValues(bottom = 28.dp)) {
    item {
      Row(
        Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 10.dp).clip(Shape.control).background(c.raised).clickable(role = Role.Button) { app.open(Route.Search) }
          .heightIn(min = 52.dp).padding(horizontal = 16.dp).testTag("open_search"),
        Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
      ) { Icon(Icons.search, null, Modifier.size(20.dp), c.muted); Text(s.searchHint, style = LocalType.current.body, color = c.muted, maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
    if (lead != null) item { Lead(lead, onOpen) }
    item {
      SectionHead(s.byPlatform, Modifier.padding(top = 14.dp))
      Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Gutter), Arrangement.spacedBy(8.dp)) {
        app.platformsHere.forEach { p ->
          Choice(PLATFORMS.getValue(p), false, {
            val list = cat.spinnable.filter { p in it.platformsIn(app.region) }.sortedWith(compareByDescending<Title> { it.year }.thenByDescending { it.rating })
            app.open(Route.Grid(PLATFORMS.getValue(p), list.map { it.id }, s.justWatch))
          })
        }
      }
    }
    shelves.forEachIndexed { i, shelf ->
      item(key = shelf.title) {
        SectionHead(shelf.title, Modifier.padding(top = 18.dp), shelf.note, s.seeAll) { app.open(Route.Grid(shelf.title, shelf.items.map { it.id }, shelf.note)) }
        Rail(shelf.items.take(20), app.english, onOpen, caption = shelf.caption)
      }
      // İleride: her üç rafta bir yerel reklam
      if (ads.enabled && !app.user.adsRemoved && i % 3 == 2) item(key = "ad$i") { ads.Native(Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 18.dp)) }
    }
  }
}

@Composable
private fun Lead(t: Title, onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  Box(Modifier.padding(horizontal = Gutter).fillMaxWidth().aspectRatio(16f / 10f).clip(Shape.panel).background(c.raised).clickable(role = Role.Button) { onOpen(t) }, Alignment.BottomStart) {
    AsyncImage(posterUrl(t.backdrop!!, 780), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.3f to DarkPalette.bg.copy(alpha = 0f), 0.75f to DarkPalette.bg.copy(alpha = 0.82f), 1f to DarkPalette.bg.copy(alpha = 0.95f))))
    Column(Modifier.padding(16.dp)) {
      Text(t.name(app.english), style = type.title, color = DarkPalette.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
      Text(s.meta(t), style = type.small, color = DarkPalette.ink)
    }
  }
}

@Composable
fun GridScreen(route: Route.Grid, onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current
  val cat = app.catalog ?: return
  val items = remember(route, cat) { cat.list(route.ids) }
  Column(Modifier.fillMaxSize()) {
    TopBar(route.label, { app.back() })
    LazyVerticalGrid(GridCells.Adaptive(104.dp), Modifier.weight(1f), contentPadding = PaddingValues(Gutter, 4.dp, Gutter, 20.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
      item(span = { GridItemSpan(maxLineSpan) }) { Text(listOfNotNull(s.titleCount(items.size), route.note).joinToString(". "), style = LocalType.current.small, color = c.muted) }
      items(items, key = { it.id }) { PosterCard(it, app.english, { onOpen(it) }, caption = if (it.date > cat.today) s.date(it.date) else null) }
    }
    if (items.count { it.date <= cat.today } >= 2) Box(Modifier.background(c.surface).padding(horizontal = Gutter, vertical = 12.dp).navigationBarsPadding()) {
      PrimaryButton(s.spinThese, { app.spinFrom(Source.Titles(route.label, route.ids)) }, Modifier.fillMaxWidth().testTag("spin_these"), Icons.reel)
    }
  }
}

@Composable
fun SearchScreen(onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current
  var query by rememberSaveable { mutableStateOf("") }
  var results by remember { mutableStateOf<List<Title>?>(null) }
  val focus = remember { FocusRequester() }
  val manager = LocalFocusManager.current
  LaunchedEffect(Unit) { if (query.isEmpty()) focus.requestFocus() }
  LaunchedEffect(query, app.catalog) { if (query.trim().length < 2) results = null else { delay(140); results = app.find(query) } }
  Column(Modifier.fillMaxSize().imePadding()) {
    TopBar(s.search, { app.back() })
    Field(query, { query = it }, s.searchHint, Modifier.padding(horizontal = Gutter, vertical = 6.dp).focusRequester(focus).testTag("search_field"),
      onDone = { manager.clearFocus() })
    val list = results
    when {
      list == null -> LazyColumn { items(app.catalog?.let { it.list(it.sections.trendingMovies + it.sections.trendingSeries) }.orEmpty().take(12), key = { it.id }) { TitleRow(it, app.english, { onOpen(it) }) } }
      list.isEmpty() -> Empty(s.noResults(query.trim()), s.noResultsBody)
      else -> LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) { items(list, key = { it.id }) { TitleRow(it, app.english, { onOpen(it) }) } }
    }
  }
}

@Composable
fun Field(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier, lines: Int = 1, onDone: () -> Unit = {}) {
  val c = LocalPalette.current; val style = LocalType.current.body
  BasicTextField(value, onChange, modifier.fillMaxWidth().semantics { contentDescription = hint }, textStyle = style.copy(color = c.ink), cursorBrush = SolidColor(c.accentText), singleLine = lines == 1, minLines = lines,
    keyboardOptions = KeyboardOptions(imeAction = if (lines == 1) ImeAction.Done else ImeAction.Default), keyboardActions = KeyboardActions(onDone = { onDone() }),
    decorationBox = { inner -> Box(Modifier.clip(Shape.control).background(c.raised).heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 14.dp), Alignment.CenterStart) { if (value.isEmpty()) Text(hint, style = style, color = c.muted); inner() } })
}
