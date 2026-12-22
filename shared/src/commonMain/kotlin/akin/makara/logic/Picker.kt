package akin.makara.logic

import akin.makara.model.Catalog
import akin.makara.model.Filters
import akin.makara.model.Kind
import akin.makara.model.Mood
import akin.makara.model.Title
import akin.makara.model.UserState
import kotlin.math.ln
import kotlin.random.Random

fun Title.matches(f: Filters, region: String): Boolean =
  (f.kind == Kind.ANY || isSeries == (f.kind == Kind.SERIES)) &&
    // Ruh hâli yapımın baskın (ilk iki) türüne bakar; "dram + komedi + aksiyon" her ruh hâline uymasın
    (f.mood == Mood.ANY || genres.take(2).any { it in f.mood.genres }) &&
    (f.maxMins == null || (mins != null && mins <= f.maxMins)) &&
    (f.platforms.isEmpty() || platformsIn(region).any { it in f.platforms }) &&
    (f.genres.isEmpty() || genres.any { it in f.genres }) &&
    (f.fromYear == null || year >= f.fromYear) &&
    (f.minRating == null || rating >= f.minRating)

fun pool(source: List<Title>, f: Filters, region: String, user: UserState): List<Title> {
  val seen = if (f.hideWatched) user.watched.mapTo(HashSet()) { it.id } else emptySet()
  return source.filter { it.id !in seen && it.matches(f, region) }
}

/** Cihazdaki zevk profili: sevilen türler ve yüksek puanlar ağırlığı artırır, vetolar azaltır. */
class Taste(user: UserState, catalog: Catalog) {
  private val score = HashMap<String, Double>()
  val hasSignal: Boolean

  init {
    user.favoriteGenres.forEach { add(it, 1.0) }
    user.watched.forEach { w ->
      val by = when (w.stars) { 5 -> 0.5; 4 -> 0.3; 1 -> -0.4; 2 -> -0.2; else -> 0.05 }
      catalog[w.id]?.genres?.take(2)?.forEach { add(it, by) }
    }
    user.watchlist.forEach { id -> catalog[id]?.genres?.take(2)?.forEach { add(it, 0.1) } }
    user.vetoed.forEach { (g, n) -> add(g, -0.15 * n) }
    hasSignal = score.values.any { it > 0 }
  }

  private fun add(genre: String, by: Double) { score[genre] = (score[genre] ?: 0.0) + by }

  fun genreScore(genre: String) = score[genre] ?: 0.0
  /** İyi ve çok izlenmiş yapımlar biraz öne çıkar; az bilinenler de çıkabilsin diye fark ölçülü kalır. */
  fun weight(t: Title): Double = (1.0 + t.genres.take(2).sumOf(::genreScore)).coerceIn(0.2, 4.0) *
    (0.5 + ((t.rating - 5.0) / 3.0).coerceIn(0.0, 1.0)) * (0.5 + (ln(1.0 + t.votes) / 9.0).coerceIn(0.0, 1.0))
}

/** Ağırlıklı rastgele seçim; [exclude] mümkünse atlanır. */
fun pickWeighted(pool: List<Title>, taste: Taste, random: Random, exclude: Set<String> = emptySet()): Title? {
  val from = pool.filter { it.id !in exclude }.ifEmpty { pool }
  if (from.isEmpty()) return null
  var left = random.nextDouble() * from.sumOf(taste::weight)
  for (t in from) { left -= taste.weight(t); if (left <= 0) return t }
  return from.last()
}

fun recommend(catalog: Catalog, user: UserState, taste: Taste, limit: Int = 20): List<Title> {
  if (!taste.hasSignal) return emptyList()
  val known = user.watched.mapTo(HashSet()) { it.id }.apply { addAll(user.watchlist) }
  return catalog.spinnable.asSequence().filter { it.id !in known && it.rating >= 6.8 }
    .sortedByDescending { taste.weight(it) * 2 + it.rating / 2 + ln(1.0 + it.votes) / 6 }
    .distinctBy { it.name(false) }.take(limit).toList()
}

fun similar(to: Title, catalog: Catalog, limit: Int = 12): List<Title> {
  val people = (to.cast.take(3) + to.makers).toSet()
  return catalog.spinnable.asSequence()
    .filter { it.id != to.id && it.isSeries == to.isSeries && it.genres.firstOrNull() in to.genres }
    .sortedByDescending { o ->
      o.genres.count { it in to.genres } * 2.0 - o.genres.count { it !in to.genres } * 0.5 +
        (o.cast + o.makers).count { it in people } * 3.0 + (if (o.lang == to.lang) 1.0 else 0.0) +
        o.rating / 4 - kotlin.math.abs(o.year - to.year) / 15.0
    }.take(limit).toList()
}

/** Türkçe karakter ve büyük/küçük harf farkını yok sayar. */
fun fold(text: String): String = buildString(text.length) {
  for (c in text) when (c) {
    'ı', 'İ', 'I', 'î', 'Î', 'í' -> append('i'); 'ğ', 'Ğ' -> append('g'); 'ş', 'Ş' -> append('s'); 'ç', 'Ç' -> append('c')
    'ö', 'Ö', 'ô', 'ó' -> append('o'); 'ü', 'Ü', 'û', 'ú' -> append('u'); 'â', 'Â', 'á', 'à', 'ä' -> append('a')
    'é', 'è', 'ê', 'ë' -> append('e'); 'ñ' -> append('n'); '\u0307' -> Unit
    else -> append(c.lowercaseChar())
  }
}

class SearchIndex(items: List<Title>) {
  private class Row(val t: Title, val names: List<String>, val people: String)
  private val rows = items.map { t ->
    Row(t, listOfNotNull(t.title, t.titleEn, t.original).map(::fold), fold((t.cast + t.makers).joinToString(" ")))
  }

  fun find(query: String, limit: Int = 60): List<Title> {
    val q = fold(query.trim())
    if (q.length < 2) return emptyList()
    return rows.mapNotNull { r ->
      val s = when {
        r.names.any { it == q } -> 5
        r.names.any { it.startsWith(q) } -> 4
        r.names.any { it.contains(" $q") } -> 3
        r.names.any { it.contains(q) } -> 2
        r.people.contains(q) -> 1
        else -> 0
      }
      if (s == 0) null else r.t to s * 10 + ln(1.0 + r.t.votes)
    }.sortedByDescending { it.second }.take(limit).map { it.first }
  }
}

/** Eleme usulü düello: ikili eşleşmeler, kazananlar sonraki tura kalır. */
data class Bracket(val round: List<Title>, val index: Int = 0, val winners: List<Title> = emptyList(), val champion: Title? = null) {
  val pair: Pair<Title, Title>? get() = if (champion != null) null else round[index * 2] to round[index * 2 + 1]
  val matches: Int get() = round.size / 2

  fun choose(winner: Title): Bracket {
    val p = pair ?: return this
    require(winner == p.first || winner == p.second)
    val w = winners + winner
    return when {
      index + 1 < matches -> copy(index = index + 1, winners = w)
      w.size == 1 -> copy(winners = w, champion = winner)
      else -> Bracket(w)
    }
  }

  companion object {
    fun sizeFor(available: Int): Int? = listOf(8, 4, 2).firstOrNull { it <= available }
  }
}

/** Ağırlıklı, tekrarsız örnek. */
fun sample(pool: List<Title>, n: Int, taste: Taste, random: Random): List<Title> {
  val left = pool.toMutableList()
  return List(minOf(n, pool.size)) { pickWeighted(left, taste, random)!!.also(left::remove) }
}
