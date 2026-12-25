package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.RateSource
import com.example.ui.theme.EdgeShadow
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.OnYellowText
import com.example.ui.theme.RaisedBottom
import com.example.ui.theme.RaisedTop
import com.example.ui.theme.RecessedWell
import com.example.ui.theme.RimHighlight
import com.example.ui.theme.RimHighlightSoft
import com.example.ui.theme.SignalYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrueBlack
import com.example.ui.theme.YellowBevelBottom
import com.example.ui.theme.YellowBevelTop
import com.example.ui.theme.YellowEdgeLip
import com.example.ui.theme.YellowRimSpecular
import com.example.util.Formatters

@Composable
fun OledCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = RaisedTop,
    borderColor: Color = RimHighlight,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    elevationDp: Dp = 4.dp,
    bottomLipDp: Dp = 2.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val bottomTone = if (backgroundColor == RaisedTop) {
        RaisedBottom
    } else {
        Color(
            red = (backgroundColor.red * 0.78f).coerceIn(0f, 1f),
            green = (backgroundColor.green * 0.78f).coerceIn(0f, 1f),
            blue = (backgroundColor.blue * 0.80f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }

    Column(
        modifier = modifier
            .skeuoRaisedSurface(
                cornerRadius = cornerRadius,
                topColor = backgroundColor,
                bottomColor = bottomTone,
                rimColor = borderColor,
                sideBorderColor = RimHighlightSoft,
                shadowColor = EdgeShadow,
                elevationDp = elevationDp,
                bottomLipDp = bottomLipDp
            )
            .clip(RoundedCornerShape(cornerRadius))
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun YellowPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    testTag: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) 2.5.dp else 0.dp,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.65f),
        label = "yellow_btn_press"
    )
    val lipHeight by animateDpAsState(
        targetValue = if (pressed && enabled) 0.5.dp else 3.dp,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.65f),
        label = "yellow_btn_lip"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.985f else 1f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.7f),
        label = "yellow_btn_scale"
    )

    val topFace = if (enabled) {
        if (pressed) YellowBevelBottom else YellowBevelTop
    } else ElevatedSurface
    val bottomFace = if (enabled) YellowBevelBottom else Color(0xFF141418)
    val lipColor = if (enabled) YellowEdgeLip else Color(0xFF0A0A0D)
    val contentColor = if (enabled) OnYellowText else TextSecondary

    Box(
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .let { if (testTag != null) it.testTag(testTag) else it }
            .drawBehind {
                val r = 14.dp.toPx()
                val lipPx = lipHeight.toPx()
                val yOff = pressOffset.toPx()

                // Soft grounded shadow underneath keycap
                drawRoundRect(
                    color = Color.Black.copy(alpha = if (pressed) 0.35f else 0.6f),
                    topLeft = Offset(0f, yOff + lipPx + 1.dp.toPx()),
                    size = Size(size.width, size.height - 2.dp.toPx()),
                    cornerRadius = CornerRadius(r, r)
                )

                // Physical thickness side/bottom lip
                drawRoundRect(
                    color = lipColor,
                    topLeft = Offset(0f, yOff + lipPx),
                    size = Size(size.width, size.height - 3.dp.toPx()),
                    cornerRadius = CornerRadius(r, r)
                )

                // Main matte keycap face
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(topFace, bottomFace)),
                    topLeft = Offset(0f, yOff),
                    size = Size(size.width, size.height - 3.dp.toPx()),
                    cornerRadius = CornerRadius(r, r)
                )
            }
            .drawWithContent {
                drawContent()
                if (enabled) {
                    val r = 14.dp.toPx()
                    val yOff = pressOffset.toPx()
                    val inset = r * 0.6f
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                YellowRimSpecular.copy(alpha = if (pressed) 0.3f else 0.72f),
                                Color.Transparent
                            )
                        ),
                        start = Offset(inset, yOff + 1.2.dp.toPx()),
                        end = Offset(size.width - inset, yOff + 1.2.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(bottom = 3.dp)
            .offset(y = pressOffset),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                if (icon != null) {
                    icon()
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun OledOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    borderColor: Color = RimHighlight,
    contentColor: Color = TextPrimary,
    testTag: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (pressed) 2.dp else 0.dp,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.65f),
        label = "dark_btn_press"
    )
    val lipHeight by animateDpAsState(
        targetValue = if (pressed) 0.5.dp else 2.5.dp,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.65f),
        label = "dark_btn_lip"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.7f),
        label = "dark_btn_scale"
    )

    Box(
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .let { if (testTag != null) it.testTag(testTag) else it }
            .drawBehind {
                val r = 14.dp.toPx()
                val lipPx = lipHeight.toPx()
                val yOff = pressOffset.toPx()

                drawRoundRect(
                    color = Color.Black.copy(alpha = if (pressed) 0.35f else 0.68f),
                    topLeft = Offset(0f, yOff + lipPx + 1.dp.toPx()),
                    size = Size(size.width, size.height - 2.5.dp.toPx()),
                    cornerRadius = CornerRadius(r, r)
                )
                drawRoundRect(
                    color = Color(0xFF070709),
                    topLeft = Offset(0f, yOff + lipPx),
                    size = Size(size.width, size.height - 2.5.dp.toPx()),
                    cornerRadius = CornerRadius(r, r)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        if (pressed) listOf(Color(0xFF131318), Color(0xFF18181E))
                        else listOf(Color(0xFF23232B), Color(0xFF15151A))
                    ),
                    topLeft = Offset(0f, yOff),
                    size = Size(size.width, size.height - 2.5.dp.toPx()),
                    cornerRadius = CornerRadius(r, r)
                )
            }
            .drawWithContent {
                drawContent()
                val r = 14.dp.toPx()
                val yOff = pressOffset.toPx()
                val strokeW = 1.dp.toPx()
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(borderColor.copy(alpha = 0.78f), Color.Black.copy(alpha = 0.6f))
                    ),
                    topLeft = Offset(strokeW / 2f, yOff + strokeW / 2f),
                    size = Size(size.width - strokeW, size.height - 2.5.dp.toPx() - strokeW),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = strokeW)
                )
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(bottom = 2.5.dp)
            .offset(y = pressOffset),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                if (icon != null) {
                    icon()
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun <T> SegmentedPillSelector(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segment"
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .skeuoRecessedWell(cornerRadius = 14.dp)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, option ->
            val isSelected = option == selected
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val fg by animateColorAsState(
                targetValue = if (isSelected) OnYellowText else TextSecondary,
                animationSpec = spring(stiffness = 500f),
                label = "seg_fg"
            )
            val yOffset by animateDpAsState(
                targetValue = if (pressed) 1.5.dp else 0.dp,
                animationSpec = spring(stiffness = 800f),
                label = "seg_press"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .offset(y = yOffset)
                    .let {
                        if (isSelected) {
                            it.drawBehind {
                                val r = 10.dp.toPx()
                                drawRoundRect(
                                    color = YellowEdgeLip,
                                    topLeft = Offset(0f, 1.5.dp.toPx()),
                                    size = size,
                                    cornerRadius = CornerRadius(r, r)
                                )
                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(YellowBevelTop, YellowBevelBottom)),
                                    topLeft = Offset.Zero,
                                    size = Size(size.width, size.height - 0.5.dp.toPx()),
                                    cornerRadius = CornerRadius(r, r)
                                )
                                val inset = r * 0.6f
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color.Transparent, YellowRimSpecular.copy(alpha = 0.7f), Color.Transparent)
                                    ),
                                    start = Offset(inset, 1.dp.toPx()),
                                    end = Offset(size.width - inset, 1.dp.toPx()),
                                    strokeWidth = 0.9.dp.toPx()
                                )
                            }
                        } else it
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        if (!isSelected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(option)
                        }
                    }
                    .padding(vertical = 9.dp, horizontal = 6.dp)
                    .testTag("${testTagPrefix}_$idx"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelProvider(option),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Tactile recessed black LED indicator pill for tgju / manual rate source.
 */
@Composable
fun RateSourcePill(
    source: RateSource,
    modifier: Modifier = Modifier
) {
    val isLive = source == RateSource.TGJU
    val dot = if (isLive) LiveGreen else SignalYellow
    val text = if (isLive) "tgju" else "دستی"

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(TrueBlack)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF000000), if (isLive) HairlineBorder else dot.copy(alpha = 0.45f))
                ),
                shape = CircleShape
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .drawBehind {
                    drawCircle(color = dot.copy(alpha = 0.35f), radius = size.minDimension * 0.95f)
                    drawCircle(color = dot, radius = size.minDimension * 0.45f)
                }
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (isLive) TextSecondary else dot,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

