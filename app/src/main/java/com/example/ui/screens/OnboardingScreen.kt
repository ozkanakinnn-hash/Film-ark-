package com.example.ui.screens

import com.example.ui.theme.NeonBrand
import com.example.ui.theme.NeonTokens
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.ui.components.MoviePosterImage
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PopcornGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/** Seçim durumu: 1 dokunuş İzledim, 2 dokunuş Beğendim, 3 dokunuş kaldır. */
enum class TastePick { WATCHED, LIKED }

/**
 * İlk açılış: kullanıcı daha önce izlediği ve beğendiği film/dizileri seçer.
 * İzlenenler çarktan çıkar; beğenilenlerin türleri "Sana Özel" önerilerde ve çarkta öne çıkar.
 */
@Composable
internal fun WatchedPicksStep(
    candidates: List<Movie>,
    onFinish: (watched: List<Movie>, liked: List<Movie>) -> Unit,
    onSkip: () -> Unit
) {
    val picks = remember { mutableStateMapOf<String, TastePick>() }
    var showSeries by remember { mutableStateOf(false) }
    val shown = candidates.filter { it.isSeries == showSeries }

    Column(modifier = Modifier.fillMaxSize().testTag("onboarding_screen")) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 16.dp),
            modifier = Modifier.weight(1f).testTag("onboarding_grid")
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.padding(top = 22.dp, bottom = 6.dp)) {
                    // Açılış marka alanı: yatay neon logo (oran korunur)
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(com.example.R.drawable.brand_logo_horizontal),
                        contentDescription = "Ne İzlesek? logosu",
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.height(54.dp).testTag("onboarding_brand_logo")
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Seni tanıyalım 🍿",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = PopcornGold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onSkip, modifier = Modifier.testTag("onboarding_skip_button")) {
                            Text("Atla", color = TextSecondary)
                        }
                    }
                    Text(
                        "Daha önce izlediklerini seç; önerileri sana göre ayarlayalım.\n" +
                            "Bir dokunuş: İzledim ✓   •   İki dokunuş: Beğendim ❤   •   Üç: kaldır",
                        fontSize = NeonTokens.TextBody,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CinemaSurface, NeonTokens.ShapeMedium)
                            .padding(4.dp)
                    ) {
                        listOf(false to "Filmler", true to "Diziler").forEach { (series, label) ->
                            val selected = series == showSeries
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(NeonTokens.ShapeSmall)
                                    .background(if (selected) PopcornGold else Color.Transparent)
                                    .clickable { showSeries = series }
                                    .testTag(if (series) "onboarding_tab_series" else "onboarding_tab_movies")
                            ) {
                                Text(
                                    label,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
                                    fontSize = NeonTokens.TextBody
                                )
                            }
                        }
                    }
                }
            }
            items(shown, key = { it.id }) { movie ->
                val pick = picks[movie.id]
                val shape = NeonTokens.ShapeMedium
                val borderColor = when (pick) {
                    TastePick.LIKED -> NeonPink
                    TastePick.WATCHED -> EmeraldGreen
                    null -> CinemaBorder
                }
                Column(
                    modifier = Modifier
                        .clip(shape)
                        .clickable(onClickLabel = "Seçimi değiştir") {
                            val next = when (pick) {
                                null -> TastePick.WATCHED
                                TastePick.WATCHED -> TastePick.LIKED
                                TastePick.LIKED -> null
                            }
                            if (next == null) picks.remove(movie.id) else picks[movie.id] = next
                        }
                        .semantics {
                            contentDescription = movie.title + when (pick) {
                                TastePick.WATCHED -> ", izledim"
                                TastePick.LIKED -> ", beğendim"
                                null -> ""
                            }
                        }
                        .testTag("onboarding_item_${movie.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .clip(shape)
                            .border(if (pick != null) 3.dp else 1.dp, borderColor, shape)
                    ) {
                        MoviePosterImage(
                            title = movie.title,
                            posterPath = movie.posterPath,
                            posterUrl = movie.posterUrl,
                            accentColorHex = movie.colorHex,
                            cornerRadius = 14.dp,
                            showFallbackTitleBadge = false,
                            genre = movie.genre,
                            year = movie.year,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (pick != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.35f))
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(44.dp)
                                    .background(borderColor, CircleShape)
                            ) {
                                Icon(
                                    if (pick == TastePick.LIKED) Icons.Default.Favorite else Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        movie.title,
                        fontSize = NeonTokens.TextLabel,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        val watchedCount = picks.values.count { it == TastePick.WATCHED }
        val likedCount = picks.values.count { it == TastePick.LIKED }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CinemaSurface)
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Text(
                "$watchedCount izledim • $likedCount beğendim",
                fontSize = NeonTokens.TextCaption,
                color = TextSecondary,
                modifier = Modifier.testTag("onboarding_counter")
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val byId = candidates.associateBy { it.id }
                    onFinish(
                        picks.filterValues { it == TastePick.WATCHED }.keys.mapNotNull { byId[it] },
                        picks.filterValues { it == TastePick.LIKED }.keys.mapNotNull { byId[it] }
                    )
                },
                shape = NeonTokens.ShapeMedium,
                colors = ButtonDefaults.buttonColors(containerColor = PopcornGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_finish_button")
            ) {
                Text(
                    if (picks.isEmpty()) "Seçmeden Devam Et" else "Önerilerimi Hazırla",
                    fontWeight = FontWeight.Black,
                    fontSize = NeonTokens.TextBodyLarge
                )
            }
        }
    }
}


