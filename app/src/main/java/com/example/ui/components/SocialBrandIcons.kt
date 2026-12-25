package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Modern crisp brand & contact vector marks rendered cleanly via Compose Canvas
 * (no external drawable bloat, sharp at every DPI).
 */
@Composable
fun PhoneBrandIcon(
    size: Dp = 26.dp,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF34D058), Color(0xFF159B38))
            ),
            cornerRadius = CornerRadius(radius, radius),
            alpha = alpha
        )
        val path = Path().apply {
            moveTo(w * 0.34f, h * 0.25f)
            lineTo(w * 0.43f, h * 0.25f)
            lineTo(w * 0.47f, h * 0.39f)
            lineTo(w * 0.39f, h * 0.45f)
            cubicTo(w * 0.43f, h * 0.54f, w * 0.46f, h * 0.57f, w * 0.55f, h * 0.61f)
            lineTo(w * 0.61f, h * 0.53f)
            lineTo(w * 0.75f, h * 0.57f)
            lineTo(w * 0.75f, h * 0.66f)
            cubicTo(w * 0.75f, h * 0.72f, w * 0.70f, h * 0.76f, w * 0.63f, h * 0.75f)
            cubicTo(w * 0.42f, h * 0.71f, w * 0.29f, h * 0.58f, w * 0.25f, h * 0.37f)
            cubicTo(w * 0.24f, h * 0.30f, w * 0.28f, h * 0.25f, w * 0.34f, h * 0.25f)
            close()
        }
        drawPath(path = path, color = Color.White.copy(alpha = alpha))
    }
}

@Composable
fun SmsBrandIcon(
    size: Dp = 26.dp,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF4BA3FF), Color(0xFF1D6CE0))
            ),
            cornerRadius = CornerRadius(radius, radius),
            alpha = alpha
        )
        val bubble = Path().apply {
            moveTo(w * 0.24f, h * 0.30f)
            lineTo(w * 0.76f, h * 0.30f)
            quadraticTo(w * 0.80f, h * 0.30f, w * 0.80f, h * 0.36f)
            lineTo(w * 0.80f, h * 0.58f)
            quadraticTo(w * 0.80f, h * 0.64f, w * 0.74f, h * 0.64f)
            lineTo(w * 0.44f, h * 0.64f)
            lineTo(w * 0.27f, h * 0.75f)
            lineTo(w * 0.30f, h * 0.64f)
            lineTo(w * 0.26f, h * 0.64f)
            quadraticTo(w * 0.20f, h * 0.64f, w * 0.20f, h * 0.58f)
            lineTo(w * 0.20f, h * 0.36f)
            quadraticTo(w * 0.20f, h * 0.30f, w * 0.24f, h * 0.30f)
            close()
        }
        drawPath(path = bubble, color = Color.White.copy(alpha = alpha))
        val dotColor = Color(0xFF1D6CE0).copy(alpha = alpha)
        val r = w * 0.048f
        drawCircle(dotColor, r, Offset(w * 0.36f, h * 0.47f))
        drawCircle(dotColor, r, Offset(w * 0.50f, h * 0.47f))
        drawCircle(dotColor, r, Offset(w * 0.64f, h * 0.47f))
    }
}

@Composable
fun WhatsappBrandIcon(
    size: Dp = 26.dp,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF3BF07D), Color(0xFF12B850))
            ),
            cornerRadius = CornerRadius(radius, radius),
            alpha = alpha
        )
        val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val white = Color.White.copy(alpha = alpha)
        // Outer chat circle + tail
        val ring = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(w * 0.23f, h * 0.21f, w * 0.77f, h * 0.73f))
        }
        drawPath(ring, color = white, style = stroke)
        val tail = Path().apply {
            moveTo(w * 0.28f, h * 0.64f)
            lineTo(w * 0.22f, h * 0.79f)
            lineTo(w * 0.39f, h * 0.71f)
            close()
        }
        drawPath(tail, color = white)
        // Small inner handset
        val handset = Path().apply {
            moveTo(w * 0.41f, h * 0.36f)
            lineTo(w * 0.45f, h * 0.36f)
            lineTo(w * 0.47f, h * 0.44f)
            lineTo(w * 0.43f, h * 0.47f)
            cubicTo(w * 0.46f, h * 0.52f, w * 0.48f, h * 0.54f, w * 0.53f, h * 0.56f)
            lineTo(w * 0.56f, h * 0.52f)
            lineTo(w * 0.63f, h * 0.54f)
            lineTo(w * 0.63f, h * 0.58f)
            cubicTo(w * 0.62f, h * 0.62f, w * 0.56f, h * 0.63f, w * 0.49f, h * 0.59f)
            cubicTo(w * 0.42f, h * 0.55f, w * 0.38f, h * 0.48f, w * 0.38f, h * 0.41f)
            cubicTo(w * 0.38f, h * 0.38f, w * 0.39f, h * 0.36f, w * 0.41f, h * 0.36f)
            close()
        }
        drawPath(handset, color = white)
    }
}

