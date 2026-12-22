package com.example.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonBrand
import com.example.ui.theme.TextMuted

/**
 * Kullanıcının kendi 1–5 yıldız puanı (Sinema Günlüğüm). Aynı yıldıza tekrar dokunmak puanı siler.
 * Etiketler: `<tagPrefix>` (satır), `<tagPrefix>_<1..5>` (yıldızlar).
 */
@Composable
fun UserRatingStars(
    rating: Int,
    onRate: (Int) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier,
    starSize: Dp = 20.dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .testTag(tagPrefix)
            .semantics {
                contentDescription = "Senin puanın"
                stateDescription = if (rating == 0) "Puanlanmadı" else "$rating / 5 yıldız"
            }
    ) {
        for (star in 1..5) {
            val filled = star <= rating
            IconButton(
                onClick = { onRate(if (star == rating) 0 else star) },
                modifier = Modifier.size(starSize + 16.dp).testTag("${tagPrefix}_$star")
            ) {
                Icon(
                    imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "$star yıldız",
                    tint = if (filled) NeonBrand.Star else TextMuted,
                    modifier = Modifier.size(starSize)
                )
            }
        }
    }
}
