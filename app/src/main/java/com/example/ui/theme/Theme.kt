package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val MatteSkeuoColorScheme = darkColorScheme(
    primary = SignalYellow,
    onPrimary = OnYellowText,
    primaryContainer = YellowTintContainer,
    onPrimaryContainer = SignalYellow,
    secondary = AmberGold,
    onSecondary = OnYellowText,
    secondaryContainer = YellowNavIndicator,
    onSecondaryContainer = SignalYellow,
    tertiary = LiveGreen,
    onTertiary = OnYellowText,
    background = OledBlack,
    onBackground = TextPrimary,
    surface = OledBlack,
    onSurface = TextPrimary,
    surfaceVariant = GraphiteSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = RecessedWell,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = GraphiteSurface,
    surfaceContainerHigh = ElevatedSurface,
    surfaceContainerHighest = HigherSurface,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = DangerRed,
    onError = TextPrimary,
    errorContainer = DangerRedContainer,
    onErrorContainer = DangerRed
)

private val DollarFactorShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DollarFactorTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = MatteSkeuoColorScheme,
            typography = AppTypography,
            shapes = DollarFactorShapes,
            content = content
        )
    }
}
