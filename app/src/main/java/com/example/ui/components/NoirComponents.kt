package com.example.ui.components

import com.example.ui.theme.NeonBrand
import com.example.ui.theme.NeonTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CinemaTheme
import com.example.ui.theme.pressScale
import com.example.ui.theme.rememberPressSource
import androidx.compose.foundation.LocalIndication
import kotlin.math.cos
import kotlin.math.sin

/*
 * "Neon Sinema" ortak yapı taşları (eski adıyla Noir 2.0).
 * Kural: tek ana vurgu (neon fuşya) yalnızca birincil eylemde; ikincil eylemler yüzey + ince kenar.
 * Ölçüler 8 dp ızgarasına oturur: kenar boşluğu 20, kart köşesi 26, düğme köşesi 18, chip tam yuvarlak.
 */

/** Birincil eylem: neon fuşya gradyan dolgu, açık metin, neon ışıma (Glow). */
@Composable
fun NoirPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 56.dp,
    enabled: Boolean = true,
    /** Kızıl dolgu ("Bunu Niye İzledim?" gibi bilerek kötü seçimler için). */
    danger: Boolean = false
) {
    val colors = CinemaTheme.colors
    val shape = NeonTokens.ShapeLarge
    val press = rememberPressSource()
    val accent = if (danger) colors.velvetCrimson else colors.marqueeGold
    val container = if (enabled) accent else colors.surfaceVariant
    val content = if (enabled) {
        Color.White
    } else colors.textMuted
    Row(
        modifier = modifier
            .height(height)
            .pressScale(press)
            .neonGlow(color = accent, cornerRadius = 18.dp, interactionSource = press, enabled = enabled)
            .shadow(if (enabled) 14.dp else 0.dp, shape, ambientColor = accent, spotColor = accent)
            .clip(shape)
            .background(
                if (enabled) Brush.horizontalGradient(listOf(lerp(container, Color.White, 0.12f), container, lerp(container, com.example.ui.theme.NeonBrand.Bordo, 0.35f)))
                else Brush.linearGradient(listOf(container, container))
            )
            .clickable(interactionSource = press, indication = LocalIndication.current, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text = text, color = content, fontSize = NeonTokens.TextBodyLarge, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** İkincil eylem: yüzey dolgu + ince kenar. */
@Composable
fun NoirSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 50.dp,
    contentColor: Color = CinemaTheme.colors.textPrimary
) {
    val colors = CinemaTheme.colors
    val shape = NeonTokens.ShapeLarge
    val press = rememberPressSource()
    Row(
        modifier = modifier
            .height(height)
            .pressScale(press)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .clickable(interactionSource = press, indication = LocalIndication.current, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, color = contentColor, fontSize = NeonTokens.TextBody, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** 42 dp yuvarlak ikon düğmesi (üst çubuk). [onImage] afiş üstünde cam görünümü verir. */
@Composable
fun NoirIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onImage: Boolean = false,
    tint: Color = if (onImage) Color.White else CinemaTheme.colors.textPrimary,
    badge: (@Composable () -> Unit)? = null
) {
    val colors = CinemaTheme.colors
    // Dış kutu yalnızca 48 dp dokunma alanı; çağıranın modifier'ı (testTag dahil) tıklanabilir iç düğmeye
    // uygulanır — böylece tıklanabilir bir satırın içinde kullanıldığında etiket satıra karışmaz.
    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (onImage) Color(0x7309090D) else colors.surface)
                .border(1.dp, if (onImage) Color(0x1FFFFFFF) else colors.border, CircleShape)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        if (badge != null) {
            Box(modifier = Modifier.align(Alignment.TopEnd)) { badge() }
        }
    }
}

/** Hap şeklinde seçim çipi: seçili olan açık zemin + koyu metin (tek bakışta okunur). */
@Composable
fun NoirChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CinemaTheme.colors
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(if (selected) colors.textPrimary else colors.surface)
            .border(1.dp, if (selected) colors.textPrimary else colors.border, shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = NeonTokens.TextBody,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) colors.background else colors.textSecondary,
            maxLines = 1
        )
    }
}

/** Bölüm başlığı + isteğe bağlı sağ eylem ("Tümü"). */
@Composable
fun NoirSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
            color = CinemaTheme.colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        trailing()
    }
}

