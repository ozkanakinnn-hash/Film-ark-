package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LocalReduceMotion
import com.example.data.model.Movie
import com.example.ui.theme.NeonBrand
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlin.math.abs

/**
 * Öne Çıkanlar: 3D coverflow. Ortadaki afiş büyük, düz, hafif zoom + neon ışımalı; yandakiler küçülür,
 * içe doğru döner (rotationY) ve soluklaşır. Arkada ortadaki afişin baskın rengiyle atmosfer ışığı.
 * Liste iki yöne de "bitmez" (çok kez tekrarlanır, ortadan başlar). Kullanıcı dokunmazsa birkaç saniyede
 * bir sonraki afişe kayar; "Animasyonları azalt" açıkken ve testlerde (sonsuz kare saati durur) kaymaz.
 */
@Composable
fun NewReleasesBannerStrip(
    movies: List<Movie>,
    lastUpdatedDate: String,
    @Suppress("UNUSED_PARAMETER") onRefreshClick: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Öne çıkanlar",
    onSeeAll: (() -> Unit)? = null
) {
    if (movies.isEmpty()) return
    val canLoop = movies.size >= 2
    val pageCount = if (canLoop) movies.size * LOOP_REPEAT else movies.size
    val startPage = if (canLoop) movies.size * (LOOP_REPEAT / 2) else 0
    val pagerState = rememberPagerState(initialPage = startPage) { pageCount }
    val firstMovieId = movies.first().id
    LaunchedEffect(firstMovieId, movies.size) { pagerState.scrollToPage(startPage) }

    val reduceMotion = LocalReduceMotion.current
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(firstMovieId, movies.size, isDragged, reduceMotion) {
        if (!canLoop || isDragged || reduceMotion) return@LaunchedEffect
        var start = -1L
        while (true) {
            // Sonsuz kare saati: testlerde ve sistem animasyonları kapalıyken durur
            val now = withInfiniteAnimationFrameNanos { it }
            if (start < 0L) start = now
            if (now - start >= AUTO_ADVANCE_NANOS && !pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage(pagerState.currentPage + 1, animationSpec = tween(650))
                start = -1L
            }
        }
    }

    val centerMovie = movies[pagerState.currentPage % movies.size]
    val atmosphere by animateColorAsState(rememberPosterAccent(centerMovie), tween(700), label = "coverflow_atmosphere")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("new_releases_strip_section")
    ) {
        NoirSectionHeader(title = title, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            if (onSeeAll != null) {
                Text(
                    text = "Tümü",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NeonBrand.FuchsiaGlow,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onSeeAll)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("home_popular_see_all")
                )
            }
        }
        Text(
            text = "Haftalık güncel · $lastUpdatedDate",
            fontSize = 12.5.sp,
            color = TextMuted,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 20.dp).testTag("new_releases_date_badge")
        )

        Spacer(modifier = Modifier.height(10.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Ortadaki afişin renginden yumuşak atmosfer ışığı (blur yok)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(atmosphere.copy(alpha = 0.32f), atmosphere.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(size.width / 2f, size.height * 0.45f),
                            radius = size.height * 0.75f
                        ),
                        radius = size.height * 0.75f,
                        center = Offset(size.width / 2f, size.height * 0.45f)
                    )
                }
        ) {
            val cardWidth = (maxWidth * 0.44f).coerceIn(140.dp, 210.dp)
            val sidePadding = (maxWidth - cardWidth) / 2
            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(cardWidth),
                contentPadding = PaddingValues(horizontal = sidePadding),
                beyondViewportPageCount = 2,
                key = { page -> "new_strip_${movies[page % movies.size].id}_$page" },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp)
                    .testTag("new_releases_carousel")
            ) { page ->
                val movie = movies[page % movies.size]
                val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val distance = abs(offset).coerceAtMost(1.5f)
                CoverflowPosterCard(
                    movie = movie,
                    selected = distance < 0.5f,
                    modifier = Modifier
                        .width(cardWidth)
                        .graphicsLayer {
                            val d = distance.coerceAtMost(1f)
                            val scale = 1f - 0.2f * d
                            scaleX = scale
                            scaleY = scale
                            alpha = 1f - 0.4f * d
                            rotationY = (offset * 32f).coerceIn(-40f, 40f)
                            // Yandaki kartlar ortadakine doğru yaklaşır (üst üste binen coverflow)
                            translationX = offset * size.width * 0.16f
                            cameraDistance = 12f * density
                        },
                    onClick = { onMovieClick(movie) }
                )
            }
        }
    }
}

private const val LOOP_REPEAT = 1000
private const val AUTO_ADVANCE_NANOS = 4_000_000_000L

@Composable
private fun CoverflowPosterCard(
    movie: Movie,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val isRecentlyAdded = movie.addedDateKey != null
    val zoom = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .posterZoom(zoom)
            .clickable(interactionSource = zoom, indication = LocalIndication.current) { onClick() }
            .semantics(mergeDescendants = true) {}
            .testTag("new_release_card_${movie.id}")
    ) {
        PremiumPosterCard(
            movie = movie,
            selected = selected,
            quality = PosterQuality.THUMB,
            subtitle = "${movie.year}  ·  ${movie.platforms.firstOrNull() ?: movie.genre.substringBefore(" /")}",
            topStart = {
                Text(
                    text = if (isRecentlyAdded) "SON EKLENEN" else "POPÜLER",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isRecentlyAdded) NeonBrand.Turquoise else NeonBrand.FuchsiaGlow,
                    modifier = Modifier
                        .background(Color(0xD909090D), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
            },
            modifier = Modifier.fillMaxWidth().align(Alignment.Center)
        )
    }
}
