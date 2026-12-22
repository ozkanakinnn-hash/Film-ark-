package akin.makara.ui.parts

import akin.makara.i18n.LocalStrings
import akin.makara.model.Title
import akin.makara.model.posterUrl
import akin.makara.ui.theme.Icons
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalType
import akin.makara.ui.theme.Shape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

/** Afiş. Görsel gelene kadar (ya da çevrimdışıyken) yapımın adı, ad zaten yanında yazıyorsa ([named] = false) makara simgesi görünür. */
@Composable
fun Poster(t: Title, english: Boolean, modifier: Modifier = Modifier, width: Int = 342, named: Boolean = width == 342) {
  val c = LocalPalette.current
  var loaded by remember(t.id, english) { mutableStateOf(false) }
  Box(modifier.background(c.raised), contentAlignment = Alignment.Center) {
    if (!loaded && !named) Icon(Icons.reel, null, Modifier.fillMaxSize(0.36f).sizeIn(maxWidth = 72.dp, maxHeight = 72.dp), c.line)
    else if (!loaded) Text(t.name(english), Modifier.padding(8.dp), style = LocalType.current.name, color = c.muted, textAlign = TextAlign.Center, maxLines = 4, overflow = TextOverflow.Ellipsis)
    t.poster(english)?.let {
      AsyncImage(posterUrl(it, width), contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, onSuccess = { loaded = true })
    }
  }
}

