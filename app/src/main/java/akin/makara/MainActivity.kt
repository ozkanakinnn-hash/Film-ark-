package akin.makara

import akin.makara.ads.AdProvider
import akin.makara.data.CatalogRepository
import akin.makara.platform.AndroidPlatform
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class MakaraApplication : Application() {
  val platform by lazy { AndroidPlatform(this, BuildConfig.VERSION_NAME) }
  val http by lazy { CatalogRepository.client() }
  val ads: AdProvider by lazy { createAds(this) }
  /** Uygulama açık kaldığı sürece tek durum: ekran dönünce makara ve gezinme korunur. */
  val state by lazy { createAppState(platform, ads, http, CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)).also { it.load() } }
}

class MainActivity : ComponentActivity() {
  private val host get() = application as MakaraApplication

  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    host.platform.attach(this)
    AdHost.activity = this
    setContent { MakaraRoot(host.state, host.ads, host.http) }
  }

  override fun onDestroy() {
    host.platform.detach(this)
    if (AdHost.activity === this) AdHost.activity = null
    super.onDestroy()
  }
}

/** Reklam SDK'sının istediği açık Activity; reklamsız türde kullanılmaz. */
object AdHost { @JvmField @Suppress("StaticFieldLeak") var activity: android.app.Activity? = null }
