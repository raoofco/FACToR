package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import kotlin.math.cos

private val VelvetySpinEasing = CubicBezierEasing(0.32f, 0.0f, 0.18f, 1.0f)

/**
 * Luxury "+" action key that runs a silky 500ms eased spin with smooth raised-cosine
 * tire squash-and-stretch purely inside the RenderThread graphicsLayer phase.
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

    SkeuoSquareActionKey(
        onClick = {
            onClick()
            if (animateEnabled) {
                scope.launch {
                    progress.snapTo(0f)
                    progress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 500,
                            easing = VelvetySpinEasing
                        )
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
            val t = progress.value
            // Raised-cosine bell curve: zero slope at start, peak, and end for buttery rubber feel
            val bell = if (t > 0f && t < 1f) ((1.0 - cos(2.0 * PI * t)) * 0.5).toFloat() else 0f
            val keyPop = 1f + (0.08f * bell)
            scaleX = keyPop
            scaleY = keyPop
        }
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = contentDescription,
            tint = p.onPrimary,
            modifier = Modifier
                .size(iconSizeDp)
                .graphicsLayer {
                    val t = progress.value
                    // Smooth 360° single turn avoids 60Hz stroboscopic aliasing on symmetrical "+"
                    rotationZ = if (t > 0f && t < 1f) t * 360f else 0f
                    val bell = if (t > 0f && t < 1f) ((1.0 - cos(2.0 * PI * t)) * 0.5).toFloat() else 0f
                    scaleX = 1f + (0.30f * bell)
                    scaleY = 1f - (0.24f * bell)
                }
        )
    }
}
