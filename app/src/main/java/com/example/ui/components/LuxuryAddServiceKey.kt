package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/**
 * Luxury "+" action key that executes a 500ms spinning tire-squash animation when tapped:
 * accelerates smoothly to peak angular velocity mid-flight, squashes horizontally / flattens
 * vertically like a spinning tire under load at peak speed, then recovers as it decelerates.
 */
@Composable
fun LuxuryAddServiceKey(
    onClick: () -> Unit,
    animateEnabled: Boolean,
    contentDescription: String = "افزودن به فاکتور",
    sizeDp: Dp = 28.dp,
    iconSizeDp: Dp = 18.dp,
    testTag: String? = null
) {
    val p = AppTheme.palette
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }

    val t = progress.value
    // Smooth accelerate-then-decelerate rotation curve (EaseInOutCubic) over 720 degrees
    val easedAngle = if (t < 0.5f) {
        4f * t * t * t
    } else {
        1f - (-2f * t + 2f).pow(3) / 2f
    }
    val rotationDeg = if (t > 0f && t < 1f) easedAngle * 720f else 0f

    // Speed envelope peaks cleanly at t = 0.5 (mid-animation), zero at start/end
    val speedEnvelope = if (t > 0f && t < 1f) {
        sin(PI * t).toFloat().coerceIn(0f, 1f).pow(1.25f)
    } else {
        0f
    }

    // Tire squash-and-stretch proportional to spin speed
    val squashX = 1f + (0.36f * speedEnvelope)
    val squashY = 1f - (0.30f * speedEnvelope)
    val keyPopScale = 1f + (0.09f * speedEnvelope)

    SkeuoSquareActionKey(
        onClick = {
            onClick()
            if (animateEnabled) {
                scope.launch {
                    progress.snapTo(0f)
                    progress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 500, easing = LinearEasing)
                    )
                    progress.snapTo(0f)
                }
            }
        },
        contentDescription = contentDescription,
        isPrimaryYellow = true,
        sizeDp = sizeDp,
        testTag = testTag,
        modifier = Modifier.graphicsLayer {
            scaleX = keyPopScale
            scaleY = keyPopScale
        }
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = contentDescription,
            tint = p.onPrimary,
            modifier = Modifier
                .size(iconSizeDp)
                .graphicsLayer {
                    rotationZ = rotationDeg
                    scaleX = squashX
                    scaleY = squashY
                }
        )
    }
}
