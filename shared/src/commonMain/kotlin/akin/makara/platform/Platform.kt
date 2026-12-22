package akin.makara.platform

import akin.makara.data.Files
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

enum class Haptic { TICK, THUD }

/** İşletim sistemine özgü işler. Android ve iOS ayrı ayrı uygular; testlerde sahtesi kullanılır. */
interface Platform {
  val files: Files
  val appVersion: String
  val languageCode: String
  val regionCode: String
  val storeUrl: String
  fun haptic(kind: Haptic)
  fun openUrl(url: String)
  fun shareImage(image: ImageBitmap, text: String)
  fun exportBackup(fileName: String, text: String)
  /** Kullanıcı vazgeçerse geri çağrı yapılmaz; dosya okunamazsa null gelir. */
  fun importBackup(onText: (String?) -> Unit)
}

/** Durum çubuğu simgelerini temaya uydurur. */
@Composable expect fun SystemBars(dark: Boolean)
