package akin.makara.model

import kotlinx.serialization.Serializable

enum class Kind { ANY, MOVIE, SERIES }

enum class Mood(val genres: Set<String>) {
  ANY(emptySet()),
  LAUGH(setOf("comedy")),
  TENSE(setOf("thriller", "crime", "mystery")),
  SCARED(setOf("horror")),
  FEEL(setOf("romance", "drama")),
  ESCAPE(setOf("fantasy", "scifi", "adventure")),
  ACTION(setOf("action", "war", "western")),
  FAMILY(setOf("family", "animation")),
  THINK(setOf("mystery", "scifi", "history", "documentary")),
}

val ALL_GENRES = listOf("action", "adventure", "animation", "comedy", "crime", "documentary", "drama", "family", "fantasy",
  "history", "horror", "music", "mystery", "romance", "scifi", "thriller", "war", "western")

val PLATFORMS: Map<String, String> = linkedMapOf(
  "netflix" to "Netflix", "prime" to "Prime Video", "disney" to "Disney+", "hbo" to "HBO Max", "apple" to "Apple TV+", "mubi" to "MUBI", "tvplus" to "TV+", "crunchyroll" to "Crunchyroll",
  "tod" to "TOD", "gain" to "GAİN", "exxen" to "Exxen", "tabii" to "tabii", "puhu" to "puhutv",
  "hulu" to "Hulu", "paramount" to "Paramount+", "peacock" to "Peacock",
)

@Serializable
data class Filters(
  val kind: Kind = Kind.ANY,
  val mood: Mood = Mood.ANY,
  val maxMins: Int? = null,
  val platforms: Set<String> = emptySet(),
  val genres: Set<String> = emptySet(),
  val fromYear: Int? = null,
  val minRating: Double? = null,
  val hideWatched: Boolean = true,
) {
  /** "Daha fazla" panelindeki etkin süzgeç sayısı. */
  val extraCount: Int get() = listOf(genres.isNotEmpty(), fromYear != null, minRating != null, !hideWatched).count { it }
}

@Serializable data class Watched(val id: String, val at: Long, val stars: Int = 0, val note: String = "")
@Serializable enum class Via { REEL, DUEL, MATCH }
@Serializable data class Decision(val id: String, val at: Long, val via: Via = Via.REEL)
@Serializable data class UserList(val key: String, val name: String, val ids: List<String> = emptyList())

@Serializable
data class Settings(
  val onboarded: Boolean = false,
  /** null = telefonun dili */
  val language: String? = null,
  /** null = telefonun teması, true = koyu */
  val dark: Boolean? = null,
  val region: String? = null,
  val haptics: Boolean = true,
  val reduceMotion: Boolean = false,
)

/** Kullanıcının cihazda duran bütün verisi; yedek dosyası da budur. */
@Serializable
data class UserState(
  val settings: Settings = Settings(),
  val filters: Filters = Filters(),
  val favoriteGenres: Set<String> = emptySet(),
  val vetoed: Map<String, Int> = emptyMap(),
  val watchlist: List<String> = emptyList(),
  val watched: List<Watched> = emptyList(),
  val decisions: List<Decision> = emptyList(),
  val lists: List<UserList> = emptyList(),
  val adsRemoved: Boolean = false,
)
