package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AvailablePlatforms
import com.example.data.model.ContentKindFilter
import com.example.data.repository.MovieRepository
import com.example.ui.theme.NeonBrand
import com.example.ui.theme.NeonTokens

/**
 * Çarkın hızlı filtre paneli (alttan açılır): içerik türü, tür ve platform — ve tek düğmeyle çevir.
 * Ruh hâli, yıl, puan, dublaj/altyazı ve kült kategori "Daha fazla filtre" ile tam filtre ekranında.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickFilterSheet(
    contentKind: ContentKindFilter,
    selectedGenres: Set<String>,
    selectedPlatforms: Set<String>,
    poolSize: Int,
    onContentKindChange: (ContentKindFilter) -> Unit,
    onToggleGenre: (String) -> Unit,
    onTogglePlatform: (String) -> Unit,
    onSpin: () -> Unit,
    onMoreFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().clickable(onClick = onDismiss), contentAlignment = Alignment.BottomCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = NeonTokens.RadiusSheet, topEnd = NeonTokens.RadiusSheet))
                    .background(NeonBrand.Card)
                    .border(1.dp, NeonBrand.FuchsiaGlow.copy(alpha = 0.35f), RoundedCornerShape(topStart = NeonTokens.RadiusSheet, topEnd = NeonTokens.RadiusSheet))
                    .clickable(enabled = false) {}
                    .navigationBarsPadding()
                    .padding(horizontal = NeonTokens.ScreenPadding, vertical = 14.dp)
                    .testTag("quick_filter_sheet")
            ) {
                Box(Modifier.align(Alignment.CenterHorizontally).width(40.dp).height(4.dp).background(NeonBrand.Secondary.copy(alpha = 0.4f), RoundedCornerShape(2.dp)))
                Spacer(Modifier.height(14.dp))
                Text("Çarkı hazırla", style = MaterialTheme.typography.headlineSmall, color = NeonBrand.Title)
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    SheetLabel("Ne izleyelim?")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(ContentKindFilter.MOVIES to "Film", ContentKindFilter.SERIES to "Dizi", ContentKindFilter.BOTH to "İkisi")
                            .forEach { (k, label) ->
                                NoirChip(label = label, selected = contentKind == k, onClick = { onContentKindChange(k) },
                                    modifier = Modifier.testTag("quick_filter_kind_${k.id}"))
                            }
                    }
                    SheetLabel("Tür (boşsa hepsi)")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MovieRepository.allGenres.forEach { g ->
                            NoirChip(label = g, selected = g in selectedGenres, onClick = { onToggleGenre(g) },
                                modifier = Modifier.testTag("quick_filter_genre_${g.lowercase().replace(" ", "_")}"))
                        }
                    }
                    SheetLabel("Platform")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AvailablePlatforms.forEach { p ->
                            NoirChip(label = p.name, selected = p.name in selectedPlatforms, onClick = { onTogglePlatform(p.name) },
                                modifier = Modifier.testTag("quick_filter_platform_${p.id}"))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                NoirPrimaryButton(
                    text = "Çarkı Çevir • $poolSize yapım",
                    icon = Icons.Default.Refresh,
                    onClick = onSpin,
                    modifier = Modifier.fillMaxWidth().testTag("quick_filter_spin_button")
                )
                Spacer(Modifier.height(8.dp))
                NoirSecondaryButton(
                    text = "Daha fazla filtre",
                    icon = Icons.Default.Tune,
                    onClick = onMoreFilters,
                    modifier = Modifier.fillMaxWidth().testTag("quick_filter_more_button")
                )
            }
        }
    }
}

@Composable
private fun SheetLabel(text: String) {
    Spacer(Modifier.height(16.dp))
    Text(text, fontSize = NeonTokens.TextCaption, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, color = NeonBrand.Secondary)
    Spacer(Modifier.height(8.dp))
}
