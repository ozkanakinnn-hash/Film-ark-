@file:OptIn(ExperimentalMaterial3Api::class)

package akin.makara.ui.screens

import akin.makara.LocalApp
import akin.makara.i18n.LocalStrings
import akin.makara.model.PLATFORMS
import akin.makara.model.Title
import akin.makara.model.posterUrl
import akin.makara.ui.parts.Gutter
import akin.makara.ui.parts.IconAction
import akin.makara.ui.parts.Poster
import akin.makara.ui.parts.PrimaryButton
import akin.makara.ui.parts.QuietButton
import akin.makara.ui.parts.Rail
import akin.makara.ui.parts.SectionHead
import akin.makara.ui.parts.Stars
import akin.makara.ui.parts.TextAction
import akin.makara.ui.theme.Icons
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalType
import akin.makara.ui.theme.Shape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@Composable
fun DetailScreen(id: String, onOpen: (Title) -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  val t = app.catalog?.get(id) ?: return
  val released = t.date <= app.catalog!!.today
  val watched = app.watched(id)
  var rating by remember { mutableStateOf(false) }
  var lists by remember { mutableStateOf(false) }
  var sharing by remember { mutableStateOf(false) }

  Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).testTag("detail")) {
      Box(Modifier.fillMaxWidth().aspectRatio(16f / 11f).background(c.raised)) {
        t.backdrop?.let { AsyncImage(posterUrl(it, 780), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.bg.copy(alpha = 0.4f), 0.3f to c.bg.copy(alpha = 0f), 1f to c.bg)))
      }
      Row(Modifier.padding(horizontal = Gutter).offset(y = (-64).dp), Arrangement.spacedBy(16.dp), Alignment.Bottom) {
        Poster(t, app.english, Modifier.width(116.dp).aspectRatio(2f / 3f).clip(Shape.frame), named = false)
        Column(Modifier.weight(1f)) {
          Text(t.name(app.english), Modifier.semantics { heading() }, style = type.title, color = c.ink)
          t.original?.takeIf { it != t.name(app.english) }?.let { Text(it, style = type.small, color = c.muted) }
        }
      }
      Column(Modifier.offset(y = (-46).dp)) {
        Column(Modifier.padding(horizontal = Gutter)) {
          Text(s.meta(t), style = type.body, color = c.ink)
          val score = t.shownRating
          if (!released) Text(s.release(s.date(t.date)), style = type.bodyStrong, color = c.accentText)
          else if (score != null) Text("TMDB ${s.rating(score)} (${s.number(t.votes)})", style = type.small, color = c.muted)
          Spacer(Modifier.height(16.dp))
          val saved = app.inWatchlist(id)
          if (t.trailerKey(app.english) != null) PrimaryButton(s.trailer, { app.trailer(t) }, Modifier.fillMaxWidth(), Icons.play)
          Row(Modifier.fillMaxWidth().padding(top = 10.dp), Arrangement.spacedBy(10.dp)) {
            QuietButton(if (saved) s.inWatchlist else s.addWatchlist, { app.toggleWatchlist(id) }, Modifier.weight(1f).testTag("toggle_watchlist"), if (saved) Icons.bookmarkFull else Icons.bookmark, saved)
            if (released) QuietButton(if (watched != null) s.watchedAlready else s.markWatched, { if (watched == null) app.setWatched(id); rating = true }, Modifier.weight(1f).testTag("mark_watched"), if (watched != null) Icons.check else Icons.eye, watched != null)
          }
          if (watched != null && watched.stars > 0) Stars(watched.stars, null, Modifier.padding(top = 12.dp), 22.dp)
          if (!watched?.note.isNullOrBlank()) Text(watched!!.note, Modifier.padding(top = 8.dp), style = type.body, color = c.ink)
          if (t.about(app.english).isNotEmpty()) Text(t.about(app.english), Modifier.padding(top = 18.dp), style = type.body, color = c.ink)

          if (released) {
            Label(s.whereToWatch)
            val here = t.platformsIn(app.region)
            if (here.isEmpty()) Text(s.noPlatform, style = type.body, color = c.muted)
            else { Text(here.joinToString(", ") { PLATFORMS[it] ?: it }, style = type.body, color = c.ink); Text(s.justWatch, style = type.label, color = c.muted) }
          }
          if (t.makers.isNotEmpty()) { Label(if (t.isSeries) s.creator else s.director); Text(t.makers.joinToString(", "), style = type.body, color = c.ink) }
          if (t.cast.isNotEmpty()) { Label(s.cast); Text(t.cast.joinToString(", "), style = type.body, color = c.ink) }
          QuietButton(s.addToList, { lists = true }, Modifier.padding(top = 20.dp).testTag("add_to_list"), Icons.list)
        }
        val alike = remember(id, app.catalog) { app.similarTo(t) }
        if (alike.isNotEmpty()) { SectionHead(s.similar, Modifier.padding(top = 24.dp)); Rail(alike, app.english, onOpen) }
        Spacer(Modifier.navigationBarsPadding().height(8.dp))
      }
    }
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp), Arrangement.SpaceBetween) {
      RoundIcon { IconAction(Icons.back, s.back, { app.back() }, Modifier.testTag("back")) }
      RoundIcon { IconAction(Icons.share, s.share, { sharing = true }) }
    }
  }
  if (rating) RatingSheet(t) { rating = false }
  if (lists) ListsSheet(t) { lists = false }
  if (sharing) ShareSheet(t) { sharing = false }
}

