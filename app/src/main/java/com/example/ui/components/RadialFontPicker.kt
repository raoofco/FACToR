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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppFontFamily
import com.example.ui.theme.AppTheme
import com.example.ui.theme.fontFamilyForPreset
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Stable
class RadialFontPopupState {
    var isOpen by mutableStateOf(false)
    var anchorCenterInRoot by mutableStateOf(Offset.Zero)
    var fingerOffset by mutableStateOf(Offset.Zero)
    var hoveredFont by mutableStateOf<AppFontFamily?>(null)
}

val LocalRadialFontPopupState = staticCompositionLocalOf { RadialFontPopupState() }

private fun fontAngleRadForIndex(index: Int, total: Int): Double {
    val startRad = -PI / 2.0
    return startRad + (2.0 * PI * index) / total.toDouble()
}

private fun fontAtOffset(offset: Offset, deadZonePx: Float): AppFontFamily? {
    val dist = hypot(offset.x, offset.y)
    if (dist < deadZonePx) return null
    val fonts = AppFontFamily.entries
    val deg = Math.toDegrees(atan2(offset.y.toDouble(), offset.x.toDouble())).toFloat()
    var shifted = (deg + 90f + 30f) % 360f
    if (shifted < 0f) shifted += 360f
    val idx = (shifted / 60f).toInt().coerceIn(0, fonts.lastIndex)
    return fonts[idx]
}

/**
 * Always-white draggable circular font orb rendering «فونت» in the currently active font.
 * Dragging from the center reveals a full-screen radial overlay with all 6 Persian fonts,
 * each rendered as plain horizontal text «نمونه» in its own typeface.
 */
@Composable
fun RadialFontOrbAnchor(
    activeFont: AppFontFamily,
    onPreviewFont: (AppFontFamily?) -> Unit,
    onCommitFont: (AppFontFamily) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val popupState = LocalRadialFontPopupState.current
    val deadZonePx = with(density) { 22.dp.toPx() }
    val coordsRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val previewCb by rememberUpdatedState(onPreviewFont)
    val commitCb by rememberUpdatedState(onCommitFont)
    val fonts = remember { AppFontFamily.entries }

    val orbScale by animateFloatAsState(
        targetValue = if (popupState.isOpen) 0.88f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.65f),
        label = "font_orb_scale"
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
                    popupState.hoveredFont = null
                    popupState.isOpen = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                    var lastHovered: AppFontFamily? = null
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
                        val nextHovered = fontAtOffset(offset, deadZonePx)
                        if (nextHovered != lastHovered) {
                            lastHovered = nextHovered
                            popupState.hoveredFont = nextHovered
                            previewCb(nextHovered)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }

                    val chosen = if (finishedCleanly) lastHovered else null
                    popupState.isOpen = false
                    popupState.hoveredFont = null
                    popupState.fingerOffset = Offset.Zero
                    if (chosen != null) {
                        commitCb(chosen)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } else {
                        previewCb(null)
                    }
                }
            }
            .testTag("radial_font_orb"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle 6-dot ring around the white font orb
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
            fonts.forEachIndexed { idx, font ->
                val ang = fontAngleRadForIndex(idx, fonts.size)
                val dotCenter = Offset(
                    x = center.x + (cos(ang) * r).toFloat(),
                    y = center.y + (sin(ang) * r).toFloat()
                )
                val isSelected = font == activeFont
                drawCircle(
                    color = if (isSelected) p.primary else Color.White.copy(alpha = 0.62f),
                    radius = if (isSelected) 3.8.dp.toPx() else 2.5.dp.toPx(),
                    center = dotCenter
                )
            }
        }

        // Soft ambient bottom shadow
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
                    colors = listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent),
                    center = shadowCenter,
                    radius = shadowRadius
                ),
                radius = shadowRadius,
                center = shadowCenter
            )
        }

        // Always-white center orb with «فونت» rendered in the active font
        Box(
            modifier = Modifier
                .size(48.dp)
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
                .background(Color.White, CircleShape)
                .border(
                    width = 1.4.dp,
                    color = Color.Black.copy(alpha = 0.12f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "فونت",
                fontFamily = fontFamilyForPreset(activeFont),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF121418),
                maxLines = 1
            )
        }
    }
}

/**
 * Full-screen unclipped overlay hosting the radial font picker popup.
 * All 6 options render plain horizontal text «نمونه» in their respective Persian fonts.
 */
