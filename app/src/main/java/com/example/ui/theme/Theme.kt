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

@Immutable
data class SyllableColorPair(
    val background: Color,
    val content: Color,
)

@Immutable
data class ExtendedColors(
    val headerBar: Color,
    val headerBarEnd: Color,
    val headerIconActive: Color,
    val paperBackground: Color,
    val bannerWarm: Color,
    val tracingInk: Color,
    val lineGuide: Color,
    val lineGuideSubtle: Color,
    val success: Color,
    val successLight: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val hint: Color,
    val hintContainer: Color,
    val onHintContainer: Color,
    val star: Color,
    val glowColors: List<Color>,
    val cardBorder: Color,
    val syllablePalette: List<SyllableColorPair>,
)

private val LightExtendedColors = ExtendedColors(
    headerBar = HeaderSkyBlue,
    headerBarEnd = HeaderCyanAccent,
    headerIconActive = HeaderSkyDark,
    paperBackground = CreamPaperBackground,
    bannerWarm = SoftBannerWarm,
    tracingInk = TracingNavyInk,
    lineGuide = LineGuidePrimary,
    lineGuideSubtle = LineGuideSubtle,
    success = CheckGreen,
    successLight = CheckGreenLight,
    successContainer = CheckGreenContainer,
    onSuccessContainer = CheckGreenDark,
    hint = HoneyAccent,
    hintContainer = HoneyContainerLight,
    onHintContainer = OnHoneyContainerLight,
    star = BeeYellow,
    glowColors = listOf(GlowGreen, GlowYellow, GlowSky, GlowPink),
    cardBorder = SoftWarmBorder,
    syllablePalette = listOf(
        SyllableColorPair(SyllableSkyBg, SyllableSkyFg),
        SyllableColorPair(SyllableHoneyBg, SyllableHoneyFg),
        SyllableColorPair(SyllableMintBg, SyllableMintFg),
        SyllableColorPair(SyllablePeachBg, SyllablePeachFg),
        SyllableColorPair(SyllableLavenderBg, SyllableLavenderFg),
    ),
)

private val DarkExtendedColors = LightExtendedColors.copy(
    headerBar = HeaderSkyNight,
    headerBarEnd = DashTeal,
    paperBackground = CozyNightBackground,
    bannerWarm = Color(0xFF283A5E),
    tracingInk = Color(0xFF93C5FD),
    lineGuide = Color(0xFF60A5FA),
    lineGuideSubtle = Color(0xFF3B527A),
    cardBorder = CozyNightBorder,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = HeaderSkyBlue,
    onPrimary = Color(0xFF0A2A3B),
    primaryContainer = Color(0xFF1E4E78),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = CheckGreen,
    onSecondary = CardWhite,
    secondaryContainer = CozyNightCard,
    onSecondaryContainer = CozyNightOnBackground,
    tertiary = BeeYellow,
    onTertiary = InkDark,
    background = CozyNightBackground,
    onBackground = CozyNightOnBackground,
    surface = CozyNightBackground,
    onSurface = CozyNightOnBackground,
    surfaceVariant = CozyNightSurface,
    onSurfaceVariant = CozyNightSecondary,
    surfaceContainerLowest = CozyNightCard,
    surfaceContainerLow = CozyNightSurface,
    surfaceContainer = CozyNightCard,
    outline = CozyNightBorder,
    error = BerryRetry,
    onError = CardWhite,
    errorContainer = BerryContainerLight,
    onErrorContainer = OnBerryContainerLight,
)

private val LightColorScheme = lightColorScheme(
    primary = HeaderSkyBlue,
    onPrimary = CardWhite,
    primaryContainer = SkyBlueContainerLight,
    onPrimaryContainer = OnSkyBlueContainerLight,
    secondary = CheckGreen,
    onSecondary = CardWhite,
    secondaryContainer = SoftBannerWarm,
    onSecondaryContainer = InkDark,
    tertiary = BeeYellow,
    onTertiary = InkDark,
    background = CreamPaperBackground,
    onBackground = InkDark,
    surface = CreamPaperBackground,
    onSurface = InkDark,
    surfaceVariant = SoftBannerWarm,
    onSurfaceVariant = SlateSecondary,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFFFFCF2),
    surfaceContainer = SoftBannerWarm,
    outline = SoftWarmBorder,
    error = BerryRetry,
    onError = CardWhite,
    errorContainer = BerryContainerLight,
    onErrorContainer = OnBerryContainerLight,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun VokabeltrainerTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

val MaterialTheme.extendedColors: ExtendedColors
    @Composable
    get() = LocalExtendedColors.current
