package com.example.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.ui.theme.NeonBrand
import com.example.ui.theme.NeonTokens

/**
 * Ana sayfa ve kütüphane için ortak yatay afiş şeridi: başlık + isteğe bağlı "Tümü",
 * 2:3 premium afiş kartları (afiş içinde ad + puan). Bütün şeritler aynı ölçüyü kullanır.
 */
@Composable
fun PosterRail(
    title: String,
    movies: List<Movie>,
    itemTagPrefix: String,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    cardWidth: Dp = NeonTokens.PosterMedium,
    seeAllLabel: String? = null,
    onSeeAll: (() -> Unit)? = null,
    seeAllTag: String? = null
) {
    if (movies.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        NoirSectionHeader(title = title, modifier = Modifier.padding(horizontal = NeonTokens.ScreenPadding)) {
            if (seeAllLabel != null && onSeeAll != null) {
                Text(
                    text = seeAllLabel,
                    fontSize = NeonTokens.TextBody,
                    fontWeight = FontWeight.SemiBold,
                    color = NeonBrand.FuchsiaGlow,
                    modifier = Modifier
                        .clip(NeonTokens.ShapeSmall)
                        .clickable(onClick = onSeeAll)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .let { if (seeAllTag != null) it.testTag(seeAllTag) else it }
                )
            }
        }
        if (subtitle != null) {
            Text(
                subtitle,
                fontSize = NeonTokens.TextCaption,
                color = NeonBrand.Secondary,
                modifier = Modifier.padding(horizontal = NeonTokens.ScreenPadding)
            )
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = NeonTokens.ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(NeonTokens.ItemGap)
        ) {
            items(movies, key = { "${itemTagPrefix}${it.id}" }) { movie ->
                val zoom = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .width(cardWidth)
                        .posterZoom(zoom)
                        .clip(NeonTokens.ShapeLarge)
                        .clickable(interactionSource = zoom, indication = LocalIndication.current, onClickLabel = "${movie.title} kartını aç") { onMovieClick(movie) }
                        .testTag("$itemTagPrefix${movie.id}")
                ) {
                    PremiumPosterCard(
                        movie = movie,
                        subtitle = if (movie.isSeries) "Dizi" else "${movie.year}",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