/**
 * Ana sayfa kartındaki dekoratif çark: iki noir ton dönüşümlü dilimler, altın çerçeve,
 * ampul noktaları ve logolu göbek. Statiktir (animasyon yok), bu yüzden hareket azaltma
 * ayarından etkilenmez.
 */
@Composable
fun NoirMiniWheel(modifier: Modifier = Modifier, slices: Int = 8) {
    val colors = CinemaTheme.colors
    val gold = colors.marqueeGold
    val toneA = if (colors.isDark) Color(0xFF26232D) else Color(0xFFF3EADB)
    val toneB = if (colors.isDark) Color(0xFF1A1920) else Color(0xFFE7DBC6)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f - 6.dp.toPx()
            val c = Offset(size.width / 2f, size.height / 2f)
            // yumuşak altın hale
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(gold.copy(alpha = 0.22f), Color.Transparent),
                    center = c,
                    radius = r * 1.25f
                ),
                radius = r * 1.25f,
                center = c
            )
            val sweep = 360f / slices
            for (i in 0 until slices) {
                drawArc(
                    color = if (i % 2 == 0) toneA else toneB,
                    startAngle = -90f - sweep / 2f + i * sweep,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2, r * 2)
                )
                val a = Math.toRadians((-90f - sweep / 2f + i * sweep).toDouble())
                drawLine(
                    color = colors.background,
                    start = c,
                    end = Offset(c.x + r * cos(a).toFloat(), c.y + r * sin(a).toFloat()),
                    strokeWidth = 2.dp.toPx()
                )
            }
            drawCircle(color = gold, radius = r, center = c, style = Stroke(width = 2.5.dp.toPx()))
            val bulbs = 32
            for (i in 0 until bulbs) {
                val a = Math.toRadians(i * 360.0 / bulbs)
                drawCircle(
                    color = gold.copy(alpha = if (i % 2 == 0) 0.85f else 0.35f),
                    radius = 1.6.dp.toPx(),
                    center = Offset(c.x + (r - 7.dp.toPx()) * cos(a).toFloat(), c.y + (r - 7.dp.toPx()) * sin(a).toFloat())
                )
            }
            val hub = r * 0.27f
            drawCircle(color = lerp(colors.background, Color.Black, 0.2f), radius = hub, center = c)
            drawCircle(color = gold.copy(alpha = 0.55f), radius = hub, center = c, style = Stroke(width = 1.5.dp.toPx()))
        }
        Image(
            painter = painterResource(R.drawable.brand_mark),
            contentDescription = null,
            modifier = Modifier.height(30.dp)
        )
    }
}

/** Sonuç ekranındaki "Çarkın seçimi" rozetine benzer küçük altın etiket. */
@Composable
fun NoirGoldTag(text: String, modifier: Modifier = Modifier, withLogo: Boolean = true, onImage: Boolean = false) {
    val colors = CinemaTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (onImage) Color(0xD909090D) else colors.marqueeGold.copy(alpha = 0.14f))
            .border(1.dp, colors.marqueeGold.copy(alpha = if (onImage) 0.45f else 0f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (withLogo) {
            Image(painterResource(R.drawable.brand_mark), contentDescription = null, modifier = Modifier.height(14.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text = text, color = if (onImage) Color(0xFFFF5C8A) else colors.marqueeGold, fontSize = NeonTokens.TextCaption, fontWeight = FontWeight.Bold)
    }
}

/** Alt gezinme sekmesi tanımı. */
data class NoirNavItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit
)

/**
 * Alt gezinme çubuğu: zemin rengiyle bütünleşik, üstte ince çizgi; seçili sekme açık metin +
 * altında küçük altın nokta. Sistem gezinme çubuğu boşluğunu kendisi bırakır.
 */
@Composable
fun NoirBottomBar(items: List<NoirNavItem>, modifier: Modifier = Modifier) {
    val colors = CinemaTheme.colors
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .background(colors.background.copy(alpha = 0.96f))
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        androidx.compose.material3.HorizontalDivider(color = colors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val tint = if (item.selected) colors.textPrimary else colors.textMuted
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(NeonTokens.ShapeLarge)
                        .clickable(role = Role.Tab, onClick = item.onClick)
                        .semantics { selected = item.selected }
                        .padding(vertical = 6.dp)
                        .testTag("bottom_nav_${item.key}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(item.icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(item.label, color = tint, fontSize = NeonTokens.TextLabel, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(if (item.selected) colors.marqueeGold else Color.Transparent, CircleShape)
                    )
                }
            }
        }
    }
}
