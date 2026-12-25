package com.example.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EdgeShadow
import com.example.ui.theme.InnerRimBottom
import com.example.ui.theme.InnerShadowTop
import com.example.ui.theme.RaisedBottom
import com.example.ui.theme.RaisedTop
import com.example.ui.theme.RecessedBottom
import com.example.ui.theme.RecessedWell
import com.example.ui.theme.RimHighlight
import com.example.ui.theme.RimHighlightSoft

/**
 * Lightweight vector-rendered matte raised surface with subtle drop shadow,
 * directional vertical gradient, top specular catchlight, and beveled border.
 * Keeps scrolling smooth at 60-120fps without raster shadow bitmaps.
 */
fun Modifier.skeuoRaisedSurface(
    cornerRadius: Dp = 18.dp,
    topColor: Color = RaisedTop,
    bottomColor: Color = RaisedBottom,
    rimColor: Color = RimHighlight,
    sideBorderColor: Color = RimHighlightSoft,
    shadowColor: Color = EdgeShadow,
    elevationDp: Dp = 4.dp,
    bottomLipDp: Dp = 2.dp
): Modifier = this
    .drawBehind {
        val radius = cornerRadius.toPx()
        val elev = elevationDp.toPx()
        val lip = bottomLipDp.toPx()

        // Multi-layered soft matte drop shadow (zero blur shader lag)
        if (elev > 0f) {
            drawRoundRect(
                color = shadowColor.copy(alpha = 0.28f),
                topLeft = Offset(0f, elev * 0.9f),
                size = Size(size.width, size.height + elev * 0.45f),
                cornerRadius = CornerRadius(radius + 1f, radius + 1f)
            )
            drawRoundRect(
                color = shadowColor.copy(alpha = 0.52f),
                topLeft = Offset(0f, elev * 0.45f),
                size = Size(size.width, size.height + elev * 0.15f),
                cornerRadius = CornerRadius(radius, radius)
            )
        }

        // Physical underside thickness lip
        if (lip > 0f) {
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.72f),
                topLeft = Offset(0f, lip),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(radius, radius)
            )
        }

        // Main matte directional surface gradient
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(topColor, bottomColor)
            ),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(radius, radius)
        )
    }
    .drawWithContent {
        drawContent()
        val radius = cornerRadius.toPx()
        val strokeW = 1.dp.toPx()

        // Side / bottom subtle bevel stroke
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    rimColor.copy(alpha = 0.95f),
                    sideBorderColor.copy(alpha = 0.55f),
                    Color.Black.copy(alpha = 0.65f)
                )
            ),
            topLeft = Offset(strokeW / 2f, strokeW / 2f),
            size = Size(size.width - strokeW, size.height - strokeW),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = strokeW)
        )

        // Subtle crisp matte top catchlight line
        val inset = radius * 0.65f
        if (size.width > inset * 2f) {
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        rimColor.copy(alpha = 0.85f),
                        Color.Transparent
                    )
                ),
                start = Offset(inset, strokeW + 0.5f),
                end = Offset(size.width - inset, strokeW + 0.5f),
                strokeWidth = 1.dp.toPx()
            )
        }
    }

/**
 * Lightweight recessed cavity / sunken groove well for LCD displays,
 * text inputs, toggle tracks, and active hardware dock indicators.
 */
fun Modifier.skeuoRecessedWell(
    cornerRadius: Dp = 14.dp,
    topColor: Color = RecessedWell,
    bottomColor: Color = RecessedBottom,
    innerShadowColor: Color = InnerShadowTop,
    bottomRimColor: Color = InnerRimBottom,
    focusedRingColor: Color? = null
): Modifier = this
    .drawBehind {
        val radius = cornerRadius.toPx()

        // Deep cavity body gradient
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(topColor, bottomColor)
            ),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(radius, radius)
        )

        // Soft upper inner shadow simulating recessed depth
        val shadowDepth = (size.height * 0.24f).coerceIn(6.dp.toPx(), 18.dp.toPx())
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    innerShadowColor.copy(alpha = 0.85f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = shadowDepth
            ),
            topLeft = Offset.Zero,
            size = Size(size.width, shadowDepth),
            cornerRadius = CornerRadius(radius, radius)
        )
    }
    .drawWithContent {
        drawContent()
        val radius = cornerRadius.toPx()
        val strokeW = 1.dp.toPx()

        val borderBrush = if (focusedRingColor != null) {
            Brush.verticalGradient(
                colors = listOf(focusedRingColor.copy(alpha = 0.9f), focusedRingColor.copy(alpha = 0.6f))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.9f),
                    Color(0xFF141419),
                    bottomRimColor.copy(alpha = 0.8f)
                )
            )
        }

        drawRoundRect(
            brush = borderBrush,
            topLeft = Offset(strokeW / 2f, strokeW / 2f),
            size = Size(size.width - strokeW, size.height - strokeW),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = if (focusedRingColor != null) 1.4.dp.toPx() else strokeW)
        )
    }

/**
 * Engraved matte hardware seam divider: dark groove line above subtle lit bevel line.
 */
fun Modifier.skeuoHorizontalGroove(): Modifier = this.drawBehind {
    val lineH = 1.dp.toPx()
    drawLine(
        color = Color.Black.copy(alpha = 0.85f),
        start = Offset(0f, 0f),
        end = Offset(size.width, 0f),
        strokeWidth = lineH
    )
    drawLine(
        color = RimHighlight.copy(alpha = 0.45f),
        start = Offset(0f, lineH),
        end = Offset(size.width, lineH),
        strokeWidth = lineH
    )
}
