package akin.makara

import akin.makara.ads.AdProvider
import akin.makara.i18n.LocalStrings
import akin.makara.ui.theme.LocalPalette
import android.content.Context
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlin.concurrent.thread

fun createAds(context: Context): AdProvider = AdMob(context.applicationContext)

/** AdMob + Google UMP. Onay alınmadan hiçbir reklam isteği yapılmaz. */
private class AdMob(private val context: Context) : AdProvider {
  override val enabled = true
  private var ready by mutableStateOf(false)
  private var started = false
  private var interstitial: InterstitialAd? = null
  private val consent get() = UserMessagingPlatform.getConsentInformation(context)

  override fun start() {
    val activity = AdHost.activity ?: return
    if (started) return
    started = true
    consent.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(), {
      UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { init() }
    }, { init() })
  }

  private fun init() {
    if (!consent.canRequestAds() || ready) return
    MobileAds.setRequestConfiguration(RequestConfiguration.Builder().setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_T).build())
    thread { MobileAds.initialize(context) { AdHost.activity?.runOnUiThread { ready = true; loadInterstitial() } } }
  }

  @Composable
  override fun Banner(modifier: Modifier) {
    if (!ready) return
    val width = LocalConfiguration.current.screenWidthDp
    Box(modifier, Alignment.Center) {
      AndroidView({ ctx ->
        AdView(ctx).apply {
          setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, width))
          adUnitId = BuildConfig.ADMOB_BANNER_ID
          loadAd(AdRequest.Builder().build())
        }
      }, onRelease = { it.destroy() })
    }
  }

  @Composable
  override fun Native(modifier: Modifier) {
    if (!ready) return
    val ctx = LocalContext.current
    val c = LocalPalette.current
    val label = if (LocalStrings.current.english) "Ad" else "Reklam"
    var ad by remember { mutableStateOf<NativeAd?>(null) }
    DisposableEffect(Unit) {
      var gone = false
      AdLoader.Builder(ctx, BuildConfig.ADMOB_NATIVE_ID)
        .forNativeAd { if (gone) it.destroy() else { ad?.destroy(); ad = it } }
        .withAdListener(object : AdListener() {}).build().loadAd(AdRequest.Builder().build())
      onDispose { gone = true; ad?.destroy() }
    }
    ad?.let { loaded -> AndroidView({ nativeView(it, label, c.surface.toArgb(), c.ink.toArgb(), c.muted.toArgb(), c.raised.toArgb()) }, modifier, onRelease = { it.destroy() }) { fill(it, loaded) } }
  }

  private fun nativeView(ctx: Context, label: String, surface: Int, ink: Int, muted: Int, raised: Int) = NativeAdView(ctx).apply {
    val px = { dp: Int -> (dp * resources.displayMetrics.density).toInt() }
    fun text(size: Float, color: Int, bold: Boolean = false) = TextView(ctx).apply { textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD }
    val box = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(surface); setPadding(px(14), px(12), px(14), px(14)) }
    box.addView(text(12f, muted, true).apply { text = label })
    val head = LinearLayout(ctx).apply { gravity = android.view.Gravity.CENTER_VERTICAL; setPadding(0, px(8), 0, px(8)) }
    iconView = ImageView(ctx).also { head.addView(it, px(40), px(40)) }
    headlineView = text(16f, ink, true).also { it.setPadding(px(10), 0, 0, 0); head.addView(it) }
    box.addView(head)
    mediaView = MediaView(ctx).also { box.addView(it, ViewGroup.LayoutParams.MATCH_PARENT, px(170)) }
    bodyView = text(14f, muted).also { it.setPadding(0, px(8), 0, px(8)); box.addView(it) }
    callToActionView = Button(ctx).also { it.isAllCaps = false; it.setTextColor(ink); it.setBackgroundColor(raised); box.addView(it, ViewGroup.LayoutParams.MATCH_PARENT, px(48)) }
    addView(box, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
  }

  private fun fill(v: NativeAdView, ad: NativeAd) {
    fun show(view: android.view.View?, on: Boolean) { view?.visibility = if (on) android.view.View.VISIBLE else android.view.View.GONE }
    (v.headlineView as TextView).text = ad.headline
    (v.bodyView as TextView).text = ad.body; show(v.bodyView, ad.body != null)
    (v.callToActionView as Button).text = ad.callToAction; show(v.callToActionView, ad.callToAction != null)
    (v.iconView as ImageView).setImageDrawable(ad.icon?.drawable); show(v.iconView, ad.icon != null)
    v.mediaView?.mediaContent = ad.mediaContent
    v.setNativeAd(ad)
  }

  private fun loadInterstitial() {
    InterstitialAd.load(context, BuildConfig.ADMOB_INTERSTITIAL_ID, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
      override fun onAdLoaded(ad: InterstitialAd) {
        interstitial = ad
        ad.fullScreenContentCallback = object : FullScreenContentCallback() { override fun onAdDismissedFullScreenContent() = loadInterstitial() }
      }
      override fun onAdFailedToLoad(e: LoadAdError) { interstitial = null }
    })
  }

  override fun showInterstitial(): Boolean {
    val ad = interstitial ?: return false
    val activity = AdHost.activity ?: return false
    interstitial = null
    ad.show(activity)
    return true
  }

  override val privacyOptions: (() -> Unit)?
    get() = if (consent.privacyOptionsRequirementStatus != ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) null
    else ({ AdHost.activity?.let { a -> UserMessagingPlatform.showPrivacyOptionsForm(a) {} } })
}
