package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.SnackbarEvent
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

/**
 * Custom 3-second floating toast/snackbar supporting optional omnidirectional swipe-to-dismiss
 * (fades completely within 60ms after swipe) and a bold Undo action button.
 */
@Composable
fun SwipeableToastBanner(
    toastId: Long,
    event: SnackbarEvent,
    swipeToDismissEnabled: Boolean,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val offsetX = remember(toastId) { Animatable(0f) }
    val offsetY = remember(toastId) { Animatable(0f) }
    val alpha = remember(toastId) { Animatable(0f) }
    val dismissThresholdPx = with(density) { 48.dp.toPx() }
    val fadeRangePx = with(density) { 160.dp.toPx() }

    LaunchedEffect(toastId) {
        alpha.animateTo(1f, tween(75, easing = EaseOutSnappy))
        delay(3000L)
        alpha.animateTo(0f, tween(75, easing = EaseOutSnappy))
        onDismiss()
    }

    val dragDistance = hypot(offsetX.value, offsetY.value)
    val dragFade = if (swipeToDismissEnabled) {
        (1f - (dragDistance / fadeRangePx) * 0.65f).coerceIn(0.25f, 1f)
    } else 1f
    val showUndoArrow = event.isUndo && event.actionLabel != null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .graphicsLayer {
                translationX = offsetX.value
                translationY = offsetY.value
                this.alpha = (alpha.value * dragFade).coerceIn(0f, 1f)
                val s = 1f - (dragDistance / (fadeRangePx * 4f)).coerceIn(0f, 0.06f)
                scaleX = s
                scaleY = s
            }
            .let { base ->
                if (swipeToDismissEnabled) {
                    base.pointerInput(toastId) {
                        detectDragGestures(
                            onDragEnd = {
                                val dist = hypot(offsetX.value, offsetY.value)
                                if (dist >= dismissThresholdPx) {
                                    scope.launch {
                                        val dx = offsetX.value
                                        val dy = offsetY.value
                                        launch {
                                            offsetX.animateTo(dx * 1.45f, tween(60, easing = EaseOutSnappy))
                                        }
                                        launch {
                                            offsetY.animateTo(dy * 1.45f, tween(60, easing = EaseOutSnappy))
                                        }
                                        alpha.animateTo(0f, tween(60, easing = EaseOutSnappy))
                                        onDismiss()
                                    }
                                } else {
                                    scope.launch {
                                        launch { offsetX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 620f)) }
                                        launch { offsetY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 620f)) }
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    launch { offsetX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 620f)) }
                                    launch { offsetY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 620f)) }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                    offsetY.snapTo(offsetY.value + dragAmount.y)
                                }
                            }
                        )
                    }
                } else {
                    base
                }
            }
    ) {
        Surface(
            color = p.surfaceSolid,
            contentColor = p.textPrimary,
            shape = RoundedCornerShape(p.cardRadius.coerceAtLeast(14.dp)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    p.border,
                    RoundedCornerShape(p.cardRadius.coerceAtLeast(14.dp))
                )
                .testTag("swipeable_toast_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = event.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textPrimary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                if (event.actionLabel != null) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (showUndoArrow) p.primary else Color.Transparent)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    alpha.animateTo(0f, tween(60, easing = EaseOutSnappy))
                                    onAction()
                                    onDismiss()
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("snackbar_undo_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (showUndoArrow) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "برگرداندن",
                                tint = p.onPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Text(
                            text = event.actionLabel,
                            color = if (showUndoArrow) p.onPrimary else p.primary,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