/** Raflardaki dikey kart. */
@Composable
fun PosterCard(t: Title, english: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, caption: String? = null) {
  val c = LocalPalette.current; val s = LocalStrings.current; val type = LocalType.current
  Column(modifier.clip(Shape.frame).clickable(role = Role.Button, onClick = onClick).testTag("title_${t.id}")) {
    Poster(t, english, Modifier.fillMaxWidth().aspectRatio(2f / 3f).clip(Shape.frame))
    Spacer(Modifier.height(8.dp))
    Text(t.name(english), style = type.name, color = c.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
    Text(caption ?: listOfNotNull(t.year.toString(), t.shownRating?.let { "TMDB " + s.rating(it) }).joinToString(" · "),
      style = type.label, color = c.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}

@Composable
fun SectionHead(text: String, modifier: Modifier = Modifier, note: String? = null, action: String? = null, onAction: () -> Unit = {}) {
  val c = LocalPalette.current; val type = LocalType.current
  Row(modifier.fillMaxWidth().padding(start = Gutter, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
      Text(text, Modifier.semantics { heading() }, style = type.section, color = c.ink)
      if (note != null) Text(note, style = type.small, color = c.muted)
    }
    if (action != null) TextAction(action, onAction)
  }
}

@Composable
fun Rail(items: List<Title>, english: Boolean, onOpen: (Title) -> Unit, cardWidth: Dp = 124.dp, caption: ((Title) -> String)? = null) {
  LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    itemsIndexed(items, key = { _, t -> t.id }) { _, t -> PosterCard(t, english, { onOpen(t) }, Modifier.width(cardWidth), caption?.invoke(t)) }
  }
}

val Gutter = 20.dp

/** Ekrandaki tek ana eylem. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true) {
  val c = LocalPalette.current
  Button(onClick, modifier.heightIn(min = 54.dp), enabled = enabled, shape = Shape.control,
    colors = ButtonDefaults.buttonColors(c.lamp, c.onLamp, c.raised, c.muted), contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)) { ButtonContent(text, icon) }
}

@Composable
fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, selected: Boolean = false, tint: Color? = null, enabled: Boolean = true) {
  val c = LocalPalette.current
  Surface(onClick, modifier.heightIn(min = 50.dp), enabled = enabled, shape = Shape.control, color = if (selected) c.raised else Color.Transparent,
    contentColor = tint ?: c.ink, border = BorderStroke(1.dp, c.line)) {
    Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), Arrangement.Center, Alignment.CenterVertically) { ButtonContent(text, icon) }
  }
}

@Composable
private fun RowScope.ButtonContent(text: String, icon: ImageVector?) {
  if (icon != null) { Icon(icon, null, Modifier.size(20.dp)); Spacer(Modifier.width(9.dp)) }
  // Uzun çeviri ya da büyük yazı ayarında sözcük bölünmesin: tek satıra sığana kadar küçülür
  val style = LocalType.current.bodyStrong
  BasicText(text, style = style.copy(color = LocalContentColor.current, textAlign = TextAlign.Center), maxLines = 1, softWrap = false,
    autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = style.fontSize, stepSize = 0.5.sp))
}

@Composable
fun TextAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = LocalPalette.current.accentText) {
  Box(modifier.heightIn(min = 48.dp).widthIn(min = 48.dp).clip(Shape.control).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp), Alignment.Center) {
    Text(text, style = LocalType.current.bodyStrong, color = color)
  }
}

@Composable
fun IconAction(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = LocalPalette.current.ink) {
  IconButton(onClick, modifier.size(48.dp)) { Icon(icon, label, Modifier.size(24.dp), tint) }
}

@Composable
fun Choice(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
  val c = LocalPalette.current
  // Yana kayan şeritte seçilen düğme görünür alana gelir
  val view = remember { BringIntoViewRequester() }
  LaunchedEffect(selected) { if (selected) view.bringIntoView() }
  Row(
    modifier.bringIntoViewRequester(view).heightIn(min = 44.dp).clip(Shape.control).background(if (selected) c.lamp else c.raised)
      .selectable(selected, role = Role.Checkbox, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
    Arrangement.Center, Alignment.CenterVertically,
  ) { Text(text, style = LocalType.current.bodyStrong, color = if (selected) c.onLamp else c.ink, textAlign = TextAlign.Center) }
}

@Composable
fun Empty(title: String, body: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
  val c = LocalPalette.current; val type = LocalType.current
  Column(modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Text(title, style = type.title, color = c.ink, textAlign = TextAlign.Center)
    Spacer(Modifier.height(8.dp))
    Text(body, Modifier.widthIn(max = 340.dp), style = type.body, color = c.muted, textAlign = TextAlign.Center)
    if (action != null) { Spacer(Modifier.height(20.dp)); PrimaryButton(action, onAction) }
  }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
  val s = LocalStrings.current
  Row(modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
    IconAction(Icons.back, s.back, onBack, Modifier.testTag("back"))
    Text(title, Modifier.weight(1f).padding(horizontal = 4.dp).semantics { heading() }, style = LocalType.current.section, color = LocalPalette.current.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    actions()
  }
}

/** Liste satırı: küçük afiş + ad + alt bilgi. */
@Composable
fun TitleRow(t: Title, english: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, detail: String? = null, trailing: @Composable () -> Unit = {}) {
  val c = LocalPalette.current; val type = LocalType.current; val s = LocalStrings.current
  Row(modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = Gutter, vertical = 8.dp).testTag("row_${t.id}"), verticalAlignment = Alignment.CenterVertically) {
    Poster(t, english, Modifier.width(56.dp).aspectRatio(2f / 3f).clip(Shape.frame), 185)
    Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
      Text(t.name(english), style = type.bodyStrong, color = c.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
      Text(detail ?: s.meta(t), style = type.small, color = c.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
    trailing()
  }
}

@Composable
fun Stars(value: Int, onChange: ((Int) -> Unit)?, modifier: Modifier = Modifier, size: Dp = 30.dp) {
  val c = LocalPalette.current; val s = LocalStrings.current
  Row(modifier) {
    for (i in 1..5) {
      val star = if (i <= value) Icons.starFull else Icons.star
      val tint = if (i <= value) (if (c.dark) c.lamp else c.lampShade) else c.muted
      if (onChange != null) IconButton({ onChange(if (i == value) 0 else i) }, Modifier.size(48.dp).testTag("star_$i")) { Icon(star, s.stars(i), Modifier.size(size), tint) }
      else Icon(star, if (i == 1) s.stars(value) else null, Modifier.size(size), tint)
    }
  }
}
