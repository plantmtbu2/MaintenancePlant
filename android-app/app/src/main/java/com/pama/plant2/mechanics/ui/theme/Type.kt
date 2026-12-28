package com.pama.plant2.mechanics.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pama.plant2.mechanics.domain.model.AppFontFamily

fun resolveFontFamily(option: AppFontFamily): FontFamily = when (option) {
    AppFontFamily.JETBRAINS_MONO -> FontFamily.Monospace
    AppFontFamily.ROBOTO,
    AppFontFamily.INTER,
    AppFontFamily.PLUS_JAKARTA,
    AppFontFamily.SPACE_GROTESK,
    AppFontFamily.MANROPE,
    AppFontFamily.OPEN_SANS,
    AppFontFamily.LATO,
    AppFontFamily.POPPINS -> FontFamily.SansSerif
}

fun buildPlant2Typography(
    fontOption: AppFontFamily = AppFontFamily.INTER,
    baseFontSizePx: Int = 14,
    applyFontGlobally: Boolean = true
): Typography {
    val scale = baseFontSizePx.coerceIn(12, 22) / 14f
    val mainFont = resolveFontFamily(fontOption)
    val monoOrMain = if (applyFontGlobally && fontOption == AppFontFamily.JETBRAINS_MONO) {
        FontFamily.Monospace
    } else mainFont

    return Typography(
        headlineMedium = TextStyle(
            fontFamily = mainFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (22f * scale).sp,
            lineHeight = (28f * scale).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = mainFont,
            fontWeight = FontWeight.Bold,
            fontSize = (19f * scale).sp,
            lineHeight = (25f * scale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = mainFont,
            fontWeight = FontWeight.Bold,
            fontSize = (17f * scale).sp,
            lineHeight = (23f * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = mainFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (15f * scale).sp,
            lineHeight = (21f * scale).sp
        ),
        titleSmall = TextStyle(
            fontFamily = mainFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13.5f * scale).sp,
            lineHeight = (19f * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = monoOrMain,
            fontWeight = FontWeight.Normal,
            fontSize = (14.5f * scale).sp,
            lineHeight = (20f * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = monoOrMain,
            fontWeight = FontWeight.Normal,
            fontSize = (13.5f * scale).sp,
            lineHeight = (19f * scale).sp
        ),
        bodySmall = TextStyle(
            fontFamily = monoOrMain,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * scale).sp,
            lineHeight = (16f * scale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = mainFont,
            fontWeight = FontWeight.Bold,
            fontSize = (13f * scale).sp,
            lineHeight = (18f * scale).sp,
            fontFeatureSettings = "tnum"
        ),
        labelMedium = TextStyle(
            fontFamily = mainFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (11.5f * scale).sp,
            lineHeight = (15f * scale).sp,
            fontFeatureSettings = "tnum"
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = (10.5f * scale).sp,
            lineHeight = (14f * scale).sp,
            fontFeatureSettings = "tnum"
        )
    )
}
