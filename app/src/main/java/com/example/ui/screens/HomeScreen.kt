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
import androidx.compose.ui.draw.rotate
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
import com.example.ui.theme.NeonBrand
import com.example.ui.theme.NeonTokens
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
    onOpenPopular: () -> Unit = {},
    selectedGenres: Set<String> = emptySet(),
    selectedPlatforms: Set<String> = emptySet(),
    quickPoolSize: () -> Int = { 0 },
    onToggleGenre: (String) -> Unit = {},
    onTogglePlatform: (String) -> Unit = {},
    onQuickSpin: () -> Unit = {},
    onSavedDecisionClick: (Movie) -> Unit = {}
) {
    val colors = CinemaTheme.colors
    val totalMinutesSaved = savedDecisions.sumOf { it.minutesSaved }
    var shareTarget by remember { mutableStateOf<Movie?>(null) }
    var detailMovie by remember { mutableStateOf<Movie?>(null) }
    var showSearch by remember { mutableStateOf(false) }
    var showQuickFilter by remember { mutableStateOf(false) }
    if (showQuickFilter) {
        com.example.ui.components.QuickFilterSheet(
            contentKind = contentKindFilter,
            selectedGenres = selectedGenres,
            selectedPlatforms = selectedPlatforms,
            poolSize = remember(contentKindFilter, selectedGenres, selectedPlatforms) { quickPoolSize() },
            onContentKindChange = onContentKindChange,
            onToggleGenre = onToggleGenre,
            onTogglePlatform = onTogglePlatform,
            onSpin = { showQuickFilter = false; onQuickSpin() },
            onMoreFilters = { showQuickFilter = false; onSoloClick() },
            onDismiss = { showQuickFilter = false }
        )
    }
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
            onToggleWatchLater = { onToggleWatchLater(movie) },
            onOpenMovie = { detailMovie = it }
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
                                    fontSize = NeonTokens.TextMicro,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.background
                                )
                            }
                        }
                    } else null
                )
            }
        }

        // ── 2. Karşılama: "Bu gece ne izlesek?" + slogan ─────────────
        item {
            Column(modifier = Modifier.padding(horizontal = NeonTokens.ScreenPadding)) {
                Spacer(Modifier.height(18.dp))
                Text(text = greeting, fontSize = NeonTokens.TextBody, fontWeight = FontWeight.SemiBold, color = colors.textMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = androidx.compose.ui.text.buildAnnotatedString {
                        append("$timeWord ")
                        pushStyle(androidx.compose.ui.text.SpanStyle(color = colors.marqueeGold))
                        append("ne izlesek?")
                        pop()
                    },
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = NeonTokens.TextHero, lineHeight = 40.sp, letterSpacing = (-1.2).sp),
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = NeonTokens.SLOGAN,
                    fontSize = NeonTokens.TextBody,
                    color = colors.textSecondary,
                    modifier = Modifier.testTag("home_slogan")
                )
                Spacer(Modifier.height(16.dp))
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

        // ── 3. Büyük karar çarkı alanı (uygulamanın imzası) ──────────
        item {
            val cardShape = NeonTokens.ShapeSheet
            Box(
                modifier = Modifier
                    .padding(horizontal = NeonTokens.ScreenPadding)
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(cardShape)
                    .background(Brush.linearGradient(listOf(NeonBrand.DeepBordo, NeonBrand.Noir, NeonBrand.Petrol)))
                    .border(1.dp, Brush.linearGradient(listOf(NeonBrand.FuchsiaGlow.copy(alpha = 0.55f), colors.border, NeonBrand.Turquoise.copy(alpha = 0.35f))), cardShape)
                    .clickable { onSoloClick() }
                    .testTag("solo_mode_button")
            ) {
                NoirMiniWheel(
                    modifier = Modifier
                        .size(236.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 62.dp)
                )
                Column(
                    modifier = Modifier
                        .padding(22.dp)
                        .width(190.dp)
                ) {
                    Text(text = "KARAR ÇARKI", fontSize = NeonTokens.TextLabel, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = colors.marqueeGold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Seçimi çarka bırak",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = NeonTokens.TextTitleLarge, lineHeight = 28.sp),
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$poolCount yapım hazır",
                        fontSize = NeonTokens.TextBody,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                NoirPrimaryButton(
                    text = "Çevir",
                    icon = Icons.Default.Refresh,
                    onClick = { showQuickFilter = true },
                    height = 52.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(22.dp)
                        .width(156.dp)
                        .testTag("home_spin_filters_button")
                )
            }
            Spacer(Modifier.height(NeonTokens.SectionGap))
        }

        // ── 4. Sana Özel ─────────────────────────────────────────────
        if (personalPicks.isNotEmpty()) {
            item {
                com.example.ui.components.PersonalPicksStrip(
                    picks = personalPicks,
                    onMovieClick = { movie -> detailMovie = movie }
                )
                Spacer(Modifier.height(NeonTokens.SectionGap))
            }
        }

        // ── 5. Film Kaydırmaca + Keşfet ──────────────────────────────
        item {
            Column(modifier = Modifier.padding(horizontal = NeonTokens.ScreenPadding)) {
                DuelPromoCard(
                    posters = (dailyNewReleases.take(2).takeIf { it.size == 2 } ?: personalPicks.take(2)),
                    onClick = onCompareClick
                )
                Spacer(Modifier.height(NeonTokens.SectionGap))
                NoirSectionHeader(title = "Keşfet")
                Spacer(Modifier.height(12.dp))
                val smartById = smartWheelLists.associateBy { it.id }
                val popularMovies = com.example.data.repository.SmartWheelLists.POPULAR_MOVIES
                val popularSeries = com.example.data.repository.SmartWheelLists.POPULAR_SERIES
                val worst = com.example.data.repository.SmartWheelLists.WORST
                val tiles = listOf(
                    ExploreTile(Icons.Default.SentimentDissatisfied, "Bunu Niye İzledim?", "En düşük puanlılar çarkı", "home_worst_wheel_card") { onSpinSmartList(worst) },
                    ExploreTile(Icons.Default.LocalFireDepartment, "Popüler filmler çarkı", "${smartById[popularMovies]?.movies?.size ?: 12} dilim", "home_smart_wheel_$popularMovies") { onSpinSmartList(popularMovies) },
                    ExploreTile(Icons.Default.Tv, "Popüler diziler çarkı", "Bu haftanın dizileri", "home_smart_wheel_$popularSeries") { onSpinSmartList(popularSeries) },
                    ExploreTile(Icons.AutoMirrored.Filled.FormatListBulleted, "Özel çarklarım", "$customWheelListsCount liste", "custom_lists_mode_button", onCustomListsClick),
                    ExploreTile(Icons.Default.AutoGraph, "Seçim istatistiklerin", "${savedDecisions.size} seçim · $totalMinutesSaved dk · $favoriteCount favori", "home_stats_entry_card", onStatsClick)
                )
                tiles.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(NeonTokens.ItemGap), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { tile -> ExploreTileCard(tile, Modifier.weight(1f)) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(NeonTokens.ItemGap))
                }
                Spacer(Modifier.height(NeonTokens.SectionGap - NeonTokens.ItemGap))
            }
        }

        // ── 6. Popüler'den seçmeler (3D coverflow) ──────────────────
        if (dailyNewReleases.isNotEmpty()) {
            item {
                NewReleasesBannerStrip(
                    movies = dailyNewReleases.take(8),
                    lastUpdatedDate = dailyFeedDateLabel,
                    onRefreshClick = onRefreshNewReleases,
                    onMovieClick = { movie -> detailMovie = movie },
                    title = "Popüler'den seçmeler",
                    onSeeAll = onOpenPopular
                )
                Spacer(Modifier.height(NeonTokens.SectionGap))
            }
        }

        // ── 7. İzlenecekler + son kararlar ───────────────────────────
        val watchLaterMovies = watchLaterIds.mapNotNull { MovieRepository.getMovieById(it) }
        if (watchLaterMovies.isNotEmpty()) {
            item {
                com.example.ui.components.PosterRail(
                    title = "İzleneceklerin",
                    movies = watchLaterMovies,
                    itemTagPrefix = "home_watch_later_",
                    cardWidth = NeonTokens.PosterSmall + 8.dp,
                    onMovieClick = { movie -> detailMovie = movie },
                    seeAllLabel = "Tümü",
                    onSeeAll = onProfileClick,
                    modifier = Modifier.testTag("home_watch_later_rail")
                )
                Spacer(Modifier.height(NeonTokens.SectionGap))
            }
        }

        item {
            NoirSectionHeader(
                title = "Son kararların",
                modifier = Modifier.padding(horizontal = NeonTokens.ScreenPadding)
            ) {
                Text(
                    text = "Tümü",
                    fontSize = NeonTokens.TextBody,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.marqueeGold,
                    modifier = Modifier
                        .clip(NeonTokens.ShapeSmall)
                        .clickable { onHistoryClick() }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("home_open_history_button")
                )
            }
            Spacer(Modifier.height(10.dp))
            if (savedDecisions.isEmpty()) {
                Text(
                    text = "Henüz bir seçim yok. İlk çevirişinden sonra burada görünür.",
                    fontSize = NeonTokens.TextBody,
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = NeonTokens.ScreenPadding)
                )
            }
        }

        items(savedDecisions.take(3), key = { it.id }) { decision ->
            val rowShape = NeonTokens.ShapeLarge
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
                        fontSize = NeonTokens.TextBodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${decision.dateText.replace(" • ", " · ")} · ${decision.mode} · +${decision.minutesSaved} dk",
                        fontSize = NeonTokens.TextCaption,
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

private class ExploreTile(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val tag: String,
    val onClick: () -> Unit
)

/** Keşfet ızgarası kutusu: ikon + başlık + kısa alt satır. */
@Composable
private fun ExploreTileCard(tile: ExploreTile, modifier: Modifier) {
    val colors = CinemaTheme.colors
    val shape = NeonTokens.ShapeLarge
    Column(
        modifier = modifier
            .height(112.dp)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .clickable { tile.onClick() }
            .semantics(mergeDescendants = true) {}
            .padding(14.dp)
            .testTag(tile.tag)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(NeonBrand.DeepBordo, NeonTokens.ShapeSmall),
            contentAlignment = Alignment.Center
        ) {
            Icon(tile.icon, contentDescription = null, tint = colors.marqueeGold, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.weight(1f))
        Text(text = tile.title, fontSize = NeonTokens.TextBody, fontWeight = FontWeight.Bold, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(text = tile.subtitle, fontSize = NeonTokens.TextLabel, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Film Kaydırmaca tanıtım kartı: iki eğik afiş + neon VS, tek dokunuşla düello. */
@Composable
private fun DuelPromoCard(posters: List<Movie>, onClick: () -> Unit) {
    val colors = CinemaTheme.colors
    val shape = NeonTokens.ShapeSheet
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(NeonBrand.Petrol.copy(alpha = 0.55f), NeonBrand.Card, NeonBrand.DeepBordo)))
            .border(1.dp, Brush.horizontalGradient(listOf(NeonBrand.Turquoise.copy(alpha = 0.6f), NeonBrand.FuchsiaGlow.copy(alpha = 0.6f))), shape)
            .clickable { onClick() }
            .semantics(mergeDescendants = true) {}
            .testTag("compare_mode_button")
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart).padding(start = 20.dp).width(170.dp)) {
            Text("FİLM KAYDIRMACA", fontSize = NeonTokens.TextLabel, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = NeonBrand.Turquoise)
            Spacer(Modifier.height(6.dp))
            Text("İki film, tek kazanan", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text("Kaydır, seç, şampiyonu paylaş.", fontSize = NeonTokens.TextCaption, color = colors.textSecondary)
        }
        if (posters.size == 2) {
            Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 18.dp).width(150.dp).height(150.dp)) {
                posters.forEachIndexed { i, movie ->
                    MoviePosterImage(
                        title = movie.title,
                        posterPath = movie.posterPath,
                        posterUrl = movie.posterUrl,
                        genre = movie.genre,
                        year = movie.year,
                        cornerRadius = 12.dp,
                        showFallbackTitleBadge = false,
                        modifier = Modifier
                            .align(if (i == 0) Alignment.CenterStart else Alignment.CenterEnd)
                            .size(width = 80.dp, height = 120.dp)
                            .rotate(if (i == 0) -7f else 7f)
                            .border(1.5.dp, if (i == 0) NeonBrand.Turquoise else NeonBrand.FuchsiaGlow, NeonTokens.ShapeMedium)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(40.dp)
                        .background(NeonBrand.Noir, CircleShape)
                        .border(2.dp, NeonBrand.FuchsiaGlow, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("VS", fontSize = NeonTokens.TextBody, fontWeight = FontWeight.Black, color = colors.textPrimary)
                }
            }
        }
    }
}

private fun Modifier.rotate(deg: Float) = this.then(Modifier.rotate(deg))
