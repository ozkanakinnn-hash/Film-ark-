package com.example.ui.screens

import com.example.ui.components.NoirGoldTag
import com.example.ui.components.NoirIconButton
import com.example.ui.components.NoirPrimaryButton
import com.example.ui.components.NoirSecondaryButton
import com.example.ui.components.NoirSectionHeader
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.text.style.TextOverflow
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioLanguageOption
import com.example.data.model.CustomWheelList
import com.example.data.model.Movie
import com.example.data.model.kindNoun
import com.example.data.model.contentNoun
import com.example.data.audio.rememberWheelFeedbackCoordinator
import com.example.data.repository.MovieRepository
import com.example.data.sensor.rememberAccelerometerShakeEffect
import com.example.ui.components.MoviePosterImage
import com.example.ui.components.SimilarMoviesSection
import com.example.ui.components.SocialShareDialog
import com.example.ui.components.WheelCanvas
import com.example.ui.components.WheelRevealAnimationBanner
import com.example.ui.components.isHorrorMovie
import com.example.ui.components.resolveGenreRevealStyle
import com.example.ui.components.GenreRevealOverlay
import com.example.ui.components.TrailerButton
import com.example.ui.theme.pressScale
import com.example.ui.theme.rememberPressSource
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
import com.example.ui.theme.WheelThemeManager
import com.example.ui.viewmodel.SpinEvent
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WheelScreen(
    movies: List<Movie>,
    spinEvent: SpinEvent?,
    isSpinning: Boolean,
    selectedMovie: Movie?,
    isVetoedOnce: Boolean,
    isDecisionLocked: Boolean,
    activeCustomList: CustomWheelList? = null,
    selectedGenres: Set<String> = emptySet(),
    selectedPlatforms: Set<String> = emptySet(),
    selectedAudioOptions: Set<String> = emptySet(),
    minYear: Int = 1970,
    maxYear: Int = 2026,
    minRating: Double = 0.0,
    watchedMovieIds: Set<String> = emptySet(),
    excludedWheelMovieIds: Set<String> = watchedMovieIds,
    favoriteMovieIds: Set<String> = emptySet(),
    poolTotal: Int = movies.size,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {},
    onWheelMinRatingChange: (Double) -> Unit = {},
    onToggleFavorite: (Movie) -> Unit = {},
    onOpenCustomLists: () -> Unit = {},
    onSpinClick: () -> Unit,
    onSpinCompleted: (Long) -> Unit,
    onVetoClick: () -> Unit,
    onMarkAsWatched: (Movie) -> Unit = {},
    onAddToWatchLater: (Movie) -> Unit = {},
    onSelectAlternative: (Movie) -> Unit = {},
    onOpenStoryModal: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val view = LocalView.current
    var revealMovie by remember { mutableStateOf<Movie?>(null) }
    var lastRevealMovie by remember { mutableStateOf<Movie?>(null) }
    BackHandler(enabled = revealMovie != null) { revealMovie = null }
    val reduceMotion = com.example.data.local.LocalReduceMotion.current
    // Veto mührü animasyonu oynarken gösterilen film; bitince veto uygulanır
    var vetoStampMovie by remember { mutableStateOf<Movie?>(null) }
    var showDirectShareSheet by remember { mutableStateOf(false) }
    val shareContext = androidx.compose.ui.platform.LocalContext.current
    var isShakeEnabled by remember { mutableStateOf(true) }
    var isHapticEnabled by remember { mutableStateOf(true) }
    var isSoundEnabled by remember { mutableStateOf(true) }
    var rawShakeIntensity by remember { mutableFloatStateOf(0f) }

    val wheelRotation = remember { Animatable(0f) }
    val needleAngle = remember { Animatable(0f) }
    val feedbackCoordinator = rememberWheelFeedbackCoordinator(
        hapticEnabled = isHapticEnabled,
        soundEnabled = isSoundEnabled
    )

    val hasAccelerometer = rememberAccelerometerShakeEffect(
        enabled = isShakeEnabled && movies.isNotEmpty() && !showDirectShareSheet,
        isSpinning = isSpinning,
        onShakeIntensityChange = { intensity ->
            rawShakeIntensity = intensity
        },
        onShakeTriggered = {
            if (!isSpinning && movies.isNotEmpty()) {
                if (isHapticEnabled) {
                    runCatching {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    }
                }
                onSpinClick()
            }
        }
    )

    LaunchedEffect(rawShakeIntensity) {
        if (rawShakeIntensity > 0f) {
            delay(360L)
            rawShakeIntensity = 0f
        }
    }

    val animatedShakeIntensity by animateFloatAsState(
        targetValue = if (isSpinning) 1f else rawShakeIntensity,
        animationSpec = tween(durationMillis = 180),
        label = "shake_intensity_meter"
    )

    LaunchedEffect(spinEvent?.id) {
        val event = spinEvent ?: return@LaunchedEffect
        val current = ((wheelRotation.value % 360f) + 360f) % 360f
        wheelRotation.snapTo(current)

        feedbackCoordinator.onSpinStart()

        val sliceStepAngle = (360f / movies.size.coerceAtLeast(1)).coerceIn(18f, 45f)
        val totalDelta = kotlin.math.abs(event.targetAngle - current).coerceAtLeast(1f)
        var lastTickAngle = current
        var needleJob: Job? = null

        wheelRotation.animateTo(
            targetValue = event.targetAngle,
            animationSpec = tween(
                durationMillis = if (reduceMotion) 1600 else 4400,
                easing = CubicBezierEasing(0.12f, 0.8f, 0.2f, 1.0f)
            )
        ) {
            if (kotlin.math.abs(this.value - lastTickAngle) >= sliceStepAngle) {
                val spinProgress = (kotlin.math.abs(this.value - current) / totalDelta).coerceIn(0f, 1f)
                feedbackCoordinator.onSliceCrossing(spinProgress)
                if (isHapticEnabled) {
                    runCatching {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    }
                }
                lastTickAngle = this.value
                needleJob?.cancel()
                needleJob = launch {
                    needleAngle.snapTo(-16f)
                    needleAngle.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 800f))
                }
            }
        }

        val isHorrorWinner = event.winner.isHorrorMovie()
        feedbackCoordinator.onWheelStop(isHorror = isHorrorWinner)
        if (isHapticEnabled) {
            runCatching {
                view.performHapticFeedback(
                    if (isHorrorWinner) HapticFeedbackConstants.LONG_PRESS
                    else HapticFeedbackConstants.KEYBOARD_TAP
                )
            }
        }
        onSpinCompleted(event.id)
        lastRevealMovie = event.winner
        // Sonuç ekranı her zaman açılır (animasyonları azalt açıksa animasyonsuz); seçim yapılana kadar kalır
        revealMovie = event.winner
    }

    val showResult = selectedMovie != null && !isSpinning
    val isWorstWheel = activeCustomList?.id == com.example.data.repository.SmartWheelLists.WORST
    val wheelTheme = WheelThemeManager.current
    val wheelListState = androidx.compose.foundation.lazy.rememberLazyListState()
    // Sonuç belirince afiş görünsün diye listeyi başa al (çevirme sırasında kullanıcı aşağıda olabilir)
    LaunchedEffect(showResult, selectedMovie?.id) {
        if (showResult) wheelListState.scrollToItem(0)
    }
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = wheelListState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("wheel_screen_list"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showResult && selectedMovie != null) {
                // ── Sonuç: afiş öncelikli kahraman alanı (Noir 2.0) ──
                item(key = "result_hero") {
                    WheelResultHero(
                        movie = selectedMovie,
                        isDarkTheme = isDarkTheme,
                        onBack = onBack,
                        onToggleTheme = onToggleTheme,
                        onShare = { showDirectShareSheet = true }
                    )
                }
                item(key = "result_body") {
                    val isHorrorReveal = selectedMovie.isHorrorMovie()
                    LaunchedEffect(selectedMovie.id, isHorrorReveal, isHapticEnabled) {
                        if (isHorrorReveal && isHapticEnabled) {
                            runCatching { view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) }
                        }
                    }
                    val colors = CinemaTheme.colors
                    val isSelectedWatched = watchedMovieIds.contains(selectedMovie.id)
                    val canVeto = !isVetoedOnce && !isDecisionLocked && !isSelectedWatched
                    val isFavorite = favoriteMovieIds.contains(selectedMovie.id)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("★ ${selectedMovie.imdb}", color = colors.marqueeGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("·", color = colors.textMuted, fontSize = 14.sp)
                            Text("${selectedMovie.year}", color = colors.textSecondary, fontSize = 14.sp)
                            Text("·", color = colors.textMuted, fontSize = 14.sp)
                            Text(
                                if (selectedMovie.isSeries) "Dizi · ${selectedMovie.durationLabel()}" else "${selectedMovie.durationMins} dk",
                                color = colors.textSecondary, fontSize = 14.sp
                            )
                            Text("·", color = colors.textMuted, fontSize = 14.sp)
                            Text(selectedMovie.genre, color = colors.textSecondary, fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = selectedMovie.logline,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (selectedMovie.platforms.isNotEmpty()) {
                                Text("İzle:", color = colors.textMuted, fontSize = 13.sp)
                                Text(
                                    selectedMovie.platforms.joinToString("  ·  "),
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                text = selectedMovie.audioBadgesText(),
                                color = colors.textMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.testTag("wheel_movie_audio_badge")
                            )
                        }
                        Spacer(Modifier.height(20.dp))

                        // Birincil eylem: fragman (YouTube'da açılır)
                        if (selectedMovie.trailerKey != null) {
                            TrailerButton(movie = selectedMovie)
                            Spacer(Modifier.height(10.dp))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (isSelectedWatched) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .background(colors.filmTeal.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                                        .border(1.dp, colors.filmTeal.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                        .semantics(mergeDescendants = true) {}
                                        .testTag("watched_confirmed_badge"),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "İzlendi", tint = colors.filmTeal, modifier = Modifier.size(19.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("İzlendi · Çarktan çıkarıldı", color = colors.filmTeal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            } else {
                                NoirSecondaryButton(
                                    text = "İzledim",
                                    icon = Icons.Default.Check,
                                    onClick = { onMarkAsWatched(selectedMovie) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("mark_watched_button")
                                )
                            }
                            if (canVeto) {
                                NoirSecondaryButton(
                                    text = "Veto · 1",
                                    icon = Icons.Default.Refresh,
                                    onClick = { vetoStampMovie = selectedMovie },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("veto_action_button")
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NoirSecondaryButton(
                                text = "Paylaş",
                                icon = Icons.Default.Share,
                                onClick = { showDirectShareSheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wheel_direct_share_button")
                            )
                            NoirSecondaryButton(
                                text = if (isFavorite) "Favorimde" else "Favorile",
                                icon = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentColor = if (isFavorite) colors.rosePremiere else colors.textPrimary,
                                onClick = { onToggleFavorite(selectedMovie) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wheel_favorite_button")
                            )
                        }
                        if (isDecisionLocked || isSelectedWatched) {
                            Spacer(Modifier.height(10.dp))
                            NoirSecondaryButton(
                                text = "Yeni bir ${movies.contentNoun().lowercase(java.util.Locale.forLanguageTag("tr"))} için çevir",
                                icon = Icons.Default.Refresh,
                                onClick = onSpinClick,
                                contentColor = colors.textSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("spin_again_button")
                            )
                        }
                        if (isDecisionLocked || isVetoedOnce) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (isDecisionLocked) "Karar kilitlendi · İtiraz yok, mısırlar hazır" else "Veto kullanıldı · Bu tur son karar",
                                color = colors.textMuted,
                                fontSize = 12.5.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(Modifier.height(22.dp))
                        // Neden bu film?
                        val personalReason = remember(selectedMovie.id, selectedPlatforms, selectedGenres) {
                            com.example.data.repository.buildWhyThisMovie(
                                movie = selectedMovie,
                                profile = com.example.data.repository.TasteProfileRepository.snapshot(),
                                selectedPlatforms = selectedPlatforms,
                                selectedGenres = selectedGenres
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surface, RoundedCornerShape(20.dp))
                                .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Text("Neden bu ${selectedMovie.kindNoun.lowercase(java.util.Locale.forLanguageTag("tr"))}?", color = colors.marqueeGold, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = personalReason,
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.testTag("wheel_why_this_movie")
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(selectedMovie.whyWatch, color = colors.textSecondary, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                        Spacer(Modifier.height(16.dp))
                        WheelRevealAnimationBanner(movie = selectedMovie)
                        Spacer(Modifier.height(20.dp))
                        val similarAlternatives = remember(selectedMovie.id, excludedWheelMovieIds) {
                            MovieRepository.findSimilarAlternatives(
                                targetMovie = selectedMovie,
                                excludedMovieIds = excludedWheelMovieIds,
                                limit = 3
                            )
                        }
                        SimilarMoviesSection(
                            targetMovie = selectedMovie,
                            isTargetWatched = isSelectedWatched,
                            recommendations = similarAlternatives,
                            onSelectAlternative = onSelectAlternative
                        )
                        Spacer(Modifier.height(28.dp))
                        HorizontalDivider(color = colors.border)
                        Spacer(Modifier.height(20.dp))
                        NoirSectionHeader(title = "Çark", modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                    }
                }
            } else {
                item(key = "top_bar") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NoirIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri",
                            onClick = onBack,
                            modifier = Modifier.testTag("wheel_back_button")
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Karar çarkı",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CinemaTheme.colors.textPrimary
                            )
                            Text(
                                text = "${movies.size} ${movies.contentNoun().lowercase(java.util.Locale.forLanguageTag("tr"))}",
                                fontSize = 12.5.sp,
                                color = CinemaTheme.colors.textMuted
                            )
                        }
                        NoirIconButton(
                            icon = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Açık Temaya Geç" else "Koyu Temaya Geç",
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("wheel_theme_toggle_button")
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            // ── Çark bölümü ──
            item(key = "wheel_section") {
                val colors = CinemaTheme.colors
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isWorstWheel) {
                        com.example.ui.components.WorstWheelHeader(modifier = Modifier.padding(bottom = 12.dp))
                    } else if (activeCustomList != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                                .clickable { onOpenCustomLists() }
                                .semantics(mergeDescendants = true) {}
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("wheel_custom_list_badge"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${activeCustomList.emoji}  ${activeCustomList.name} · ${movies.size} yapım",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("Listeler", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.marqueeGold)
                        }
                    }

                    val hasActiveNarrowing = selectedGenres.isNotEmpty() || selectedAudioOptions.isNotEmpty() || minYear > 1970 || maxYear < 2026 || minRating > 0.0
                    if (hasActiveNarrowing) {
                        val pills = buildList {
                            addAll(selectedGenres)
                            selectedAudioOptions.forEach { id -> add(AudioLanguageOption.entries.find { it.id == id }?.label ?: id) }
                            if (minYear > 1970 || maxYear < 2026) add("$minYear–$maxYear")
                            if (minRating > 0.0) add("★ ${String.format(Locale.US, "%.1f", minRating)}+")
                        }
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .testTag("wheel_active_filters_row"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pills.forEach { label ->
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary,
                                    modifier = Modifier
                                        .background(colors.surface, RoundedCornerShape(50))
                                        .border(1.dp, colors.border, RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    WheelCanvas(
                        movies = movies,
                        showRatings = isWorstWheel,
                        rotationProvider = { wheelRotation.value },
                        needleDeflectionProvider = { needleAngle.value },
                        isSpinning = isSpinning,
                        selectedMovie = selectedMovie,
                        wheelTheme = wheelTheme,
                        onWheelClick = {
                            if (!isSpinning && movies.isNotEmpty()) onSpinClick()
                        },
                        modifier = Modifier
                            .widthIn(max = 380.dp)
                            .fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .semantics(mergeDescendants = true) {}
                            .testTag("wheel_theme_badge"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = "Aktif çark teması", tint = colors.textMuted, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(wheelTheme.themeLabel, fontSize = 12.sp, color = colors.textMuted)
                    }

                    if (isSpinning) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Çark dönüyor…",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.marqueeGold,
                            modifier = Modifier
                                .semantics(mergeDescendants = true) {}
                                .testTag("wheel_spinning_badge")
                        )
                    } else if (selectedMovie != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Seçilen: ${selectedMovie.title}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.marqueeGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .semantics(mergeDescendants = true) {}
                                .testTag("wheel_winner_highlight_badge")
                        )
                    }

                    if (!showResult) {
                        Spacer(Modifier.height(22.dp))
                        Text(
                            text = if (isSpinning) "Kader dönüyor" else "Hazırsan çevir",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, letterSpacing = (-0.8).sp),
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = when {
                                isDecisionLocked -> "Karar kilitlendi · İtiraz yok, mısırlar hazır"
                                isVetoedOnce -> "Veto kullanıldı · Bu tur son karar"
                                else -> "${movies.size} ${movies.contentNoun().lowercase(java.util.Locale.forLanguageTag("tr"))} · Beğenmezsen 1 veto hakkın var"
                            },
                            fontSize = 14.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (selectedMovie == null || isSpinning) {
                        Spacer(Modifier.height(22.dp))
                        NoirPrimaryButton(
                            text = if (isSpinning) "Çark dönüyor…" else if (isWorstWheel) "Kendi isteğinle çevir" else "Çarkı çevir",
                            icon = Icons.Default.Refresh,
                            onClick = onSpinClick,
                            enabled = !isSpinning && movies.isNotEmpty(),
                            danger = isWorstWheel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("spin_wheel_button")
                        )
                        if (hasAccelerometer && isShakeEnabled && !isSpinning) {
                            Spacer(Modifier.height(12.dp))
                            Text("ya da telefonu salla", fontSize = 12.5.sp, color = colors.textMuted)
                        }
                    }

                    Spacer(Modifier.height(28.dp))
                    if (isWorstWheel) {
                        // Bu çarkta puan filtresi yok: Rezalet Ölçer bilgi kartı
                        com.example.ui.components.RezaletMeter(movies = movies, poolTotal = poolTotal)
                    } else {
                        WheelMinImdbFilterBar(
                            currentMinRating = minRating,
                            poolCount = movies.size,
                            poolNoun = movies.contentNoun(),
                            poolTotal = poolTotal,
                            isSpinning = isSpinning,
                            onSelectMinRating = onWheelMinRatingChange
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    ShakeToSpinSensorCard(
                        hasAccelerometer = hasAccelerometer,
                        isShakeEnabled = isShakeEnabled,
                        isHapticEnabled = isHapticEnabled,
                        isSoundEnabled = isSoundEnabled,
                        isSpinning = isSpinning,
                        shakeIntensity = animatedShakeIntensity,
                        onToggleShake = { isShakeEnabled = !isShakeEnabled },
                        onToggleHaptic = { isHapticEnabled = !isHapticEnabled },
                        onToggleSound = {
                            val nextEnabled = !isSoundEnabled
                            isSoundEnabled = nextEnabled
                            feedbackCoordinator.soundEngine.isEnabled = nextEnabled
                            if (nextEnabled) {
                                feedbackCoordinator.soundEngine.playPreviewClick()
                            } else {
                                feedbackCoordinator.soundEngine.stopAll()
                            }
                        }
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }

        // Çark durduğunda türe özel tam ekran sinematik açılış sahnesi
        AnimatedVisibility(
            visible = revealMovie != null,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(220))
        ) {
            val movieForReveal = revealMovie ?: lastRevealMovie
            if (movieForReveal != null) {
                GenreRevealOverlay(
                    movie = movieForReveal,
                    onFinished = { revealMovie = null },
                    actions = com.example.ui.components.RevealActions(
                        canVeto = !isVetoedOnce && !isDecisionLocked,
                        onVeto = {
                            revealMovie = null
                            onVetoClick()
                        },
                        onWatchLater = {
                            onAddToWatchLater(movieForReveal)
                            revealMovie = null
                        },
                        onShare = { com.example.ui.components.shareMovieNative(shareContext, movieForReveal) },
                        onClose = { revealMovie = null }
                    ),
                    stampText = if (activeCustomList?.id == com.example.data.repository.SmartWheelLists.WORST) {
                        "Bunu sen istedin! 🤷"
                    } else {
                        null
                    }
                )
            }
        }

        // Veto mührü: afişe kırmızı VETO damgası vurulur, bitince çark yeniden döner
        vetoStampMovie?.let { vetoed ->
            com.example.ui.components.VetoStampOverlay(
                movie = vetoed,
                onFinished = {
                    vetoStampMovie = null
                    onVetoClick()
                }
            )
        }
    }

    // Multi-Platform Direct Social Share Dialog
    if (showDirectShareSheet && selectedMovie != null) {
        SocialShareDialog(
            movie = selectedMovie,
            onOpenStoryCard = onOpenStoryModal,
            onDismiss = { showDirectShareSheet = false }
        )
    }
}

private data class WheelImdbPreset(
    val label: String,
    val minRating: Double,
    val tag: String
)

private val WheelImdbPresets = listOf(
    WheelImdbPreset("Tümü", 0.0, "wheel_imdb_chip_all"),
    WheelImdbPreset("7.0+", 7.0, "wheel_imdb_chip_7_0"),
    WheelImdbPreset("7.5+", 7.5, "wheel_imdb_chip_7_5"),
    WheelImdbPreset("8.0+", 8.0, "wheel_imdb_chip_8_0"),
    WheelImdbPreset("8.5+", 8.5, "wheel_imdb_chip_8_5")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WheelMinImdbFilterBar(
    currentMinRating: Double,
    poolCount: Int,
    poolNoun: String = "Film",
    poolTotal: Int = poolCount,
    isSpinning: Boolean,
    onSelectMinRating: (Double) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CinemaBorder, RoundedCornerShape(16.dp))
            .testTag("wheel_min_imdb_filter_bar"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CinemaSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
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
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Minimum Puan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Surface(
                    color = CinemaSurfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (poolTotal > poolCount) "$poolCount/$poolTotal $poolNoun" else "$poolCount $poolNoun",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("wheel_pool_count_badge")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WheelImdbPresets.forEach { preset ->
                    val isSelected = kotlin.math.abs(currentMinRating - preset.minRating) < 0.05
                    Surface(
                        color = if (isSelected) PopcornGold else CinemaSurfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) PopcornGold else CinemaBorder
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = !isSpinning) { onSelectMinRating(preset.minRating) }
                            .testTag(preset.tag)
                    ) {
                        Text(
                            text = if (preset.minRating > 0.0) "★ ${preset.label}" else preset.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sallayarak çevirme, titreşim ve ses ayarlarını tek satırda gösteren sade ayar şeridi.
 */
@Composable
private fun ShakeToSpinSensorCard(
    hasAccelerometer: Boolean,
    isShakeEnabled: Boolean,
    isHapticEnabled: Boolean,
    isSoundEnabled: Boolean,
    isSpinning: Boolean,
    shakeIntensity: Float,
    onToggleShake: () -> Unit,
    onToggleHaptic: () -> Unit,
    onToggleSound: () -> Unit
) {
    val shakeActive = hasAccelerometer && isShakeEnabled
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wheel_shake_sensor_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hasAccelerometer) {
                WheelSettingChip(
                    icon = Icons.Default.Sensors,
                    title = "Salla",
                    enabled = isShakeEnabled,
                    accent = ElectricCyan,
                    statusText = when {
                        isSpinning && shakeActive -> "Dönüyor"
                        isShakeEnabled -> "Açık"
                        else -> "Kapalı"
                    },
                    onClick = onToggleShake,
                    clickTag = "shake_sensor_toggle",
                    statusTag = "shake_sensor_status_text",
                    contentDescription = "Telefonu sallayarak çevirme",
                    modifier = Modifier.weight(1f)
                )
            }
            WheelSettingChip(
                icon = Icons.Default.Vibration,
                title = "Titreşim",
                enabled = isHapticEnabled,
                accent = PopcornGold,
                statusText = if (isHapticEnabled) "Açık" else "Kapalı",
                onClick = onToggleHaptic,
                clickTag = "wheel_haptic_toggle_button",
                statusTag = "wheel_haptic_status_label",
                contentDescription = "Titreşim geri bildirimi",
                modifier = Modifier.weight(1f)
            )
            WheelSettingChip(
                icon = if (isSoundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                title = "Ses",
                enabled = isSoundEnabled,
                accent = ElectricCyan,
                statusText = if (isSoundEnabled) "Açık" else "Kapalı",
                onClick = onToggleSound,
                clickTag = "wheel_sound_toggle_button",
                statusTag = "wheel_sound_status_label",
                contentDescription = "Çark sesi",
                modifier = Modifier.weight(1f)
            )
        }
        if (shakeActive) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(CinemaSurfaceVariant)
                    .testTag("shake_intensity_bar")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = shakeIntensity.coerceIn(0.04f, 1f))
                        .fillMaxHeight()
                        .background(PopcornGold)
                )
            }
        }
    }
}

@Composable
private fun WheelSettingChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    enabled: Boolean,
    @Suppress("UNUSED_PARAMETER") accent: Color,
    statusText: String,
    onClick: () -> Unit,
    clickTag: String,
    statusTag: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (enabled) CinemaSurfaceVariant else CinemaSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CinemaBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClickLabel = "$title ayarını değiştir") { onClick() }
            .semantics { this.contentDescription = contentDescription }
            .testTag(clickTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) accent else TextMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) TextPrimary else TextSecondary,
                    maxLines = 1
                )
                Text(
                    text = statusText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) PopcornGold else TextMuted,
                    maxLines = 1,
                    modifier = Modifier.testTag(statusTag)
                )
            }
        }
    }
}

/** Sonuç ekranı kahraman alanı: tam genişlik afiş, aşağı doğru zemine eriyen geçiş, cam düğmeler. */
@Composable
private fun WheelResultHero(
    movie: Movie,
    isDarkTheme: Boolean,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onShare: () -> Unit
) {
    val colors = CinemaTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(460.dp)
    ) {
        MoviePosterImage(
            title = movie.title,
            posterPath = movie.posterPath,
            posterUrl = movie.posterUrl,
            accentColorHex = movie.colorHex,
            genre = movie.genre,
            year = movie.year,
            cornerRadius = 0.dp,
            showFallbackTitleBadge = false,
            testTag = "wheel_movie_poster",
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.35f),
                        0.22f to Color.Transparent,
                        0.52f to Color.Transparent,
                        0.80f to colors.background.copy(alpha = 0.82f),
                        1f to colors.background
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NoirIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Geri",
                onClick = onBack,
                onImage = true,
                modifier = Modifier.testTag("wheel_back_button")
            )
            Spacer(Modifier.weight(1f))
            NoirIconButton(
                icon = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (isDarkTheme) "Açık Temaya Geç" else "Koyu Temaya Geç",
                onClick = onToggleTheme,
                onImage = true,
                modifier = Modifier.testTag("wheel_theme_toggle_button")
            )
            NoirIconButton(
                icon = Icons.Default.Share,
                contentDescription = "Paylaş",
                onClick = onShare,
                onImage = true,
                modifier = Modifier.testTag("open_story_modal_header_button")
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 20.dp)
                .padding(bottom = 14.dp)
        ) {
            NoirGoldTag(text = "Çarkın seçimi", onImage = true)
            Spacer(Modifier.height(10.dp))
            Text(
                text = movie.title,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = if (movie.title.length > 22) 30.sp else 36.sp,
                    lineHeight = if (movie.title.length > 22) 33.sp else 38.sp,
                    letterSpacing = (-1.1).sp
                ),
                color = colors.textPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("wheel_selected_movie_title")
            )
            if (movie.originalTitle.isNotEmpty() && movie.originalTitle != movie.title) {
                Spacer(Modifier.height(2.dp))
                Text(movie.originalTitle, fontSize = 13.sp, color = colors.textSecondary)
            }
        }
    }
}
