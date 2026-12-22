package akin.makara.i18n

import akin.makara.model.Kind
import akin.makara.model.Mood
import akin.makara.model.Title
import akin.makara.model.Via
import androidx.compose.runtime.staticCompositionLocalOf

/** Bütün arayüz metinleri; her satırda Türkçe ve İngilizce yan yana durur, eksik çeviri olamaz. */
class Strings(val english: Boolean) {
  private fun t(tr: String, en: String) = if (english) en else tr

  // Sekmeler
  val tabSpin = t("Makara", "Reel")
  val tabDiscover = t("Keşfet", "Discover")
  val tabTogether = t("Birlikte", "Together")
  val tabJournal = t("Defter", "Journal")

  // Ortak
  val back = t("Geri", "Back")
  val close = t("Kapat", "Close")
  val done = t("Tamam", "Done")
  val cancel = t("Vazgeç", "Cancel")
  val delete = t("Sil", "Delete")
  val save = t("Kaydet", "Save")
  val search = t("Ara", "Search")
  val settings = t("Ayarlar", "Settings")
  val share = t("Paylaş", "Share")
  val undo = t("Geri al", "Undo")
  val clear = t("Temizle", "Clear")

  // Cümle: "Bu akşam {tür} izleyelim. Canım {ruh hâli} istiyor. {süre} vaktim var. Platform: {…}."
  val s1a = t("Bu akşam ", "Tonight, let's watch ")
  val s1b = t(" izleyelim. ", ". ")
  val s2a = t("Canım ", "I'm in the mood for ")
  val s2b = t(" istiyor. ", ". ")
  val s3a = t("", "I have ")
  val s3b = t(" vaktim var. ", ". ")
  val s4a = t("Platform: ", "On ")
  val s4b = "."
  fun kindWord(k: Kind) = when (k) {
    Kind.ANY -> t("film ya da dizi", "a movie or series"); Kind.MOVIE -> t("film", "a movie"); Kind.SERIES -> t("dizi", "a series")
  }
  fun moodWord(m: Mood) = when (m) {
    Mood.ANY -> t("herhangi bir şey", "anything"); Mood.LAUGH -> t("komik bir şey", "something funny")
    Mood.TENSE -> t("gerilimli bir şey", "something tense"); Mood.SCARED -> t("korkutucu bir şey", "something scary")
    Mood.FEEL -> t("duygusal bir şey", "something moving"); Mood.ESCAPE -> t("başka bir dünya", "another world")
    Mood.ACTION -> t("bol aksiyon", "pure action"); Mood.FAMILY -> t("ailece bir şey", "something for the family")
    Mood.THINK -> t("kafa yoran bir şey", "something to chew on")
  }
  fun timeWord(m: Int?) = when (m) {
    null -> t("Bolca", "all night"); 45 -> t("En çok 45 dakika", "45 minutes at most"); 90 -> t("En çok 1,5 saat", "an hour and a half at most")
    else -> t("En çok ${m / 60} saat", "${m / 60} hours at most")
  }
  val anyPlatform = t("fark etmez", "any platform")
  val pickKind = t("Ne izleyelim?", "What are we watching?")
  val pickMood = t("Canın ne istiyor?", "What are you in the mood for?")
  val pickTime = t("Ne kadar vaktin var?", "How much time do you have?")
  val timeNote = t("Dizilerde bir bölümün süresi sayılır.", "For series, this is the length of one episode.")
  val pickPlatform = t("Nerede izleyeceksin?", "Where are you watching?")
  val moreFilters = t("Diğer süzgeçler", "More filters")
  val resetFilters = t("Süzgeçleri sıfırla", "Reset filters")
  val genres = t("Türler", "Genres")
  val sinceYear = t("Yapım yılı", "Release year")
  val minRating = t("En düşük TMDB puanı", "Minimum TMDB score")
  val any = t("Hepsi", "Any")
  fun since(y: Int) = t("$y ve sonrası", "$y or later")
  val hideWatched = t("İzlediklerimi gösterme", "Hide what I've watched")

