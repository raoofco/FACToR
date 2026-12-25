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
    val orbColor3: Color
) {
    val primaryBrush: Brush
        get() = Brush.linearGradient(colors = listOf(primary, primaryEnd))

    val cardBorderBrush: Brush
        get() = Brush.verticalGradient(colors = listOf(cardBorderTop, cardBorderBottom))

    val heroBackgroundBrush: Brush
        get() = when (mode) {
            AppThemeMode.BINANCE -> Brush.verticalGradient(listOf(Color(0xFF232830), Color(0xFF1E2329)))
            AppThemeMode.IPHONE_GLASS -> Brush.linearGradient(listOf(Color(0x47FFFFFF), Color(0x2194A3B8), Color(0x2E0A84FF)))
            AppThemeMode.FLCLASH -> Brush.linearGradient(listOf(Color(0xFF232836), Color(0xFF1B1F29)))
        }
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
 * iPhone-inspired dark Liquid Glass translucent palette.
 */
val IphoneGlassPalette = AppThemePalette(
    mode = AppThemeMode.IPHONE_GLASS,
    background = Color(0xFF0B0F1A),
    surface = Color(0x26FFFFFF),
    surfaceSolid = Color(0xEE182032),
    surfaceElevated = Color(0x33FFFFFF),
    surfaceHigher = Color(0x42FFFFFF),
    well = Color(0x33050811),
    dockBackground = Color(0x401E293B),
    border = Color(0x38FFFFFF),
    cardBorderTop = Color(0x66FFFFFF),
    cardBorderBottom = Color(0x1CFFFFFF),
    primary = Color(0xFF0A84FF),
    primaryEnd = Color(0xFF5AC8FA),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF64D2FF),
    accentContainer = Color(0x330A84FF),
    navIndicator = Color(0x3BFFFFFF),
    positive = Color(0xFF30D158),
    positiveContainer = Color(0x2E30D158),
    danger = Color(0xFFFF453A),
    dangerContainer = Color(0x2EFF453A),
    gold = Color(0xFFFFD60A),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFD1D9E6),
    textTertiary = Color(0xFF8E9BB0),
    cardRadius = 24.dp,
    buttonRadius = 22.dp,
    dockRadius = 30.dp,
    wellRadius = 16.dp,
    isGlass = true,
    showAmbientOrbs = true,
    orbColor1 = Color(0xFF0A84FF),
    orbColor2 = Color(0xFF5E5CE6),
    orbColor3 = Color(0xFF30D158)
)

/**
 * FlClash 0.9.7 inspired Material You / Superellipse M3 dark palette.
 */
val FlClashPalette = AppThemePalette(
    mode = AppThemeMode.FLCLASH,
    background = Color(0xFF111318),
    surface = Color(0xFF1D2026),
    surfaceSolid = Color(0xFF1D2026),
    surfaceElevated = Color(0xFF282B33),
    surfaceHigher = Color(0xFF323640),
    well = Color(0xFF15181E),
    dockBackground = Color(0xFF1A1D24),
    border = Color(0xFF2E323C),
    cardBorderTop = Color(0xFF363B47),
    cardBorderBottom = Color(0xFF252932),
    primary = Color(0xFFA8C7FA),
    primaryEnd = Color(0xFF7CACF8),
    onPrimary = Color(0xFF062E6F),
    secondary = Color(0xFF7CE0C3),
    accentContainer = Color(0xFF284777),
    navIndicator = Color(0xFF284777),
    positive = Color(0xFF7CE0C3),
    positiveContainer = Color(0xFF163830),
    danger = Color(0xFFFFB4AB),
    dangerContainer = Color(0xFF4E2326),
    gold = Color(0xFFF5C963),
    textPrimary = Color(0xFFE2E2E9),
    textSecondary = Color(0xFFA8ABB8),
    textTertiary = Color(0xFF747886),
    cardRadius = 20.dp,
    buttonRadius = 16.dp,
    dockRadius = 22.dp,
    wellRadius = 14.dp,
    isGlass = false,
    showAmbientOrbs = false,
    orbColor1 = Color.Transparent,
    orbColor2 = Color.Transparent,
    orbColor3 = Color.Transparent
)

fun paletteForMode(mode: AppThemeMode): AppThemePalette = when (mode) {
    AppThemeMode.BINANCE -> BinancePalette
    AppThemeMode.IPHONE_GLASS -> IphoneGlassPalette
    AppThemeMode.FLCLASH -> FlClashPalette
}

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
