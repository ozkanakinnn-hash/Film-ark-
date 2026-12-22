package com.example.ui.screens

import com.example.ui.theme.NeonBrand
import com.example.ui.theme.NeonTokens
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.foundation.lazy.LazyRow
import com.example.ui.components.MovieDetailSheet
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WatchedMovieEntity
import com.example.data.model.Movie
import com.example.data.repository.MovieRepository
import com.example.data.repository.SavedDecision
import com.example.ui.components.DataSourceAttributionCard
import com.example.ui.components.FavoritesSocialShareDialog
import com.example.ui.components.GenreStatisticsPanel
import com.example.ui.components.MovieCollectionWallCard
import com.example.ui.components.MoviePosterImage
import com.example.ui.components.SocialShareDialog
import com.example.ui.components.WatchedStatsChartCard
import com.example.widget.MovieWheelAppWidgetProvider
import com.example.ui.theme.CinemaBackground
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.CinemaTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PopcornGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VetoRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val QuickNoteChips = listOf(
    "🔥 Efsane",
    "😂 Çok Güldük",
    "🤯 Ters Köşe",
    "❤️ Favorim"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    watchLaterMovies: List<Movie> = emptyList(),
    onToggleWatchLater: (Movie) -> Unit = {},
    onMarkWatchLaterWatched: (Movie) -> Unit = {},
    onAddToWheel: (Movie) -> Unit = {},
    watchedMovies: List<WatchedMovieEntity>,
    savedDecisions: List<SavedDecision>,
    favoriteMovieIds: Set<String> = emptySet(),
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {},
    onToggleFavorite: (String, String) -> Unit = { _, _ -> },
    onToggleRewatch: (String) -> Unit = {},
    onSaveNote: (String, String) -> Unit = { _, _ -> },
    onRemoveWatched: (String) -> Unit,
    onMovieFlexClick: (Movie) -> Unit,
    onStatsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    initialTab: Int = 0,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var watchLaterDetail by remember { mutableStateOf<Movie?>(null) }
    var watchedKindTab by remember { mutableStateOf(0) }
    // Sinema Günlüğüm sekmeleri: 0 İzlenecekler, 1 İzlediklerim, 2 Favoriler, 3 Kararlar, 4 İstatistik
    var libraryTab by rememberSaveable { mutableStateOf(initialTab) }
    val watchedSeriesCount = watchedMovies.count { it.movieId.startsWith("tv") }
    val watchedFilmCount = watchedMovies.size - watchedSeriesCount
    val shownWatched = when (watchedKindTab) {
        1 -> watchedMovies.filterNot { it.movieId.startsWith("tv") }
        2 -> watchedMovies.filter { it.movieId.startsWith("tv") }
        else -> watchedMovies
    }
    watchLaterDetail?.let { movie ->
        MovieDetailSheet(
            movie = movie,
            onDismiss = { watchLaterDetail = null },
            onAddToWheel = {
                watchLaterDetail = null
                onAddToWheel(movie)
            },
            isInWatchLater = watchLaterMovies.any { it.id == movie.id },
            onToggleWatchLater = { onToggleWatchLater(movie) },
            onOpenMovie = { watchLaterDetail = it }
        )
    }

    val totalWatchedMins = watchedMovies.sumOf { it.durationMins }
    val totalHours = totalWatchedMins / 60
    val remainingMins = totalWatchedMins % 60
    val totalSavedMins = savedDecisions.sumOf { it.minutesSaved }
    var shareTargetMovie by remember { mutableStateOf<Movie?>(null) }
    var showFavoritesListShareDialog by remember { mutableStateOf(false) }

    val favoriteMoviesList = remember(favoriteMovieIds, watchedMovies) {
        favoriteMovieIds.mapNotNull { favId ->
            MovieRepository.getMovieById(favId) ?: watchedMovies.find { it.movieId == favId }?.let { w ->
                Movie(
                    id = w.movieId,
                    title = w.title,
                    originalTitle = w.title,
                    year = w.year,
                    durationMins = w.durationMins,
                    imdb = w.imdb,
                    moodTag = "favorite",
                    platforms = emptyList(),
                    genre = w.genre,
                    logline = w.personalNote.ifBlank { "${w.genre} • ${w.year}" },
                    whyWatch = "Favorilerimden öneri",
                    posterPath = w.posterPath ?: "",
                    colorHex = 0xFFDB2777
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .testTag("profile_screen_list"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(24.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .background(CinemaSurface, CircleShape)
                        .testTag("profile_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Sinema Günlüğüm",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Not ekle, tekrar izlemek istediklerini çarka aç 🎬",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Zero-Login User Profile Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(NeonTokens.ShapeLarge)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                CinemaTheme.colors.heroGradientStart,
                                CinemaTheme.colors.heroGradientEnd
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        Brush.horizontalGradient(listOf(NeonPurple, PopcornGold)),
                        NeonTokens.ShapeLarge
                    )
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(
                                    Brush.linearGradient(listOf(NeonPurple, ElectricCyan)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Kullanıcı profili",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sinema Gurmesi 🍿",
                                fontSize = NeonTokens.TextTitleSmall,
                                fontWeight = FontWeight.Black,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = NeonBrand.Turquoise.copy(alpha = 0.2f),
                                shape = NeonTokens.ShapeSmall
                            ) {
                                Text(
                                    text = "Sıfır Kayıt • Cihaz İçi Profil",
                                    fontSize = NeonTokens.TextMicro,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileStatTile(
                            value = "${watchedMovies.size}",
                            label = "İzlenen Film",
                            accent = PopcornGold,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            value = if (totalHours > 0) "${totalHours}s ${remainingMins}dk" else "${totalWatchedMins} dk",
                            label = "İzleme Süresi",
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            value = "$totalSavedMins dk",
                            label = "Kurtarılan Zaman",
                            accent = EmeraldGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LibraryTabs(selected = libraryTab, onSelect = { libraryTab = it })
            Spacer(modifier = Modifier.height(16.dp))
            if (libraryTab == 0 && watchLaterMovies.isEmpty()) {
                com.example.ui.components.NeonEmptyState(
                    title = "İzlenecek listen boş",
                    message = "Bir filmin detayında \"İzleneceklerime Ekle\"ye dokun; burada biriksin."
                )
            }
            if (libraryTab == 2 && favoriteMoviesList.isEmpty()) {
                com.example.ui.components.NeonEmptyState(
                    title = "Henüz favorin yok",
                    message = "İzlediklerinde kalbe dokun ya da ilk kullanımda sevdiklerini seç."
                )
            }

            if (libraryTab == 3) {
            // Geçmiş Analiz Dashboard (ana sayfadan buraya taşındı)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(NeonTokens.ShapeLarge)
                    .background(CinemaSurface)
                    .border(1.5.dp, ElectricCyan.copy(alpha = 0.45f), NeonTokens.ShapeLarge)
                    .clickable { onStatsClick() }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("home_stats_entry_card")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .background(Brush.linearGradient(listOf(ElectricCyan, NeonPink)), CircleShape)
                ) {
                    Icon(Icons.Default.AutoGraph, contentDescription = "Geçmiş analizi", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Geçmiş Analiz Dashboard 📊", fontSize = NeonTokens.TextBody, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        "${savedDecisions.size} karar • En sık seçilen türler ve filmler",
                        fontSize = NeonTokens.TextLabel,
                        color = TextSecondary
                    )
                }
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PopcornGold, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // "Geçmişte Ne Seçtik?" (ana sayfadan buraya taşındı): son 5 karar + Tümünü Gör
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Geçmişte Ne Seçtik?", fontSize = NeonTokens.TextBodyLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("${savedDecisions.size} karar cihazında kayıtlı", fontSize = NeonTokens.TextLabel, color = TextSecondary)
                }
                Text(
                    "Tümünü Gör →",
                    fontSize = NeonTokens.TextCaption,
                    fontWeight = FontWeight.Bold,
                    color = PopcornGold,
                    modifier = Modifier
                        .clip(NeonTokens.ShapeSmall)
                        .background(CinemaSurface)
                        .clickable { onHistoryClick() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("home_open_history_button")
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (savedDecisions.isEmpty()) {
                Text(
                    "Henüz bir karar yok. Çarkı çevirdiğinde seçimlerin burada görünür.",
                    fontSize = NeonTokens.TextCaption,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
            savedDecisions.take(5).forEach { decision ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(NeonTokens.ShapeMedium)
                        .background(CinemaSurface)
                        .clickable { onMovieFlexClick(decision.movie) }
                        .padding(12.dp)
                        .testTag("home_saved_decision_${decision.id}")
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(decision.movie.title, fontSize = NeonTokens.TextBody, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
                        Text("${decision.dateText} • ${decision.mode}", fontSize = NeonTokens.TextLabel, color = TextSecondary, maxLines = 1)
                    }
                    IconButton(
                        onClick = { shareTargetMovie = decision.movie },
                        modifier = Modifier.size(40.dp).testTag("home_decision_share_${decision.id}")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Seçilen filmi paylaş", tint = PopcornGold, modifier = Modifier.size(18.dp))
                    }
                }
            }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (libraryTab == 4) {
            // Home Screen Widget Quick-Pin Card
            val profileContext = LocalContext.current
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(NeonTokens.ShapeLarge)
                    .clickable {
                        val manager = AppWidgetManager.getInstance(profileContext)
                        val provider = ComponentName(profileContext, MovieWheelAppWidgetProvider::class.java)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager?.isRequestPinAppWidgetSupported == true) {
                            manager.requestPinAppWidget(provider, null, null)
                        } else {
                            Toast.makeText(
                                profileContext,
                                "Ana ekrana basılı tutup Widget'lar menüsünden 'Ne İzlesek? Çarkı'nı ekleyebilirsin!",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                    .border(1.dp, ElectricCyan.copy(alpha = 0.45f), NeonTokens.ShapeLarge)
                    .testTag("profile_pin_widget_card"),
                shape = NeonTokens.ShapeLarge,
                colors = CardDefaults.cardColors(containerColor = CinemaSurface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = "Ana ekran widgetı",
                            tint = ElectricCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Ana Ekran Widget'ı Ekle",
                                fontSize = NeonTokens.TextBody,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Uygulamayı açmadan çark çevir & günün filmini gör",
                                fontSize = NeonTokens.TextLabel,
                                color = TextSecondary
                            )
                        }
                    }
                    Surface(
                        color = ElectricCyan.copy(alpha = 0.16f),
                        shape = NeonTokens.ShapeSmall
                    ) {
                        Text(
                            text = "Ekle",
                            fontSize = NeonTokens.TextCaption,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (libraryTab == 4) {
            // Wheel-Spun vs. Liked Genre Distribution Panel (Charts)
            GenreStatisticsPanel(
                savedDecisions = savedDecisions,
                favoriteMovieIds = favoriteMovieIds,
                watchedMovies = watchedMovies
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Visual Genre & Watch-Time Summary Chart
            WatchedStatsChartCard(watchedMovies = watchedMovies)

            Spacer(modifier = Modifier.height(18.dp))

            // Film Collection Wall (3-column poster grid)
            MovieCollectionWallCard(
                watchedMovies = watchedMovies,
                favoriteMovieIds = favoriteMovieIds,
                onShareMovie = { shareTargetMovie = it }
            )
            }

            if (libraryTab == 0) {
            // "Daha Sonra İzle" listesi
            if (watchLaterMovies.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_watch_later_section")
                ) {
                    Text(
                        text = "🎟️ İzlenecekler (${watchLaterMovies.size})",
                        fontSize = NeonTokens.TextBodyLarge,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "İzlediğinde \"İzlendi\"ye bas, izlenenlere taşınsın. Afişe dokun: fragman ya da çarka ekle",
                        fontSize = NeonTokens.TextCaption,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(watchLaterMovies, key = { "wl_${it.id}" }) { movie ->
                            Column(
                                modifier = Modifier
                                    .width(104.dp)
                                    .clip(NeonTokens.ShapeMedium)
                                    .clickable { watchLaterDetail = movie }
                                    .testTag("watch_later_item_${movie.id}")
                            ) {
                                MoviePosterImage(
                                    title = movie.title,
                                    posterPath = movie.posterPath,
                                    posterUrl = movie.posterUrl,
                                    accentColorHex = movie.colorHex,
                                    genre = movie.genre,
                                    year = movie.year,
                                    cornerRadius = 12.dp,
                                    modifier = Modifier
                                        .width(104.dp)
                                        .height(154.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = movie.title,
                                    fontSize = NeonTokens.TextCaption,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "✓ İzlendi",
                                    fontSize = NeonTokens.TextLabel,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(NeonBrand.FuchsiaGlow)
                                        .clickable(onClickLabel = "${movie.title} izlendi olarak işaretle") { onMarkWatchLaterWatched(movie) }
                                        .padding(vertical = 6.dp)
                                        .testTag("watch_later_mark_watched_${movie.id}")
                                )
                            }
                        }
                    }
                }
            }
            }

            if (libraryTab == 2) {
            if (favoriteMoviesList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_favorites_section")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "❤️ Favorilerim",
                                fontSize = NeonTokens.TextTitleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "En beğendiklerini doğrudan sosyal medyada paylaş",
                                fontSize = NeonTokens.TextLabel,
                                color = TextSecondary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = PopcornGold,
                                shape = NeonTokens.ShapeSmall,
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(NeonTokens.ShapeSmall)
                                    .clickable { showFavoritesListShareDialog = true }
                                    .testTag("share_favorites_list_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Favori listesini posterle paylaş",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Listeyi Paylaş",
                                        fontSize = NeonTokens.TextLabel,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }

                            Surface(
                                color = NeonPink.copy(alpha = 0.16f),
                                shape = NeonTokens.ShapeSmall
                            ) {
                                Text(
                                    text = "${favoriteMoviesList.size} Favori",
                                    fontSize = NeonTokens.TextCaption,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonPink,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    favoriteMoviesList.forEach { favMovie ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(1.dp, NeonPink.copy(alpha = 0.45f), NeonTokens.ShapeLarge)
                                .testTag("favorite_movie_card_${favMovie.id}"),
                            shape = NeonTokens.ShapeLarge,
                            colors = CardDefaults.cardColors(containerColor = CinemaSurface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MoviePosterImage(
                                    title = favMovie.title,
                                    posterPath = favMovie.posterPath,
                                    posterUrl = favMovie.posterUrl,
                                    accentColorHex = favMovie.colorHex,
                                    genre = favMovie.genre,
                                    year = favMovie.year,
                                    cornerRadius = 10.dp,
                                    showFallbackTitleBadge = false,
                                    modifier = Modifier
                                        .width(42.dp)
                                        .height(60.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = favMovie.title,
                                        fontSize = NeonTokens.TextBody,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "★ ${favMovie.imdb} • ${favMovie.year} • ${favMovie.genre}",
                                        fontSize = NeonTokens.TextLabel,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = PopcornGold,
                                    shape = NeonTokens.ShapeSmall,
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clip(NeonTokens.ShapeSmall)
                                        .clickable { shareTargetMovie = favMovie }
                                        .testTag("favorite_share_button_${favMovie.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Favoriyi paylaş",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Paylaş",
                                            fontSize = NeonTokens.TextCaption,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onToggleFavorite(favMovie.id, favMovie.title) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(44.dp)
                                        .testTag("favorite_remove_button_${favMovie.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Favorilerden çıkar",
                                        tint = NeonPink,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }

            if (libraryTab == 1) {
            Spacer(modifier = Modifier.height(24.dp))

            // Section Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "İzlediklerim",
                        fontSize = NeonTokens.TextTitleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Varsayılan olarak çark dışıdır; 'Tekrar İzle' ile çarka açabilirsin",
                        fontSize = NeonTokens.TextLabel,
                        color = TextSecondary
                    )
                }
                Surface(
                    color = NeonBrand.FuchsiaGlow.copy(alpha = 0.2f),
                    shape = NeonTokens.ShapeSmall
                ) {
                    Text(
                        text = "${watchedFilmCount} Film • ${watchedSeriesCount} Dizi",
                        fontSize = NeonTokens.TextCaption,
                        fontWeight = FontWeight.Bold,
                        color = PopcornGold,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("profile_watched_count")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Filmler / Diziler ayrımı (dizi kimlikleri "tv" ile başlar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CinemaSurface, NeonTokens.ShapeMedium)
                    .padding(4.dp)
                    .testTag("profile_watched_kind_tabs")
            ) {
                listOf(0 to "Tümü (${watchedMovies.size})", 1 to "Filmler ($watchedFilmCount)", 2 to "Diziler ($watchedSeriesCount)")
                    .forEach { (idx, label) ->
                        val selected = watchedKindTab == idx
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(NeonTokens.ShapeSmall)
                                .background(if (selected) PopcornGold else Color.Transparent)
                                .clickable { watchedKindTab = idx }
                                .testTag("profile_watched_tab_$idx")
                        ) {
                            Text(
                                label,
                                fontSize = NeonTokens.TextCaption,
                                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
            }
            Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (libraryTab == 1) {
        if (shownWatched.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CinemaBorder, NeonTokens.ShapeLarge)
                        .testTag("profile_watched_empty"),
                    shape = NeonTokens.ShapeLarge,
                    colors = CardDefaults.cardColors(containerColor = CinemaSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🎞️", fontSize = NeonTokens.TextHero)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = when (watchedKindTab) {
                                2 -> "Henüz izlediğin bir dizi yok"
                                1 -> "Henüz izlediğin bir film yok"
                                else -> "Henüz izlediğin bir film ya da dizi yok"
                            },
                            fontSize = NeonTokens.TextBodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Çarkta çıkan filmi izledikten sonra 'Bu Filmi İzledim' seçeneğine dokun; burada not alıp tekrar izleme işareti koyabilirsin!",
                            fontSize = NeonTokens.TextCaption,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        } else {
            items(shownWatched, key = { it.movieId }) { watched ->
                val isFav = watched.isFavorite || favoriteMovieIds.contains(watched.movieId)
                WatchedMovieCard(
                    watched = watched,
                    isFavorite = isFav,
                    onToggleFavorite = { onToggleFavorite(watched.movieId, watched.title) },
                    onToggleRewatch = { onToggleRewatch(watched.movieId) },
                    onSaveNote = { newNote -> onSaveNote(watched.movieId, newNote) },
                    onRemoveWatched = { onRemoveWatched(watched.movieId) },
                    onShareMovie = { shareTargetMovie = it },
                    onMovieFlexClick = onMovieFlexClick
                )
            }
        }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
            DataSourceAttributionCard()
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    shareTargetMovie?.let { movie ->
        SocialShareDialog(
            movie = movie,
            onOpenStoryCard = { onMovieFlexClick(movie) },
            onDismiss = { shareTargetMovie = null }
        )
    }

    if (showFavoritesListShareDialog && favoriteMoviesList.isNotEmpty()) {
        FavoritesSocialShareDialog(
            favoriteMovies = favoriteMoviesList,
            onDismiss = { showFavoritesListShareDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WatchedMovieCard(
    watched: WatchedMovieEntity,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleRewatch: () -> Unit,
    onSaveNote: (String) -> Unit,
    onRemoveWatched: () -> Unit,
    onShareMovie: (Movie) -> Unit,
    onMovieFlexClick: (Movie) -> Unit
) {
    val fullMovie = remember(watched.movieId) { MovieRepository.getMovieById(watched.movieId) }
    val shareableMovie = remember(watched, fullMovie) {
        fullMovie ?: Movie(
            id = watched.movieId,
            title = watched.title,
            originalTitle = watched.title,
            year = watched.year,
            durationMins = watched.durationMins,
            imdb = watched.imdb,
            moodTag = "watched",
            platforms = emptyList(),
            genre = watched.genre,
            logline = watched.personalNote.ifBlank { "${watched.genre} • ${watched.year}" },
            whyWatch = "Koleksiyonumdan öneri",
            posterPath = watched.posterPath ?: "",
            colorHex = 0xFF8B5CF6
        )
    }
    val formattedDate = remember(watched.watchedAtMillis) {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("tr-TR"))
            .format(Date(watched.watchedAtMillis))
    }

    var isEditingNote by remember(watched.movieId) { mutableStateOf(false) }
    var draftNote by remember(watched.movieId, watched.personalNote) {
        mutableStateOf(watched.personalNote)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(
                width = if (watched.wantToRewatch) 1.5.dp else 1.dp,
                color = if (watched.wantToRewatch) ElectricCyan else CinemaBorder,
                shape = NeonTokens.ShapeLarge
            )
            .testTag("watched_movie_card_${watched.movieId}"),
        shape = NeonTokens.ShapeLarge,
        colors = CardDefaults.cardColors(containerColor = CinemaSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Movie Title & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoviePosterImage(
                    title = watched.title,
                    posterPath = fullMovie?.posterPath,
                    posterUrl = fullMovie?.posterUrl,
                    accentColorHex = fullMovie?.colorHex ?: 0xFF8B5CF6,
                    cornerRadius = 10.dp,
                    showFallbackTitleBadge = false,
                    testTag = "watched_movie_poster_${watched.movieId}",
                    modifier = Modifier
                        .width(48.dp)
                        .height(68.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Text(
                        text = watched.title,
                        fontSize = NeonTokens.TextBodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${watched.year} • ${watched.durationMins} dk • ${watched.genre}",
                        fontSize = NeonTokens.TextCaption,
                        color = TextSecondary
                    )
                    com.example.ui.components.UserRatingStars(
                        rating = watched.userRating,
                        onRate = { com.example.data.repository.WatchedMovieRepository.setRating(watched.movieId, it) },
                        tagPrefix = "watched_rating_${watched.movieId}",
                        starSize = 18.dp,
                        modifier = Modifier.offset(x = (-8).dp)
                    )
                }

                Surface(
                    color = if (watched.wantToRewatch) NeonBrand.Turquoise.copy(alpha = 0.2f) else NeonBrand.Turquoise.copy(alpha = 0.16f),
                    shape = NeonTokens.ShapeSmall
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (watched.wantToRewatch) Icons.Default.Replay else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (watched.wantToRewatch) ElectricCyan else EmeraldGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (watched.wantToRewatch) "Tekrar İzlenecek" else "Çark Dışı",
                            fontSize = NeonTokens.TextLabel,
                            fontWeight = FontWeight.Bold,
                            color = if (watched.wantToRewatch) ElectricCyan else EmeraldGreen,
                            modifier = Modifier.testTag("watched_status_badge_${watched.movieId}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // IMDb + Date + Flex/Delete Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = PopcornGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${watched.imdb}",
                        fontSize = NeonTokens.TextCaption,
                        fontWeight = FontWeight.Bold,
                        color = PopcornGold
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "İzlenme: $formattedDate",
                        fontSize = NeonTokens.TextLabel,
                        color = TextMuted
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .testTag("favorite_toggle_${watched.movieId}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
                            tint = if (isFavorite) NeonPink else TextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Surface(
                        color = PopcornGold.copy(alpha = 0.2f),
                        shape = NeonTokens.ShapeSmall,
                        border = BorderStroke(1.dp, PopcornGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .clip(NeonTokens.ShapeSmall)
                            .clickable { onShareMovie(shareableMovie) }
                            .testTag("watched_share_button_${watched.movieId}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Sosyal medyada paylaş",
                                tint = PopcornGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Paylaş",
                                fontSize = NeonTokens.TextLabel,
                                fontWeight = FontWeight.Bold,
                                color = PopcornGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    if (fullMovie != null) {
                        Surface(
                            color = CinemaTheme.colors.selectedChipFill,
                            shape = NeonTokens.ShapeSmall,
                            modifier = Modifier
                                .clip(NeonTokens.ShapeSmall)
                                .clickable { onMovieFlexClick(fullMovie) }
                                .testTag("watched_flex_button_${watched.movieId}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Flex",
                                    fontSize = NeonTokens.TextLabel,
                                    fontWeight = FontWeight.Bold,
                                    color = PopcornGold
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onRemoveWatched,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .testTag("remove_watched_button_${watched.movieId}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "İzlenenlerden çıkar",
                            tint = VetoRed,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // Saved Personal Note Preview
            if (watched.personalNote.isNotBlank() && !isEditingNote) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CinemaTheme.colors.calloutSurface, NeonTokens.ShapeMedium)
                        .border(1.dp, NeonPurple.copy(alpha = 0.45f), NeonTokens.ShapeMedium)
                        .padding(12.dp)
                        .testTag("movie_note_box_${watched.movieId}")
                ) {
                    Column {
                        Text(
                            text = "📝 Kişisel Notun",
                            fontSize = NeonTokens.TextMicro,
                            fontWeight = FontWeight.Bold,
                            color = PopcornGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = watched.personalNote,
                            fontSize = NeonTokens.TextBody,
                            color = TextPrimary,
                            lineHeight = 18.sp,
                            modifier = Modifier.testTag("movie_note_text_${watched.movieId}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Personalization Actions: [Tekrar İzle] & [Not Al / Düzenle]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = if (watched.wantToRewatch) NeonBrand.Turquoise.copy(alpha = 0.2f) else CinemaSurfaceVariant,
                    shape = NeonTokens.ShapeMedium,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (watched.wantToRewatch) ElectricCyan else CinemaBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(NeonTokens.ShapeMedium)
                        .clickable { onToggleRewatch() }
                        .testTag("rewatch_toggle_${watched.movieId}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = "Tekrar izle",
                            tint = if (watched.wantToRewatch) ElectricCyan else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (watched.wantToRewatch) "Çarka Açık 🔁" else "Tekrar İzle",
                            fontSize = NeonTokens.TextCaption,
                            fontWeight = if (watched.wantToRewatch) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (watched.wantToRewatch) ElectricCyan else TextPrimary,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    color = if (isEditingNote || watched.personalNote.isNotBlank()) NeonBrand.FuchsiaGlow.copy(alpha = 0.2f) else CinemaSurfaceVariant,
                    shape = NeonTokens.ShapeMedium,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isEditingNote || watched.personalNote.isNotBlank()) PopcornGold else CinemaBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(NeonTokens.ShapeMedium)
                        .clickable {
                            draftNote = watched.personalNote
                            isEditingNote = !isEditingNote
                        }
                        .testTag("note_button_${watched.movieId}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Not al",
                            tint = if (isEditingNote || watched.personalNote.isNotBlank()) PopcornGold else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (watched.personalNote.isBlank()) "Not Al" else "Notu Düzenle",
                            fontSize = NeonTokens.TextCaption,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isEditingNote || watched.personalNote.isNotBlank()) PopcornGold else TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Expandable Inline Note Editor
            AnimatedVisibility(
                visible = isEditingNote,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .background(CinemaTheme.colors.calloutSurface, NeonTokens.ShapeMedium)
                        .border(1.dp, PopcornGold.copy(alpha = 0.5f), NeonTokens.ShapeMedium)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Film Deneyimini Kişiselleştir",
                        fontSize = NeonTokens.TextCaption,
                        fontWeight = FontWeight.Bold,
                        color = PopcornGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = draftNote,
                        onValueChange = { if (it.length <= 200) draftNote = it },
                        placeholder = {
                            Text(
                                text = "Nasıl buldun? Kiminle izledin, aklında ne kaldı?",
                                fontSize = NeonTokens.TextCaption,
                                color = TextMuted
                            )
                        },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PopcornGold,
                            unfocusedBorderColor = CinemaBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = PopcornGold
                        ),
                        shape = NeonTokens.ShapeMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_input_${watched.movieId}")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick 1-tap reaction chips
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickNoteChips.forEach { tag ->
                            Surface(
                                color = CinemaSurfaceVariant,
                                shape = NeonTokens.ShapeSmall,
                                border = androidx.compose.foundation.BorderStroke(1.dp, CinemaBorder),
                                modifier = Modifier
                                    .clip(NeonTokens.ShapeSmall)
                                    .clickable {
                                        val updated = if (draftNote.isBlank()) tag else "$draftNote • $tag"
                                        if (updated.length <= 200) {
                                            draftNote = updated
                                        }
                                    }
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = NeonTokens.TextLabel,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                draftNote = watched.personalNote
                                isEditingNote = false
                            },
                            shape = NeonTokens.ShapeSmall,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(
                                text = "İptal",
                                fontSize = NeonTokens.TextCaption,
                                color = TextSecondary
                            )
                        }

                        Button(
                            onClick = {
                                onSaveNote(draftNote)
                                isEditingNote = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PopcornGold),
                            shape = NeonTokens.ShapeSmall,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_note_button_${watched.movieId}")
                        ) {
                            Text(
                                text = "Kaydet",
                                fontSize = NeonTokens.TextCaption,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CinemaSurfaceVariant.copy(alpha = 0.7f),
        shape = NeonTokens.ShapeMedium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = NeonTokens.TextBodyLarge,
                fontWeight = FontWeight.Black,
                color = accent,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = NeonTokens.TextLabel,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}


private val LibraryTabLabels = listOf(
    "izlenecekler" to "İzlenecekler",
    "izlediklerim" to "İzlediklerim",
    "favoriler" to "Favoriler",
    "kararlar" to "Kararlar",
    "istatistik" to "İstatistik"
)

/** Sinema Günlüğüm sekme çubuğu (yatay kaydırılabilir hap çipler). */
@Composable
private fun LibraryTabs(selected: Int, onSelect: (Int) -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().testTag("library_tabs")
    ) {
        items(LibraryTabLabels.size) { i ->
            com.example.ui.components.NoirChip(
                label = LibraryTabLabels[i].second,
                selected = selected == i,
                onClick = { onSelect(i) },
                modifier = Modifier.testTag("library_tab_${LibraryTabLabels[i].first}")
            )
        }
    }
}
