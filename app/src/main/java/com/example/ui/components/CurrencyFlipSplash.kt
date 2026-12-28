package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppTheme
import kotlin.math.abs

// Balanced YouTube-inspired easing: snappy pop-in, smooth readable middle flip, crisp settle
private val FlipEase = CubicBezierEasing(0.32f, 0.0f, 0.22f, 1f)

/**
 * Silky, immediate GPU-composited entry animation:
 * - Waits 2 clean rendered frames before starting the clock so t=0 is genuinely shown (never jumps to middle).
 * - Pre-mounts both banknote faces for zero mid-flip inflation/jank.
 * - Supports instant tap-to-skip for an interactive, YouTube-snappy feel.
 */
@Composable
fun CurrencyFlipSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val density = LocalDensity.current.density

    val progress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    var skipRequested by remember { mutableStateOf(false) }

    val tomanAura = remember {
        Brush.radialGradient(listOf(Color(0xFF2DD4BF).copy(alpha = 0.26f), Color.Transparent))
    }
    val dollarAura = remember {
        Brush.radialGradient(listOf(Color(0xFF4ADE80).copy(alpha = 0.30f), Color.Transparent))
    }
    val tomanBg = remember {
        Brush.linearGradient(listOf(Color(0xFF0F5E56), Color(0xFF1A7F6E), Color(0xFF135C52)))
    }
    val dollarBg = remember {
        Brush.linearGradient(listOf(Color(0xFF3E5F47), Color(0xFF567D5C), Color(0xFF3A5741)))
    }

    LaunchedEffect(skipRequested) {
        if (skipRequested) {
            overlayAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
            onFinished()
            return@LaunchedEffect
        }
        // Let Compose render the initial frame cleanly before advancing the animation clock
        withFrameNanos { }
        withFrameNanos { }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1120, easing = FlipEase)
        )
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    fun flipRotationY(): Float {
        val flipT = ((progress.value - 0.12f) / 0.68f).coerceIn(0f, 1f)
        return flipT * 180f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(p.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { skipRequested = true },
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.size(320.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = if (flipRotationY() < 90f) 1f else 0f }
                    .background(tomanAura)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = if (flipRotationY() >= 90f) 1f else 0f }
                    .background(dollarAura)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 248.dp, height = 118.dp)
                    .graphicsLayer {
                        val t = progress.value
                        val entryT = (t / 0.22f).coerceIn(0f, 1f)
                        val settleT = if (t > 0.78f) ((t - 0.78f) / 0.22f) else 0f
                        val exitExpand = (1f - overlayAlpha.value) * 0.08f
                        val scale = 0.78f + 0.22f * entryT + 0.04f * settleT + exitExpand
                        cameraDistance = 14f * density
                        rotationY = flipRotationY()
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(14.dp))
            ) {
                BanknoteFace(
                    bgBrush = tomanBg,
                    outerBorderColor = Color(0xFFE5C87B).copy(alpha = 0.72f),
                    innerBorderColor = Color(0xFF9DE8D6).copy(alpha = 0.35f),
                    ovalFillColor = Color(0xFF0A4039).copy(alpha = 0.55f),
                    ovalStrokeColor = Color(0xFFE5C87B).copy(alpha = 0.65f),
                    ovalWidthFraction = 0.50f,
                    cornerLabel = "۱۰۰۰",
                    cornerLabelColor = Color(0xFFF6E7B4),
                    cornerLabelSize = 15f,
                    mainLabel = "۱۰۰۰",
                    mainLabelColor = Color(0xFFFFF3CC),
                    mainLabelSize = 28f,
                    subLabel = "هزار تومان",
                    subLabelColor = Color(0xFFBFF4E7),
                    subLabelSize = 11f,
                    subLabelSpacing = 0f,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = if (flipRotationY() < 90f) 1f else 0f }
                )

                BanknoteFace(
                    bgBrush = dollarBg,
                    outerBorderColor = Color(0xFFD9E4C7).copy(alpha = 0.78f),
                    innerBorderColor = Color(0xFF233827).copy(alpha = 0.60f),
                    ovalFillColor = Color(0xFFE7EAD6).copy(alpha = 0.90f),
                    ovalStrokeColor = Color(0xFF2A422F).copy(alpha = 0.72f),
                    ovalWidthFraction = 0.46f,
                    cornerLabel = "1",
                    cornerLabelColor = Color(0xFFF1F5E5),
                    cornerLabelSize = 18f,
                    mainLabel = "$1",
                    mainLabelColor = Color(0xFF1E3524),
                    mainLabelSize = 31f,
                    subLabel = "ONE DOLLAR",
                    subLabelColor = Color(0xFF2B4B33),
                    subLabelSize = 8f,
                    subLabelSpacing = 1f,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationY = 180f
                            alpha = if (flipRotationY() >= 90f) 1f else 0f
                        }
                )

                // Soft golden sheen peaking strictly at edge-on 90° crossing
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = (1f - abs(flipRotationY() - 90f) / 30f).coerceIn(0f, 1f) * 0.52f
                        }
                        .background(Color(0xFFFDE68A))
                )
            }

            Text(
                text = "FACToR",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 3.sp,
                color = p.primary.copy(alpha = 0.94f),
                modifier = Modifier.graphicsLayer {
                    val textT = (progress.value / 0.25f).coerceIn(0f, 1f)
                    alpha = 0.35f + 0.65f * textT
                    translationY = (1f - textT) * 10f
                }
            )
        }
    }
}

@Composable
private fun BanknoteFace(
    bgBrush: Brush,
    outerBorderColor: Color,
    innerBorderColor: Color,
    ovalFillColor: Color,
    ovalStrokeColor: Color,
    ovalWidthFraction: Float,
    cornerLabel: String,
    cornerLabelColor: Color,
    cornerLabelSize: Float,
    mainLabel: String,
    mainLabelColor: Color,
    mainLabelSize: Float,
    subLabel: String,
    subLabelColor: Color,
    subLabelSize: Float,
    subLabelSpacing: Float,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.background(bgBrush)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = outerBorderColor,
                topLeft = Offset(7f, 7f),
                size = Size(w - 14f, h - 14f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 2.2f)
            )
            drawRoundRect(
                color = innerBorderColor,
                topLeft = Offset(14f, 14f),
                size = Size(w - 28f, h - 28f),
                cornerRadius = CornerRadius(7f, 7f),
                style = Stroke(width = 1.2f)
            )
            val ovalLeft = w * (1f - ovalWidthFraction) * 0.5f
            val ovalSize = Size(w * ovalWidthFraction, h * 0.72f)
            drawOval(
                color = ovalFillColor,
                topLeft = Offset(ovalLeft, h * 0.14f),
                size = ovalSize
            )
            drawOval(
                color = ovalStrokeColor,
                topLeft = Offset(ovalLeft, h * 0.14f),
                size = ovalSize,
                style = Stroke(width = 1.6f)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = cornerLabel,
                color = cornerLabelColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = cornerLabelSize.sp
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = mainLabel,
                    color = mainLabelColor,
                    fontWeight = FontWeight.Black,
                    fontSize = mainLabelSize.sp,
                    lineHeight = (mainLabelSize + 2f).sp
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subLabel,
                    color = subLabelColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = subLabelSize.sp,
                    letterSpacing = subLabelSpacing.sp
                )
            }
            Text(
                text = cornerLabel,
                color = cornerLabelColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = cornerLabelSize.sp
            )
        }
    }
}
