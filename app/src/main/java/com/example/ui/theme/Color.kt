package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode

@Immutable
data class AppThemePalette(
    val mode: AppThemeMode,
    val background: Color,
    val surface: Color,
    val surfaceSolid: Color,
    val surfaceElevated: Color,
    val surfaceHigher: Color,
    val well: Color,
    val dockBackground: Color,
    val border: Color,
    val cardBorderTop: Color,
    val cardBorderBottom: Color,
    val primary: Color,
    val primaryEnd: Color,
    val onPrimary: Color,
    val secondary: Color,
    val accentContainer: Color,
    val navIndicator: Color,
    val positive: Color,
    val positiveContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val gold: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val cardRadius: Dp,
    val buttonRadius: Dp,
    val dockRadius: Dp,
    val wellRadius: Dp,
    val isGlass: Boolean,
    val showAmbientOrbs: Boolean,
    val orbColor1: Color,
    val orbColor2: Color,
    val orbColor3: Color,
    val orbColor4: Color = Color.Transparent
) {
    // Cached once per palette singleton to eliminate per-recomposition Brush & Shape allocations
    val primaryBrush: Brush = Brush.linearGradient(colors = listOf(primary, primaryEnd))

    val cardBorderBrush: Brush = if (isGlass) {
        Brush.linearGradient(
            colors = listOf(
                cardBorderTop,
                Color(0x28FFFFFF),
                cardBorderBottom
            )
        )
    } else {
        Brush.verticalGradient(colors = listOf(cardBorderTop, cardBorderBottom))
    }

    val glassSurfaceBrush: Brush = Brush.linearGradient(
        colors = listOf(
            Color(0x30F0F6FF),
            Color(0x18DDE7FF)
        )
    )

    val heroBackgroundBrush: Brush = when (mode) {
        AppThemeMode.BINANCE -> Brush.verticalGradient(listOf(Color(0xFF232830), Color(0xFF1E2329)))
        AppThemeMode.SOFT_GLASS -> Brush.linearGradient(
            listOf(
                Color(0x40E6EEFF),
                Color(0x2094A3FF)
            )
        )
        AppThemeMode.FLUTTER -> Brush.linearGradient(listOf(Color(0xFF1A2842), Color(0xFF111A2C)))
        AppThemeMode.RUST -> Brush.linearGradient(listOf(Color(0xFF2B1C17), Color(0xFF1A1412)))
        AppThemeMode.REACT -> Brush.linearGradient(listOf(Color(0xFF2B281E), Color(0xFF1E222A)))
    }

    val cardShape = androidx.compose.foundation.shape.RoundedCornerShape(cardRadius)
    val buttonShape = androidx.compose.foundation.shape.RoundedCornerShape(buttonRadius)
    val wellShape = androidx.compose.foundation.shape.RoundedCornerShape(wellRadius)
    val solidCardBorderBrush: Brush = androidx.compose.ui.graphics.SolidColor(border)
}

/**
 * Exact official Binance Android dark palette.
 */
val BinancePalette = AppThemePalette(
    mode = AppThemeMode.BINANCE,
    background = Color(0xFF181A20),
    surface = Color(0xFF1E2329),
    surfaceSolid = Color(0xFF1E2329),
    surfaceElevated = Color(0xFF2B313A),
    surfaceHigher = Color(0xFF363D49),
    well = Color(0xFF0B0E11),
    dockBackground = Color(0xFA181A20),
    border = Color(0xFF2B3139),
    cardBorderTop = Color(0xFF363C47),
    cardBorderBottom = Color(0xFF23272E),
    primary = Color(0xFFFCD535),
    primaryEnd = Color(0xFFF0B90B),
    onPrimary = Color(0xFF181A20),
    secondary = Color(0xFFF0B90B),
    accentContainer = Color(0x29FCD535),
    navIndicator = Color(0x22FCD535),
    positive = Color(0xFF0ECB81),
    positiveContainer = Color(0xFF132B24),
    danger = Color(0xFFF6465D),
    dangerContainer = Color(0xFF2E161C),
    gold = Color(0xFFFCD535),
    textPrimary = Color(0xFFEAECEF),
    textSecondary = Color(0xFF848E9C),
    textTertiary = Color(0xFF5E6673),
    cardRadius = 12.dp,
    buttonRadius = 10.dp,
    dockRadius = 0.dp,
    wellRadius = 10.dp,
    isGlass = false,
    showAmbientOrbs = false,
    orbColor1 = Color.Transparent,
    orbColor2 = Color.Transparent,
    orbColor3 = Color.Transparent
)