  // Makara
  val spin = t("ÇEVİR", "SPIN")
  val spinning = t("Dönüyor", "Spinning")
  fun poolCount(n: Int) = t("${number(n)} yapım makarada", "${number(n)} titles on the reel")
  val poolEmptyTitle = t("Makara boş kaldı", "The reel is empty")
  val poolEmptyBody = t("Bu süzgeçlere uyan yapım yok. Cümleden birini gevşet ya da hepsini sıfırla.", "Nothing matches these filters. Loosen one of them, or reset them all.")
  val sourceAll = t("Bütün katalog", "Whole catalogue")
  val sourceWatchlist = t("İzleneceklerim", "My watchlist")
  val sourceWorst = t("Bunu niye izledim?", "So bad it's good")
  val tonight = t("Bu akşamın filmi", "Tonight's pick")
  val tonightSeries = t("Bu akşamın dizisi", "Tonight's series")
  val watchThis = t("Bunu izliyoruz", "We're watching this")
  val veto = t("Veto et, yeniden çevir", "Veto and spin again")
  val vetoUsed = t("Veto hakkın bitti. Makara böyle istedi.", "You've used your veto. The reel has spoken.")
  val trailer = t("Fragman", "Trailer")
  val decided = t("Karar verildi, iyi seyirler!", "Decided. Enjoy the show!")
  val inJournal = t("Kararlarına eklendi", "Added to your decisions")
  fun whyPlatform(p: String) = t("$p kataloğunda", "Streaming on $p")
  fun whyGenre(g: String) = t("sevdiğin türden: $g", "a genre you love: $g")
  fun whyRating(r: String) = t("TMDB puanı $r", "scores $r on TMDB")

  // Keşfet
  val searchHint = t("Film, dizi, oyuncu ya da yönetmen", "Movie, series, actor or director")
  fun noResults(q: String) = t("“$q” için sonuç yok", "No results for “$q”")
  val noResultsBody = t("Yazımı kontrol et ya da oyuncu adıyla dene.", "Check the spelling, or try an actor's name.")
  val trendingMovies = t("Bu hafta konuşulan filmler", "Movies everyone's talking about")
  val trendingSeries = t("Bu hafta konuşulan diziler", "Series everyone's talking about")
  val inTheaters = t("Sinemalarda", "In cinemas")
  val upcoming = t("Yakında vizyonda", "Coming to cinemas")
  val forYou = t("Sana göre", "For you")
  val hiddenGems = t("Gözden kaçanlar", "Hidden gems")
  val hiddenGemsNote = t("Yüksek puanlı ama az bilinen", "Highly rated, little known")
  val shortOnes = t("90 dakikanın altında", "Under 90 minutes")
  val turkish = t("Türkiye'den", "From Türkiye")
  val classics = t("Eskimeyenler", "Timeless classics")
  val worst = t("Bunu niye izledim?", "So bad it's good")
  val worstNote = t("TMDB'nin en düşük puanlı filmleri", "TMDB's lowest-rated movies")
  val byPlatform = t("Platforma göre", "By platform")
  val seeAll = t("Tümü", "See all")
  val spinThese = t("Bunları çevir", "Spin these")
  fun titleCount(n: Int) = t("${number(n)} yapım", if (n == 1) "1 title" else "${number(n)} titles")

