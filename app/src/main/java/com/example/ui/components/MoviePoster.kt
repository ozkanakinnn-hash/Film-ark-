package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.Movie
import com.example.data.model.TmdbImageConfig
import com.example.ui.theme.NeonBrand

/**
 * Afiş kalitesi: TMDB boyutu + Coil'e verilen AÇIK piksel boyutu.
 * Boyutu açıkça vermek önemli: Coil boyutu yerleşimden çözmeye çalışınca (ör. geçiş animasyonu içinde
 * ölçülen kartlarda) istek hiç başlamayabiliyor ve afiş alanı boş kalıyordu.
 */
enum class PosterQuality(val tmdbSize: String, val widthPx: Int, val heightPx: Int) {
    /** Bulanık arka plan için: çok küçük, büyütülünce kendiliğinden yumuşar. */
    TINY("w92", 46, 69),
    /** Izgara, şerit ve liste kutucukları. */
    THUMB("w342", 342, 513),
    /** Detay, kaydırmaca ve sonuç kartı gibi büyük afişler. */
    LARGE("w780", 780, 1170)
}

/** Afiş adresini istenen kalitede çözer (afiş modu kapalıysa null). */
fun posterUrlFor(posterPath: String?, posterUrl: String?, quality: PosterQuality): String? =
    TmdbImageConfig.getPosterUrl(posterPath?.takeIf { it.isNotBlank() } ?: posterUrl, quality.tmdbSize)

/**
 * Gerçek TMDB afişini gösteren temel bileşen (Coil: bellek + disk önbelleği, tembel yükleme).
 * - Yüklenirken: sinema temalı yer tutucu (film şeridi kenarları + dönen makara + film adı) — boş alan yok.
 * - Adres yoksa ya da yüklenemezse: [genre] verildiyse türe özel afiş kartı, yoksa aynı yer tutucu.
 * Asla başka bir filmin görseli gösterilmez; yapay zekâ ile afiş üretilmez.
 */
@Composable
fun MoviePosterImage(
    title: String,
    posterPath: String? = null,
    posterUrl: String? = null,
    @Suppress("UNUSED_PARAMETER") accentColorHex: Long = 0xFF8B5CF6,
    cornerRadius: Dp = 12.dp,
    showFallbackTitleBadge: Boolean = true,
    testTag: String? = null,
    /** Verilirse poster yokken/yüklenemezken türe özel afiş kartı çizilir. */
    genre: String? = null,
    year: Int? = null,
    modifier: Modifier = Modifier,
    quality: PosterQuality = PosterQuality.THUMB,
    contentScale: ContentScale = ContentScale.Crop,
    /** Kırpma odağı (tam alan afişlerde: ortadan). */
    alignment: Alignment = Alignment.Center,
    /** false: kenar çizgisi çizilmez (çerçeveyi dış kart çiziyorsa). */
    showFrame: Boolean = true
) {
    val context = LocalContext.current
    val resolvedUrl = remember(posterPath, posterUrl, quality) { posterUrlFor(posterPath, posterUrl, quality) }
    var state by remember(resolvedUrl) { mutableStateOf(if (resolvedUrl == null) PosterState.FAILED else PosterState.LOADING) }
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .background(NeonBrand.Card)
            .let { if (showFrame) it.border(1.dp, NeonPosterFrame, shape) else it }
            .let { if (testTag != null) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        when {
            state == PosterState.FAILED && genre != null ->
                GenrePosterCard(title = title, genre = genre, year = year, modifier = Modifier.fillMaxSize())
            state != PosterState.SUCCESS ->
                CinemaPosterPlaceholder(
                    title = title,
                    loading = state == PosterState.LOADING,
                    showTitle = showFallbackTitleBadge || state == PosterState.FAILED,
                    modifier = Modifier.fillMaxSize()
                )
        }
        if (resolvedUrl != null && state != PosterState.FAILED) {
            val request = remember(resolvedUrl) {
                ImageRequest.Builder(context)
                    .data(resolvedUrl)
                    .size(quality.widthPx, quality.heightPx)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .crossfade(220)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = title,
                contentScale = contentScale,
                alignment = alignment,
                onState = { s ->
                    state = when (s) {
                        is AsyncImagePainter.State.Success -> PosterState.SUCCESS
                        is AsyncImagePainter.State.Error -> PosterState.FAILED
                        else -> state
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private enum class PosterState { LOADING, SUCCESS, FAILED }

/**
 * Sinema temalı afiş yer tutucusu: bordo→salon siyahı zemin, petrol ışığı, iki yanda film şeridi delikleri,
 * ortada (yüklenirken dönen) neon makara ve altta film adı. Gerçek afişin yerine geçmez, onu bekler.
 */
@Composable
fun CinemaPosterPlaceholder(
    title: String,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    showTitle: Boolean = true
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF2A0F1B), NeonBrand.Noir)))
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(NeonBrand.Petrol.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.9f),
                    radius = size.maxDimension * 0.6f
                ),
                radius = size.maxDimension * 0.6f,
                center = Offset(size.width * 0.85f, size.height * 0.9f)
            )
            // Film şeridi delikleri (iki kenar)
            val hole = (size.width * 0.045f).coerceIn(3f, 14f)
            val gap = hole * 2.2f
            var y = gap / 2
            while (y < size.height - hole) {
                listOf(hole * 0.6f, size.width - hole * 1.6f).forEach { x ->
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.07f),
                        topLeft = Offset(x, y),
                        size = Size(hole, hole * 1.3f),
                        cornerRadius = CornerRadius(hole * 0.25f)
                    )
                }
                y += gap
            }
        }
        NeonReelLoader(
            modifier = Modifier.fillMaxWidth(0.3f).aspectRatio(1f),
            color = NeonBrand.FuchsiaGlow.copy(alpha = if (loading) 0.9f else 0.55f),
            spinning = loading
        )
        if (showTitle && title.isNotBlank()) {
            Text(
                text = title,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                color = NeonBrand.Title.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            )
        }
    }
}

