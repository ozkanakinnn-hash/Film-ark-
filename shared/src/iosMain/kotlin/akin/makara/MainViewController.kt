@file:OptIn(ExperimentalForeignApi::class)

package akin.makara

import akin.makara.ads.AdProvider
import akin.makara.ads.NoAds
import akin.makara.platform.IosPlatform
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIView
import platform.UIKit.UIViewController

/** Swift tarafındaki AdMob köprüsü (iosApp/Ads/AdMobBridge.swift). Reklamsız yayında verilmez. */
interface IosAdBridge {
  fun start()
  fun bannerView(): UIView
  fun nativeView(): UIView
  fun showInterstitial(): Boolean
  fun privacyOptionsRequired(): Boolean
  fun showPrivacyOptions()
}

private class IosAds(private val bridge: IosAdBridge) : AdProvider {
  override val enabled = true
  override fun start() = bridge.start()
  @Composable override fun Banner(modifier: Modifier) = UIKitView({ bridge.bannerView() }, modifier.height(60.dp))
  @Composable override fun Native(modifier: Modifier) = UIKitView({ bridge.nativeView() }, modifier.height(300.dp))
  override fun showInterstitial() = bridge.showInterstitial()
  override val privacyOptions: (() -> Unit)? get() = if (bridge.privacyOptionsRequired()) bridge::showPrivacyOptions else null
}

fun MainViewController(ads: IosAdBridge?): UIViewController {
  val provider = ads?.let(::IosAds) ?: NoAds
  return ComposeUIViewController { MakaraApp(IosPlatform, provider) }
}
