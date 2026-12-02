package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ContentKindFilter
import com.example.data.model.Movie
import com.example.data.repository.MovieRepository
import com.example.data.repository.SavedDecision
import com.example.ui.components.MovieDetailSheet
import com.example.ui.components.MoviePosterImage
import com.example.ui.components.MovieSearchDialog
import com.example.ui.components.NewReleasesBannerStrip
import com.example.ui.components.NoirChip
import com.example.ui.components.NoirIconButton
import com.example.ui.components.NoirMiniWheel
import com.example.ui.components.NoirPrimaryButton
import com.example.ui.components.NoirSectionHeader
import com.example.ui.components.SocialShareDialog
import com.example.ui.theme.CinemaTheme
import java.util.Calendar

/** Saate ve güne göre sakin bir karşılama: "Cuma akşamı", "Pazar sabahı"… */
internal fun homeGreeting(calendar: Calendar = Calendar.getInstance()): Pair<String, String> {
    val days = listOf("Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi")
    val day = days[(calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
    return when (calendar.get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "$day sabahı" to "Bugün"
        in 12..16 -> "$day öğleden sonra" to "Bugün"
        in 17..23 -> "$day akşamı" to "Bu akşam"
        else -> "$day gecesi" to "Bu gece"
    }
}

@Composable
fun HomeScreen(
    savedDecisions: List<SavedDecision>,
    watchedCount: Int = 0,
    favoriteCount: Int = 0,
    customWheelListsCount: Int = 3,
    isDarkTheme: Boolean = true,
    dailyNewReleases: List<Movie> = MovieRepository.dailyUpdatedMovies.value,
    dailyFeedDateLabel: String = MovieRepository.dailyFeedLastUpdated.value,
    contentKindFilter: ContentKindFilter = ContentKindFilter.BOTH,
    onContentKindChange: (ContentKindFilter) -> Unit = {},
    onRefreshNewReleases: () -> Unit = {},
    onNewReleaseMovieClick: (Movie) -> Unit = {},
    watchLaterIds: List<String> = emptyList(),
    onToggleWatchLater: (Movie) -> Unit = {},
    onToggleTheme: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    personalPicks: List<Movie> = emptyList(),
    smartWheelLists: List<com.example.data.model.CustomWheelList> = emptyList(),
    onSpinSmartList: (String) -> Unit = {},
    onSoloClick: () -> Unit,
    onCompareClick: () -> Unit = {},
    onCustomListsClick: () -> Unit = {},
    onHistoryClick: () -> Unit,
    onProfileClick: () -> Unit = {},
    onStatsClick: () -> Unit = {},
    onSavedDecisionClick: (Movie) -> Unit = {}
) {
    val colors = CinemaTheme.colors
    val totalMinutesSaved = savedDecisions.sumOf { it.minutesSaved }
    var shareTarget by remember { mutableStateOf<Movie?>(null) }
    var detailMovie by remember { mutableStateOf<Movie?>(null) }
    var showSearch by remember { mutableStateOf(false) }
    val (greeting, timeWord) = remember { homeGreeting() }
    val poolCount = remember(contentKindFilter) {
        MovieRepository.allMovies.count { contentKindFilter.accepts(it) }
    }

    if (showSearch) {
        MovieSearchDialog(
            movies = MovieRepository.allMovies,
            onMovieClick = { movie -> detailMovie = movie },
            onDismiss = { showSearch = false }
        )
    }
    detailMovie?.let { movie ->
        MovieDetailSheet(
            movie = movie,
            onDismiss = { detailMovie = null },
            onAddToWheel = {
                detailMovie = null
                onNewReleaseMovieClick(movie)
            },
            isInWatchLater = watchLaterIds.contains(movie.id),
            onToggleWatchLater = { onToggleWatchLater(movie) }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list")
    ) {
        // ── Üst çubuk ───────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 14.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .semantics(mergeDescendants = true) { contentDescription = "Ne İzlesek? logosu" }
                        .testTag("home_brand_logo")
                ) {
                    // Marka alanı: neon logo simgesi + "NE İZLESEK?" (küçük boyutta okunaklı olsun diye
                    // kelime logosu metinle çizilir; görsel yatay varyant: R.drawable.brand_logo_horizontal)
                    Image(
                        painter = painterResource(R.drawable.brand_mark),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.height(34.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = androidx.compose.ui.text.buildAnnotatedString {
                            append("NE ")
                            pushStyle(androidx.compose.ui.text.SpanStyle(color = colors.marqueeGold))
                            append("İZLESEK?")
                            pop()
                        },
                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 0.5.sp),
                        fontWeight = FontWeight.Black,
                        color = colors.textPrimary
                    )
                }
                NoirIconButton(
                    icon = Icons.Default.Search,
                    contentDescription = "Film ara",
                    onClick = { showSearch = true },
                    modifier = Modifier.testTag("home_search_button")
                )
                NoirIconButton(
                    icon = Icons.Default.Settings,
                    contentDescription = "Ayarlar",
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("home_settings_button")
                )
                NoirIconButton(
                    icon = Icons.Default.Person,
                    contentDescription = "Profilim ve İzlediklerim",
                    onClick = onProfileClick,
                    modifier = Modifier.testTag("profile_icon_button"),
                    badge = if (watchedCount > 0) {
                        {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp, end = 2.dp)
                                    .size(18.dp)
                                    .background(colors.marqueeGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (watchedCount > 99) "99" else "$watchedCount",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.background
                                )
                            }
                        }
                    } else null
                )
            }
        }

        // ── Karşılama ───────────────────────────────────────────────
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(22.dp))
                Text(
                    text = greeting,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textMuted
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = timeWord,
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 42.sp, lineHeight = 44.sp, letterSpacing = (-1.4).sp),
                    color = colors.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = "ne izlesek?",
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 42.sp, lineHeight = 44.sp, letterSpacing = (-1.4).sp),
                    color = colors.marqueeGold,
                    modifier = Modifier.offset(y = (-2).dp)
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ContentKindFilter.BOTH to "Tümü", ContentKindFilter.MOVIES to "Film", ContentKindFilter.SERIES to "Dizi")
                        .forEach { (kind, label) ->
                            NoirChip(
                                label = label,
                                selected = contentKindFilter == kind,
                                onClick = { onContentKindChange(kind) },
                                modifier = Modifier.testTag("home_kind_chip_${kind.id}")
                            )
                        }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        // ── Karar çarkı kartı (birincil eylem) ─────────────────────
        item {
            val cardShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(208.dp)
                    .clip(cardShape)
                    .background(Brush.linearGradient(listOf(colors.heroGradientStart, colors.heroGradientEnd)))
                    .border(1.dp, colors.border, cardShape)
                    .clickable { onSoloClick() }
                    .testTag("solo_mode_button")
            ) {
                NoirMiniWheel(
                    modifier = Modifier
                        .size(262.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 112.dp)
                )
                Column(
                    modifier = Modifier
                        .padding(22.dp)
                        .width(196.dp)
                ) {
                    Text(
                        text = "Karar çarkı",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.marqueeGold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Seçimi çarka bırak",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp, lineHeight = 26.sp),
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$poolCount yapım hazır",
                        fontSize = 13.5.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                NoirPrimaryButton(
                    text = "Çevir",
                    icon = Icons.Default.Refresh,
                    onClick = onSoloClick,
                    height = 50.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(22.dp)
                        .width(150.dp)
                        .testTag("home_spin_filters_button")
                )
            }
            Spacer(Modifier.height(28.dp))
        }

        // ── Yeni çıkanlar ──────────────────────────────────────────
        if (dailyNewReleases.isNotEmpty()) {
            item {
                NewReleasesBannerStrip(
                    movies = dailyNewReleases,
                    lastUpdatedDate = dailyFeedDateLabel,
                    onRefreshClick = onRefreshNewReleases,
                    // Afişe dokununca önce film kartı açılır; çarka geçiş karttaki "Çarkta Aç" ile
                    onMovieClick = { movie -> detailMovie = movie }
                )
                Spacer(Modifier.height(28.dp))
            }
        }

        // ── Sana Özel (zevk profiline göre) ────────────────────────
        if (personalPicks.isNotEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    com.example.ui.components.PersonalPicksStrip(
                        picks = personalPicks,
                        onMovieClick = { movie -> detailMovie = movie }
                    )
                }
                Spacer(Modifier.height(28.dp))
            }
        }

        // ── Diğer karar yolları ────────────────────────────────────
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                NoirSectionHeader(title = "Başka yollar")
                Spacer(Modifier.height(12.dp))
                val groupShape = RoundedCornerShape(22.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(groupShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, groupShape)
                ) {
                    HomeRouteRow(
                        icon = Icons.Default.CompareArrows,
                        title = "VS Düello",
                        subtitle = "İki film yan yana, kazananı sen seç",
                        onClick = onCompareClick,
                        tag = "compare_mode_button"
                    )
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(start = 70.dp))
                    // Hazır çarklar (haftalık katalogdan otomatik): dokununca o çark çevrilir
                    val smartById = smartWheelLists.associateBy { it.id }
                    val popularMovies = com.example.data.repository.SmartWheelLists.POPULAR_MOVIES
                    val popularSeries = com.example.data.repository.SmartWheelLists.POPULAR_SERIES
                    val worst = com.example.data.repository.SmartWheelLists.WORST
                    HomeRouteRow(
                        icon = Icons.Default.LocalFireDepartment,
                        title = "Popüler filmler çarkı",
                        subtitle = "Türkiye'de bu hafta en çok izlenenler · ${smartById[popularMovies]?.movies?.size ?: 12} dilim",
                        onClick = { onSpinSmartList(popularMovies) },
                        tag = "home_smart_wheel_$popularMovies"
                    )
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(start = 70.dp))
                    HomeRouteRow(
                        icon = Icons.Default.Tv,
                        title = "Popüler diziler çarkı",
                        subtitle = "Türkiye'de bu hafta en çok izlenen diziler",
                        onClick = { onSpinSmartList(popularSeries) },
                        tag = "home_smart_wheel_$popularSeries"
                    )
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(start = 70.dp))
                    HomeRouteRow(
                        icon = Icons.Default.SentimentDissatisfied,
                        title = "Bunu Niye İzledim?",
                        subtitle = "Çok izlenen, en düşük puanlı filmler",
                        onClick = { onSpinSmartList(worst) },
                        tag = "home_worst_wheel_card"
                    )
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(start = 70.dp))
                    HomeRouteRow(
                        icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                        title = "Özel çark listeleri",
                        subtitle = "$customWheelListsCount liste · Kendi çarkını kur",
                        onClick = onCustomListsClick,
                        tag = "custom_lists_mode_button"
                    )
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(start = 70.dp))
                    HomeRouteRow(
                        icon = Icons.Default.AutoGraph,
                        title = "Seçim istatistiklerin",
                        subtitle = "${savedDecisions.size} seçim · $totalMinutesSaved dk kazandın · $favoriteCount favori",
                        onClick = onStatsClick,
                        tag = "home_stats_entry_card"
                    )
                }
                Spacer(Modifier.height(28.dp))
            }
        }

        // ── Geçmişte ne seçtik? ────────────────────────────────────
        item {
            NoirSectionHeader(
                title = "Geçmişte ne seçtik?",
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Tümü",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onHistoryClick() }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("home_open_history_button")
                )
            }
            Spacer(Modifier.height(10.dp))
            if (savedDecisions.isEmpty()) {
                Text(
                    text = "Henüz bir seçim yok. İlk çevirişinden sonra burada görünür.",
                    fontSize = 13.5.sp,
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        items(savedDecisions.take(5), key = { it.id }) { decision ->
            val rowShape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .clip(rowShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, rowShape)
                    .clickable { onSavedDecisionClick(decision.movie) }
                    .padding(10.dp)
                    .testTag("home_saved_decision_${decision.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoviePosterImage(
                    title = decision.movie.title,
                    posterPath = decision.movie.posterPath,
                    posterUrl = decision.movie.posterUrl,
                    accentColorHex = decision.movie.colorHex,
                    genre = decision.movie.genre,
                    year = decision.movie.year,
                    cornerRadius = 10.dp,
                    showFallbackTitleBadge = false,
                    modifier = Modifier.size(width = 44.dp, height = 62.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = decision.movie.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${decision.dateText.replace(" • ", " · ")} · ${decision.mode} · +${decision.minutesSaved} dk",
                        fontSize = 12.5.sp,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                NoirIconButton(
                    icon = Icons.Default.Share,
                    contentDescription = "Seçilen filmi posterle paylaş",
                    onClick = { shareTarget = decision.movie },
                    tint = colors.textSecondary,
                    modifier = Modifier.testTag("home_decision_share_${decision.id}")
                )
            }
        }

        item { Spacer(Modifier.height(28.dp)) }
    }

    shareTarget?.let { movie ->
        SocialShareDialog(
            movie = movie,
            onOpenStoryCard = { onSavedDecisionClick(movie) },
            onDismiss = { shareTarget = null }
        )
    }
}

@Composable
private fun HomeRouteRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    val colors = CinemaTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(colors.surfaceVariant, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colors.marqueeGold, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.5.sp,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(22.dp)
        )
    }
}
