package akin.makara

import akin.makara.ads.AdProvider
import akin.makara.ads.NoAds
import akin.makara.data.AppJson
import akin.makara.data.CatalogRepository
import akin.makara.data.Files
import akin.makara.data.UserStore
import akin.makara.model.Catalog
import akin.makara.model.CatalogFile
import akin.makara.model.Settings
import akin.makara.model.UserState
import akin.makara.platform.Haptic
import akin.makara.platform.Platform
import androidx.compose.ui.graphics.ImageBitmap
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.random.Random

class MemoryFiles : Files {
  val map = HashMap<String, String>()
  override fun read(name: String) = map[name]
  override fun write(name: String, text: String) { map[name] = text }
}

class FakePlatform(override val files: Files = MemoryFiles(), override val languageCode: String = "tr", override val regionCode: String = "TR") : Platform {
  val opened = mutableListOf<String>()
  var shared: String? = null
  var exported: String? = null
  var toImport: String? = null
  override val appVersion = "1.0.0"
  override val storeUrl = "https://example.invalid"
  override fun haptic(kind: Haptic) = Unit
  override fun openUrl(url: String) { opened += url }
  override fun shareImage(image: ImageBitmap, text: String) { shared = text }
  override fun exportBackup(fileName: String, text: String) { exported = text }
  override fun importBackup(onText: (String?) -> Unit) = onText(toImport)
}

/** Uygulamayla gelen gerçek katalog; testler gerçek veriyle çalışır. */
object Real {
  val text: String by lazy { java.io.File("../shared/src/commonMain/composeResources/files/catalog.json").readText() }
  val file: CatalogFile by lazy { AppJson.decodeFromString(CatalogFile.serializer(), text) }
  val catalog: Catalog by lazy { Catalog(file, file.generatedAt) }
}

const val NOW = 1_797_940_000_000L // 22 Aralık 2026

fun offline() = HttpClient(MockEngine { respond("", HttpStatusCode.ServiceUnavailable) }) { expectSuccess = false }

fun appState(platform: FakePlatform = FakePlatform(), user: UserState = UserState(settings = Settings(onboarded = true)), ads: AdProvider = NoAds, now: () -> Long = { NOW }, seed: Int = 7): AppState {
  platform.files.write(UserStore.FILE, AppJson.encodeToString(UserState.serializer(), user))
  val scope = CoroutineScope(Dispatchers.Unconfined)
  val repo = CatalogRepository(platform.files, offline(), now, { Real.file.generatedAt }) { Real.text }
  return AppState(platform, repo, UserStore(platform.files, scope), ads, scope, now, Random(seed), Dispatchers.Unconfined).also { it.load() }
}

/** Robolectric kitaplıkların sağlayıcısını başlatmaz; Compose kaynakları (logo, katalog) bağlamı buradan alır. */
fun initResources() {
  @Suppress("UNCHECKED_CAST")
  val c = Class.forName("org.jetbrains.compose.resources.AndroidContextProvider") as Class<android.content.ContentProvider>
  val info = android.content.pm.ProviderInfo().apply { authority = "akin.ai5.resources.AndroidContextProvider" }
  org.robolectric.Robolectric.buildContentProvider(c).create(info)
}
