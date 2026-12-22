package akin.makara.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/** Bir film ya da dizi. Veriler TMDB'den, platform bilgisi JustWatch'tan (TMDB üzerinden) gelir. */
@Serializable
data class Title(
  val id: String,
  val title: String,
  val titleEn: String? = null,
  val original: String? = null,
  val lang: String? = null,
  val date: String,
  val mins: Int? = null,
  val rating: Double = 0.0,
  val votes: Int = 0,
  val genres: List<String> = emptyList(),
  val platforms: Map<String, List<String>> = emptyMap(),
  val about: String = "",
  val aboutEn: String? = null,
  val poster: String? = null,
  val posterEn: String? = null,
  val backdrop: String? = null,
  val trailer: String? = null,
  val trailerEn: String? = null,
  val cast: List<String> = emptyList(),
  val makers: List<String> = emptyList(),
  val seasons: Int? = null,
  val episodes: Int? = null,
) {
  @Transient val year: Int = date.take(4).toIntOrNull() ?: 0
  val isSeries: Boolean get() = id.startsWith("tv")

  fun name(english: Boolean) = if (english) titleEn ?: title else title
  fun about(english: Boolean) = if (english) aboutEn ?: about else about
  fun trailerKey(english: Boolean) = if (english) trailerEn ?: trailer else trailer ?: trailerEn
  fun poster(english: Boolean) = if (english) posterEn ?: poster else poster
  fun platformsIn(region: String) = platforms[region].orEmpty()
  /** 10 oydan az puan yanıltıcıdır, gösterilmez. */
  val shownRating: Double? get() = rating.takeIf { votes >= 10 && it > 0 }
}

@Serializable
data class Sections(
  val trendingMovies: List<String> = emptyList(),
  val trendingSeries: List<String> = emptyList(),
  val inTheaters: List<String> = emptyList(),
  val upcoming: List<String> = emptyList(),
  val worst: List<String> = emptyList(),
)

@Serializable
data class CatalogFile(
  val format: String,
  val version: Int,
  val generatedAt: String,
  val sections: Sections = Sections(),
  val items: List<Title>,
)

/** Kimliğe göre hızlı erişimli katalog. */
class Catalog(val file: CatalogFile, val today: String) {
  private val byId = file.items.associateBy { it.id }
  private val worst = file.sections.worst.toSet()
  val sections get() = file.sections

  /** Makaraya girebilecek yapımlar: çıkmış olanlar, "en kötüler" listesi hariç. */
  val spinnable: List<Title> = file.items.filter { it.date <= today && it.id !in worst }

  operator fun get(id: String): Title? = byId[id]
  fun list(ids: List<String>): List<Title> = ids.mapNotNull(byId::get)

  companion object {
    private val ID = Regex("(t|tv)\\d{1,10}")
    private val IMAGE = Regex("/[A-Za-z0-9_-]+\\.(jpg|png)")
    private val TRAILER = Regex("[A-Za-z0-9_-]{11}")

    /** Uzaktan gelen dosya güvenilmez sayılır: biçim, sürüm, sayı ve alanlar denetlenir. */
    fun isValid(f: CatalogFile): Boolean =
      f.format == "makara-catalog" && f.version == 2 && f.items.size >= 500 &&
        f.items.all { t ->
          ID.matches(t.id) && t.title.isNotBlank() &&
            listOfNotNull(t.poster, t.posterEn).all(IMAGE::matches) && (t.backdrop == null || IMAGE.matches(t.backdrop)) &&
            (t.trailer == null || TRAILER.matches(t.trailer)) && (t.trailerEn == null || TRAILER.matches(t.trailerEn))
        }
  }
}

fun posterUrl(path: String, width: Int = 342) = "https://image.tmdb.org/t/p/w$width$path"