/**
 * Raised tactile hardware square keycap placed inside a full 48dp accessible touch target.
 */
@Composable
fun SkeuoSquareActionKey(
    onClick: () -> Unit,
    contentDescription: String,
    isPrimaryYellow: Boolean = true,
    sizeDp: Dp = 30.dp,
    testTag: String? = null,
    icon: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val yOff by animateDpAsState(
        targetValue = if (pressed) 1.5.dp else 0.dp,
        animationSpec = spring(stiffness = 950f, dampingRatio = 0.65f),
        label = "key_press"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 950f, dampingRatio = 0.7f),
        label = "key_scale"
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = contentDescription
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .let { if (testTag != null) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .offset(y = yOff)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .drawBehind {
                    val r = 8.dp.toPx()
                    val lip = if (pressed) 0.5.dp.toPx() else 2.dp.toPx()
                    if (isPrimaryYellow) {
                        drawRoundRect(
                            color = YellowEdgeLip,
                            topLeft = Offset(0f, lip),
                            size = size,
                            cornerRadius = CornerRadius(r, r)
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(YellowBevelTop, YellowBevelBottom)),
                            size = size,
                            cornerRadius = CornerRadius(r, r)
                        )
                        drawLine(
                            color = YellowRimSpecular.copy(alpha = 0.65f),
                            start = Offset(r * 0.6f, 1.dp.toPx()),
                            end = Offset(size.width - r * 0.6f, 1.dp.toPx()),
                            strokeWidth = 0.9.dp.toPx()
                        )
                    } else {
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.75f),
                            topLeft = Offset(0f, lip),
                            size = size,
                            cornerRadius = CornerRadius(r, r)
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xFF24242D), Color(0xFF14141A))),
                            size = size,
                            cornerRadius = CornerRadius(r, r)
                        )
                        drawRoundRect(
                            color = RimHighlight.copy(alpha = 0.75f),
                            size = size,
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
    }
}

