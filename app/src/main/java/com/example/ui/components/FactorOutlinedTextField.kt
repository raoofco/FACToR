package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppTheme
import kotlin.math.abs

/**
 * Strict geometric clearance invariant around the floating label text glyphs:
 * No straight stroke, corner arc, or Bezier shoulder of the outer contour may enter
 * within [LABEL_CLEARANCE_H] horizontally or [LABEL_CLEARANCE_V] vertically of the
 * measured label bounding box (ensuring straight AND diagonal corner clearance).
 */
private val LABEL_CLEARANCE_H = 6.5.dp
private val LABEL_CLEARANCE_V = 6.5.dp
private val LOBE_CORNER_RADIUS = 5.5.dp
private val LOBE_SHOULDER_WIDTH = 6.5.dp
private val FLOATING_LABEL_START_INSET = 10.dp

private fun computeLocalLabelRect(
    container: LayoutCoordinates?,
    label: LayoutCoordinates?
): Rect? {
    if (container == null || label == null || !container.isAttached || !label.isAttached) return null
    val w = label.size.width
    val h = label.size.height
    if (w <= 0 || h <= 0) return null
    val topLeft = container.localPositionOf(label, Offset.Zero)
    val bottomRight = container.localPositionOf(label, Offset(w.toFloat(), h.toFloat()))
    return Rect(
        left = minOf(topLeft.x, bottomRight.x),
        top = minOf(topLeft.y, bottomRight.y),
        right = maxOf(topLeft.x, bottomRight.x),
        bottom = maxOf(topLeft.y, bottomRight.y)
    )
}

private fun rectsDifferSignificantly(a: Rect?, b: Rect?): Boolean {
    if (a === b) return false
    if (a == null || b == null) return true
    return abs(a.left - b.left) > 0.4f ||
        abs(a.top - b.top) > 0.4f ||
        abs(a.right - b.right) > 0.4f ||
        abs(a.bottom - b.bottom) > 0.4f
}

