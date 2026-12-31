package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.ThemePreset

@Immutable
data class SmartEduTokens(
    val navyDeep: Color,
    val navyMid: Color,
    val gold: Color,
    val goldBright: Color,
    val goldContainer: Color,
    val goldBorder: Color,
    val onGold: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val live: Color,
    val liveSoft: Color,
    val subtleOutline: Color
)

val LocalSmartEduTokens = staticCompositionLocalOf {
    SmartEduTokens(
        navyDeep = NavyDeep,
        navyMid = NavyMedium,
        gold = GoldPrimary,
        goldBright = GoldBright,
        goldContainer = GoldContainer,
        goldBorder = GoldBorder,
        onGold = OnGold,
        success = SuccessGreen,
        successContainer = SuccessContainerLight,
        warning = WarningAmber,
        warningContainer = WarningContainerLight,
        live = LiveRed,
        liveSoft = LiveRedSoft,
        subtleOutline = LightOutlineSubtle
    )
}

private val NavyGoldLightScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavyDeep,
    secondary = GoldPrimary,
    onSecondary = OnGold,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGold,
    tertiary = NavyLight,
    onTertiary = Color.White,
    tertiaryContainer = NavyContainerStrong,
    onTertiaryContainer = NavyDeep,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7A1710)
)

private val RoyalGoldLightScheme = lightColorScheme(
    primary = Color(0xFF1A3A7A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE7FA),
    onPrimaryContainer = Color(0xFF0A1D47),
    secondary = Color(0xFFD4A017),
    onSecondary = OnGold,
    secondaryContainer = Color(0xFFFFF6DC),
    onSecondaryContainer = OnGold,
    tertiary = Color(0xFF335CA8),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE4ECFA),
    onTertiaryContainer = Color(0xFF0A1D47),
    background = Color(0xFFF6F8FC),
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = Color(0xFFEAEFF8),
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7A1710)
)

private val MidnightGoldDarkScheme = darkColorScheme(
    primary = GoldLight,
    onPrimary = NavyDeep,
    primaryContainer = NavyMedium,
    onPrimaryContainer = Color(0xFFEAF0FC),
    secondary = GoldBright,
    onSecondary = OnGold,
    secondaryContainer = Color(0xFF3E2D07),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = Color(0xFF93B4F5),
    onTertiary = NavyDeep,
    tertiaryContainer = DarkSurfaceVariant,
    onTertiaryContainer = Color(0xFFDCE8FF),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineSubtle,
    error = ErrorCrimsonDark,
    onError = Color(0xFF450A0A),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

val SmartEduShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object SmartEduThemeDefaults {
    val tokens: SmartEduTokens
        @Composable get() = LocalSmartEduTokens.current
}

@Composable
fun SmartEduTheme(
    preset: ThemePreset = ThemePreset.NAVY_GOLD,
    content: @Composable () -> Unit
) {
    val colorScheme = when (preset) {
        ThemePreset.NAVY_GOLD -> NavyGoldLightScheme
        ThemePreset.ROYAL_GOLD -> RoyalGoldLightScheme
        ThemePreset.MIDNIGHT_GOLD -> MidnightGoldDarkScheme
    }
    val tokens = when (preset) {
        ThemePreset.MIDNIGHT_GOLD -> SmartEduTokens(
            navyDeep = Color(0xFF061026),
            navyMid = Color(0xFF132852),
            gold = GoldLight,
            goldBright = GoldBright,
            goldContainer = Color(0xFF3A2C08),
            goldBorder = Color(0xFF7A5D18),
            onGold = OnGold,
            success = SuccessGreenDark,
            successContainer = SuccessContainerDark,
            warning = WarningAmberDark,
            warningContainer = WarningContainerDark,
            live = Color(0xFFF87171),
            liveSoft = Color(0xFF4C1414),
            subtleOutline = DarkOutlineSubtle
        )
        ThemePreset.ROYAL_GOLD -> SmartEduTokens(
            navyDeep = Color(0xFF102A63),
            navyMid = Color(0xFF1E4494),
            gold = Color(0xFFD4A017),
            goldBright = Color(0xFFF2C230),
            goldContainer = Color(0xFFFFF6DC),
            goldBorder = Color(0xFFE7CA70),
            onGold = OnGold,
            success = SuccessGreen,
            successContainer = SuccessContainerLight,
            warning = WarningAmber,
            warningContainer = WarningContainerLight,
            live = LiveRed,
            liveSoft = LiveRedSoft,
            subtleOutline = LightOutlineSubtle
        )
        ThemePreset.NAVY_GOLD -> SmartEduTokens(
            navyDeep = NavyDeep,
            navyMid = NavyMedium,
            gold = GoldPrimary,
            goldBright = GoldBright,
            goldContainer = GoldContainer,
            goldBorder = GoldBorder,
            onGold = OnGold,
            success = SuccessGreen,
            successContainer = SuccessContainerLight,
            warning = WarningAmber,
            warningContainer = WarningContainerLight,
            live = LiveRed,
            liveSoft = LiveRedSoft,
            subtleOutline = LightOutlineSubtle
        )
    }

    CompositionLocalProvider(LocalSmartEduTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SmartEduTypography,
            shapes = SmartEduShapes,
            content = content
        )
    }
}