@Composable
fun TelegramBrandIcon(
    size: Dp = 26.dp,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF39B5F5), Color(0xFF1D89CC))
            ),
            cornerRadius = CornerRadius(radius, radius),
            alpha = alpha
        )
        val plane = Path().apply {
            moveTo(w * 0.77f, h * 0.27f)
            lineTo(w * 0.20f, h * 0.49f)
            quadraticTo(w * 0.17f, h * 0.51f, w * 0.21f, h * 0.53f)
            lineTo(w * 0.38f, h * 0.58f)
            lineTo(w * 0.44f, h * 0.75f)
            lineTo(w * 0.52f, h * 0.64f)
            lineTo(w * 0.67f, h * 0.74f)
            quadraticTo(w * 0.70f, h * 0.76f, w * 0.71f, h * 0.72f)
            lineTo(w * 0.80f, h * 0.31f)
            quadraticTo(w * 0.81f, h * 0.26f, w * 0.77f, h * 0.27f)
            close()
        }
        drawPath(plane, color = Color.White.copy(alpha = alpha))
        // Subtle fold shadow
        val fold = Path().apply {
            moveTo(w * 0.38f, h * 0.58f)
            lineTo(w * 0.68f, h * 0.37f)
            lineTo(w * 0.46f, h * 0.61f)
            close()
        }
        drawPath(fold, color = Color(0xFFCBE8F8).copy(alpha = alpha))
    }
}

@Composable
fun InstagramBrandIcon(
    size: Dp = 26.dp,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF833AB4),
                    Color(0xFFE1306C),
                    Color(0xFFFD8D32),
                    Color(0xFFFCAF45)
                ),
                start = Offset(0f, h),
                end = Offset(w, 0f)
            ),
            cornerRadius = CornerRadius(radius, radius),
            alpha = alpha
        )
        val white = Color.White.copy(alpha = alpha)
        val stroke = Stroke(width = w * 0.075f)
        drawRoundRect(
            color = white,
            topLeft = Offset(w * 0.23f, h * 0.23f),
            size = Size(w * 0.54f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = stroke
        )
        drawCircle(
            color = white,
            radius = w * 0.135f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = stroke
        )
        drawCircle(
            color = white,
            radius = w * 0.042f,
            center = Offset(w * 0.66f, h * 0.34f)
        )
    }
}

@Composable
fun GithubBrandIcon(
    size: Dp = 26.dp,
    containerColor: Color = Color(0xFF161B22),
    glyphColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f
        drawRoundRect(
            color = containerColor,
            cornerRadius = CornerRadius(radius, radius)
        )
        // Stylized modern Octocat silhouette
        val cat = Path().apply {
            moveTo(w * 0.50f, h * 0.20f)
            cubicTo(w * 0.32f, h * 0.20f, w * 0.20f, h * 0.33f, w * 0.20f, h * 0.50f)
            cubicTo(w * 0.20f, h * 0.63f, w * 0.28f, h * 0.74f, w * 0.40f, h * 0.78f)
            lineTo(w * 0.40f, h * 0.68f)
            cubicTo(w * 0.33f, h * 0.70f, w * 0.31f, h * 0.64f, w * 0.31f, h * 0.64f)
            cubicTo(w * 0.29f, h * 0.60f, w * 0.27f, h * 0.59f, w * 0.27f, h * 0.59f)
            cubicTo(w * 0.32f, h * 0.59f, w * 0.35f, h * 0.64f, w * 0.35f, h * 0.64f)
            cubicTo(w * 0.38f, h * 0.66f, w * 0.41f, h * 0.64f, w * 0.42f, h * 0.62f)
            cubicTo(w * 0.35f, h * 0.61f, w * 0.30f, h * 0.57f, w * 0.30f, h * 0.48f)
            cubicTo(w * 0.30f, h * 0.44f, w * 0.32f, h * 0.41f, w * 0.34f, h * 0.39f)
            cubicTo(w * 0.33f, h * 0.36f, w * 0.34f, h * 0.33f, w * 0.34f, h * 0.33f)
            cubicTo(w * 0.37f, h * 0.33f, w * 0.41f, h * 0.36f, w * 0.41f, h * 0.36f)
            cubicTo(w * 0.47f, h * 0.34f, w * 0.53f, h * 0.34f, w * 0.59f, h * 0.36f)
            cubicTo(w * 0.59f, h * 0.36f, w * 0.63f, h * 0.33f, w * 0.66f, h * 0.33f)
            cubicTo(w * 0.66f, h * 0.33f, w * 0.67f, h * 0.36f, w * 0.66f, h * 0.39f)
            cubicTo(w * 0.68f, h * 0.41f, w * 0.70f, h * 0.44f, w * 0.70f, h * 0.48f)
            cubicTo(w * 0.70f, h * 0.57f, w * 0.65f, h * 0.61f, w * 0.58f, h * 0.62f)
            cubicTo(w * 0.60f, h * 0.64f, w * 0.60f, h * 0.67f, w * 0.60f, h * 0.71f)
            lineTo(w * 0.60f, h * 0.78f)
            cubicTo(w * 0.72f, h * 0.74f, w * 0.80f, h * 0.63f, w * 0.80f, h * 0.50f)
            cubicTo(w * 0.80f, h * 0.33f, w * 0.68f, h * 0.20f, w * 0.50f, h * 0.20f)
            close()
        }
        drawPath(cat, color = glyphColor)
    }
}
