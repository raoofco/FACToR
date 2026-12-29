package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppAccentPreset
import com.example.data.model.AppFontFamily
import com.example.data.model.AppFontSizePreset
import com.example.data.model.AppThemeMode

val LocalAppPalette = staticCompositionLocalOf<AppThemePalette> {
    applyAccentOverride(ReactPalette, AppAccentPreset.YOUTUBE_RED)
}

object AppTheme {
    val palette: AppThemePalette
        @Composable get() = LocalAppPalette.current
}

@Composable
fun FactorTheme(
    themeMode: AppThemeMode = AppThemeMode.REACT,
    accentPreset: AppAccentPreset? = AppAccentPreset.YOUTUBE_RED,
    appFontFamily: AppFontFamily = AppFontFamily.VAZIRMATN,
    appFontSizePreset: AppFontSizePreset = AppFontSizePreset.NORMAL,
    appFontBold: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = remember(themeMode, accentPreset) {
        applyAccentOverride(paletteForMode(themeMode), accentPreset)
    }
    val typography = remember(appFontFamily, appFontSizePreset, appFontBold) {
        buildAppTypography(
            fontPreset = appFontFamily,
            sizePreset = appFontSizePreset,
            boldEnabled = appFontBold
        )
    }
    val colorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.accentContainer,
        onPrimaryContainer = palette.primary,
        secondary = palette.secondary,
        onSecondary = palette.onPrimary,
        secondaryContainer = palette.navIndicator,
        onSecondaryContainer = palette.textPrimary,
        tertiary = palette.positive,
        onTertiary = palette.onPrimary,
        background = palette.background,
        onBackground = palette.textPrimary,
        surface = palette.background,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surface,
        onSurfaceVariant = palette.textSecondary,
        surfaceContainerLowest = palette.well,
        surfaceContainerLow = palette.surface,
        surfaceContainer = palette.surfaceSolid,
        surfaceContainerHigh = palette.surfaceElevated,
        surfaceContainerHighest = palette.surfaceHigher,
        outline = palette.border,
        outlineVariant = palette.border,
        error = palette.danger,
        onError = palette.textPrimary,
        errorContainer = palette.dangerContainer,
        onErrorContainer = palette.danger
    )
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(palette.wellRadius * 0.7f),
        small = RoundedCornerShape(palette.wellRadius),
        medium = RoundedCornerShape(palette.cardRadius),
        large = RoundedCornerShape(palette.cardRadius + 4.dp),
        extraLarge = RoundedCornerShape(28.dp)
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalAppPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
