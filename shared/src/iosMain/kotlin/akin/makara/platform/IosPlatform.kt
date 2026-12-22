@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package akin.makara.platform

import akin.makara.data.Files
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSHomeDirectory
import platform.Foundation.NSLocale
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.countryCode
import platform.Foundation.create
import platform.Foundation.currentLocale
import platform.Foundation.preferredLanguages
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIImage
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UniformTypeIdentifiers.UTTypeJSON
import platform.darwin.NSObject

private object IosFiles : Files {
  private val dir = NSHomeDirectory() + "/Library/Application Support"
  init { NSFileManager.defaultManager.createDirectoryAtPath(dir, true, null, null) }
  override fun read(name: String): String? = NSString.stringWithContentsOfFile("$dir/$name", NSUTF8StringEncoding, null)
  override fun write(name: String, text: String) {
    NSString.create(string = text).writeToFile("$dir/$name", true, NSUTF8StringEncoding, null)
  }
}

object IosPlatform : Platform {
  override val files: Files = IosFiles
  override val appVersion = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""
  override val languageCode get() = (NSLocale.preferredLanguages.firstOrNull() as? String ?: "en").substringBefore('-')
  override val regionCode get() = NSLocale.currentLocale.countryCode.orEmpty()
  /** App Store kaydı açılınca Info.plist'teki AppStoreID doldurulur. */
  override val storeUrl: String get() {
    val id = (NSBundle.mainBundle.objectForInfoDictionaryKey("AppStoreID") as? String).orEmpty()
    return if (id.isEmpty()) "https://ozkanakinnn-hash.github.io/Butcee/makara/" else "https://apps.apple.com/app/id$id"
  }

  private val light = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight)
  private val heavy = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleHeavy)
  override fun haptic(kind: Haptic) = (if (kind == Haptic.TICK) light else heavy).impactOccurred()

  override fun openUrl(url: String) {
    NSURL.URLWithString(url)?.let { UIApplication.sharedApplication.openURL(it, emptyMap<Any?, Any>(), null) }
  }

  fun topController(): UIViewController? {
    val scene = UIApplication.sharedApplication.connectedScenes.firstOrNull { it is UIWindowScene } as? UIWindowScene
    val window = scene?.windows?.firstOrNull { (it as? UIWindow)?.isKeyWindow() == true } as? UIWindow ?: scene?.windows?.firstOrNull() as? UIWindow
    var top = window?.rootViewController
    while (top?.presentedViewController != null) top = top.presentedViewController
    return top
  }

  private fun present(items: List<Any>) { topController()?.presentViewController(UIActivityViewController(items, null), true, null) }

  override fun shareImage(image: ImageBitmap, text: String) {
    val png = Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes ?: return
    val data = png.usePinned { NSData.create(bytes = it.addressOf(0), length = png.size.toULong()) }
    present(listOfNotNull(UIImage.imageWithData(data), text))
  }

  override fun exportBackup(fileName: String, text: String) {
    val path = NSTemporaryDirectory() + fileName
    NSString.create(string = text).writeToFile(path, true, NSUTF8StringEncoding, null)
    present(listOf(NSURL.fileURLWithPath(path)))
  }

  private var picker: PickerDelegate? = null // delege zayıf tutulduğundan burada saklanır
  override fun importBackup(onText: (String?) -> Unit) {
    val d = PickerDelegate(onText).also { picker = it }
    val c = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeJSON), asCopy = true)
    c.delegate = d
    topController()?.presentViewController(c, true, null)
  }
}

private class PickerDelegate(private val onText: (String?) -> Unit) : NSObject(), UIDocumentPickerDelegateProtocol {
  override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
    val path = (didPickDocumentsAtURLs.firstOrNull() as? NSURL)?.path ?: return
    onText(NSString.stringWithContentsOfFile(path, NSUTF8StringEncoding, null))
  }
}

@Composable
actual fun SystemBars(dark: Boolean) { IosBars.apply(dark) }

/** Durum çubuğu ve sistem pencereleri uygulamanın seçili temasını izler. */
internal object IosBars {
  fun apply(dark: Boolean) {
    val style = if (dark) platform.UIKit.UIUserInterfaceStyle.UIUserInterfaceStyleDark else platform.UIKit.UIUserInterfaceStyle.UIUserInterfaceStyleLight
    IosPlatform.topController()?.view?.window?.let { if (it.overrideUserInterfaceStyle != style) it.overrideUserInterfaceStyle = style }
  }
}
