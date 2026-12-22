package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * "Premium Neon Cinema" tasarım belirteçleri. Yeni ve yenilenen ekranlar ölçüleri buradan alır;
 * böylece her ekran aynı uygulamanın parçası gibi görünür.
 *
 * Renkler: [NeonBrand]. Yazı ölçekleri: MaterialTheme.typography (Type.kt). Süreler: [CinemaMotion].
 */
object NeonTokens {
    /** Marka sloganı. */
    const val SLOGAN = "Karar verme. Eğlenceyi başlat."

    // Boşluklar (8 dp ızgarası)
    val ScreenPadding = 20.dp
    val SectionGap = 28.dp
    val ItemGap = 12.dp
    val InnerPadding = 16.dp

    // Köşeler: 4 değer
    val RadiusSmall = 8.dp
    val RadiusMedium = 14.dp
    val RadiusLarge = 18.dp
    val RadiusSheet = 28.dp
    val ShapeSmall = RoundedCornerShape(RadiusSmall)
    val ShapeMedium = RoundedCornerShape(RadiusMedium)
    val ShapeLarge = RoundedCornerShape(RadiusLarge)
    val ShapeSheet = RoundedCornerShape(RadiusSheet)

    // Afiş genişlikleri (oran her zaman 2:3)
    val PosterSmall = 104.dp
    val PosterMedium = 148.dp
    val PosterLarge = 200.dp
    const val POSTER_RATIO = 2f / 3f

    // Düğme yükseklikleri
    val ButtonHeight = 52.dp
    val ButtonHeightSmall = 44.dp

    // Yazı ölçeği: 10 adım (eski ekranlardaki 23 farklı boyut buna indirildi)
    val TextMicro = 10.sp
    val TextLabel = 11.sp
    val TextCaption = 12.sp
    val TextBody = 14.sp
    val TextBodyLarge = 16.sp
    val TextTitleSmall = 18.sp
    val TextTitle = 20.sp
    val TextTitleLarge = 24.sp
    val TextDisplay = 28.sp
    val TextHero = 36.sp

    // Animasyon süreleri (ms)
    const val MotionFast = 180
    const val MotionMedium = 300
    const val MotionSlow = 450
}
