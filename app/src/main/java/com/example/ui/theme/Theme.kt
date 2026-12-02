package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SanctuaryTeal,
    onPrimary = ParchmentSurface,
    primaryContainer = SanctuaryTealContainer,
    onPrimaryContainer = OnSanctuaryTealContainer,
    secondary = CathedralGold,
    onSecondary = ParchmentSurface,
    secondaryContainer = CathedralGoldContainer,
    onSecondaryContainer = OnCathedralGoldContainer,
    tertiary = OliveSage,
    onTertiary = ParchmentSurface,
    tertiaryContainer = OliveSageContainer,
    onTertiaryContainer = OnOliveSageContainer,
    background = AlabasterBg,
    onBackground = InkCharcoal,
    surface = ParchmentSurface,
    onSurface = InkCharcoal,
    surfaceVariant = WarmLinenSurface,
    onSurfaceVariant = MutedStone,
    surfaceContainerLowest = ParchmentSurface,
    surfaceContainerLow = AlabasterBg,
    surfaceContainer = WarmLinenSurface,
    surfaceContainerHigh = SoftStoneSurface,
    outline = HairlineOutline,
    error = LiveCrimson,
    errorContainer = LiveCrimsonContainer,
    onErrorContainer = OnLiveCrimsonContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = VespersTeal,
    onPrimary = SanctuaryTealDark,
    primaryContainer = VespersTealContainer,
    onPrimaryContainer = VespersInk,
    secondary = VespersGold,
    onSecondary = OnCathedralGoldContainer,
    secondaryContainer = VespersGoldContainer,
    onSecondaryContainer = CathedralGoldContainer,
    tertiary = OliveSageContainer,
    onTertiary = OnOliveSageContainer,
    background = VespersBg,
    onBackground = VespersInk,
    surface = VespersSurface,
    onSurface = VespersInk,
    surfaceVariant = VespersSurfaceHigh,
    onSurfaceVariant = VespersMuted,
    surfaceContainerLowest = VespersBg,
    surfaceContainerLow = VespersSurface,
    surfaceContainer = VespersSurfaceHigh,
    outline = MutedStone,
    error = LiveCrimson,
    errorContainer = LiveCrimsonContainer,
    onErrorContainer = OnLiveCrimsonContainer
)

val KoinoniaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KoinoniaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = KoinoniaTypography,
        shapes = KoinoniaShapes,
        content = content
    )
}