/**
 * Compact drop-in replacement for Material 3 OutlinedTextField that renders ONE seamless
 * continuous outer contour — including a soft-shouldered rounded pill lobe around the floating
 * label — obeying a strict minimum clearance envelope on every straight and diagonal edge.
 *
 * Uses live [LayoutCoordinates.localPositionOf] so sheet drags, scrolling, and IME transitions
 * never cause root-coordinate desync or drop the label outside the border.
 * Optional [supportingText] is rendered cleanly OUTSIDE below the contour box.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FactorOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape? = null,
    colors: TextFieldColors? = null,
    compact: Boolean = false,
    forceLtr: Boolean = false
) {
    val p = AppTheme.palette
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by actualInteraction.collectIsFocusedAsState()
    val hasLabel = label != null
    val isLabelFloating = hasLabel && (isFocused || value.isNotEmpty())

    var containerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var labelCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var measuredLabelRect by remember { mutableStateOf<Rect?>(null) }

    val targetBorderColor = when {
        isError -> p.danger
        isFocused -> p.primary
        !enabled -> p.border.copy(alpha = 0.45f)
        else -> p.border
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(110),
        label = "capsule_border_color"
    )
    val strokeWidth by animateDpAsState(
        targetValue = if (isFocused) 1.5.dp else 1.dp,
        animationSpec = tween(110),
        label = "capsule_stroke_w"
    )
    val bulgeFactor by animateFloatAsState(
        targetValue = if (isLabelFloating) 1f else 0f,
        animationSpec = tween(140, easing = EaseOutSnappy),
        label = "capsule_bulge"
    )

    val actualShape = shape ?: p.wellShape
    val resolvedFill = p.well
    val resolvedTextColor = if (!enabled) p.textTertiary else p.textPrimary

    val baseColors = (colors ?: OutlinedTextFieldDefaults.colors(
        focusedLabelColor = p.primary,
        unfocusedLabelColor = p.textSecondary,
        focusedTextColor = p.textPrimary,
        unfocusedTextColor = p.textPrimary,
        cursorColor = p.primary,
        errorLabelColor = p.danger
    )).copy(
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent
    )

    // Shift floating label inward away from the rounded corner FIRST, then measure the raw
    // label glyph box directly relative to the contour container via localPositionOf.
    val floatingInsetStart by animateDpAsState(
        targetValue = if (isLabelFloating) FLOATING_LABEL_START_INSET else 0.dp,
        animationSpec = tween(140, easing = EaseOutSnappy),
        label = "floating_label_start_inset"
    )
    val measuredLabel: @Composable (() -> Unit)? = if (label != null) {
        {
            CompositionLocalProvider(
                LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                Box(modifier = Modifier.padding(start = floatingInsetStart)) {
                    Box(
                        modifier = Modifier.onGloballyPositioned { coords ->
                            labelCoords = coords
                            val updated = computeLocalLabelRect(containerCoords, coords)
                            if (rectsDifferSignificantly(measuredLabelRect, updated)) {
                                measuredLabelRect = updated
                            }
                        }
                    ) {
                        label()
                    }
                }
            }
        }
    } else null

    // Balanced vertical proportions (+15% height) across all screens:
    // - 9.dp top padding gives generous headroom above the floating label for the raised pill lobe.
    // - 44.dp minHeight + 9.dp/8.dp vertical content padding adds ~15% vertical breathing room.
    val topPadding = if (hasLabel) 9.dp else 0.dp
    val defaultTopLineOffsetPx = with(density) { 17.dp.toPx() }
    val minTargetBoxTopPx = with(density) { 13.dp.toPx() }
    val maxTargetBoxTopPx = with(density) { 22.dp.toPx() }
    val boxCornerPx = with(density) { p.wellRadius.toPx().coerceAtLeast(10f) }
    val clearHPx = with(density) { LABEL_CLEARANCE_H.toPx() }
    val clearVPx = with(density) { LABEL_CLEARANCE_V.toPx() }
    val lobeCornerPx = with(density) { LOBE_CORNER_RADIUS.toPx() }
    val shoulderPx = with(density) { LOBE_SHOULDER_WIDTH.toPx() }
    val strokePx = with(density) { strokeWidth.toPx() }
    val mergedTextStyle = textStyle.merge(
        TextStyle(
            color = resolvedTextColor,
            textDirection = if (forceLtr) TextDirection.Ltr else textStyle.textDirection,
            textAlign = if (forceLtr) TextAlign.Left else textStyle.textAlign
        )
    )

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    containerCoords = coords
                    val updated = computeLocalLabelRect(coords, labelCoords)
                    if (rectsDifferSignificantly(measuredLabelRect, updated)) {
                        measuredLabelRect = updated
                    }
                }
                .drawWithContent {
                    val inset = strokePx / 2f
                    val boxLeft = inset
                    val boxRight = (size.width - inset).coerceAtLeast(boxLeft + 24f)

                    // Always prefer exact live matrix-transformed label bounds inside draw pass.
                    val liveRect = computeLocalLabelRect(containerCoords, labelCoords) ?: measuredLabelRect
                    val hasValidLabel = liveRect != null && liveRect.width > 1f

                    val textLeft = if (hasValidLabel) liveRect!!.left else {
                        if (isRtl) boxRight - with(density) { 56.dp.toPx() } else boxLeft + with(density) { 22.dp.toPx() }
                    }
                    val textRight = if (hasValidLabel) liveRect!!.right else textLeft + with(density) { 36.dp.toPx() }
                    val textTop = if (hasValidLabel) liveRect!!.top else defaultTopLineOffsetPx - with(density) { 6.dp.toPx() }
                    val textCenterY = if (hasValidLabel) liveRect!!.center.y else defaultTopLineOffsetPx

                    // Clamp targetBoxTop to the floating top-line band so transitional frames
                    // never pull the top border down while the label is still rising from center.
                    val targetBoxTop = (textCenterY + with(density) { 1.dp.toPx() })
                        .coerceIn(minTargetBoxTopPx, maxTargetBoxTopPx)
                    val boxTop = if (hasLabel) {
                        defaultTopLineOffsetPx + (targetBoxTop - defaultTopLineOffsetPx) * bulgeFactor
                    } else inset
                    val boxBottom = (size.height - inset).coerceAtLeast(boxTop + 20f)
                    val r = boxCornerPx.coerceAtMost((boxBottom - boxTop) / 2f)

                    val contour = if (bulgeFactor > 0.01f && hasValidLabel) {
                        // STRICT CLEARANCE ENVELOPE:
                        // Flat roof spans strictly beyond [textLeft - clearHPx .. textRight + clearHPx]
                        // and NEVER clamps inward onto glyphs.
                        val flatRoofLeft = textLeft - clearHPx
                        val flatRoofRight = textRight + clearHPx

                        // Lobe vertical top clears text top by full clearVPx without ever dropping lobe.
                        val targetLobeTop = (textTop - clearVPx).coerceAtLeast(inset)
                        val lobeTop = boxTop - (boxTop - targetLobeTop).coerceAtLeast(0f) * bulgeFactor
                        val rise = (boxTop - lobeTop).coerceAtLeast(0f)
                        val actualLobeCorner = lobeCornerPx.coerceAtMost(rise.coerceAtLeast(1f))

                        // Rounded lobe corners and S-curve shoulders sit strictly OUTSIDE the flat roof.
                        val lobeLeft = (flatRoofLeft - actualLobeCorner).coerceAtLeast(boxLeft + inset)
                        val lobeRight = (flatRoofRight + actualLobeCorner).coerceAtMost(boxRight - inset)
                        val riseStart = (lobeLeft - shoulderPx).coerceAtLeast(boxLeft + inset)
                        val riseEnd = (lobeRight + shoulderPx).coerceAtMost(boxRight - inset)

                        // On narrow fields, smoothly yield only the adjacent top box corner radius
                        // instead of squeezing the pill curve into the letters.
                        val topLeftR = minOf(r, (riseStart - boxLeft).coerceAtLeast(0f))
                        val topRightR = minOf(r, (boxRight - riseEnd).coerceAtLeast(0f))

                        buildClearanceLabelContourPath(
                            left = boxLeft,
                            top = boxTop,
                            right = boxRight,
                            bottom = boxBottom,
                            topLeftRadius = topLeftR,
                            topRightRadius = topRightR,
                            bottomRadius = r,
                            riseStart = riseStart,
                            lobeLeft = lobeLeft,
                            lobeRight = lobeRight,
                            riseEnd = riseEnd,
                            lobeTop = lobeTop,
                            lobeRadius = actualLobeCorner
                        )
                    } else {
                        Path().apply {
                            addRoundRect(
                                RoundRect(
                                    left = boxLeft,
                                    top = boxTop,
                                    right = boxRight,
                                    bottom = boxBottom,
                                    radiusX = r,
                                    radiusY = r
                                )
                            )
                        }
                    }

                    drawPath(path = contour, color = resolvedFill)
                    drawPath(
                        path = contour,
                        color = borderColor,
                        style = Stroke(
                            width = strokePx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    drawContent()
                }
        ) {
            val fieldDirection = if (forceLtr) LayoutDirection.Ltr else LocalLayoutDirection.current
            CompositionLocalProvider(LocalLayoutDirection provides fieldDirection) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = topPadding)
                        .defaultMinSize(minHeight = if (compact) 40.dp else 44.dp),
                    enabled = enabled,
                    readOnly = readOnly,
                    textStyle = mergedTextStyle,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    singleLine = singleLine,
                    maxLines = maxLines,
                    minLines = minLines,
                    visualTransformation = visualTransformation,
                    interactionSource = actualInteraction,
                    cursorBrush = SolidColor(if (isError) p.danger else p.primary),
                    decorationBox = { innerTextField ->
                        // Shift text/placeholder slightly downward to sit dead-center inside the
                        // drawn contour box [boxTop..boxBottom] WITHOUT altering measuredLabel,
                        // topPadding, contentPadding, or the top pill lobe geometry.
                        val textCenterShiftY = if (hasLabel) (if (compact) 3.dp else 3.5.dp) else 0.dp
                        val centeredPlaceholder: @Composable (() -> Unit)? = placeholder?.let { ph ->
                            { Box(modifier = Modifier.offset(y = textCenterShiftY)) { ph() } }
                        }
                        val centeredPrefix: @Composable (() -> Unit)? = prefix?.let { px ->
                            { Box(modifier = Modifier.offset(y = textCenterShiftY)) { px() } }
                        }
                        val centeredSuffix: @Composable (() -> Unit)? = suffix?.let { sx ->
                            { Box(modifier = Modifier.offset(y = textCenterShiftY)) { sx() } }
                        }
                        OutlinedTextFieldDefaults.DecorationBox(
                            value = value,
                            visualTransformation = visualTransformation,
                            innerTextField = {
                                Box(modifier = Modifier.offset(y = textCenterShiftY)) {
                                    innerTextField()
                                }
                            },
                            placeholder = centeredPlaceholder,
                            label = measuredLabel,
                            leadingIcon = leadingIcon,
                            trailingIcon = trailingIcon,
                            prefix = centeredPrefix,
                            suffix = centeredSuffix,
                            supportingText = null,
                            singleLine = singleLine,
                            enabled = enabled,
                            isError = isError,
                            interactionSource = actualInteraction,
                            colors = baseColors,
                            contentPadding = PaddingValues(
                                start = 12.dp,
                                end = 12.dp,
                                top = if (compact) 6.dp else 9.dp,
                                bottom = if (compact) 6.dp else 8.dp
                            ),
                            container = {
                                OutlinedTextFieldDefaults.Container(
                                    enabled = enabled,
                                    isError = isError,
                                    interactionSource = actualInteraction,
                                    colors = baseColors,
                                    shape = actualShape,
                                    focusedBorderThickness = 0.dp,
                                    unfocusedBorderThickness = 0.dp
                                )
                            }
                        )
                    }
                )
            }
        }

        if (supportingText != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 4.dp)
            ) {
                ProvideTextStyle(
                    value = MaterialTheme.typography.labelSmall.copy(color = p.textTertiary)
                ) {
                    supportingText()
                }
            }
        }
    }
}

/**
 * Constructs one unbroken clockwise path where the raised pill lobe maintains a flat horizontal
 * clearance zone across `[lobeLeft + lobeRadius .. lobeRight - lobeRadius]`, with rounded lobe
 * shoulders transitioning strictly OUTSIDE that envelope into independent top box corner radii.
 */
