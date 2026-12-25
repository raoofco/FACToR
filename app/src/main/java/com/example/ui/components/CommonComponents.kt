package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppThemeMode
import com.example.data.model.RateSource
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Responsive ease-out curve used for tab switching, dock indicator glide, and icon morphs.
 */
val EaseOutSnappy = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/**
 * Reusable icon morphing transition combining crisp ease-out scale, subtle rotation, and crossfade.
 */
@Composable
fun MorphingIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = imageVector,
        transitionSpec = {
            (fadeIn(tween(80, easing = EaseOutSnappy)) +
                scaleIn(tween(90, easing = EaseOutSnappy), initialScale = 0.72f)) togetherWith
                (fadeOut(tween(60, easing = EaseOutSnappy)) +
                    scaleOut(tween(60, easing = EaseOutSnappy), targetScale = 0.78f))
        },
        label = "morph_icon"
    ) { icon ->
        val rot by animateFloatAsState(
            targetValue = 0f,
            animationSpec = tween(80, easing = EaseOutSnappy),
            label = "morph_icon_rot"
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier.graphicsLayer { rotationZ = rot }
        )
    }
}

/**
 * Theme-aware background canvas:
 * - Binance, Flutter, Rust, React: ultra-fast solid dark surface (zero idle GPU churn).
 * - SoftGlass: subtle drifting ambient glass-reflection orbs behind frosted cards.
 */
@Composable
fun AuroraAmbientBackground(modifier: Modifier = Modifier) {
    val p = AppTheme.palette
    if (!p.showAmbientOrbs) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(p.background)
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "glass_ambient")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glass_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(p.background)
    ) {
        val w = size.width
        val h = size.height
        val s1 = sin(phase)
        val c1 = cos(phase)
        val s2 = sin(phase * 0.7f + 1.4f)
        val c2 = cos(phase * 0.7f + 1.4f)

        val s3 = sin(phase * 0.55f + 3.1f)
        val c3 = cos(phase * 0.55f + 3.1f)

        val orb1 = Offset(w * (0.82f + 0.10f * c1), h * (0.12f + 0.08f * s1))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(p.orbColor1.copy(alpha = 0.34f), Color.Transparent),
                center = orb1,
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = orb1
        )

        val orb2 = Offset(w * (0.14f + 0.14f * s2), h * (0.34f + 0.11f * c2))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(p.orbColor2.copy(alpha = 0.32f), Color.Transparent),
                center = orb2,
                radius = w * 0.90f
            ),
            radius = w * 0.90f,
            center = orb2
        )

        val orb3 = Offset(w * (0.76f - 0.14f * s1), h * (0.64f + 0.09f * c3))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(p.orbColor3.copy(alpha = 0.24f), Color.Transparent),
                center = orb3,
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = orb3
        )

        if (p.orbColor4 != Color.Transparent) {
            val orb4 = Offset(w * (0.28f + 0.16f * c3), h * (0.88f - 0.06f * s2))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.orbColor4.copy(alpha = 0.22f), Color.Transparent),
                    center = orb4,
                    radius = w * 0.76f
                ),
                radius = w * 0.76f,
                center = orb4
            )
        }

        // Soft upper atmospheric veil so frosted cards catch light evenly
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x1AE6EEFF), Color.Transparent, Color(0x120B1220))
            )
        )
    }
}

/**
 * Theme-adaptive card surface for all 5 FACToR themes.
 */