/**
 * Liquid Glass dark refractive aesthetic with crisp specular rims,
 * translucent liquid frosted cards, and subtle ambient light fields.
 */
val SoftGlassPalette = AppThemePalette(
    mode = AppThemeMode.SOFT_GLASS,
    background = Color(0xFF070C1A),
    surface = Color(0x36DCE8FF),
    surfaceSolid = Color(0xF013203A),
    surfaceElevated = Color(0x48E8F1FF),
    surfaceHigher = Color(0x5EFFFFFF),
    well = Color(0x55060C18),
    dockBackground = Color(0x6E162642),
    border = Color(0x75CBE2FF),
    cardBorderTop = Color(0xE0FFFFFF),
    cardBorderBottom = Color(0x8090BFFF),
    primary = Color(0xFFFCD535),
    primaryEnd = Color(0xFFF0B90B),
    onPrimary = Color(0xFF14161D),
    secondary = Color(0xFF93C5FD),
    accentContainer = Color(0x36FCD535),
    navIndicator = Color(0x44FFFFFF),
    positive = Color(0xFF6EE7B7),
    positiveContainer = Color(0x3310B981),
    danger = Color(0xFFFDA4AF),
    dangerContainer = Color(0x33F43F5E),
    gold = Color(0xFFFCD535),
    textPrimary = Color(0xFFF8FAFF),
    textSecondary = Color(0xFFD8E4FA),
    textTertiary = Color(0xFFA0B6DA),
    cardRadius = 26.dp,
    buttonRadius = 22.dp,
    dockRadius = 34.dp,
    wellRadius = 16.dp,
    isGlass = true,
    showAmbientOrbs = true,
    orbColor1 = Color(0xFF38BDF8),
    orbColor2 = Color(0xFFA78BFA),
    orbColor3 = Color(0xFF2DD4BF),
    orbColor4 = Color(0xFF60A5FA)
)

/**
 * Flutter / Material 3 dark navy slate theme with signature Yellow accent.
 */
val FlutterPalette = AppThemePalette(
    mode = AppThemeMode.FLUTTER,
    background = Color(0xFF071529),
    surface = Color(0xFF0F2542),
    surfaceSolid = Color(0xFF0F2542),
    surfaceElevated = Color(0xFF17365E),
    surfaceHigher = Color(0xFF21487A),
    well = Color(0xFF050F1E),
    dockBackground = Color(0xFA0A1B33),
    border = Color(0xFF234978),
    cardBorderTop = Color(0xFF3467A6),
    cardBorderBottom = Color(0xFF183354),
    primary = Color(0xFFFCD535),
    primaryEnd = Color(0xFFF0B90B),
    onPrimary = Color(0xFF071529),
    secondary = Color(0xFF7CC4FA),
    accentContainer = Color(0x29FCD535),
    navIndicator = Color(0x26FCD535),
    positive = Color(0xFF00D2A0),
    positiveContainer = Color(0xFF0D2E2A),
    danger = Color(0xFFFF6B7A),
    dangerContainer = Color(0xFF381922),
    gold = Color(0xFFFCD535),
    textPrimary = Color(0xFFEAF4FF),
    textSecondary = Color(0xFF9AC0E8),
    textTertiary = Color(0xFF5E84AD),
    cardRadius = 22.dp,
    buttonRadius = 18.dp,
    dockRadius = 26.dp,
    wellRadius = 14.dp,
    isGlass = false,
    showAmbientOrbs = false,
    orbColor1 = Color.Transparent,
    orbColor2 = Color.Transparent,
    orbColor3 = Color.Transparent
)

