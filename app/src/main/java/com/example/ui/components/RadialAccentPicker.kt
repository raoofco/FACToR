package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppAccentPreset
import com.example.ui.theme.AppTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Stable
class RadialAccentPopupState {
    var isOpen by mutableStateOf(false)
    var anchorCenterInRoot by mutableStateOf(Offset.Zero)
    var fingerOffset by mutableStateOf(Offset.Zero)
    var hoveredPreset by mutableStateOf<AppAccentPreset?>(null)
}

val LocalRadialAccentPopupState = staticCompositionLocalOf { RadialAccentPopupState() }

private fun angleRadForIndex(index: Int, total: Int): Double {
    val startRad = -PI / 2.0 // Top (12 o'clock)
    return startRad + (2.0 * PI * index) / total.toDouble()
}

private fun angleDegForIndex(index: Int, total: Int): Float {
    return (-90f + (360f * index) / total.toFloat())
}

private fun presetAtOffset(offset: Offset, deadZonePx: Float): AppAccentPreset? {
    val dist = hypot(offset.x, offset.y)
    if (dist < deadZonePx) return null
    val presets = AppAccentPreset.entries
    var deg = Math.toDegrees(atan2(offset.y.toDouble(), offset.x.toDouble())).toFloat()
    // Shift so index 0 sits centered at -90 deg
    var shifted = (deg + 90f + 30f) % 360f
    if (shifted < 0f) shifted += 360f
    val idx = (shifted / 60f).toInt().coerceIn(0, presets.lastIndex)
    return presets[idx]
}

/**
 * Compact circular accent orb rendered directly underneath the Rust theme card.
 * Touching and dragging in any direction opens a full-screen unclipped radial popup
 * with 6 text-free pills pointing perpendicularly outward from the center.
 */
@Composable
fun RadialAccentOrbAnchor(
    activeColor: Color,
    onPreviewAccent: (AppAccentPreset?) -> Unit,
    onCommitAccent: (AppAccentPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val popupState = LocalRadialAccentPopupState.current
    val deadZonePx = with(density) { 22.dp.toPx() }
    val coordsRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val previewCb by rememberUpdatedState(onPreviewAccent)
    val commitCb by rememberUpdatedState(onCommitAccent)
    val presets = remember { AppAccentPreset.entries }

    val orbScale by animateFloatAsState(
        targetValue = if (popupState.isOpen) 0.88f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.65f),
        label = "accent_orb_scale"
    )

    Box(
        modifier = modifier
            .onGloballyPositioned { coords -> coordsRef[0] = coords }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    down.consume()

                    val coords = coordsRef[0]
                    val centerInRoot = if (coords != null && coords.isAttached) {
                        val pos = coords.positionInRoot()
                        Offset(pos.x + coords.size.width * 0.5f, pos.y + coords.size.height * 0.5f)
                    } else {
                        Offset.Zero
                    }
                    val startPos = down.position

                    popupState.anchorCenterInRoot = centerInRoot
                    popupState.fingerOffset = Offset.Zero
                    popupState.hoveredPreset = null
                    popupState.isOpen = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                    var lastHovered: AppAccentPreset? = null
                    var finishedCleanly = false

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id }
                            ?: event.changes.firstOrNull()
                            ?: break

                        change.consume()
                        if (!change.pressed) {
                            finishedCleanly = true
                            break
                        }

                        val offset = change.position - startPos
                        popupState.fingerOffset = offset
                        val nextHovered = presetAtOffset(offset, deadZonePx)
                        if (nextHovered != lastHovered) {
                            lastHovered = nextHovered
                            popupState.hoveredPreset = nextHovered
                            previewCb(nextHovered)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }

                    val chosen = if (finishedCleanly) lastHovered else null
                    popupState.isOpen = false
                    popupState.hoveredPreset = null
                    popupState.fingerOffset = Offset.Zero
                    if (chosen != null) {
                        commitCb(chosen)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } else {
                        previewCb(null)
                    }
                }
            }
            .testTag("radial_accent_orb"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle 6-color halo ring around the draggable center orb
        Canvas(
            modifier = Modifier
                .size(66.dp)
                .graphicsLayer {
                    scaleX = orbScale
                    scaleY = orbScale
                }
        ) {
            val r = size.minDimension * 0.44f
            val center = Offset(size.width * 0.5f, size.height * 0.5f)
            drawCircle(
                color = p.border.copy(alpha = 0.65f),
                radius = r,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
            presets.forEachIndexed { idx, preset ->
                val ang = angleRadForIndex(idx, presets.size)
                val dotCenter = Offset(
                    x = center.x + (cos(ang) * r).toFloat(),
                    y = center.y + (sin(ang) * r).toFloat()
                )
                drawCircle(
                    color = Color(preset.primaryHex),
                    radius = 3.2.dp.toPx(),
                    center = dotCenter
                )
            }
        }

        // Soft ambient shadow cast strictly along the bottom edge
        Canvas(
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer {
                    scaleX = orbScale
                    scaleY = orbScale
                }
        ) {
            val shadowCenter = Offset(size.width * 0.5f, size.height * 0.84f)
            val shadowRadius = size.minDimension * 0.38f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.42f),
                        Color.Transparent
                    ),
                    center = shadowCenter,
                    radius = shadowRadius
                ),
                radius = shadowRadius,
                center = shadowCenter
            )
        }

        // Main draggable solid-color accent orb with clean bottom edge shadow (no top-left glare spot)
        Box(
            modifier = Modifier
                .size(46.dp)
                .graphicsLayer {
                    scaleX = orbScale
                    scaleY = orbScale
                }
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.40f),
                    spotColor = Color.Black.copy(alpha = 0.55f)
                )
                .clip(CircleShape)
                .background(activeColor, CircleShape)
                .border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = 0.24f),
                    shape = CircleShape
                )
        )
    }
}