/**
 * Afişin arkasındaki atmosfer: AYNI afişin çok küçük (w92) kopyası büyütülür — bu kendiliğinden yumuşak bir
 * bulanıklık verir (pahalı blur gerekmez); Android 12+ üzerinde ek olarak hafif blur uygulanır. Üstüne
 * karartma ve alt siyah gradyan çekilir. Afiş yoksa marka ışıkları kullanılır.
 */
@Composable
fun BlurredPosterBackdrop(
    movie: Movie,
    modifier: Modifier = Modifier,
    dim: Float = 0.55f
) {
    val context = LocalContext.current
    val url = remember(movie.id) { posterUrlFor(movie.posterPath, movie.posterUrl, PosterQuality.TINY) }
    Box(modifier = modifier.clipToBounds().background(NeonBrand.Noir)) {
        if (url != null) {
            val request = remember(url) {
                ImageRequest.Builder(context)
                    .data(url)
                    .size(PosterQuality.TINY.widthPx, PosterQuality.TINY.heightPx)
                    .crossfade(300)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = 1.15f; scaleY = 1.15f }
                    .let { if (Build.VERSION.SDK_INT >= 31) it.blur(28.dp) else it }
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(NeonBrand.Bordo, NeonBrand.Noir, NeonBrand.Petrol)))
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to NeonBrand.Noir.copy(alpha = dim * 0.7f),
                        0.55f to NeonBrand.Noir.copy(alpha = dim),
                        1f to NeonBrand.Noir.copy(alpha = 0.96f)
                    )
                )
        )
    }
}

/**
 * Premium afiş kartı (2:3): tam alan gerçek afiş, alt siyah gradyan, içte film adı + yıl/puan,
 * çok ince fuşya→bordo ışık çizgisi, derinlik gölgesi. [selected] iken hafif zoom + neon ışıma.
 */
@Composable
fun PremiumPosterCard(
    movie: Movie,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    showInfo: Boolean = true,
    cornerRadius: Dp = 18.dp,
    quality: PosterQuality = PosterQuality.THUMB,
    topStart: (@Composable () -> Unit)? = null,
    topEnd: (@Composable () -> Unit)? = null,
    subtitle: String? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val reduce = com.example.data.local.LocalReduceMotion.current
    val zoom by animateFloatAsState(if (selected && !reduce) 1.04f else 1f, tween(220), label = "premium_zoom")
    Box(
        modifier = modifier
            .aspectRatio(2f / 3f)
            .graphicsLayer { scaleX = zoom; scaleY = zoom }
            .neonGlow(color = NeonBrand.FuchsiaGlow, cornerRadius = cornerRadius, spread = 8.dp, enabled = selected)
            .shadow(if (selected) 16.dp else 8.dp, shape, ambientColor = NeonBrand.Bordo, spotColor = NeonBrand.FuchsiaGlow)
            .clip(shape)
            .background(NeonBrand.Card)
    ) {
        MoviePosterImage(
            title = movie.title,
            posterPath = movie.posterPath,
            posterUrl = movie.posterUrl,
            genre = movie.genre,
            year = movie.year,
            cornerRadius = 0.dp,
            showFallbackTitleBadge = !showInfo,
            quality = quality,
            showFrame = false,
            modifier = Modifier.fillMaxSize()
        )
        if (showInfo) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            0.82f to NeonBrand.Noir.copy(alpha = 0.78f),
                            1f to NeonBrand.Noir.copy(alpha = 0.96f)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Text(
                    text = movie.title,
                    fontSize = 13.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonBrand.Title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start) {
                    if (movie.imdb > 0.0) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = NeonBrand.Star, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("${movie.imdb}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NeonBrand.Title)
                        Text("  ·  ", fontSize = 11.sp, color = NeonBrand.Secondary)
                    }
                    Text(
                        text = subtitle ?: "${movie.year}",
                        fontSize = 11.sp,
                        color = NeonBrand.Secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        topStart?.let { Box(Modifier.align(Alignment.TopStart).padding(8.dp)) { it() } }
        topEnd?.let { Box(Modifier.align(Alignment.TopEnd).padding(8.dp)) { it() } }
        // İnce neon ışık çizgisi (üst fuşya → alt bordo); seçiliyken daha parlak
        Box(
            Modifier
                .fillMaxSize()
                .border(
                    if (selected) 1.5.dp else 1.dp,
                    Brush.verticalGradient(
                        listOf(
                            NeonBrand.FuchsiaGlow.copy(alpha = if (selected) 0.95f else 0.55f),
                            NeonBrand.Bordo.copy(alpha = 0.8f),
                            NeonBrand.Fuchsia.copy(alpha = if (selected) 0.7f else 0.35f)
                        )
                    ),
                    shape
                )
        )
    }
}