/**
 * Iconic Rust dark theme (Warm charcoal-espresso with terracotta crab orange & copper).
 */
val RustPalette = AppThemePalette(
    mode = AppThemeMode.RUST,
    background = Color(0xFF141110),
    surface = Color(0xFF1F1A18),
    surfaceSolid = Color(0xFF1F1A18),
    surfaceElevated = Color(0xFF2B2420),
    surfaceHigher = Color(0xFF372E29),
    well = Color(0xFF0D0B0A),
    dockBackground = Color(0xFA171312),
    border = Color(0xFF362B26),
    cardBorderTop = Color(0xFF4B3A32),
    cardBorderBottom = Color(0xFF261E1A),
    primary = Color(0xFFF46623),
    primaryEnd = Color(0xFFCE422B),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFDEA584),
    accentContainer = Color(0x33F46623),
    navIndicator = Color(0x2EF46623),
    positive = Color(0xFF4CC38A),
    positiveContainer = Color(0xFF132A20),
    danger = Color(0xFFE5484D),
    dangerContainer = Color(0xFF34181A),
    gold = Color(0xFFDEA584),
    textPrimary = Color(0xFFF3ECE7),
    textSecondary = Color(0xFFB39F94),
    textTertiary = Color(0xFF7D6B62),
    cardRadius = 10.dp,
    buttonRadius = 9.dp,
    dockRadius = 0.dp,
    wellRadius = 8.dp,
    isGlass = false,
    showAmbientOrbs = false,
    orbColor1 = Color.Transparent,
    orbColor2 = Color.Transparent,
    orbColor3 = Color.Transparent
)

/**
 * React dark slate charcoal theme with signature Yellow accent.
 */
val ReactPalette = AppThemePalette(
    mode = AppThemeMode.REACT,
    background = Color(0xFF1D222B),
    surface = Color(0xFF2A313D),
    surfaceSolid = Color(0xFF2A313D),
    surfaceElevated = Color(0xFF363F4E),
    surfaceHigher = Color(0xFF424D5F),
    well = Color(0xFF161A21),
    dockBackground = Color(0xFA222833),
    border = Color(0xFF434D5E),
    cardBorderTop = Color(0xFF566378),
    cardBorderBottom = Color(0xFF323A47),
    primary = Color(0xFFFCD535),
    primaryEnd = Color(0xFFF0B90B),
    onPrimary = Color(0xFF16181D),
    secondary = Color(0xFF61DAFB),
    accentContainer = Color(0x29FCD535),
    navIndicator = Color(0x26FCD535),
    positive = Color(0xFF46C98E),
    positiveContainer = Color(0xFF132C25),
    danger = Color(0xFFF87171),
    dangerContainer = Color(0xFF331B1E),
    gold = Color(0xFFFCD535),
    textPrimary = Color(0xFFF6F7F9),
    textSecondary = Color(0xFFAFB8CA),
    textTertiary = Color(0xFF7B8599),
    cardRadius = 15.dp,
    buttonRadius = 12.dp,
    dockRadius = 20.dp,
    wellRadius = 12.dp,
    isGlass = false,
    showAmbientOrbs = false,
    orbColor1 = Color.Transparent,
    orbColor2 = Color.Transparent,
    orbColor3 = Color.Transparent
)

fun paletteForMode(mode: AppThemeMode): AppThemePalette = when (mode) {
    AppThemeMode.BINANCE -> BinancePalette
    AppThemeMode.SOFT_GLASS -> SoftGlassPalette
    AppThemeMode.FLUTTER -> FlutterPalette
    AppThemeMode.RUST -> RustPalette
    AppThemeMode.REACT -> ReactPalette
}

