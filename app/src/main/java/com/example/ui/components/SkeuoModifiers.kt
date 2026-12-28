package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppTheme

/**
 * Lightweight theme-aware surface modifier.
 * Reads [AppTheme.palette] directly so switching between Binance, iPhone Glass, and FlClash
 * updates every surface, radius, and border instantly at 60-120fps.
 */
@Composable
fun Modifier.skeuoRaisedSurface(
    cornerRadius: Dp = AppTheme.palette.cardRadius,
    topColor: Color = AppTheme.palette.surface,
    bottomColor: Color = AppTheme.palette.surface,
    rimColor: Color = AppTheme.palette.cardBorderTop,
    sideBorderColor: Color = AppTheme.palette.cardBorderBottom,
    shadowColor: Color = Color.Transparent,
    elevationDp: Dp = 0.dp,
    bottomLipDp: Dp = 0.dp
): Modifier {
    val palette = AppTheme.palette
    val shape = if (cornerRadius == palette.cardRadius) {
        palette.cardShape
    } else {
        androidx.compose.runtime.remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    }
    val bgMod = if (topColor == bottomColor) {
        Modifier.background(color = topColor, shape = shape)
    } else {
        val brush = androidx.compose.runtime.remember(topColor, bottomColor) {
            Brush.verticalGradient(listOf(topColor, bottomColor))
        }
        Modifier.background(brush = brush, shape = shape)
    }
    val borderMod = if (rimColor == palette.cardBorderTop && sideBorderColor == palette.cardBorderBottom) {
        Modifier.border(width = 1.dp, color = if (palette.isGlass) palette.cardBorderTop.copy(alpha = 0.36f) else palette.border, shape = shape)
    } else {
        Modifier.border(width = 1.dp, color = rimColor.copy(alpha = 0.5f), shape = shape)
    }
    return this
        .clip(shape)
        .then(bgMod)
        .then(borderMod)
}

/**
 * Theme-aware recessed well for inputs, displays, badges, and segmented tracks.
 */
@Composable
fun Modifier.skeuoRecessedWell(
    cornerRadius: Dp = AppTheme.palette.wellRadius,
    topColor: Color = AppTheme.palette.well,
    bottomColor: Color = AppTheme.palette.well,
    innerShadowColor: Color = Color.Transparent,
    bottomRimColor: Color = AppTheme.palette.border,
    focusedRingColor: Color? = null
): Modifier {
    val palette = AppTheme.palette
    val shape = if (cornerRadius == palette.wellRadius) palette.wellShape else RoundedCornerShape(cornerRadius)
    val strokeColor = focusedRingColor ?: bottomRimColor
    return this
        .clip(shape)
        .background(color = topColor, shape = shape)
        .border(width = 1.dp, color = strokeColor, shape = shape)
}

/**
 * Theme-aware top hairline divider for bottom docks.
 */
@Composable
fun Modifier.skeuoHorizontalGroove(): Modifier {
    val lineColor = AppTheme.palette.border
    return this.drawBehind {
        drawLine(
            color = lineColor,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 1.dp.toPx()
        )
    }
}