private fun buildClearanceLabelContourPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    topLeftRadius: Float,
    topRightRadius: Float,
    bottomRadius: Float,
    riseStart: Float,
    lobeLeft: Float,
    lobeRight: Float,
    riseEnd: Float,
    lobeTop: Float,
    lobeRadius: Float
): Path {
    val rise = (top - lobeTop).coerceAtLeast(0f)
    val leftSh = (lobeLeft - riseStart).coerceAtLeast(0f)
    val rightSh = (riseEnd - lobeRight).coerceAtLeast(0f)
    val maxFlatCorner = ((lobeRight - lobeLeft) * 0.45f).coerceAtLeast(0f)
    val lr = lobeRadius.coerceAtMost(rise).coerceAtMost(maxFlatCorner)

    return Path().apply {
        moveTo(left + topLeftRadius, top)

        if (rise > 0.5f) {
            if (riseStart > left + topLeftRadius) {
                lineTo(riseStart, top)
            }
            // Left S-curve strictly outside [lobeLeft + lr .. lobeRight - lr]
            cubicTo(
                riseStart + leftSh * 0.55f, top,
                lobeLeft - leftSh * 0.10f, lobeTop,
                lobeLeft + lr, lobeTop
            )
            // Guaranteed flat horizontal roof covering the entire label text + H clearance
            lineTo(lobeRight - lr, lobeTop)
            // Right S-curve strictly outside [lobeLeft + lr .. lobeRight - lr]
            cubicTo(
                lobeRight + rightSh * 0.10f, lobeTop,
                riseEnd - rightSh * 0.55f, top,
                riseEnd, top
            )
        }

        if (right - topRightRadius > riseEnd) {
            lineTo(right - topRightRadius, top)
        }
        if (topRightRadius > 0.5f) {
            arcTo(
                rect = Rect(right - topRightRadius * 2f, top, right, top + topRightRadius * 2f),
                startAngleDegrees = -90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
        } else {
            lineTo(right, top)
        }

        lineTo(right, bottom - bottomRadius)
        arcTo(
            rect = Rect(right - bottomRadius * 2f, bottom - bottomRadius * 2f, right, bottom),
            startAngleDegrees = 0f,
            sweepAngleDegrees = 90f,
            forceMoveTo = false
        )

        lineTo(left + bottomRadius, bottom)
        arcTo(
            rect = Rect(left, bottom - bottomRadius * 2f, left + bottomRadius * 2f, bottom),
            startAngleDegrees = 90f,
            sweepAngleDegrees = 90f,
            forceMoveTo = false
        )

        lineTo(left, top + topLeftRadius)
        if (topLeftRadius > 0.5f) {
            arcTo(
                rect = Rect(left, top, left + topLeftRadius * 2f, top + topLeftRadius * 2f),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
        } else {
            lineTo(left, top)
        }

        close()
    }
}