@Composable
fun RadialFontPopupOverlay(
    state: RadialFontPopupState,
    savedFont: AppFontFamily,
    modifier: Modifier = Modifier
) {
    val openProgress by animateFloatAsState(
        targetValue = if (state.isOpen) 1f else 0f,
        animationSpec = spring(stiffness = 560f, dampingRatio = 0.72f),
        label = "radial_font_popup_open"
    )
    if (!state.isOpen && openProgress < 0.01f) return

    val p = AppTheme.palette
    val density = LocalDensity.current
    val fonts = remember { AppFontFamily.entries }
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

            val orbitRadiusPx = with(density) { 104.dp.toPx() }
            val pillWidthPx = with(density) { 86.dp.toPx() }
            val pillHeightPx = with(density) { 48.dp.toPx() }
            val edgeMarginX = orbitRadiusPx + pillWidthPx * 0.6f + with(density) { 12.dp.toPx() }
            val edgeMarginY = orbitRadiusPx + pillHeightPx * 0.75f + with(density) { 16.dp.toPx() }

            val rawCenter = state.anchorCenterInRoot - overlayOriginInRoot
            val safeCenter = Offset(
                x = rawCenter.x.coerceIn(edgeMarginX, (overlayW - edgeMarginX).coerceAtLeast(edgeMarginX)),
                y = rawCenter.y.coerceIn(edgeMarginY, (overlayH - edgeMarginY).coerceAtLeast(edgeMarginY))
            )

            val fingerOffset = state.fingerOffset
            val fingerPos = safeCenter + fingerOffset
            val fingerDist = hypot(fingerOffset.x, fingerOffset.y)
            val knobTravel = fingerDist.coerceAtMost(orbitRadiusPx * 0.50f)
            val knobAngle = if (fingerDist > 0.1f) atan2(fingerOffset.y.toDouble(), fingerOffset.x.toDouble()) else 0.0
            val knobPos = if (fingerDist > 0.1f) {
                Offset(
                    x = safeCenter.x + (cos(knobAngle) * knobTravel).toFloat(),
                    y = safeCenter.y + (sin(knobAngle) * knobTravel).toFloat()
                )
            } else {
                safeCenter
            }
            val displayFont = state.hoveredFont ?: savedFont

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.50f * openProgress))
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = p.surfaceSolid.copy(alpha = 0.88f * openProgress),
                    radius = orbitRadiusPx * 0.72f * openProgress,
                    center = safeCenter
                )
                drawCircle(
                    color = p.primary.copy(alpha = 0.45f * openProgress),
                    radius = orbitRadiusPx * openProgress,
                    center = safeCenter,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                if (fingerDist > 4f) {
                    drawLine(
                        color = p.primary.copy(alpha = 0.65f * openProgress),
                        start = safeCenter,
                        end = knobPos,
                        strokeWidth = 2.6.dp.toPx()
                    )
                }
            }

            // 6 plain horizontal Persian «نمونه» pills, each styled in its own font
            val proximityRangePx = with(density) { 96.dp.toPx() }
            fonts.forEachIndexed { idx, font ->
                val rad = fontAngleRadForIndex(idx, fonts.size)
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
                val isHovered = state.hoveredFont == font
                val isActive = savedFont == font && state.hoveredFont == null
                val proximity by animateFloatAsState(
                    targetValue = if (isHovered) maxOf(rawProximity, 0.9f) else rawProximity,
                    animationSpec = spring(stiffness = 780f, dampingRatio = 0.68f),
                    label = "font_pill_prox_$idx"
                )
                val pushOutPx = with(density) { 8.dp.toPx() } * proximity
                val pillCenter = Offset(
                    x = baseCenter.x + (cos(rad) * pushOutPx).toFloat(),
                    y = baseCenter.y + (sin(rad) * pushOutPx).toFloat()
                )
                val scale = (0.58f + 0.42f * openProgress) * (1f + 0.16f * proximity)

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (pillCenter.x - pillWidthPx * 0.5f).roundToInt(),
                                y = (pillCenter.y - pillHeightPx * 0.5f).roundToInt()
                            )
                        }
                        .size(width = 86.dp, height = 48.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = openProgress
                        }
                        .shadow(
                            elevation = (4f + 10f * proximity).dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = Color.Black.copy(alpha = 0.45f),
                            spotColor = Color.Black.copy(alpha = 0.65f)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            color = if (isHovered) Color.White else p.surfaceElevated.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .border(
                            width = if (isHovered) 2.2.dp else if (isActive) 1.6.dp else 1.dp,
                            color = when {
                                isHovered -> p.primary
                                isActive -> p.primary.copy(alpha = 0.85f)
                                else -> Color.White.copy(alpha = 0.25f)
                            },
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "نمونه",
                            fontFamily = fontFamilyForPreset(font),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 16.sp,
                            color = if (isHovered) Color(0xFF121418) else Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = font.label,
                            fontFamily = fontFamilyForPreset(font),
                            fontWeight = FontWeight.Normal,
                            fontSize = 9.5.sp,
                            lineHeight = 11.sp,
                            color = if (isHovered) Color(0xFF3E4552) else Color.White.copy(alpha = 0.78f),
                            maxLines = 1
                        )
                    }
                }
            }

            // Always-white center tracking knob showing «فونت» in hovered/active font
            val knobSizePx = with(density) { 46.dp.toPx() }
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (knobPos.x - knobSizePx * 0.5f).roundToInt(),
                            y = (knobPos.y - knobSizePx * 0.5f).roundToInt()
                        )
                    }
                    .size(46.dp)
                    .graphicsLayer {
                        scaleX = 0.72f + 0.28f * openProgress
                        scaleY = 0.72f + 0.28f * openProgress
                        alpha = openProgress
                    }
                    .shadow(elevation = 12.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(Color.White, CircleShape)
                    .border(2.dp, p.primary.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "فونت",
                    fontFamily = fontFamilyForPreset(displayFont),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF121418),
                    maxLines = 1
                )
            }
        }
    }
}
