package akin.makara.data

import akin.makara.model.Decision
import akin.makara.model.UserList
import akin.makara.model.UserState
import akin.makara.model.Via
import akin.makara.model.Watched
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull

/** Yedek dosyası. Geri yükleme birleştirir, hiçbir şeyi silmez. Eski "Ne İzlesek?" yedeklerini de okur. */
object Backup {
  @Serializable private data class File(val format: String, val version: Int, val data: UserState)
  private const val FORMAT = "makara-backup"
  private const val MAX = 5_000_000
  private val ID = Regex("(t|tv)\\d{1,10}")

  fun export(user: UserState): String = AppJson.encodeToString(File.serializer(), File(FORMAT, 1, user.copy(adsRemoved = false)))

  /** Dosya geçersizse null. */
  fun restore(text: String, into: UserState): UserState? {
    if (text.length > MAX) return null
    val root = runCatching { AppJson.parseToJsonElement(text).jsonObject }.getOrNull() ?: return null
    val incoming = when (root.str("format")) {
      FORMAT -> runCatching { AppJson.decodeFromString(File.serializer(), text) }.getOrNull()?.takeIf { it.version == 1 }?.data
      "ne-izlesek-backup" -> legacy(root)
      else -> null
    } ?: return null
    return merge(into, incoming)
  }

  private fun merge(a: UserState, b: UserState) = a.copy(
    favoriteGenres = a.favoriteGenres + b.favoriteGenres,
    vetoed = (a.vetoed.keys + b.vetoed.keys).associateWith { maxOf(a.vetoed[it] ?: 0, b.vetoed[it] ?: 0).coerceIn(0, 50) },
    watchlist = (a.watchlist + b.watchlist.filter(ID::matches)).distinct(),
    watched = (a.watched + b.watched.filter { ID.matches(it.id) }).groupBy { it.id }.map { (_, same) ->
      val first = same.first()
      first.copy(stars = (same.firstOrNull { it.stars > 0 }?.stars ?: 0).coerceIn(0, 5), note = same.firstOrNull { it.note.isNotBlank() }?.note.orEmpty().take(1000))
    }.sortedByDescending { it.at },
    decisions = (a.decisions + b.decisions.filter { ID.matches(it.id) }).distinct().sortedByDescending { it.at },
    lists = (a.lists + b.lists.map { it.copy(name = it.name.take(40), ids = it.ids.filter(ID::matches)) }).groupBy { it.key }
      .map { (_, same) -> same.first().copy(ids = same.flatMap { it.ids }.distinct()) },
  )

  private fun legacy(o: JsonObject): UserState {
    val fav = o.arr("favoriteIds").mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.toSet()
    return UserState(
      watchlist = o.arr("watchLaterIds").mapNotNull { (it as? JsonPrimitive)?.contentOrNull },
      watched = o.arr("watchedMovies").mapNotNull { e ->
        val w = e as? JsonObject ?: return@mapNotNull null
        val id = w.str("movieId") ?: return@mapNotNull null
        val stars = w.num("userRating").toInt()
        Watched(id, w.num("watchedAtMillis"), if (stars == 0 && id in fav) 5 else stars.coerceIn(0, 5), w.str("personalNote").orEmpty())
      },
      decisions = o.arr("savedDecisions").mapNotNull { e ->
        val d = e as? JsonObject ?: return@mapNotNull null
        Decision(d.str("movieId") ?: return@mapNotNull null, d.num("selectedAtMillis"), if (d.str("mode")?.contains("Çark") == false) Via.DUEL else Via.REEL)
      },
      lists = o.arr("customLists").mapNotNull { e ->
        val l = e as? JsonObject ?: return@mapNotNull null
        if ((l["isPreset"] as? JsonPrimitive)?.contentOrNull == "true") return@mapNotNull null
        UserList(l.str("id") ?: return@mapNotNull null, l.str("name") ?: return@mapNotNull null, l.str("movieIdsCsv").orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() })
      },
    )
  }

  private fun JsonObject.str(k: String) = (this[k] as? JsonPrimitive)?.contentOrNull
  private fun JsonObject.num(k: String) = (this[k] as? JsonPrimitive)?.let { it.longOrNull ?: it.intOrNull?.toLong() } ?: 0L
  private fun JsonObject.arr(k: String) = (this[k] as? JsonArray).orEmpty()
}