  // Ayrıntı
  val addWatchlist = t("İzleneceklere ekle", "Add to watchlist")
  val inWatchlist = t("İzleneceklerde", "On your watchlist")
  val markWatched = t("İzledim", "Watched it")
  val watchedAlready = t("İzledin", "Watched")
  val addToList = t("Listeye ekle", "Add to a list")
  val cast = t("Oyuncular", "Cast")
  val director = t("Yönetmen", "Director")
  val creator = t("Yaratıcı", "Created by")
  val whereToWatch = t("Nerede izlenir", "Where to watch")
  val noPlatform = t("Bölgende abonelikle yayınlandığı bir platform görünmüyor.", "Not on a subscription service in your region right now.")
  val justWatch = t("Platform bilgisi: JustWatch", "Availability data: JustWatch")
  val similar = t("Buna benzer", "More like this")
  fun release(d: String) = t("Vizyon: $d", "Release: $d")
  fun seasons(n: Int) = t("$n sezon", if (n == 1) "1 season" else "$n seasons")
  fun duration(mins: Int): String {
    val h = mins / 60; val m = mins % 60
    return if (h == 0) t("$m dk", "${m}m") else if (m == 0) t("$h sa", "${h}h") else t("$h sa $m dk", "${h}h ${m}m")
  }
  val yourRating = t("Senin puanın", "Your rating")
  val yourNote = t("Notun", "Your note")
  val noteHint = t("Aklında ne kaldı?", "What stayed with you?")
  val removeWatched = t("İzlediklerimden çıkar", "Remove from watched")
  fun stars(n: Int) = t("$n yıldız", if (n == 1) "1 star" else "$n stars")

  // Birlikte
  val togetherTitle = t("Birlikte karar verin", "Decide together")
  val duel = t("Düello", "Duel")
  val duelBody = t("Sekiz aday, üç tur. İki filmden birini seçe seçe şampiyonu bulun.", "Eight contenders, three rounds. Keep picking one of two until a champion remains.")
  val match = t("Eşleşme", "Match")
  val matchBody = t("Tek telefon, iki kişi. Sırayla beğenin; ikinizin de istediği ortaya çıksın.", "One phone, two people. Take turns liking titles and see what you both want.")
  val start = t("Başla", "Start")
  val usesFilters = t("Adaylar, Makara sekmesindeki cümlene göre seçilir.", "Contenders follow the sentence on your Reel tab.")
  val notEnough = t("Yeterli aday yok. Makara sekmesindeki süzgeçleri gevşet.", "Not enough contenders. Loosen the filters on the Reel tab.")
  fun roundName(size: Int) = when (size) { 2 -> t("Final", "Final"); 4 -> t("Yarı final", "Semi-final"); else -> t("Çeyrek final", "Quarter-final") }
  fun matchOf(i: Int, n: Int) = t("$i / $n", "$i of $n")
  val tapFavourite = t("İzlemek istediğine dokun", "Tap the one you'd rather watch")
  val champion = t("Şampiyon", "Champion")
  val again = t("Yeniden oyna", "Play again")
  fun player(n: Int) = t("$n. kişi", "Player $n")
  fun passTo(n: Int) = t("Telefonu $n. kişiye ver", "Pass the phone to player $n")
  val passBody = t("Diğerinin seçimleri gizli. Hazır olunca başla.", "The other choices stay hidden. Start when you're ready.")
  val ready = t("Hazırım", "I'm ready")
  val like = t("İzlerim", "I'd watch it")
  val pass = t("Geç", "Skip")
  fun matches(n: Int) = if (n == 0) t("Ortak film çıkmadı", "No match this time") else t("$n ortak seçim", if (n == 1) "1 match" else "$n matches")
  val noMatchBody = t("Zevkler ayrı düştü. Yeni adaylarla bir tur daha deneyin.", "Your tastes went separate ways. Try another round with fresh titles.")
  val matchHint = t("Birini seçin ya da kararı makaraya bırakın.", "Pick one, or let the reel decide.")

