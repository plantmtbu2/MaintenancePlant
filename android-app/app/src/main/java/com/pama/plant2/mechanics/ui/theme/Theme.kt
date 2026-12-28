package com.pama.plant2.mechanics.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.pama.plant2.mechanics.domain.model.AppFontFamily
import com.pama.plant2.mechanics.domain.model.ScreenLayoutMode

private val DarkColorScheme = darkColorScheme(
    primary = IndustrialAmber,
    onPrimary = Obsidian950,
    primaryContainer = Color(0xFF452704),
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = SkyBlue500,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = Emerald500,
    onTertiary = Obsidian950,
    error = Rose500,
    onError = Color.White,
    background = Obsidian950,
    onBackground = Slate200,
    surface = Slate900,
    onSurface = Slate200,
    surfaceVariant = Slate850,
    onSurfaceVariant = Slate400,
    outline = Slate700,
    outlineVariant = Slate800
)

private val LightColorScheme = lightColorScheme(
    primary = IndustrialAmberDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF78350F),
    secondary = SkyBlue500,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF075985),
    tertiary = EmeraldDark,
    onTertiary = Color.White,
    error = RoseDark,
    onError = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = Color(0xFFE2E8F0)
)

enum class EffectiveLayoutTier {
    MOBILE, TABLET, DESKTOP
}

val LocalLayoutTier = staticCompositionLocalOf { EffectiveLayoutTier.MOBILE }

@Composable
fun Plant2Theme(
    darkTheme: Boolean = true,
    fontOption: AppFontFamily = AppFontFamily.INTER,
    baseFontSizePx: Int = 14,
    applyFontGlobally: Boolean = true,
    layoutTier: EffectiveLayoutTier = EffectiveLayoutTier.MOBILE,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = buildPlant2Typography(fontOption, baseFontSizePx, applyFontGlobally)

    CompositionLocalProvider(LocalLayoutTier provides layoutTier) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}

fun resolveEffectiveLayoutTier(mode: ScreenLayoutMode, widthDp: Int): EffectiveLayoutTier = when (mode) {
    ScreenLayoutMode.MOBILE -> EffectiveLayoutTier.MOBILE
    ScreenLayoutMode.TABLET -> EffectiveLayoutTier.TABLET
    ScreenLayoutMode.DESKTOP -> EffectiveLayoutTier.DESKTOP
    ScreenLayoutMode.AUTO -> when {
        widthDp >= 840 -> EffectiveLayoutTier.DESKTOP
        widthDp >= 600 -> EffectiveLayoutTier.TABLET
        else -> EffectiveLayoutTier.MOBILE
    }
}
