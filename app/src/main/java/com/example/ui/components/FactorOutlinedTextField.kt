package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppTheme

/**
 * Drop-in replacement for Material 3 [OutlinedTextField] that renders ONE seamless continuous
 * outer contour — including a soft-shouldered rounded pill bulge around the floating label
 * when focused or non-empty — with matching interior background fill and balanced 4-sided
 * label padding.
 */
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
    colors: TextFieldColors? = null
) {
    val p = AppTheme.palette
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by actualInteraction.collectIsFocusedAsState()
    val hasLabel = label != null
    val isLabelFloating = hasLabel && (isFocused || value.isNotEmpty())

    var labelStartPx by remember { mutableFloatStateOf(0f) }
    var labelWidthPx by remember { mutableFloatStateOf(0f) }
    var labelHeightPx by remember { mutableFloatStateOf(0f) }

    val targetBorderColor = when {
        isError -> p.danger
        isFocused -> p.primary
        !enabled -> p.border.copy(alpha = 0.45f)
        else -> p.border
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(120),
        label = "capsule_border_color"
    )
    val strokeWidth by animateDpAsState(
        targetValue = if (isFocused) 1.5.dp else 1.dp,
        animationSpec = tween(120),
        label = "capsule_stroke_w"
    )
    val bulgeFactor by animateFloatAsState(
        targetValue = if (isLabelFloating && labelWidthPx > 0f) 1f else 0f,
        animationSpec = tween(150, easing = EaseOutSnappy),
        label = "capsule_bulge"
    )

    val actualShape = shape ?: RoundedCornerShape(p.wellRadius)
    val resolvedFill = p.well

    // Suppress M3's notched border and container fill so our single unified Path owns both
    // the background fill and the unbroken continuous border stroke.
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

    // Keep balanced padding on all 4 sides of the floating label inside the raised pill lobe.
    val measuredLabel: @Composable (() -> Unit)? = if (label != null) {
        {
            Box(
                modifier = Modifier
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInParent()
                        labelStartPx = pos.x
                        labelWidthPx = coords.size.width.toFloat()
                        labelHeightPx = coords.size.height.toFloat()
                    }
                    .padding(horizontal = if (isLabelFloating) 4.dp else 0.dp)
            ) {
                label()
            }
        }
    } else null

    val topLineOffsetPx = with(density) { 8.dp.toPx() }
    val boxCornerPx = with(density) { p.wellRadius.toPx().coerceAtLeast(10f) }
    val pillPadHPx = with(density) { 8.dp.toPx() }
    val pillPadVPx = with(density) { 5.dp.toPx() }
    val shoulderPx = with(density) { 10.dp.toPx() }
    val strokePx = with(density) { strokeWidth.toPx() }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.drawWithContent {
            val inset = strokePx / 2f
            val boxTop = if (hasLabel) topLineOffsetPx else inset
            val boxBottom = (size.height - inset).coerceAtLeast(boxTop + 20f)
            val boxLeft = inset
            val boxRight = (size.width - inset).coerceAtLeast(boxLeft + 20f)
            val r = boxCornerPx.coerceAtMost((boxBottom - boxTop) / 2f)

            val contour = if (bulgeFactor > 0.01f && labelWidthPx > 0f) {
                val pillW = (labelWidthPx + pillPadHPx * 2f)
                    .coerceAtMost((boxRight - boxLeft - r * 2f - 4f).coerceAtLeast(24f))
                val measuredCenterX = if (labelStartPx > 0f) {
                    labelStartPx + labelWidthPx / 2f
                } else {
                    if (isRtl) boxRight - r - pillW / 2f - with(density) { 8.dp.toPx() }
                    else boxLeft + r + pillW / 2f + with(density) { 8.dp.toPx() }
                }
                val minPillLeft = boxLeft + r + shoulderPx * 0.5f
                val maxPillRight = boxRight - r - shoulderPx * 0.5f
                val rawLeft = (measuredCenterX - pillW / 2f).coerceIn(
                    minPillLeft.coerceAtMost(maxPillRight),
                    (maxPillRight - pillW).coerceAtLeast(minPillLeft)
                )
                val pillLeft = rawLeft
                val pillRight = (pillLeft + pillW).coerceAtMost(boxRight - r)

                // Symmetric vertical rise so the label sits centered with equal top/bottom air!
                val halfPillRise = ((labelHeightPx / 2f + pillPadVPx).coerceAtMost(boxTop - inset)) * bulgeFactor
                val lobeTop = (boxTop - halfPillRise).coerceAtLeast(inset)
                val lobeCorner = halfPillRise.coerceAtLeast(1f)
                val sh = shoulderPx.coerceAtMost((pillLeft - (boxLeft + r)).coerceAtLeast(0f))
                    .coerceAtMost(((boxRight - r) - pillRight).coerceAtLeast(0f))

                buildSeamlessLabelContourPath(
                    left = boxLeft,
                    top = boxTop,
                    right = boxRight,
                    bottom = boxBottom,
                    boxRadius = r,
                    lobeLeft = pillLeft,
                    lobeRight = pillRight,
                    lobeTop = lobeTop,
                    lobeRadius = lobeCorner,
                    shoulder = sh
                )
            } else {
                Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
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

            // Fill interior cleanly inside the exact same contour (including inside the top pill lobe!)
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
        },
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = measuredLabel,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = actualInteraction,
        shape = actualShape,
        colors = baseColors
    )
}