@Composable
private fun RatingSheet(t: Title, onClose: () -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  val w = app.watched(t.id)
  var stars by remember { mutableStateOf(w?.stars ?: 0) }
  var note by remember { mutableStateOf(w?.note.orEmpty()) }
  ModalBottomSheet(onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = c.surface, contentColor = c.ink) {
    Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = Gutter).navigationBarsPadding().padding(bottom = 16.dp)) {
      Text(t.name(app.english), style = type.title, color = c.ink)
      Label(s.yourRating)
      Stars(stars, { stars = it })
      Label(s.yourNote)
      Field(note, { note = it.take(1000) }, s.noteHint, Modifier.testTag("note_field"), lines = 3)
      Spacer(Modifier.height(18.dp))
      PrimaryButton(s.save, { app.setWatched(t.id, stars, note.trim()); onClose() }, Modifier.fillMaxWidth().testTag("save_rating"))
      TextAction(s.removeWatched, { val before = app.user; app.removeWatched(t.id); app.message = akin.makara.AppState.Message(s.removeWatched, { app.restoreUser(before) }); onClose() }, Modifier.align(Alignment.CenterHorizontally), c.signal)
    }
  }
}

@Composable
private fun ListsSheet(t: Title, onClose: () -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  var name by remember { mutableStateOf("") }
  ModalBottomSheet(onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = c.surface, contentColor = c.ink) {
    Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = Gutter).navigationBarsPadding().padding(bottom = 16.dp)) {
      Text(s.addToList, style = type.title, color = c.ink)
      app.user.lists.forEach { l ->
        val on = t.id in l.ids
        Row(Modifier.fillMaxWidth().toggleable(on, role = Role.Checkbox) { app.toggleInList(l.key, t.id) }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(Modifier.weight(1f)) { Text(l.name, style = type.bodyStrong, color = c.ink); Text(s.titleCount(l.ids.size), style = type.small, color = c.muted) }
          if (on) Icon(Icons.check, null, tint = c.accentText)
        }
      }
      Label(s.newList)
      val add = { if (name.isNotBlank()) { app.createList(name, t.id); name = "" } }
      Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        Field(name, { name = it.take(40) }, s.listName, Modifier.weight(1f).testTag("list_name"), onDone = add)
        PrimaryButton(s.save, add, Modifier.testTag("save_list"), enabled = name.isNotBlank())
      }
    }
  }
}