/**
 * Full-screen unclipped overlay hosting the interactive radial accent picker popup.
 * Positioned above Scaffold/HorizontalPager/Dock so all 6 pills remain fully visible
 * even when the anchor sits near a screen edge.
 */
@Composable
fun RadialAccentPopupOverlay(
    state: RadialAccentPopupState,
    savedAccentColor: Color,
    modifier: Modifier = Modifier
) {
    val openProgress by animateFloatAsState(
        targetValue = if (state.isOpen) 1f else 0f,
        animationSpec = spring(stiffness = 560f, dampingRatio = 0.72f),
        label = "radial_popup_open"
    )
    if (!state.isOpen && openProgress < 0.01f) return

    val p = AppTheme.palette
    val density = LocalDensity.current
    val presets = remember { AppAccentPreset.entries }

    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    overlayOriginInRoot = coords.positionInRoot()
                }
        ) {
            val overlayW = with(density) { maxWidth.toPx() }
            val overlayH = with(density) { maxHeight.toPx() }

            val orbitRadiusPx = with(density) { 82.dp.toPx() }
            val pillWidthPx = with(density) { 46.dp.toPx() }
            val pillHeightPx = with(density) { 20.dp.toPx() }
            val edgeMarginPx = orbitRadiusPx + pillWidthPx * 0.75f + with(density) { 14.dp.toPx() }

            val rawCenter = state.anchorCenterInRoot - overlayOriginInRoot
            val safeCenter = Offset(
                x = rawCenter.x.coerceIn(edgeMarginPx, (overlayW - edgeMarginPx).coerceAtLeast(edgeMarginPx)),
                y = rawCenter.y.coerceIn(edgeMarginPx, (overlayH - edgeMarginPx).coerceAtLeast(edgeMarginPx))
            )

            val fingerOffset = state.fingerOffset
            val fingerPos = safeCenter + fingerOffset
        val fingerDist = hypot(fingerOffset.x, fingerOffset.y)
        val knobTravel = fingerDist.coerceAtMost(orbitRadiusPx * 0.56f)
        val knobAngle = if (fingerDist > 0.1f) atan2(fingerOffset.y.toDouble(), fingerOffset.x.toDouble()) else 0.0
        val knobPos = if (fingerDist > 0.1f) {
            Offset(
                x = safeCenter.x + (cos(knobAngle) * knobTravel).toFloat(),
                y = safeCenter.y + (sin(knobAngle) * knobTravel).toFloat()
            )
        } else {
            safeCenter
        }
        val activeKnobColor = state.hoveredPreset?.let { Color(it.primaryHex) } ?: savedAccentColor

        // Subtle scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.44f * openProgress))
        )

        // Orbital guide ring & soft radial glow matching live hovered color
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeKnobColor.copy(alpha = 0.24f * openProgress),
                        Color.Transparent
                    ),
                    center = safeCenter,
                    radius = orbitRadiusPx * 1.45f
                ),
                radius = orbitRadiusPx * 1.45f,
                center = safeCenter
            )
            drawCircle(
                color = p.surfaceSolid.copy(alpha = 0.86f * openProgress),
                radius = orbitRadiusPx * 0.72f * openProgress,
                center = safeCenter
            )
            drawCircle(
                color = activeKnobColor.copy(alpha = 0.52f * openProgress),
                radius = orbitRadiusPx * openProgress,
                center = safeCenter,
                style = Stroke(width = 1.4.dp.toPx())
            )
            if (fingerDist > 4f) {
                drawLine(
                    color = activeKnobColor.copy(alpha = 0.65f * openProgress),
                    start = safeCenter,
                    end = knobPos,
                    strokeWidth = 2.6.dp.toPx()
                )
            }
        }

        // 6 text-free radial pills oriented perpendicularly outward from the center
        val proximityRangePx = with(density) { 86.dp.toPx() }
        presets.forEachIndexed { idx, preset ->
            val rad = angleRadForIndex(idx, presets.size)
            val deg = angleDegForIndex(idx, presets.size)
            val pillColor = Color(preset.primaryHex)
            val baseCenter = Offset(
                x = safeCenter.x + (cos(rad) * orbitRadiusPx * openProgress).toFloat(),
                y = safeCenter.y + (sin(rad) * orbitRadiusPx * openProgress).toFloat()
            )
            val distToFinger = hypot(fingerPos.x - baseCenter.x, fingerPos.y - baseCenter.y)
            val rawProximity = if (fingerDist < with(density) { 12.dp.toPx() }) {
                0f
            } else {
                (1f - distToFinger / proximityRangePx).coerceIn(0f, 1f)
            }
            val isHovered = state.hoveredPreset == preset
            val proximity by animateFloatAsState(
                targetValue = if (isHovered) maxOf(rawProximity, 0.85f) else rawProximity,
                animationSpec = spring(stiffness = 780f, dampingRatio = 0.68f),
                label = "pill_prox_$idx"
            )
            val pushOutPx = with(density) { 10.dp.toPx() } * proximity
            val pillCenter = Offset(
                x = baseCenter.x + (cos(rad) * pushOutPx).toFloat(),
                y = baseCenter.y + (sin(rad) * pushOutPx).toFloat()
            )
            val scale = (0.55f + 0.45f * openProgress) * (1f + 0.32f * proximity)

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (pillCenter.x - pillWidthPx * 0.5f).roundToInt(),
                            y = (pillCenter.y - pillHeightPx * 0.5f).roundToInt()
                        )
                    }
                    .size(width = 46.dp, height = 20.dp)
                    .graphicsLayer {
                        rotationZ = deg
                        scaleX = scale
                        scaleY = scale
                        alpha = openProgress
                    }
                    .shadow(
                        elevation = (4f + 12f * proximity).dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = pillColor.copy(alpha = 0.65f),
                        spotColor = pillColor.copy(alpha = 0.85f)
                    )
                    .clip(RoundedCornerShape(50))
                    .background(pillColor, RoundedCornerShape(50))
                    .border(
                        width = if (isHovered) 2.2.dp else 1.2.dp,
                        color = if (isHovered) Color.White else Color.White.copy(alpha = 0.38f),
                        shape = RoundedCornerShape(50)
                    )
            )
        }

        // Center draggable knob tracking the user's thumb direction
        val knobSizePx = with(density) { 38.dp.toPx() }
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (knobPos.x - knobSizePx * 0.5f).roundToInt(),
                        y = (knobPos.y - knobSizePx * 0.5f).roundToInt()
                    )
                }
                .size(38.dp)
                .graphicsLayer {
                    scaleX = 0.72f + 0.28f * openProgress
                    scaleY = 0.72f + 0.28f * openProgress
                    alpha = openProgress
                }
                .shadow(elevation = 12.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(activeKnobColor, CircleShape)
                .border(2.2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
        )
        }
    }
}
