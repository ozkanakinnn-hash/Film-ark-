package com.example.ui.components

import com.example.ui.theme.NeonTokens
import androidx.compose.runtime.collectAsState
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.theme.NeonBrand
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Movie
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaMotion
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.CinemaTheme
import com.example.ui.theme.PopcornGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary


/**
 * Film detay kartı.
 * Üstte: AYNI afişin büyük, bulanık ve karartılmış kopyası (atmosfer) + alt siyah gradyan; ortada afişin
 * TAMAMI (2:3, kırpılmadan — başlık ve karakterler kesilmez), ince neon bordo/fuşya ışıma ile.
 * Altta: ad, tür, yıl, puan, süre, platform, açıklama; Veto Et • İzleneceklerime Ekle • Paylaş;
 * ardından fragman ve "Çarka Ekle".
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieDetailSheet(
    movie: Movie,
    onDismiss: () -> Unit,
    /** null ise "Çarka Ekle" gizlenir (ör. henüz vizyona girmemiş filmler). */
    onAddToWheel: (() -> Unit)?,
    isInWatchLater: Boolean = false,
    onToggleWatchLater: (() -> Unit)? = null,
    /** Veto: türü zevk profilinde geri plana atar (çarktaki veto ile aynı kayıt) ve kartı kapatır. */
    showVeto: Boolean = true,
    /** Benzer filmlerden birine dokunulunca (null ise benzer filmler bölümü gösterilmez). */
    onOpenMovie: ((Movie) -> Unit)? = null
) {
    val context = LocalContext.current
    val enter = remember(movie.id) { Animatable(0f) }
    LaunchedEffect(movie.id) { enter.animateTo(1f, tween(CinemaMotion.DurationLong, easing = CinemaMotion.EmphasizedDecelerate)) }
    val shape = NeonTokens.ShapeSheet
    val fuchsia = NeonBrand.FuchsiaGlow
    // Afişin baskın renginden üretilen atmosfer (yüklenene kadar marka fuşyası)
    val posterAccent by androidx.compose.animation.animateColorAsState(
        rememberPosterAccent(movie), tween(600), label = "detail_accent"
    )
    val detailScroll = rememberScrollState()
    var showShare by remember(movie.id) { mutableStateOf(false) }
    val watchedIds by com.example.data.repository.WatchedMovieRepository.watchedMovieIds.collectAsState()
    val isWatched = watchedIds.contains(movie.id)
    val watchedEntries by com.example.data.repository.WatchedMovieRepository.watchedMovies.collectAsState()
    val myRating = watchedEntries.firstOrNull { it.movieId == movie.id }?.userRating ?: 0
    // Benzer filmler: aynı türden (film/dizi), izlenmemiş, tür + puan benzerliği
    val similar = remember(movie.id) {
        if (onOpenMovie == null) emptyList()
        else com.example.data.repository.MovieRepository
            .findSimilarAlternatives(movie, com.example.data.repository.WatchedMovieRepository.watchedMovieIds.value, limit = 10)
            .map { it.movie }
            .filter { it.isSeries == movie.isSeries }
            .take(8)
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .graphicsLayer {
                    val p = enter.value
                    alpha = p
                    scaleX = 0.92f + 0.08f * p
                    scaleY = 0.92f + 0.08f * p
                    translationY = (1f - p) * 40.dp.toPx()
                }
                .clip(shape)
                .background(NeonBrand.Noir)
                .border(1.dp, Brush.verticalGradient(listOf(fuchsia.copy(alpha = 0.7f), NeonBrand.Bordo, NeonBrand.Petrol.copy(alpha = 0.6f))), shape)
                .testTag("movie_detail_sheet")
        ) {
            // Afiş kartın tüm genişliğini kaplar (tam ekran, 2:3 → kırpılmaz); tek efekt: kaydırınca parallax.
            // Çok uzun olmasın diye yükseklik ekranın %78'iyle sınırlı.
            val headerHeight = minOf(maxWidth * 1.5f, maxHeight * 0.78f)
            Column(modifier = Modifier.verticalScroll(detailScroll)) {
                Box(modifier = Modifier.fillMaxWidth().height(headerHeight).clipToBounds()) {
                    MoviePosterImage(
                        title = movie.title,
                        posterPath = movie.posterPath,
                        posterUrl = movie.posterUrl,
                        genre = movie.genre,
                        year = movie.year,
                        cornerRadius = 0.dp,
                        quality = PosterQuality.LARGE,
                        showFrame = false,
                        alignment = Alignment.TopCenter,
                        testTag = "movie_detail_poster",
                        modifier = Modifier.fillMaxSize().parallax({ detailScroll.value }, 0.4f)
                    )
                    // Alt siyah gradyan: afiş bilgilere yumuşakça geçer
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(headerHeight * 0.3f)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, NeonBrand.Noir)))
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(40.dp)
                            .background(NeonBrand.Noir.copy(alpha = 0.6f), CircleShape)
                            .testTag("movie_detail_close")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = NeonBrand.Title)
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = movie.title,
                        fontSize = NeonTokens.TextTitleLarge,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = NeonBrand.Title,
                        modifier = Modifier.testTag("movie_detail_title")
                    )
                    if (movie.originalTitle.isNotBlank() && movie.originalTitle != movie.title) {
                        Text(text = movie.originalTitle, fontSize = NeonTokens.TextBody, color = TextMuted)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (movie.imdb > 0.0) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = NeonBrand.Star, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("${movie.imdb}", fontSize = NeonTokens.TextBody, fontWeight = FontWeight.Bold, color = NeonBrand.Title)
                            Text("  •  ", fontSize = NeonTokens.TextBody, color = NeonBrand.Secondary)
                        }
                        Text(
                            text = "${movie.year} • ${movie.genre} • ${movie.durationLabel()}${if (movie.isSeries) " • Dizi" else ""}",
                            fontSize = NeonTokens.TextBody,
                            color = NeonBrand.Secondary,
                            modifier = Modifier.testTag("movie_detail_meta")
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        movie.platforms.forEach { platform ->
                            Surface(color = NeonBrand.Card, shape = NeonTokens.ShapeSmall, border = BorderStroke(1.dp, CinemaBorder)) {
                                Text(platform, fontSize = NeonTokens.TextCaption, fontWeight = FontWeight.SemiBold, color = NeonBrand.Title,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                            }
                        }
                        Surface(color = fuchsia.copy(alpha = 0.14f), shape = NeonTokens.ShapeSmall) {
                            Text(movie.audioBadgesText(), fontSize = NeonTokens.TextCaption, fontWeight = FontWeight.SemiBold, color = fuchsia,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                        }
                    }

                    if (movie.logline.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Text(text = movie.logline, fontSize = NeonTokens.TextBody, lineHeight = 20.sp, color = NeonBrand.Title)
                    }
                    if (movie.whyWatch.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(text = "“${movie.whyWatch}”", fontSize = NeonTokens.TextBody, lineHeight = 18.sp, color = NeonBrand.Secondary,
                            modifier = Modifier.heightIn(max = 120.dp))
                    }

                    Spacer(Modifier.height(18.dp))
                    // Ana eylemler: Veto Et | İzleneceklerime Ekle, altında Paylaş
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        if (showVeto) OutlinedButton(
                            onClick = {
                                com.example.data.repository.TasteProfileRepository.recordVeto(movie)
                                android.widget.Toast.makeText(context, "Veto edildi: ${movie.genre} türü daha az gelecek", android.widget.Toast.LENGTH_SHORT).show()
                                onDismiss()
                            },
                            shape = NeonTokens.ShapeMedium,
                            border = BorderStroke(1.3.dp, NeonBrand.Danger),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = NeonBrand.Card),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("movie_detail_veto")
                        ) {
                            Icon(Icons.Default.Block, contentDescription = null, tint = NeonBrand.Danger, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Veto Et", color = NeonBrand.Title, fontWeight = FontWeight.Bold, fontSize = NeonTokens.TextBody, maxLines = 1)
                        }
                        if (onToggleWatchLater != null) Button(
                            onClick = onToggleWatchLater,
                            shape = NeonTokens.ShapeMedium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isInWatchLater) NeonBrand.Card else NeonBrand.Fuchsia,
                                contentColor = Color.White
                            ),
                            border = if (isInWatchLater) BorderStroke(1.2.dp, fuchsia) else null,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1.35f)
                                .height(52.dp)
                                .testTag("movie_detail_watch_later")
                        ) {
                            Icon(
                                if (isInWatchLater) Icons.Default.BookmarkAdded else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isInWatchLater) fuchsia else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isInWatchLater) "İzleneceklerde" else "İzleneceklerime Ekle",
                                fontWeight = FontWeight.Bold,
                                fontSize = NeonTokens.TextBody,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        if (showVeto) OutlinedButton(
                            onClick = {
                                if (isWatched) com.example.data.repository.WatchedMovieRepository.removeWatched(movie.id)
                                else com.example.data.repository.WatchedMovieRepository.markAsWatched(movie)
                            },
                            shape = NeonTokens.ShapeMedium,
                            border = BorderStroke(1.2.dp, if (isWatched) NeonBrand.Turquoise else CinemaBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = if (isWatched) NeonBrand.Petrol.copy(alpha = 0.5f) else NeonBrand.Card),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("movie_detail_watched")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonBrand.Turquoise, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isWatched) "İzledim ✓" else "İzledim", color = NeonBrand.Title, fontWeight = FontWeight.Bold, fontSize = NeonTokens.TextBody, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showShare = true },
                            shape = NeonTokens.ShapeMedium,
                            border = BorderStroke(1.2.dp, NeonBrand.Turquoise.copy(alpha = 0.8f)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("movie_detail_share")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = NeonBrand.Turquoise, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Paylaş", color = NeonBrand.Title, fontWeight = FontWeight.Bold, fontSize = NeonTokens.TextBody)
                        }
                    }
                    if (isWatched && showVeto) {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Senin puanın", color = NeonBrand.Secondary, fontSize = NeonTokens.TextBody, modifier = Modifier.weight(1f))
                            UserRatingStars(
                                rating = myRating,
                                onRate = { com.example.data.repository.WatchedMovieRepository.setRating(movie.id, it) },
                                tagPrefix = "movie_detail_rating"
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    if (movie.trailerKey != null) {
                        TrailerButton(movie = movie)
                        Spacer(Modifier.height(10.dp))
                    }
                    if (onAddToWheel != null) Button(
                        onClick = onAddToWheel,
                        shape = NeonTokens.ShapeMedium,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBrand.Petrol, contentColor = NeonBrand.Title),
                        border = BorderStroke(1.dp, NeonBrand.Turquoise.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("movie_detail_open_wheel")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Çarka Ekle", fontWeight = FontWeight.Black, fontSize = NeonTokens.TextBodyLarge)
                    }
                    if (similar.isNotEmpty() && onOpenMovie != null) {
                        Spacer(Modifier.height(24.dp))
                        Text("Benzer ${if (movie.isSeries) "diziler" else "filmler"}", style = MaterialTheme.typography.titleMedium, color = NeonBrand.Title)
                        Spacer(Modifier.height(10.dp))
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.testTag("movie_detail_similar")
                        ) {
                            items(similar.size) { i ->
                                val m = similar[i]
                                Box(
                                    modifier = Modifier
                                        .width(104.dp)
                                        .clip(NeonTokens.ShapeMedium)
                                        .clickable { onOpenMovie(m) }
                                        .testTag("movie_detail_similar_${m.id}")
                                ) {
                                    PremiumPosterCard(movie = m, cornerRadius = 14.dp, subtitle = "${m.year}", modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
    if (showShare) {
        SocialShareDialog(movie = movie, onDismiss = { showShare = false })
    }
}