@Composable
fun OledCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    elevationDp: Dp = 0.dp,
    bottomLipDp: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = AppTheme.palette
    val effectiveRadius = cornerRadius ?: p.cardRadius
    val effectiveBg = backgroundColor ?: p.surface
    val shape = remember(effectiveRadius) { RoundedCornerShape(effectiveRadius) }

    val borderModifier = if (borderColor != null) {
        Modifier.border(borderWidth, borderColor.copy(alpha = 0.55f), shape)
    } else if (p.isGlass) {
        Modifier.border(1.dp, p.cardBorderBrush, shape)
    } else {
        Modifier.border(borderWidth, p.border, shape)
    }

    Column(
        modifier = modifier
            .clip(shape)
            .let { base ->
                if (p.isGlass && backgroundColor == null) {
                    base.background(p.glassSurfaceBrush, shape)
                } else {
                    base.background(effectiveBg, shape)
                }
            }
            .then(borderModifier)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Primary action button styled per active theme with GPU spring press feedback.
 */
@Composable
fun YellowPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    testTag: String? = null
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.62f),
        label = "primary_btn_scale"
    )
    val contentColor = if (enabled) p.onPrimary else p.textSecondary
    val shape = remember(p.buttonRadius) { RoundedCornerShape(p.buttonRadius) }

    Box(
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clip(shape)
            .let {
                if (enabled) {
                    val borderMod = if (p.isGlass) {
                        it.border(1.dp, Color.White.copy(alpha = 0.40f), shape)
                    } else it
                    if (p.mode == AppThemeMode.BINANCE) {
                        borderMod.background(p.primary, shape)
                    } else {
                        borderMod.background(p.primaryBrush, shape)
                    }
                } else {
                    it
                        .background(p.surfaceElevated, shape)
                        .border(1.dp, p.border, shape)
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = p.onPrimary.copy(alpha = 0.22f)),
                enabled = enabled
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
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

/**
 * Secondary outlined/tonal button matching active theme.
 */
@Composable
fun OledOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    borderColor: Color? = null,
    contentColor: Color? = null,
    testTag: String? = null
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.65f),
        label = "outlined_btn_scale"
    )
    val shape = remember(p.buttonRadius) { RoundedCornerShape(p.buttonRadius) }
    val effectiveBorder = borderColor ?: p.border
    val effectiveContent = contentColor ?: p.textPrimary

    Box(
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clip(shape)
            .background(if (p.isGlass) Color(0x2EFFFFFF) else p.surfaceElevated, shape)
            .border(1.dp, effectiveBorder, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = p.primary.copy(alpha = 0.22f))
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides effectiveContent) {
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
                    color = effectiveContent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Smooth gliding segmented selector reacting to active theme.
 */
@Composable
fun <T> SegmentedPillSelector(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segment"
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val selectedIndex = options.indexOf(selected).coerceAtLeast(0)
    val trackRadius = p.wellRadius + 2.dp
    val thumbRadius = p.wellRadius - 1.dp
    val trackShape = remember(trackRadius) { RoundedCornerShape(trackRadius) }
    val thumbShape = remember(thumbRadius) { RoundedCornerShape(thumbRadius) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(trackShape)
            .background(p.well, trackShape)
            .border(1.dp, p.border, trackShape)
            .padding(4.dp)
    ) {
        val count = options.size.coerceAtLeast(1)
        val segmentWidth = maxWidth / count
        val animatedIndex by animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec = spring(stiffness = 460f, dampingRatio = 0.78f),
            label = "seg_slide"
        )

        val thumbModifier = when (p.mode) {
            AppThemeMode.BINANCE, AppThemeMode.RUST -> Modifier
                .background(p.surfaceElevated, thumbShape)
                .border(1.dp, p.primary.copy(alpha = 0.45f), thumbShape)
            AppThemeMode.SOFT_GLASS -> Modifier
                .background(
                    Brush.linearGradient(listOf(Color(0x66FFFFFF), Color(0x33D5E3FF))),
                    thumbShape
                )
                .border(1.dp, Color.White.copy(alpha = 0.58f), thumbShape)
            AppThemeMode.FLUTTER, AppThemeMode.REACT -> Modifier
                .background(p.accentContainer, thumbShape)
        }

        Box(
            modifier = Modifier
                .width(segmentWidth)
                .fillMaxHeight()
                .offset {
                    val segPx = with(density) { segmentWidth.toPx() }
                    IntOffset((animatedIndex * segPx).roundToInt(), 0)
                }
                .clip(thumbShape)
                .then(thumbModifier)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { idx, option ->
                val isSelected = idx == selectedIndex
                val activeFg = when (p.mode) {
                    AppThemeMode.SOFT_GLASS -> Color.White
                    else -> p.primary
                }
                val fg by animateColorAsState(
                    targetValue = if (isSelected) activeFg else p.textSecondary,
                    animationSpec = tween(durationMillis = 80, easing = EaseOutSnappy),
                    label = "seg_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .clip(thumbShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(option)
                            }
                        }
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
}

/**
 * Compact status pill for tgju live / manual rate source.
 */
@Composable
fun RateSourcePill(
    source: RateSource,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val isLive = source == RateSource.TGJU
    val dot = if (isLive) p.positive else p.primary
    val text = if (isLive) "tgju" else "دستی"

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(if (isLive) p.positiveContainer else p.accentContainer)
            .border(1.dp, dot.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .drawBehind {
                    drawCircle(color = dot.copy(alpha = 0.35f), radius = size.minDimension * 0.95f)
                    drawCircle(color = dot, radius = size.minDimension * 0.48f)
                }
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = dot,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * Compact rounded square action key inside a guaranteed 48dp touch target.
 */
@Composable
fun SkeuoSquareActionKey(
    onClick: () -> Unit,
    contentDescription: String,
    isPrimaryYellow: Boolean = true,
    sizeDp: Dp = 32.dp,
    testTag: String? = null,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.58f),
        label = "key_scale"
    )
    val shape = remember(p.wellRadius) { RoundedCornerShape(p.wellRadius) }
    val iconColor = if (isPrimaryYellow) p.onPrimary else p.textPrimary

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 22.dp, color = p.primary.copy(alpha = 0.3f)),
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
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(shape)
                .let {
                    if (isPrimaryYellow) {
                        if (p.mode == AppThemeMode.BINANCE) {
                            it.background(p.primary, shape)
                        } else {
                            it.background(p.primaryBrush, shape)
                        }
                    } else {
                        it
                            .background(p.surfaceElevated, shape)
                            .border(1.dp, p.border, shape)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides iconColor) {
                icon()
            }
        }
    }
}

