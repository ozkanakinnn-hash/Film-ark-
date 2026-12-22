package akin.makara.data

import akin.makara.model.Catalog
import akin.makara.model.CatalogFile
import akin.makara.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsBytes
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentLength
import kotlinx.serialization.Serializable

/**
 * Katalog: uygulamayla gelen dosya + GitHub'daki güncel dosya (haftada iki kez TMDB'den yenilenir).
 * Uygulamada TMDB anahtarı yoktur; sunucuya kişisel veri gönderilmez.
 */
class CatalogRepository(
  private val files: Files,
  private val http: HttpClient,
  private val now: () -> Long,
  private val today: () -> String,
  private val bundled: suspend () -> String = { Res.readBytes("files/catalog.json").decodeToString() },
) {
  @Serializable private data class Meta(val etag: String? = null, val checkedAt: Long = 0)

  suspend fun local(): Catalog {
    val shipped = AppJson.decodeFromString(CatalogFile.serializer(), bundled())
    val cached = files.read(CACHE)?.let(::parse)
    return Catalog(if (cached != null && cached.generatedAt > shipped.generatedAt) cached else shipped, today())
  }

  /** Yeni katalog varsa indirir; yoksa, çevrimdışıysa ya da dosya bozuksa null. */
  suspend fun refresh(current: Catalog, force: Boolean = false): Catalog? {
    val meta = files.read(META)?.let { runCatching { AppJson.decodeFromString(Meta.serializer(), it) }.getOrNull() } ?: Meta()
    if (!force && now() - meta.checkedAt in 0 until CHECK_EVERY) return null
    return runCatching {
      val res = http.get(URL) { meta.etag?.let { header(HttpHeaders.IfNoneMatch, it) } }
      if (res.status == HttpStatusCode.NotModified) { save(meta.copy(checkedAt = now())); return null }
      if (res.status != HttpStatusCode.OK || (res.contentLength() ?: 0) > MAX_BYTES) return null
      val bytes = res.bodyAsBytes()
      if (bytes.size > MAX_BYTES) return null
      val text = bytes.decodeToString()
      val file = parse(text)
      save(Meta(res.headers[HttpHeaders.ETag], now()))
      if (file == null || file.generatedAt <= current.file.generatedAt) return null
      files.write(CACHE, text)
      Catalog(file, today())
    }.getOrNull()
  }

  private fun parse(text: String) = runCatching { AppJson.decodeFromString(CatalogFile.serializer(), text) }.getOrNull()?.takeIf(Catalog::isValid)
  private fun save(m: Meta) = files.write(META, AppJson.encodeToString(Meta.serializer(), m))

  companion object {
    const val URL = "https://raw.githubusercontent.com/ozkanakinnn-hash/Film-ark-/main/shared/src/commonMain/composeResources/files/catalog.json"
    private const val CACHE = "catalog.json"
    private const val META = "catalog-meta.json"
    private const val CHECK_EVERY = 12 * 60 * 60 * 1000L
    private const val MAX_BYTES = 12_000_000

    fun client() = HttpClient { expectSuccess = false; install(HttpTimeout) { requestTimeoutMillis = 40_000; connectTimeoutMillis = 10_000 } }
  }
}