/**
 * Constructs one unbroken clockwise path for a rounded rectangle with a softly raised
 * rounded pill lobe along its top edge. Every transition uses smooth cubic Bezier shoulders
 * so there are zero sharp corners or broken strokes.
 */
private fun buildSeamlessLabelContourPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    boxRadius: Float,
    lobeLeft: Float,
    lobeRight: Float,
    lobeTop: Float,
    lobeRadius: Float,
    shoulder: Float
): Path {
    val rise = (top - lobeTop).coerceAtLeast(0f)
    val lr = lobeRadius.coerceAtMost(rise).coerceAtMost((lobeRight - lobeLeft) * 0.45f)
    val sh = shoulder.coerceAtLeast(0f)

    return Path().apply {
        // Start right after top-left box corner
        moveTo(left + boxRadius, top)

        if (rise > 0.5f) {
            val riseStart = (lobeLeft - sh).coerceAtLeast(left + boxRadius)
            val riseEnd = (lobeRight + sh).coerceAtMost(right - boxRadius)
            lineTo(riseStart, top)
            // Soft S-curve up onto the top of the label pill
            cubicTo(
                riseStart + sh * 0.55f, top,
                lobeLeft - sh * 0.15f, lobeTop,
                lobeLeft + lr, lobeTop
            )
            lineTo(lobeRight - lr, lobeTop)
            // Soft S-curve back down onto the main top border line
            cubicTo(
                lobeRight + sh * 0.15f, lobeTop,
                riseEnd - sh * 0.55f, top,
                riseEnd, top
            )
        }

        lineTo(right - boxRadius, top)
        arcTo(
            rect = Rect(right - boxRadius * 2f, top, right, top + boxRadius * 2f),
            startAngleDegrees = -90f,
            sweepAngleDegrees = 90f,
            forceMoveTo = false
        )

        lineTo(right, bottom - boxRadius)
        arcTo(
            rect = Rect(right - boxRadius * 2f, bottom - boxRadius * 2f, right, bottom),
            startAngleDegrees = 0f,
            sweepAngleDegrees = 90f,
            forceMoveTo = false
        )

        lineTo(left + boxRadius, bottom)
        arcTo(
            rect = Rect(left, bottom - boxRadius * 2f, left + boxRadius * 2f, bottom),
            startAngleDegrees = 90f,
            sweepAngleDegrees = 90f,
            forceMoveTo = false
        )

        lineTo(left, top + boxRadius)
        arcTo(
            rect = Rect(left, top, left + boxRadius * 2f, top + boxRadius * 2f),
            startAngleDegrees = 180f,
            sweepAngleDegrees = 90f,
            forceMoveTo = false
        )

        close()
    }
}
