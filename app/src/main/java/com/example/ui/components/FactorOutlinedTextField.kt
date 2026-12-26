package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
 * Drop-in replacement for Material 3 [OutlinedTextField] that closes the top-edge label gap
 * with a continuous rounded pill/capsule border wrapped cleanly around the floating label
 * when focused or non-empty.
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
    val capsuleAlpha by animateFloatAsState(
        targetValue = if (isLabelFloating && labelWidthPx > 0f) 1f else 0f,
        animationSpec = tween(130, easing = EaseOutSnappy),
        label = "capsule_alpha"
    )

    val actualShape = shape ?: RoundedCornerShape(p.wellRadius)
    val baseColors = colors ?: OutlinedTextFieldDefaults.colors(
        focusedBorderColor = p.primary,
        unfocusedBorderColor = p.border,
        focusedLabelColor = p.primary,
        unfocusedLabelColor = p.textSecondary,
        focusedTextColor = p.textPrimary,
        unfocusedTextColor = p.textPrimary,
        cursorColor = p.primary,
        focusedContainerColor = p.well,
        unfocusedContainerColor = p.well,
        errorBorderColor = p.danger,
        errorLabelColor = p.danger
    )

    val measuredLabel: @Composable (() -> Unit)? = if (label != null) {
        {
            Box(
                modifier = Modifier.onGloballyPositioned { coords ->
                    val pos = coords.positionInParent()
                    labelStartPx = pos.x
                    labelWidthPx = coords.size.width.toFloat()
                    labelHeightPx = coords.size.height.toFloat()
                }
            ) {
                label()
            }
        }
    } else null

    val topEdgeOffsetPx = with(density) { 8.dp.toPx() }
    val padHPx = with(density) { 7.dp.toPx() }
    val padVPx = with(density) { 3.dp.toPx() }
    val pillStrokePx = with(density) { strokeWidth.toPx() }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.drawWithContent {
            drawContent()
            if (capsuleAlpha > 0.01f && labelWidthPx > 0f) {
                val pillW = (labelWidthPx + padHPx * 2f).coerceAtMost(size.width - 12f)
                val pillH = (labelHeightPx + padVPx * 2f).coerceAtLeast(with(density) { 18.dp.toPx() })
                val pillX = if (labelStartPx > 0f) {
                    (labelStartPx - padHPx).coerceIn(4f, size.width - pillW - 4f)
                } else {
                    if (isRtl) size.width - pillW - with(density) { 10.dp.toPx() }
                    else with(density) { 10.dp.toPx() }
                }
                val pillY = (topEdgeOffsetPx - pillH / 2f).coerceAtLeast(0f)
                val corner = pillH / 2f

                // Draw solid subtle backing only along the border-line edge? No — draw the crisp continuous
                // rounded capsule rim that wraps cleanly around the floating label and reconnects the top border!
                drawRoundRect(
                    color = borderColor.copy(alpha = borderColor.alpha * capsuleAlpha),
                    topLeft = Offset(pillX, pillY),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = pillStrokePx)
                )
            }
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
