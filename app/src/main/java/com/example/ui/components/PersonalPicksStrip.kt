package com.example.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.data.repository.TasteProfileRepository
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/** Ana ekran "Sana Özel" şeridi: zevk profiline göre seçilmiş izlenmemiş yapımlar. */
@Composable
fun PersonalPicksStrip(
    picks: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    if (picks.isEmpty()) return
    val topGenre = remember(picks) {
        TasteProfileRepository.likedGenres().maxByOrNull { it.value }?.key
    }
    PosterRail(
        title = "Sana Özel",
        subtitle = if (topGenre != null) "Zevkine göre seçtik · en sevdiğin tür: $topGenre" else "İzlediklerine ve beğendiklerine göre seçtik",
        movies = picks,
        itemTagPrefix = "personal_pick_",
        onMovieClick = onMovieClick,
        modifier = modifier.testTag("home_personal_picks")
    )
}