  // Defter
  val watchlist = t("İzlenecek", "To watch")
  val watched = t("İzledim", "Watched")
  val decisions = t("Kararlar", "Decisions")
  val lists = t("Listeler", "Lists")
  val stats = t("Özet", "Stats")
  val watchlistEmpty = t("İzlenecek listen boş", "Your watchlist is empty")
  val watchlistEmptyBody = t("Keşfet'te bir yapımı aç ve İzleneceklere ekle'ye dokun.", "Open a title in Discover and tap Add to watchlist.")
  val watchedEmpty = t("Henüz film işaretlemedin", "Nothing marked as watched yet")
  val watchedEmptyBody = t("İzlediğin yapımlara puan ver, öneriler sana göre değişsin.", "Rate what you've watched and suggestions will adapt to you.")
  val decisionsEmpty = t("Henüz karar yok", "No decisions yet")
  val decisionsEmptyBody = t("Makarayı çevir; seçtiklerin burada birikir.", "Spin the reel; your picks collect here.")
  val listsEmpty = t("Kendi makaranı kur", "Build your own reel")
  val listsEmptyBody = t("Bir liste oluştur, içine yapım ekle, sonra yalnızca o listeyi çevir.", "Create a list, add titles, then spin just that list.")
  val statsEmpty = t("Özet için veri yok", "No stats yet")
  val statsEmptyBody = t("Birkaç film izledi olarak işaretleyince burada görünür.", "Mark a few titles as watched to see them here.")
  val newList = t("Yeni liste", "New list")
  val listName = t("Liste adı", "List name")
  val spinList = t("Bu listeyi çevir", "Spin this list")
  val deleteList = t("Listeyi sil", "Delete list")
  fun deleteListAsk(n: String) = t("“$n” silinsin mi? İçindeki yapımlar katalogda kalır.", "Delete “$n”? The titles stay in the catalogue.")
  val listEmpty = t("Bu listede yapım yok", "This list is empty")
  val listEmptyBody = t("Bir yapımın sayfasında Listeye ekle'ye dokun.", "Tap Add to a list on any title's page.")
  val statWatched = t("izlenen", "watched")
  val statHours = t("saat film", "hours of film")
  val statDecisions = t("karar", "decisions")
  val topGenres = t("En çok izlediğin türler", "Genres you watch most")
  val yourStars = t("Verdiğin puanlar", "Your ratings")
  fun via(v: Via) = when (v) { Via.REEL -> tabSpin; Via.DUEL -> duel; Via.MATCH -> match }

  // İlk kullanım
  val hello1 = t("Ne izlesek diye\nbir saat aramak yok.", "No more hour-long\nscrolling.")
  val hello1Body = t("Makarayı çevir, bu akşamın filmini o seçsin. Önce seni biraz tanıyalım.", "Spin the reel and let it pick tonight's movie. First, tell us a little about you.")
  val hello2 = t("Hangi türleri seversin?", "Which genres do you love?")
  val hello2Body = t("Makara bunlara daha sık denk gelir.", "The reel will land on these more often.")
  val hello3 = t("Nerelerde izliyorsun?", "Where do you watch?")
  val hello3Body = t("Yalnızca bu platformlardaki yapımlar döner. Sonra değiştirebilirsin.", "Only titles on these platforms will spin. You can change this later.")
  val next = t("Devam", "Continue")
  val skip = t("Geç", "Skip")
  val letsGo = t("Makarayı aç", "Open the reel")

