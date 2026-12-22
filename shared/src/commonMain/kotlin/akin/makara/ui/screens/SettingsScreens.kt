package akin.makara.ui.screens

import akin.makara.AppState
import akin.makara.LocalApp
import akin.makara.ads.LocalAds
import akin.makara.i18n.LocalStrings
import akin.makara.ui.parts.Choice
import akin.makara.ui.parts.Gutter
import akin.makara.ui.parts.Logo
import akin.makara.ui.parts.PrimaryButton
import akin.makara.ui.parts.QuietButton
import akin.makara.ui.parts.TextAction
import akin.makara.ui.parts.TopBar
import akin.makara.ui.theme.LocalPalette
import akin.makara.ui.theme.LocalType
import akin.makara.resources.Res
import akin.makara.resources.tmdb_logo
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource

private const val SITE = "https://ozkanakinnn-hash.github.io/Butcee/makara"

@Composable
fun SettingsScreen() {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current; val ads = LocalAds.current
  val set = app.user.settings
  Column(Modifier.fillMaxSize()) {
    TopBar(s.settings, { app.back() })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Gutter).testTag("settings")) {
      Label(s.language)
      Wrap { listOf(null to s.system, "tr" to "Türkçe", "en" to "English").forEach { (v, l) -> Choice(l, set.language == v, { app.settings { it.copy(language = v) } }, Modifier.testTag("lang_$v")) } }
      Label(s.theme)
      Wrap { listOf(null to s.system, true to s.dark, false to s.light).forEach { (v, l) -> Choice(l, set.dark == v, { app.settings { it.copy(dark = v) } }) } }
      Label(s.region)
      Wrap { listOf("TR" to s.regionTr, "US" to s.regionUs).forEach { (v, l) -> Choice(l, app.region == v, { app.filters { it.copy(platforms = emptySet()) }; app.settings { it.copy(region = v) } }) } }
      Spacer(Modifier.height(14.dp))
      ToggleRow(s.haptics, set.haptics) { v -> app.settings { it.copy(haptics = v) } }
      ToggleRow(s.reduceMotion, set.reduceMotion) { v -> app.settings { it.copy(reduceMotion = v) } }
      Label(s.taste)
      GenrePicker(app.user.favoriteGenres, app::setFavorites)
      if (app.user.vetoed.isNotEmpty()) TextAction(s.resetVeto, { app.resetVeto(); app.message = AppState.Message(s.vetoReset) })
      Label(s.data)
      Text(s.dataBody, style = type.body, color = c.muted)
      Row(Modifier.fillMaxWidth().padding(top = 12.dp), Arrangement.spacedBy(10.dp)) {
        QuietButton(s.backup, app::exportBackup, Modifier.weight(1f).testTag("backup"))
        QuietButton(s.restore, { app.importBackup(s) }, Modifier.weight(1f).testTag("restore"))
      }
      Label(s.about)
      Image(painterResource(Res.drawable.tmdb_logo), "TMDB", Modifier.padding(bottom = 10.dp).height(14.dp))
      Text(s.tmdbNote, style = type.small, color = c.muted)
      Text(s.justWatch + ". " + s.brandNote, Modifier.padding(top = 8.dp), style = type.small, color = c.muted)
      Text(s.version(app.platform.appVersion) + " · " + s.catalogDate(s.date(app.catalog!!.file.generatedAt)), Modifier.padding(top = 8.dp), style = type.small, color = c.muted)
      Wrap {
        TextAction(s.privacy, { app.platform.openUrl(SITE + if (app.english) "/privacy-policy.html" else "/gizlilik.html") })
        TextAction(s.support, { app.platform.openUrl("$SITE/support.html") })
        TextAction("TMDB", { app.platform.openUrl("https://www.themoviedb.org") })
        ads.privacyOptions?.let { TextAction(s.adPrivacy, it) }
      }
      Spacer(Modifier.navigationBarsPadding().height(24.dp))
    }
  }
}

@Composable
fun OnboardingScreen() {
  val app = LocalApp.current; val s = LocalStrings.current; val c = LocalPalette.current; val type = LocalType.current
  var step by rememberSaveable { mutableStateOf(0) }
  var platforms by rememberSaveable { mutableStateOf(listOf<String>()) }
  Column(Modifier.widthIn(max = 640.dp).fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = Gutter).testTag("onboarding_$step")) {
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = if (step == 0) Arrangement.Bottom else Arrangement.Top) {
      if (step == 0) Logo(Modifier.padding(top = 24.dp, bottom = 40.dp).size(216.dp))
      Text(listOf(s.hello1, s.hello2, s.hello3)[step], Modifier.padding(top = 28.dp).semantics { heading() }, style = type.hero, color = c.ink)
      Text(listOf(s.hello1Body, s.hello2Body, s.hello3Body)[step], Modifier.padding(top = 10.dp, bottom = 24.dp), style = type.body, color = c.muted)
      when (step) {
        1 -> GenrePicker(app.user.favoriteGenres, app::setFavorites)
        2 -> PlatformPicker(platforms.toSet()) { platforms = it.toList() }
      }
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
      if (step > 0) TextAction(s.skip, { if (step == 2) app.finishOnboarding(emptySet()) else { app.setFavorites(emptySet()); step++ } })
      PrimaryButton(if (step == 2) s.letsGo else s.next, { if (step == 2) app.finishOnboarding(platforms.toSet()) else step++ }, Modifier.weight(1f).testTag("onboarding_next"))
    }
  }
}