fun applyAccentOverride(
    base: AppThemePalette,
    accent: com.example.data.model.AppAccentPreset?
): AppThemePalette {
    if (accent == null) return base
    val primaryColor = Color(accent.primaryHex)
    val endColor = Color(accent.endHex)
    val secondaryColor = Color(accent.secondaryHex)
    val onPrimaryColor = if (accent.darkOnPrimary) Color(0xFF101318) else Color(0xFFFFFFFF)
    return base.copy(
        primary = primaryColor,
        primaryEnd = endColor,
        onPrimary = onPrimaryColor,
        secondary = secondaryColor,
        accentContainer = primaryColor.copy(alpha = if (base.isGlass) 0.24f else 0.17f),
        navIndicator = if (base.isGlass) primaryColor.copy(alpha = 0.26f) else primaryColor.copy(alpha = 0.16f),
        gold = primaryColor
    )
}

fun defaultAccentForMode(mode: AppThemeMode): com.example.data.model.AppAccentPreset =
    if (mode == AppThemeMode.RUST) com.example.data.model.AppAccentPreset.RUST_ORANGE
    else com.example.data.model.AppAccentPreset.YELLOW

// Legacy top-level defaults mapped cleanly to exact Binance Android palette
val OledBlack = BinancePalette.background
val TrueBlack = BinancePalette.well
val CarbonSurface = BinancePalette.surface
val GraphiteSurface = BinancePalette.surface
val ElevatedSurface = BinancePalette.surfaceElevated
val HigherSurface = BinancePalette.surfaceHigher
val RaisedTop = BinancePalette.surface
val RaisedBottom = BinancePalette.surface
val RecessedWell = BinancePalette.well
val RecessedBottom = BinancePalette.well
val RimHighlight = BinancePalette.cardBorderTop
val RimHighlightSoft = BinancePalette.border
val EdgeShadow = Color(0xFF000000)
val InnerShadowTop = Color(0xFF000000)
val InnerRimBottom = BinancePalette.border
val DockTop = BinancePalette.dockBackground
val DockBottom = BinancePalette.background
val HairlineBorder = BinancePalette.border
val FocusedBorder = BinancePalette.primary

val AuroraCyan = BinancePalette.primary
val AuroraSky = BinancePalette.primary
val AuroraIndigo = BinancePalette.primaryEnd
val AuroraViolet = BinancePalette.primaryEnd
val AuroraMagenta = BinancePalette.secondary
val AuroraMint = BinancePalette.positive
val AuroraGold = BinancePalette.gold
val AuroraRose = BinancePalette.danger

val SignalYellow = BinancePalette.primary
val AmberGold = BinancePalette.primaryEnd
val DeepAmber = BinancePalette.primaryEnd
val YellowBevelTop = BinancePalette.primary
val YellowBevelMid = BinancePalette.primaryEnd
val YellowBevelBottom = BinancePalette.primaryEnd
val YellowEdgeLip = Color(0xFF8A6B00)
val YellowRimSpecular = Color(0x55FFF0A3)
val YellowTintContainer = BinancePalette.accentContainer
val YellowNavIndicator = BinancePalette.navIndicator
val OnYellowText = BinancePalette.onPrimary

val TextPrimary = BinancePalette.textPrimary
val TextSecondary = BinancePalette.textSecondary
val TextTertiary = BinancePalette.textTertiary

val LiveGreen = BinancePalette.positive
val LiveGreenContainer = BinancePalette.positiveContainer
val DangerRed = BinancePalette.danger
val DangerRedContainer = BinancePalette.dangerContainer

val AuroraPrimaryBrush: Brush = BinancePalette.primaryBrush
val AuroraSubtleCardBorderBrush: Brush = BinancePalette.cardBorderBrush
val AuroraAccentWellBorderBrush: Brush = BinancePalette.primaryBrush
