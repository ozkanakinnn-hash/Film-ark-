package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomWheelList
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PopcornGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Ana sayfa: "Karar Çarkını Çevir" ve "Özel Çark Listeleri" tek kartta.
 * Üstte filtre akışı, altta neon ikonlu hazır liste kutucukları (dokununca o liste çevrilir).
 */
@Composable
fun WheelAndListsCard(
    lists: List<CustomWheelList>,
    onSpinClick: () -> Unit,
    onSpinList: (String) -> Unit,
    onManageLists: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CinemaSurface)
            .border(1.dp, CinemaBorder, shape)
            .padding(18.dp)
            .testTag("home_wheel_lists_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClickLabel = "Karar çarkını aç", onClick = onSpinClick)
                .testTag("solo_mode_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(com.example.ui.theme.CinemaSurfaceVariant, RoundedCornerShape(14.dp))
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = PopcornGold, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Filtreli çark", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Tür, platform ve puanı seç; çark ona göre kurulsun",
                    fontSize = 12.5.sp,
                    color = com.example.ui.theme.TextMuted,
                    lineHeight = 17.sp
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = com.example.ui.theme.TextMuted, modifier = Modifier.size(22.dp))
        }

        Spacer(Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(com.example.ui.theme.CinemaSurfaceVariant)
                .border(1.dp, CinemaBorder, RoundedCornerShape(16.dp))
                .clickable(onClick = onSpinClick)
                .padding(vertical = 13.dp)
                .testTag("home_spin_filters_button")
        ) {
            Text("Filtreleri seç ve çevir", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }

        if (lists.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            // Hazır listeler varsayılan olarak kapalı; başlığa dokununca açılır/kapanır
            var expanded by rememberSaveable { mutableStateOf(false) }
            val arrowTurn by animateFloatAsState(if (expanded) 180f else 0f, label = "lists_arrow")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(com.example.ui.theme.CinemaSurfaceVariant)
                    .border(1.dp, CinemaBorder, RoundedCornerShape(12.dp))
                    .clickable(onClickLabel = if (expanded) "Hazır listeleri gizle" else "Hazır listeleri göster") { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 11.dp)
                    .testTag("home_ready_lists_toggle")
            ) {
                Text("Hazır listeler", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(Modifier.width(8.dp))
                Text("${lists.size} liste", fontSize = 12.5.sp, color = com.example.ui.theme.TextMuted)
                Spacer(Modifier.weight(1f))
                Text(
                    if (expanded) "Gizle" else "Göster",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = arrowTurn }
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
            Column {
            Spacer(Modifier.height(10.dp))
            lists.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    pair.forEach { list ->
                        val icon = filmIconForList(list)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(com.example.ui.theme.CinemaSurfaceVariant)
                                .border(1.dp, CinemaBorder, RoundedCornerShape(12.dp))
                                .clickable(onClickLabel = "${list.name} çarkını çevir") { onSpinList(list.id) }
                                .padding(horizontal = 8.dp, vertical = 7.dp)
                                .testTag("home_list_tile_${list.id}")
                        ) {
                            FilmIconView(icon = icon, size = 36.dp)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(list.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${list.movies.size} film", fontSize = 11.sp, color = com.example.ui.theme.TextMuted)
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
            }
            }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                "+ Liste oluştur",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PopcornGold,
                maxLines = 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CinemaBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onManageLists)
                    .padding(vertical = 10.dp)
                    .testTag("home_create_list_button")
            )
            Text(
                "Listeleri düzenle",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary,
                maxLines = 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CinemaBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onManageLists)
                    .padding(vertical = 10.dp)
                    .testTag("custom_lists_mode_button")
            )
        }
    }
}

