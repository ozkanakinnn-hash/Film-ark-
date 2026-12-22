package akin.makara.platform

import akin.makara.data.Files
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import java.io.File
import java.util.Locale

class AndroidFiles(context: Context) : Files {
  private val dir = context.filesDir
  override fun read(name: String): String? = runCatching { File(dir, name).takeIf { it.exists() }?.readText() }.getOrNull()
  override fun write(name: String, text: String) {
    val tmp = File(dir, "$name.tmp")
    tmp.writeText(text)
    if (!tmp.renameTo(File(dir, name))) { File(dir, name).writeText(text); tmp.delete() }
  }
}

/** Ekran döndüğünde Activity değişir; [attach] yenisini bağlar. */
class AndroidPlatform(private val context: Context, override val appVersion: String) : Platform {
  private var activity: Activity? = null
  private var create: ((String) -> Unit)? = null
  private var pick: (() -> Unit)? = null
  private var pendingBackup: String? = null
  private var onText: ((String?) -> Unit)? = null

  override val files: Files = AndroidFiles(context)
  override val languageCode: String get() = Locale.getDefault().language
  override val regionCode: String get() = Locale.getDefault().country
  override val storeUrl = "https://play.google.com/store/apps/details?id=${context.packageName}"

  fun attach(a: ComponentActivity) {
    activity = a
    val out = a.registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      val text = pendingBackup; pendingBackup = null
      if (uri != null && text != null) runCatching { context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray()) } }
    }
    val open = a.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      val done = onText; onText = null
      if (uri != null) done?.invoke(read(uri))
    }
    create = { runCatching { out.launch(it) } }
    pick = { runCatching { open.launch(arrayOf("application/json", "text/*", "application/octet-stream")) } }
  }
  fun detach(a: Activity) { if (activity === a) { activity = null; create = null; pick = null } }

  private fun read(uri: Uri): String? = runCatching {
    context.contentResolver.openInputStream(uri)?.use { input ->
      val out = java.io.ByteArrayOutputStream(); val buf = ByteArray(8192)
      while (true) { val n = input.read(buf); if (n < 0) break; out.write(buf, 0, n); if (out.size() > MAX) return null }
      out.toString("UTF-8")
    }
  }.getOrNull()

  override fun haptic(kind: Haptic) {
    @Suppress("DEPRECATION") val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    if (!v.hasVibrator()) return
    val ms = if (kind == Haptic.TICK) 8L else 45L
    if (Build.VERSION.SDK_INT >= 29) v.vibrate(VibrationEffect.createPredefined(if (kind == Haptic.TICK) VibrationEffect.EFFECT_TICK else VibrationEffect.EFFECT_HEAVY_CLICK))
    else if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
    else @Suppress("DEPRECATION") v.vibrate(ms)
  }

  private fun launch(i: Intent) {
    try { activity?.startActivity(i) } catch (_: ActivityNotFoundException) { }
  }
  override fun openUrl(url: String) = launch(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

  override fun shareImage(image: ImageBitmap, text: String) {
    runCatching {
      val dir = File(context.cacheDir, "shared").apply { mkdirs() }
      val f = File(dir, "makara.png")
      val src = image.asAndroidBitmap().let { if (Build.VERSION.SDK_INT >= 26 && it.config == Bitmap.Config.HARDWARE) it.copy(Bitmap.Config.ARGB_8888, false) else it }
      f.outputStream().use { src.compress(Bitmap.CompressFormat.PNG, 100, it) }
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", f)
      val send = Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, uri).putExtra(Intent.EXTRA_TEXT, text).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      send.clipData = ClipData.newRawUri(null, uri)
      launch(Intent.createChooser(send, null))
    }
  }

  override fun exportBackup(fileName: String, text: String) { pendingBackup = text; create?.invoke(fileName) }
  override fun importBackup(onText: (String?) -> Unit) { this.onText = onText; pick?.invoke() }

  private companion object { const val MAX = 5_000_000 }
}

@Composable
actual fun SystemBars(dark: Boolean) {
  val view = LocalView.current
  SideEffect {
    val window = (view.context as? Activity)?.window ?: return@SideEffect
    WindowCompat.getInsetsController(window, view).apply { isAppearanceLightStatusBars = !dark; isAppearanceLightNavigationBars = !dark }
  }
}
