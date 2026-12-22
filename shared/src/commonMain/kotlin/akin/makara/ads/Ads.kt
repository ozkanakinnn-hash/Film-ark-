package akin.makara.ads

import akin.makara.model.UserState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/**
 * Reklam altyapısı. Şu anki yayında [NoAds] kullanılır ve reklam SDK'sı uygulamaya hiç girmez.
 * Açmak için: docs/REKLAM.md
 */
interface AdProvider {
  val enabled: Boolean
  /** Onay (UMP) formu ve SDK başlatma. Reklamlar ancak onaydan sonra yüklenir. */
  fun start()
  @Composable fun Banner(modifier: Modifier)
  @Composable fun Native(modifier: Modifier)
  /** Hazır reklam varsa gösterir ve true döner. */
  fun showInterstitial(): Boolean
  /** Ayarlar'daki "Reklam gizlilik seçenekleri"; gerekmiyorsa null. */
  val privacyOptions: (() -> Unit)?
}

object NoAds : AdProvider {
  override val enabled = false
  override fun start() = Unit
  @Composable override fun Banner(modifier: Modifier) = Unit
  @Composable override fun Native(modifier: Modifier) = Unit
  override fun showInterstitial() = false
  override val privacyOptions: (() -> Unit)? = null
}

/**
 * Geçiş reklamı kuralları: karar anını (makara, sonuç, düello, eşleşme) asla bölmez.
 * Yalnız sekme değiştirirken, açılıştan en az 3 dk ve öncekinden en az 10 dk sonra, oturumda en çok 2 kez.
 */
class InterstitialGate(private val startedAt: Long) {
  private var lastAt: Long? = null
  private var shown = 0

  fun mayShow(now: Long, user: UserState): Boolean =
    !user.adsRemoved && user.decisions.size >= 2 && shown < 2 && now - startedAt >= 3 * MIN && (lastAt?.let { now - it >= 10 * MIN } ?: true)

  fun onShown(now: Long) { shown++; lastAt = now }

  private companion object { const val MIN = 60_000L }
}

val LocalAds = staticCompositionLocalOf<AdProvider> { NoAds }
