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
    val primaryBrush: Brush
        get() = Brush.linearGradient(colors = listOf(primary, primaryEnd))

    val cardBorderBrush: Brush
        get() = if (isGlass) {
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

    val glassSurfaceBrush: Brush
        get() = Brush.linearGradient(
            colors = listOf(
                Color(0x3DF0F6FF),
                Color(0x1EE8ECFF),
                Color(0x17DDE7FF)
            )
        )

    val heroBackgroundBrush: Brush
        get() = when (mode) {
            AppThemeMode.BINANCE -> Brush.verticalGradient(listOf(Color(0xFF232830), Color(0xFF1E2329)))
            AppThemeMode.SOFT_GLASS -> Brush.linearGradient(
                listOf(
                    Color(0x52E6EEFF),
                    Color(0x2AC4B5FD),
                    Color(0x3660A5FA)
                )
            )
            AppThemeMode.FLUTTER -> Brush.linearGradient(listOf(Color(0xFF142744), Color(0xFF0E1B30)))
            AppThemeMode.RUST -> Brush.linearGradient(listOf(Color(0xFF2B1C17), Color(0xFF1A1412)))
            AppThemeMode.REACT -> Brush.linearGradient(listOf(Color(0xFF1B2B36), Color(0xFF1C2027)))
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
 * Layered pastel SoftGlass dark frosted aesthetic with luminous diagonal rims
 * and softly drifting iridescent ambient light fields.
 */
val SoftGlassPalette = AppThemePalette(
    mode = AppThemeMode.SOFT_GLASS,
    background = Color(0xFF0C1120),
    surface = Color(0x2EEDF2FF),
    surfaceSolid = Color(0xEE182136),
    surfaceElevated = Color(0x3DFFFFFF),
    surfaceHigher = Color(0x4FFFFFFF),
    well = Color(0x420A1022),
    dockBackground = Color(0x4D1E2942),
    border = Color(0x42E2ECFF),
    cardBorderTop = Color(0x99FFFFFF),
    cardBorderBottom = Color(0x52B4D2FF),
    primary = Color(0xFF60A5FA),
    primaryEnd = Color(0xFFA78BFA),
    onPrimary = Color(0xFF081021),
    secondary = Color(0xFFF9A8D4),
    accentContainer = Color(0x3B7CC4FF),
    navIndicator = Color(0x47FFFFFF),
    positive = Color(0xFF6EE7B7),
    positiveContainer = Color(0x3310B981),
    danger = Color(0xFFFDA4AF),
    dangerContainer = Color(0x33F43F5E),
    gold = Color(0xFFFDE68A),
    textPrimary = Color(0xFFF8FAFF),
    textSecondary = Color(0xFFD5DEF2),
    textTertiary = Color(0xFF9FB0D0),
    cardRadius = 24.dp,
    buttonRadius = 22.dp,
    dockRadius = 32.dp,
    wellRadius = 16.dp,
    isGlass = true,
    showAmbientOrbs = true,
    orbColor1 = Color(0xFF7CC4FF),
    orbColor2 = Color(0xFFB497FF),
    orbColor3 = Color(0xFFF9A8D4),
    orbColor4 = Color(0xFF6EE7B7)
)

/**
 * Official Flutter / Material 3 dark brand theme (Sky Blue & Deep Navy Slate).
 */
val FlutterPalette = AppThemePalette(
    mode = AppThemeMode.FLUTTER,
    background = Color(0xFF0B1220),
    surface = Color(0xFF131C2E),
    surfaceSolid = Color(0xFF131C2E),
    surfaceElevated = Color(0xFF1C2942),
    surfaceHigher = Color(0xFF243452),
    well = Color(0xFF0E1626),
    dockBackground = Color(0xFF101829),
    border = Color(0xFF243350),
    cardBorderTop = Color(0xFF31476E),
    cardBorderBottom = Color(0xFF1B2740),
    primary = Color(0xFF54C5F8),
    primaryEnd = Color(0xFF0175C2),
    onPrimary = Color(0xFF041C32),
    secondary = Color(0xFF13B9FD),
    accentContainer = Color(0xFF0F3559),
    navIndicator = Color(0xFF0F3D6B),
    positive = Color(0xFF00D2A0),
    positiveContainer = Color(0xFF0D2E2A),
    danger = Color(0xFFFF6B7A),
    dangerContainer = Color(0xFF381922),
    gold = Color(0xFF81D4FA),
    textPrimary = Color(0xFFEAF2FF),
    textSecondary = Color(0xFF9FB2CC),
    textTertiary = Color(0xFF677B98),
    cardRadius = 20.dp,
    buttonRadius = 16.dp,
    dockRadius = 24.dp,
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
 * Official react.dev dark theme (Deep slate charcoal with luminous React Cyan).
 */
val ReactPalette = AppThemePalette(
    mode = AppThemeMode.REACT,
    background = Color(0xFF16181D),
    surface = Color(0xFF23272F),
    surfaceSolid = Color(0xFF23272F),
    surfaceElevated = Color(0xFF2D333E),
    surfaceHigher = Color(0xFF373E4B),
    well = Color(0xFF111317),
    dockBackground = Color(0xFA191C22),
    border = Color(0xFF343A46),
    cardBorderTop = Color(0xFF424A59),
    cardBorderBottom = Color(0xFF2A2F3A),
    primary = Color(0xFF58C4DC),
    primaryEnd = Color(0xFF149ECA),
    onPrimary = Color(0xFF0A1B24),
    secondary = Color(0xFF61DAFB),
    accentContainer = Color(0x2958C4DC),
    navIndicator = Color(0x2958C4DC),
    positive = Color(0xFF46C98E),
    positiveContainer = Color(0xFF132C25),
    danger = Color(0xFFF87171),
    dangerContainer = Color(0xFF331B1E),
    gold = Color(0xFF61DAFB),
    textPrimary = Color(0xFFF6F7F9),
    textSecondary = Color(0xFF99A1B3),
    textTertiary = Color(0xFF6B7280),
    cardRadius = 16.dp,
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
