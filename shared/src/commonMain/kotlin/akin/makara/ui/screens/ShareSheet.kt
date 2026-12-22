@file:OptIn(ExperimentalMaterial3Api::class)

package akin.makara.ui.screens

import akin.makara.LocalApp
import akin.makara.i18n.LocalStrings
import akin.makara.model.Title
import akin.makara.ui.parts.Perforation
import akin.makara.ui.parts.Poster
import akin.makara.ui.parts.PrimaryButton
import akin.makara.ui.theme.DarkPalette
import akin.makara.ui.theme.Icons
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalType
import akin.makara.ui.theme.Shape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** Paylaşılacak kartın kendisi önizlemedir: ekranda ne görünüyorsa o görsel gider. */
@Composable
fun ShareSheet(t: Title, onClose: () -> Unit) {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current
  val layer = rememberGraphicsLayer()
  val scope = rememberCoroutineScope()
  ModalBottomSheet(onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = c.surface, contentColor = c.ink) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      CompositionLocalProvider(LocalPalette provides DarkPalette) {
        Column(Modifier.clip(Shape.panel).drawWithContent { layer.record { this@drawWithContent.drawContent() }; drawLayer(layer) }) { ShareCard(t) }
      }
      Spacer(Modifier.height(18.dp))
      PrimaryButton(s.share, {
        scope.launch { app.platform.shareImage(layer.toImageBitmap(), s.shareText(t.name(app.english), app.platform.storeUrl)); onClose() }
      }, Modifier.fillMaxWidth(), Icons.share)
    }
  }
}

@Composable
private fun ShareCard(t: Title) {
  val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  Column(Modifier.background(c.bg).padding(vertical = 14.dp).size(270.dp, 460.dp)) {
    Perforation(Modifier.fillMaxWidth().height(18.dp))
    Poster(t, s.english, Modifier.padding(horizontal = 20.dp, vertical = 10.dp).fillMaxWidth().weight(1f).clip(Shape.frame), 780)
    Text(s.shareHead, Modifier.padding(horizontal = 20.dp), style = type.label, color = c.accentText)
    Text(t.name(s.english), Modifier.padding(horizontal = 20.dp), style = type.title, color = c.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
    Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
      Icon(Icons.reel, null, Modifier.size(16.dp), c.lamp)
      Text("Makara", Modifier.weight(1f), style = type.label, color = c.ink)
      Text("TMDB", style = type.label, color = c.muted)
    }
    Perforation(Modifier.fillMaxWidth().height(18.dp))
  }
}