/**
 * Tactile matte physical toggle switch inside a recessed groove track.
 */
@Composable
fun SkeuoSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.75f),
        label = "switch_thumb"
    )
    val trackGlow by animateColorAsState(
        targetValue = if (checked) Color(0xFF3A3100) else RecessedWell,
        animationSpec = spring(stiffness = 500f),
        label = "switch_track"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = 800f),
        label = "switch_scale"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(28.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .skeuoRecessedWell(
                    cornerRadius = 14.dp,
                    topColor = trackGlow,
                    bottomColor = if (checked) Color(0xFF282200) else Color(0xFF0E0E12)
                )
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            // Note: in RTL, offset moves right-to-left visually which feels super natural!
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .drawBehind {
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.6f),
                            center = Offset(size.width / 2f, size.height / 2f + 1.5.dp.toPx()),
                            radius = size.minDimension / 2f
                        )
                        drawCircle(
                            brush = Brush.verticalGradient(
                                if (checked) listOf(YellowBevelTop, YellowBevelBottom)
                                else listOf(Color(0xFF34343E), Color(0xFF1E1E25))
                            )
                        )
                        drawCircle(
                            color = if (checked) YellowRimSpecular.copy(alpha = 0.65f) else RimHighlight,
                            radius = size.minDimension / 2f - 0.5.dp.toPx(),
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (checked) OnYellowText.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.45f))
                )
            }
        }
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    usePersianDigits: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .skeuoRecessedWell(cornerRadius = 12.dp)
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkeuoSquareActionKey(
            onClick = onDecrement,
            contentDescription = "کاهش تعداد",
            isPrimaryYellow = false,
            sizeDp = 30.dp,
            testTag = "stepper_minus"
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "کاهش تعداد",
                tint = TextPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = Formatters.formatNumber(quantity, usePersianDigits),
            style = MaterialTheme.typography.titleSmall,
            color = SignalYellow,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        SkeuoSquareActionKey(
            onClick = onIncrement,
            contentDescription = "افزایش تعداد",
            isPrimaryYellow = true,
            sizeDp = 30.dp,
            testTag = "stepper_plus"
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "افزایش تعداد",
                tint = OnYellowText,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun EmptyInvoiceArtwork(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionButton: (@Composable () -> Unit)? = null
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_invoice)
    } else null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .aspectRatio(4f / 3f)
                .skeuoRecessedWell(cornerRadius = 18.dp, topColor = TrueBlack, bottomColor = Color(0xFF060608))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = R.drawable.img_empty_invoice,
                contentDescription = title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        if (actionButton != null) {
            Spacer(modifier = Modifier.height(18.dp))
            actionButton()
        }
    }
}
