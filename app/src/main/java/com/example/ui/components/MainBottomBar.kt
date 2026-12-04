package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.PopcornGold
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.Screen

private data class BottomTab(val screen: Screen, val label: String, val icon: ImageVector, val tag: String)

private val tabs = listOf(
    BottomTab(Screen.HOME, "Ana Sayfa", Icons.Outlined.Home, "bottom_nav_home"),
    BottomTab(Screen.UPCOMING, "Yakında", Icons.Outlined.Event, "bottom_nav_upcoming"),
    BottomTab(Screen.POPULAR, "Popüler", Icons.Outlined.LocalFireDepartment, "bottom_nav_popular"),
    BottomTab(Screen.SERIES, "Diziler", Icons.Outlined.Tv, "bottom_nav_series"),
    BottomTab(Screen.FORUM, "Topluluk", Icons.AutoMirrored.Outlined.Chat, "bottom_nav_forum")
)

/**
 * Alt menü: Ana Sayfa, Yakında, Popüler, Diziler, Forum.
 * Noir 2.0 görünümü ([NoirBottomBar]): zeminle bütünleşik, ince üst çizgi, seçili sekme açık renk + altın nokta.
 */
@Composable
fun MainBottomBar(current: Screen, onSelect: (Screen) -> Unit) {
    NoirBottomBar(
        items = tabs.map { tab ->
            NoirNavItem(
                key = tab.tag.removePrefix("bottom_nav_"),
                label = tab.label,
                icon = tab.icon,
                selected = current == tab.screen,
                onClick = { if (current != tab.screen) onSelect(tab.screen) }
            )
        }
    )
}