/**
 * Smooth toggle switch styled per active theme with placement-phase animation.
 */
@Composable
fun SkeuoSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val density = LocalDensity.current

    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(stiffness = 550f, dampingRatio = 0.72f),
        label = "switch_thumb"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 750f),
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
                .clip(CircleShape)
                .let {
                    if (checked) {
                        val activeTrack = if (p.mode == AppThemeMode.SOFT_GLASS) p.positive else p.primary
                        it
                            .background(activeTrack, CircleShape)
                            .border(1.dp, Color.White.copy(alpha = if (p.isGlass) 0.45f else 0.10f), CircleShape)
                    } else {
                        it
                            .background(p.well, CircleShape)
                            .border(1.dp, p.border, CircleShape)
                    }
                }
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset {
                        val travelPx = with(density) { 22.dp.toPx() }
                        IntOffset((thumbProgress * travelPx).roundToInt(), 0)
                    }
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            checked && p.mode == AppThemeMode.BINANCE -> Color(0xFF181A20)
                            checked && p.mode == AppThemeMode.FLUTTER -> p.onPrimary
                            checked && p.mode == AppThemeMode.REACT -> p.onPrimary
                            checked -> Color.White
                            else -> p.textSecondary
                        }
                    )
            )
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
    val p = AppTheme.palette
    val shape = remember(p.wellRadius) { RoundedCornerShape(p.wellRadius + 2.dp) }
    Row(
        modifier = modifier
            .clip(shape)
            .background(p.well)
            .border(1.dp, p.border, shape)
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
                tint = p.textPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
        AnimatedContent(
            targetState = quantity,
            transitionSpec = {
                (fadeIn(tween(75, easing = EaseOutSnappy)) + slideInVertically(tween(75, easing = EaseOutSnappy)) { -it / 2 }) togetherWith
                    (fadeOut(tween(60, easing = EaseOutSnappy)) + slideOutVertically(tween(60, easing = EaseOutSnappy)) { it / 2 })
            },
            label = "qty_anim"
        ) { q ->
            Text(
                text = Formatters.formatNumber(q, usePersianDigits),
                style = MaterialTheme.typography.titleSmall,
                color = p.primary,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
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
                tint = p.onPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Smooth rolling/crossfade numeric text animation for prices & totals.
 */
@Composable
fun AnimatedPriceText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = AppTheme.palette.textPrimary,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    maxLines: Int = 1
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (fadeIn(tween(85, easing = EaseOutSnappy)) +
                slideInVertically(tween(85, easing = EaseOutSnappy)) { it / 4 }) togetherWith
                (fadeOut(tween(60, easing = EaseOutSnappy)) +
                    slideOutVertically(tween(60, easing = EaseOutSnappy)) { -it / 4 })
        },
        modifier = modifier,
        label = "price_roll"
    ) { value ->
        Text(
            text = value,
            style = style,
            color = color,
            fontWeight = fontWeight,
            maxLines = maxLines
        )
    }
}

@Composable
fun EmptyInvoiceArtwork(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionButton: (@Composable () -> Unit)? = null
) {
    val p = AppTheme.palette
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
                .clip(RoundedCornerShape(p.cardRadius))
                .background(p.surface)
                .border(1.dp, p.cardBorderBrush, RoundedCornerShape(p.cardRadius))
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
            color = p.textPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = p.textSecondary,
            textAlign = TextAlign.Center
        )
        if (actionButton != null) {
            Spacer(modifier = Modifier.height(18.dp))
            actionButton()
        }
    }
}