/**
 * İlk kullanım: 3 kısa adım (içerik türü → sevilen 3 tür → platformlar) + isteğe bağlı 4. adım
 * ("Daha önce izlediklerini seç"). Ruh hâli, dublaj/altyazı, yıl ve puan burada SORULMAZ; çark filtresindedir.
 */
@Composable
fun OnboardingScreen(
    candidates: List<Movie>,
    onSaveBasics: (com.example.data.model.ContentKindFilter, Set<String>, Set<String>) -> Unit,
    onFinish: (watched: List<Movie>, liked: List<Movie>) -> Unit,
    onSkip: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var kind by remember { mutableStateOf(com.example.data.model.ContentKindFilter.MOVIES) }
    val genres = remember { mutableStateMapOf<String, Boolean>() }
    val platforms = remember { mutableStateMapOf<String, Boolean>() }
    BackHandler { if (step > 1) step-- else onSkip() }

    if (step == 4) {
        WatchedPicksStep(candidates = candidates, onFinish = onFinish, onSkip = onSkip)
        return
    }
    fun saveBasics() = onSaveBasics(kind, genres.filterValues { it }.keys, platforms.filterValues { it }.keys)

    Column(modifier = Modifier.fillMaxSize().testTag("onboarding_screen").padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(com.example.R.drawable.brand_logo_horizontal),
                contentDescription = "Ne İzlesek? logosu",
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                modifier = Modifier.height(44.dp).weight(1f, fill = false).testTag("onboarding_brand_logo")
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onSkip, modifier = Modifier.testTag("onboarding_skip_button")) {
                Text("Atla", color = TextSecondary)
            }
        }
        Spacer(Modifier.height(18.dp))
        // Adım göstergesi
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.testTag("onboarding_step_$step")) {
            (1..3).forEach { i ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (i <= step) com.example.ui.theme.NeonBrand.FuchsiaGlow else CinemaBorder)
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        val (title, hint) = when (step) {
            1 -> "Ne izlemeyi seversin?" to "Çark buna göre hazırlanır; istediğin zaman değiştirebilirsin."
            2 -> "En sevdiğin 3 tür" to "En fazla 3 tane seç. Önerilerde ve çarkta öne çıkar."
            else -> "Hangi platformları kullanıyorsun?" to "Çark yalnızca bu platformlardaki yapımları getirir."
        }
        Text(title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Spacer(Modifier.height(6.dp))
        Text(hint, fontSize = NeonTokens.TextBody, color = TextSecondary, lineHeight = 18.sp)
        Spacer(Modifier.height(20.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (step) {
                1 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(
                        com.example.data.model.ContentKindFilter.MOVIES to "Film",
                        com.example.data.model.ContentKindFilter.SERIES to "Dizi",
                        com.example.data.model.ContentKindFilter.BOTH to "İkisi de"
                    ).forEach { (k, label) ->
                        OnboardingOption(label = label, selected = kind == k, tag = "onboarding_kind_${k.id}") { kind = k }
                    }
                }
                2 -> OnboardingGrid(
                    options = com.example.data.repository.MovieRepository.allGenres,
                    isSelected = { genres[it] == true },
                    tagPrefix = "onboarding_genre_",
                    onToggle = { g ->
                        val on = genres[g] == true
                        if (on) genres[g] = false
                        else if (genres.count { it.value } < 3) genres[g] = true
                    }
                )
                else -> OnboardingGrid(
                    options = com.example.data.model.AvailablePlatforms.map { it.name },
                    isSelected = { platforms[it] == true },
                    tagPrefix = "onboarding_platform_",
                    onToggle = { p -> platforms[p] = platforms[p] != true }
                )
            }
        }

        Column(modifier = Modifier.padding(vertical = 14.dp)) {
            com.example.ui.components.NoirPrimaryButton(
                text = if (step < 3) "Devam" else "Bitir",
                onClick = {
                    if (step < 3) step++ else {
                        saveBasics()
                        onFinish(emptyList(), emptyList())
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("onboarding_next_button")
            )
            if (step == 3) {
                TextButton(
                    onClick = { saveBasics(); step = 4 },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_open_watched_step")
                ) {
                    Text("İzlediklerimi de seçeyim (isteğe bağlı)", color = com.example.ui.theme.NeonBrand.Turquoise, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun OnboardingOption(label: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    val shape = NeonTokens.ShapeLarge
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(shape)
            .background(if (selected) com.example.ui.theme.NeonBrand.DeepBordo else CinemaSurface)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) com.example.ui.theme.NeonBrand.FuchsiaGlow else CinemaBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp)
            .testTag(tag)
    ) {
        Text(label, fontSize = NeonTokens.TextTitleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
        if (selected) Icon(
            Icons.Default.Check, contentDescription = "Seçili", tint = com.example.ui.theme.NeonBrand.FuchsiaGlow,
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

@Composable
private fun OnboardingGrid(
    options: List<String>,
    isSelected: (String) -> Boolean,
    tagPrefix: String,
    onToggle: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(options) { option ->
            val selected = isSelected(option)
            val shape = NeonTokens.ShapeLarge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(56.dp)
                    .clip(shape)
                    .background(if (selected) com.example.ui.theme.NeonBrand.DeepBordo else CinemaSurface)
                    .border(if (selected) 1.5.dp else 1.dp, if (selected) com.example.ui.theme.NeonBrand.FuchsiaGlow else CinemaBorder, shape)
                    .clickable { onToggle(option) }
                    .testTag(tagPrefix + option.lowercase().replace(" ", "_").replace("+", "plus"))
            ) {
                Text(option, fontSize = NeonTokens.TextBody, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold, color = if (selected) TextPrimary else TextSecondary)
            }
        }
    }
}