  // Ayarlar
  val language = t("Dil", "Language")
  val system = t("Telefonla aynı", "Same as phone")
  val theme = t("Görünüm", "Appearance")
  val dark = t("Koyu", "Dark")
  val light = t("Açık", "Light")
  val region = t("Platform bölgesi", "Streaming region")
  val regionTr = t("Türkiye", "Türkiye")
  val regionUs = t("ABD", "United States")
  val haptics = t("Titreşim", "Haptics")
  val reduceMotion = t("Animasyonları azalt", "Reduce motion")
  val taste = t("Sevdiğin türler", "Favourite genres")
  val data = t("Verilerin", "Your data")
  val dataBody = t("Her şey yalnızca bu telefonda durur. Telefon değiştirirken yedek al.", "Everything stays on this phone only. Make a backup before switching phones.")
  val backup = t("Yedek al", "Back up")
  val restore = t("Yedekten yükle", "Restore a backup")
  val restored = t("Yedek yüklendi", "Backup restored")
  val restoreFailed = t("Bu dosya bir Makara yedeği değil. Başka bir dosya seç.", "This isn't a Makara backup. Choose another file.")
  val resetVeto = t("Veto geçmişini sıfırla", "Reset veto history")
  val vetoReset = t("Veto geçmişi sıfırlandı", "Veto history reset")
  val about = t("Hakkında", "About")
  val privacy = t("Gizlilik politikası", "Privacy policy")
  val support = t("Destek", "Support")
  val adPrivacy = t("Reklam gizlilik seçenekleri", "Ad privacy options")
  // TMDB'nin istediği atıf metni; değiştirme
  val tmdbNote = t("Film bilgileri ve afişler TMDB'den gelir. ", "") + "This product uses the TMDB API but is not endorsed or certified by TMDB."
  val brandNote = t("Platform adları sahiplerinin markalarıdır; Makara bu hizmetlerle bağlantılı değildir ve içerik oynatmaz.", "Platform names are trademarks of their owners. Makara is not affiliated with them and does not stream content.")
  fun catalogDate(d: String) = t("Katalog tarihi: $d", "Catalogue date: $d")
  fun version(v: String) = t("Sürüm $v", "Version $v")
  val loading = t("Makara hazırlanıyor", "Threading the reel")
  val loadFailed = t("Katalog açılamadı", "Couldn't open the catalogue")
  val retry = t("Yeniden dene", "Try again")
  val linkFailed = t("Bağlantı açılamadı", "Couldn't open the link")

  // Paylaşım
  val shareHead = t("Bu akşam bunu izliyoruz", "Tonight we're watching")
  fun shareText(name: String, url: String) = t("Bu akşam bunu izliyoruz: $name. Makara seçti. $url", "Tonight we're watching $name. The reel decided. $url")

  fun genre(g: String) = when (g) {
    "action" -> t("Aksiyon", "Action"); "adventure" -> t("Macera", "Adventure"); "animation" -> t("Animasyon", "Animation")
    "comedy" -> t("Komedi", "Comedy"); "crime" -> t("Suç", "Crime"); "documentary" -> t("Belgesel", "Documentary"); "drama" -> t("Dram", "Drama")
    "family" -> t("Aile", "Family"); "fantasy" -> t("Fantastik", "Fantasy"); "history" -> t("Tarih", "History"); "horror" -> t("Korku", "Horror")
    "music" -> t("Müzik", "Music"); "mystery" -> t("Gizem", "Mystery"); "romance" -> t("Romantik", "Romance"); "scifi" -> t("Bilim kurgu", "Sci-fi")
    "thriller" -> t("Gerilim", "Thriller"); "war" -> t("Savaş", "War"); "western" -> t("Western", "Western"); else -> g
  }

  fun number(n: Int): String = n.toString().reversed().chunked(3).joinToString(if (english) "," else ".").reversed()
  fun rating(r: Double): String { val x = kotlin.math.round(r * 10).toInt(); return "${x / 10}${if (english) "." else ","}${x % 10}" }

  private val months = t("Oca Şub Mar Nis May Haz Tem Ağu Eyl Eki Kas Ara", "Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec").split(' ')
  /** yyyy-MM-dd → "22 Ara 2026" */
  fun date(iso: String): String {
    val (y, m, d) = iso.split('-').mapNotNull { it.toIntOrNull() }.takeIf { it.size == 3 && it[1] in 1..12 } ?: return iso
    return "$d ${months[m - 1]} $y"
  }

  fun meta(t: Title): String = listOfNotNull(
    t.year.takeIf { it > 0 }?.toString(), if (t.isSeries) t.seasons?.let(::seasons) else null, t.mins?.let(::duration),
    t.genres.take(2).joinToString(", ") { genre(it) }.ifEmpty { null },
  ).joinToString(" · ")
}

val LocalStrings = staticCompositionLocalOf { Strings(false) }
