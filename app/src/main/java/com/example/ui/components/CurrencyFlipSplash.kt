package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.ui.theme.AppTheme
import kotlin.math.abs

/**
 * Ultra-fast (~850ms), zero-bitmap, GPU-composited splash overlay:
 * A stylized Iranian 1,000 Toman banknote slides in, performs a smooth 3D Y-axis flip,
 * flashes softly at 90°, morphs into a US $1 bill, and cross-fades straight into the app.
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

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 660, easing = FastOutSlowInEasing)
        )
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    val t = progress.value
    // 0.00..0.22 entrance scale-up, 0.20..0.82 3D flip (0 -> 180°), 0.82..1.00 slight settle
    val flipT = ((t - 0.16f) / 0.66f).coerceIn(0f, 1f)
    val rotY = flipT * 180f
    val showDollar = rotY >= 90f
    val entryT = (t / 0.22f).coerceIn(0f, 1f)
    val billScale = 0.82f + 0.18f * entryT + if (t > 0.82f) ((t - 0.82f) / 0.18f) * 0.04f else 0f
    // Subtle golden sheen spike right at edge-on 90° crossing
    val flashAlpha = (1f - abs(rotY - 90f) / 28f).coerceIn(0f, 1f) * 0.55f

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(p.background),
        contentAlignment = Alignment.Center
    ) {
        // Subtle radial aura behind flipping banknote (GPU cheap single draw)
        Canvas(modifier = Modifier.size(300.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (showDollar) Color(0xFF4ADE80) else Color(0xFF2DD4BF)).copy(alpha = 0.18f + flashAlpha * 0.35f),
                        Color.Transparent
                    )
                )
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
                        cameraDistance = 14f * density
                        rotationY = rotY
                        scaleX = billScale
                        scaleY = billScale
                    }
                    .clip(RoundedCornerShape(14.dp))
            ) {
                if (!showDollar) {
                    IranianTomanBillFace(modifier = Modifier.fillMaxSize())
                } else {
                    // Counter-rotate inner face so "$1" reads left-to-right cleanly after crossing 90°
                    UsOneDollarBillFace(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                    )
                }

                // Soft flash overlay during 90° swap
                if (flashAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFDE68A).copy(alpha = flashAlpha))
                    )
                }
            }

            Text(
                text = "FACToR",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 3.sp,
                color = p.primary.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
private fun IranianTomanBillFace(modifier: Modifier = Modifier) {
    val bgBrush = remember {
        Brush.linearGradient(
            colors = listOf(Color(0xFF0F5E56), Color(0xFF1A7F6E), Color(0xFF135C52))
        )
    }
    Box(modifier = modifier.background(bgBrush)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Outer & inner ornate guilloché border frames
            drawRoundRect(
                color = Color(0xFFE5C87B).copy(alpha = 0.72f),
                topLeft = Offset(7f, 7f),
                size = Size(w - 14f, h - 14f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 2.2f)
            )
            drawRoundRect(
                color = Color(0xFF9DE8D6).copy(alpha = 0.35f),
                topLeft = Offset(14f, 14f),
                size = Size(w - 28f, h - 28f),
                cornerRadius = CornerRadius(7f, 7f),
                style = Stroke(width = 1.1f)
            )
            // Center turquoise-gold medallion oval
            drawOval(
                color = Color(0xFF0A4039).copy(alpha = 0.55f),
                topLeft = Offset(w * 0.25f, h * 0.14f),
                size = Size(w * 0.50f, h * 0.72f)
            )
            drawOval(
                color = Color(0xFFE5C87B).copy(alpha = 0.65f),
                topLeft = Offset(w * 0.25f, h * 0.14f),
                size = Size(w * 0.50f, h * 0.72f),
                style = Stroke(width = 1.5f)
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
                text = "۱۰۰۰",
                color = Color(0xFFF6E7B4),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "۱۰۰۰",
                    color = Color(0xFFFFF3CC),
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    lineHeight = 30.sp
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = "هزار تومان",
                    color = Color(0xFFBFF4E7),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
            Text(
                text = "۱۰۰۰",
                color = Color(0xFFF6E7B4),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun UsOneDollarBillFace(modifier: Modifier = Modifier) {
    val bgBrush = remember {
        Brush.linearGradient(
            colors = listOf(Color(0xFF3E5F47), Color(0xFF567D5C), Color(0xFF3A5741))
        )
    }
    Box(modifier = modifier.background(bgBrush)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color(0xFFD9E4C7).copy(alpha = 0.78f),
                topLeft = Offset(7f, 7f),
                size = Size(w - 14f, h - 14f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 2.4f)
            )
            drawRoundRect(
                color = Color(0xFF233827).copy(alpha = 0.60f),
                topLeft = Offset(14f, 14f),
                size = Size(w - 28f, h - 28f),
                cornerRadius = CornerRadius(7f, 7f),
                style = Stroke(width = 1.4f)
            )
            // Classic parchment center seal oval
            drawOval(
                color = Color(0xFFE7EAD6).copy(alpha = 0.90f),
                topLeft = Offset(w * 0.27f, h * 0.14f),
                size = Size(w * 0.46f, h * 0.72f)
            )
            drawOval(
                color = Color(0xFF2A422F).copy(alpha = 0.72f),
                topLeft = Offset(w * 0.27f, h * 0.14f),
                size = Size(w * 0.46f, h * 0.72f),
                style = Stroke(width = 1.8f)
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
                text = "1",
                color = Color(0xFFF1F5E5),
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$1",
                    color = Color(0xFF1E3524),
                    fontWeight = FontWeight.Black,
                    fontSize = 31.sp,
                    lineHeight = 32.sp
                )
                Text(
                    text = "ONE DOLLAR",
                    color = Color(0xFF2B4B33),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.sp,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = "1",
                color = Color(0xFFF1F5E5),
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }
    }
}
