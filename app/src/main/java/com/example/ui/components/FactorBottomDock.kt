package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BottomBarStyle
import com.example.data.model.AppThemeMode
import com.example.ui.AppTab
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.tan

data class DockNavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val DockRubberyEasing = CubicBezierEasing(0.32f, 0.0f, 0.18f, 1.0f)

/**
 * High-performance bottom navigation bar supporting:
 * - True Floating (overlay over scrollable menu content) or Docked mode
 * - Classic Linear or Experimental Crisp Rounded Triangular layout
 * - Liquid Glass refractive/magnifying optical lens active indicator
 * - Distance-proportional smooth indicator glide (and direct 2D straight-line jumps in triangle mode!)
 * - Rubbery 360° tire-squash spin + subtle upward hop on crossed/arriving tab icons
 */
@Composable
fun FactorBottomDock(
    destinations: List<DockNavDestination>,
    activeTab: AppTab,
    cartCount: Int,
    usePersianDigits: Boolean,
    floating: Boolean,
    triangular: Boolean = false,
    style: BottomBarStyle = if (triangular) BottomBarStyle.TRIANGULAR else BottomBarStyle.LINEAR,
    liquidGlassMagnifier: Boolean,
    isPagerDragging: Boolean = false,
    indicatorPosition: () -> Float,
    onSelectTab: (AppTab) -> Unit,
    onScrubStart: () -> Unit = {},
    onScrubFraction: (Float) -> Unit = {},
    onScrubEnd: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val useMagnifier = p.isGlass && liquidGlassMagnifier
    val effectiveFloating = if (style == BottomBarStyle.SMILE) true else floating

    val spinProgress = remember(destinations.size) {
        List(destinations.size) { Animatable(0f) }
    }

    val hopPx = with(density) { 6.dp.toPx() }
    val dockShape = remember(p.dockRadius, p.mode, effectiveFloating) {
        if (effectiveFloating) RoundedCornerShape(p.dockRadius.coerceAtLeast(28.dp))
        else RoundedCornerShape(0.dp)
    }
    val pillShape = remember(p.mode, useMagnifier) {
        when {
            useMagnifier -> CircleShape
            p.mode == AppThemeMode.BINANCE || p.mode == AppThemeMode.RUST -> RoundedCornerShape(14.dp)
            else -> CircleShape
        }
    }

    fun triggerIconSpin(index: Int) {
        val anim = spinProgress.getOrNull(index) ?: return
        scope.launch {
            anim.snapTo(0f)
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 460,
                    easing = DockRubberyEasing
                )
            )
            anim.snapTo(0f)
        }
    }

    if (style == BottomBarStyle.TRIANGULAR) {
        TriangularBottomDock(
            destinations = destinations,
            activeTab = activeTab,
            cartCount = cartCount,
            usePersianDigits = usePersianDigits,
            floating = effectiveFloating,
            useMagnifier = useMagnifier,
            isPagerDragging = isPagerDragging,
            indicatorPosition = indicatorPosition,
            spinProgress = spinProgress,
            hopPx = hopPx,
            pillShape = pillShape,
            onTriggerIconSpin = ::triggerIconSpin,
            onSelectTab = onSelectTab,
            onScrubStart = onScrubStart,
            onScrubFraction = onScrubFraction,
            onScrubEnd = onScrubEnd,
            modifier = modifier
        )
        return
    }

    val activeLinearIdx = destinations.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)
    val linearPos = remember { Animatable(activeLinearIdx.toFloat()) }
    val scrubLivePos = remember { mutableFloatStateOf(activeLinearIdx.toFloat()) }
    var linearJob by remember { mutableStateOf<Job?>(null) }
    var isScrubbingDock by remember { mutableStateOf(false) }

    fun launchLinearJump(targetIdx: Int) {
        val current = linearPos.value
        val dist = abs(targetIdx - current)
        // Crossed icons spin immediately as the pill shoots across
        val movingForward = targetIdx > current
        for (i in destinations.indices) {
            val crossed = if (movingForward) i > current && i <= targetIdx else i < current && i >= targetIdx
            if (crossed) triggerIconSpin(i)
        }
        if (dist > 0.001f) {
            linearJob?.cancel()
            // Ultra-responsive front-loaded glide starts immediately on the tap frame (zero lag after haptic)
            val durationMs = (75 + (dist * 32f)).roundToInt().coerceIn(75, 165)
            linearJob = scope.launch {
                linearPos.animateTo(
                    targetValue = targetIdx.toFloat(),
                    animationSpec = tween(durationMillis = durationMs, easing = EaseOutSnappy)
                )
            }
        }
    }

    // Sync Linear indicator live during manual finger drag on HorizontalPager (skip when user scrubs the dock directly)
    LaunchedEffect(isPagerDragging, isScrubbingDock) {
        if (isPagerDragging && !isScrubbingDock) {
            linearJob?.cancel()
            var prevPos = indicatorPosition()
            snapshotFlow { indicatorPosition() }.collect { curr ->
                linearPos.snapTo(curr)
                if (abs(curr - prevPos) > 0.0005f) {
                    val movingForward = curr > prevPos
                    for (i in destinations.indices) {
                        val threshold = i.toFloat()
                        val crossed = if (movingForward) {
                            prevPos < threshold && curr >= threshold
                        } else {
                            prevPos > threshold && curr <= threshold
                        }
                        if (crossed) triggerIconSpin(i)
                    }
                    prevPos = curr
                }
            }
        }
    }

    // Keep synced on external programmatic tab changes (e.g. from buttons inside pages)
    LaunchedEffect(activeLinearIdx, isPagerDragging, isScrubbingDock) {
        if (!isPagerDragging && !isScrubbingDock && linearJob?.isActive != true && abs(linearPos.value - activeLinearIdx) > 0.01f) {
            launchLinearJump(activeLinearIdx)
        }
    }

    if (style == BottomBarStyle.SMILE) {
        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val smileDipPx = with(density) { 14.dp.toPx() }
        val smileThicknessPx = with(density) { 58.dp.toPx() }
        val smileShape = remember(smileDipPx, smileThicknessPx) {
            GenericShape { size, _ ->
                addPath(buildSmileSausagePath(size, smileThicknessPx, smileDipPx))
            }
        }
        val tabU = { pos: Float ->
            val frac = (pos / (destinations.size - 1).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            if (isRtl) 1f - frac else frac
        }
        val smileCurveY: (Float, Float) -> Float = { u, heightPx ->
            val halfT = (smileThicknessPx * 0.5f).coerceAtMost(heightPx * 0.45f)
            val usableDip = smileDipPx.coerceAtMost((heightPx - halfT * 2f).coerceAtLeast(0f))
            val parabola = 4f * u * (1f - u)
            halfT + usableDip * parabola
        }
        val smileCurveX: (Float, Float) -> Float = { u, widthPx ->
            val pad = (smileThicknessPx * 0.58f).coerceAtMost(widthPx * 0.18f)
            val span = (widthPx - pad * 2f).coerceAtLeast(1f)
            pad + span * u
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("smile_bottom_dock"),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .shadow(
                        elevation = if (p.isGlass) 15.dp else 11.dp,
                        shape = smileShape,
                        ambientColor = Color.Black.copy(alpha = 0.45f),
                        spotColor = Color.Black.copy(alpha = 0.58f)
                    )
                    .clip(smileShape)
                    .then(
                        if (p.isGlass) {
                            Modifier
                                .liquidGlassBarSurface(smileShape)
                                .border(1.15.dp, p.cardBorderBrush, smileShape)
                        } else {
                            Modifier
                                .background(p.dockBackground, smileShape)
                                .border(1.dp, SolidColor(p.border), smileShape)
                        }
                    )
                    .pointerInput(destinations.size, isRtl) {
                        val scrubSlopPx = 8.dp.toPx()
                        val maxIdx = (destinations.size - 1).coerceAtLeast(1).toFloat()
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            val start = down.position
                            var scrubbing = false
                            var lastRounded = activeLinearIdx
                            var lastPos = linearPos.value
                            val pad = (smileThicknessPx * 0.58f).coerceAtMost(size.width * 0.18f)
                            val span = (size.width - pad * 2f).coerceAtLeast(1f)

                            fun xToPos(x: Float): Float {
                                val u = ((x - pad) / span).coerceIn(0f, 1f)
                                val logical = if (isRtl) 1f - u else u
                                return logical * maxIdx
                            }

                            try {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: event.changes.firstOrNull()
                                        ?: break
                                    if (!change.pressed) {
                                        if (scrubbing) change.consume()
                                        break
                                    }
                                    if (!scrubbing) {
                                        if (hypot(change.position.x - start.x, change.position.y - start.y) >= scrubSlopPx) {
                                            scrubbing = true
                                            linearJob?.cancel()
                                            val startPos = xToPos(change.position.x)
                                            lastPos = startPos
                                            scrubLivePos.floatValue = startPos
                                            isScrubbingDock = true
                                            onScrubStart()
                                            onScrubFraction(startPos)
                                        }
                                    }
                                    if (scrubbing) {
                                        change.consume()
                                        val pos = xToPos(change.position.x)
                                        lastPos = pos
                                        scrubLivePos.floatValue = pos
                                        onScrubFraction(pos)
                                        val rounded = pos.roundToInt().coerceIn(0, destinations.lastIndex)
                                        if (rounded != lastRounded) {
                                            lastRounded = rounded
                                            triggerIconSpin(rounded)
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                }
                            } finally {
                                if (scrubbing) {
                                    val target = lastPos.roundToInt().coerceIn(0, destinations.lastIndex)
                                    scope.launch {
                                        linearPos.snapTo(lastPos)
                                        isScrubbingDock = false
                                        launchLinearJump(target)
                                    }
                                    onScrubEnd(target)
                                }
                            }
                        }
                    }
            ) {
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }
                val pillWidth = 64.dp
                val pillHeight = 46.dp
                val pillWPx = with(density) { pillWidth.toPx() }
                val pillHPx = with(density) { pillHeight.toPx() }
                val btnW = 70.dp
                val btnH = 54.dp
                val btnWPx = with(density) { btnW.toPx() }
                val btnHPx = with(density) { btnH.toPx() }

                ActiveIndicatorPill(
                    width = pillWidth,
                    useMagnifier = useMagnifier,
                    isFloating = true,
                    pillShape = pillShape,
                    modifier = Modifier
                        .height(pillHeight)
                        .offset {
                            val currentPos = if (isScrubbingDock) scrubLivePos.floatValue else linearPos.value
                            val u = tabU(currentPos)
                            val cx = smileCurveX(u, widthPx)
                            val cy = smileCurveY(u, heightPx)
                            val visualOffsetX = (cx - pillWPx * 0.5f).roundToInt()
                            val x = if (isRtl) (widthPx - pillWPx).roundToInt() - visualOffsetX else visualOffsetX
                            IntOffset(x = x, y = (cy - pillHPx * 0.5f).roundToInt())
                        }
                )

                destinations.forEachIndexed { idx, dest ->
                    val selected = activeTab == dest.tab
                    DockTabButton(
                        dest = dest,
                        selected = selected,
                        cartCount = cartCount,
                        usePersianDigits = usePersianDigits,
                        useMagnifier = useMagnifier,
                        proximity = {
                            val currentPos = if (isScrubbingDock) scrubLivePos.floatValue else linearPos.value
                            val dist = abs(currentPos - idx.toFloat())
                            (1f - dist).coerceIn(0f, 1f)
                        },
                        spinAnim = spinProgress[idx],
                        hopPx = hopPx,
                        pillShape = pillShape,
                        compactBadge = true,
                        onClick = {
                            launchLinearJump(idx)
                            onSelectTab(dest.tab)
                        },
                        modifier = Modifier
                            .size(width = btnW, height = btnH)
                            .offset {
                                val u = tabU(idx.toFloat())
                                val cx = smileCurveX(u, widthPx)
                                val cy = smileCurveY(u, heightPx)
                                val visualOffsetX = (cx - btnWPx * 0.5f).roundToInt()
                                val x = if (isRtl) (widthPx - btnWPx).roundToInt() - visualOffsetX else visualOffsetX
                                IntOffset(x = x, y = (cy - btnHPx * 0.5f).roundToInt())
                            }
                    )
                }
            }
        }
        return
    }

    val outerPadH = if (effectiveFloating) {
        when (p.mode) {
            AppThemeMode.SOFT_GLASS -> 16.dp
            else -> 12.dp
        }
    } else 0.dp
    val outerPadV = if (effectiveFloating) 10.dp else 0.dp

    val isRtlLinear = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier = modifier
            .fillMaxWidth()
            .let {
                if (!effectiveFloating) it.background(p.dockBackground).skeuoHorizontalGroove()
                else it
            }
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = outerPadH, vertical = outerPadV)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (effectiveFloating) 66.dp else 62.dp)
                .let { base ->
                    if (effectiveFloating) {
                        base
                            .shadow(
                                elevation = if (p.isGlass) 14.dp else 10.dp,
                                shape = dockShape,
                                ambientColor = Color.Black.copy(alpha = 0.45f),
                                spotColor = Color.Black.copy(alpha = 0.55f)
                            )
                            .clip(dockShape)
                            .then(
                                if (p.isGlass) {
                                    Modifier
                                        .liquidGlassBarSurface(dockShape)
                                        .border(1.1.dp, p.cardBorderBrush, dockShape)
                                } else {
                                    Modifier
                                        .background(p.dockBackground, dockShape)
                                        .border(1.dp, SolidColor(p.border), dockShape)
                                }
                            )
                            .padding(5.dp)
                    } else {
                        base.padding(horizontal = 4.dp, vertical = 4.dp)
                    }
                }
                .pointerInput(destinations.size, isRtlLinear) {
                    val scrubSlopPx = 8.dp.toPx()
                    val maxIdx = (destinations.size - 1).coerceAtLeast(1).toFloat()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val start = down.position
                        var scrubbing = false
                        var lastRounded = activeLinearIdx
                        var lastPos = linearPos.value
                        val slot = (size.width / destinations.size.coerceAtLeast(1).toFloat()).coerceAtLeast(1f)
                        val halfSlot = slot * 0.5f

                        fun xToPos(x: Float): Float {
                            val clamped = ((x - halfSlot) / (size.width - slot).coerceAtLeast(1f)).coerceIn(0f, 1f)
                            val frac = if (isRtlLinear) 1f - clamped else clamped
                            return frac * maxIdx
                        }

                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                    ?: break
                                if (!change.pressed) {
                                    if (scrubbing) change.consume()
                                    break
                                }
                                if (!scrubbing) {
                                    if (hypot(change.position.x - start.x, change.position.y - start.y) >= scrubSlopPx) {
                                        scrubbing = true
                                        linearJob?.cancel()
                                        val startPos = xToPos(change.position.x)
                                        lastPos = startPos
                                        scrubLivePos.floatValue = startPos
                                        isScrubbingDock = true
                                        onScrubStart()
                                        onScrubFraction(startPos)
                                    }
                                }
                                if (scrubbing) {
                                    change.consume()
                                    val pos = xToPos(change.position.x)
                                    lastPos = pos
                                    scrubLivePos.floatValue = pos
                                    onScrubFraction(pos)
                                    val rounded = pos.roundToInt().coerceIn(0, destinations.lastIndex)
                                    if (rounded != lastRounded) {
                                        lastRounded = rounded
                                        triggerIconSpin(rounded)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            }
                        } finally {
                            if (scrubbing) {
                                val target = lastPos.roundToInt().coerceIn(0, destinations.lastIndex)
                                scope.launch {
                                    linearPos.snapTo(lastPos)
                                    isScrubbingDock = false
                                    launchLinearJump(target)
                                }
                                onScrubEnd(target)
                            }
                        }
                    }
                }
        ) {
            val itemWidth = maxWidth / destinations.size
            val innerHeight = maxHeight
            val pillWidth = (itemWidth - 14.dp).coerceIn(50.dp, 68.dp)
            val pillHeight = (innerHeight - 10.dp).coerceIn(40.dp, 46.dp)

            ActiveIndicatorPill(
                width = pillWidth,
                useMagnifier = useMagnifier,
                isFloating = effectiveFloating,
                pillShape = pillShape,
                modifier = Modifier
                    .height(pillHeight)
                    .offset {
                        val slotPx = with(density) { itemWidth.toPx() }
                        val pillWPx = with(density) { pillWidth.toPx() }
                        val pillHPx = with(density) { pillHeight.toPx() }
                        val innerHPx = with(density) { innerHeight.toPx() }
                        val currentPos = if (isScrubbingDock) scrubLivePos.floatValue else linearPos.value
                        IntOffset(
                            x = (currentPos * slotPx + (slotPx - pillWPx) / 2f).roundToInt(),
                            y = ((innerHPx - pillHPx) / 2f).roundToInt()
                        )
                    }
            )

            Row(modifier = Modifier.fillMaxSize()) {
                destinations.forEachIndexed { idx, dest ->
                    val selected = activeTab == dest.tab
                    DockTabButton(
                        dest = dest,
                        selected = selected,
                        cartCount = cartCount,
                        usePersianDigits = usePersianDigits,
                        useMagnifier = useMagnifier,
                        proximity = {
                            val currentPos = if (isScrubbingDock) scrubLivePos.floatValue else linearPos.value
                            val dist = abs(currentPos - idx.toFloat())
                            (1f - dist).coerceIn(0f, 1f)
                        },
                        spinAnim = spinProgress[idx],
                        hopPx = hopPx,
                        pillShape = pillShape,
                        onClick = {
                            // Fire indicator jump synchronously on the exact same frame as haptic tap!
                            launchLinearJump(idx)
                            onSelectTab(dest.tab)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

/**
 * Experimental Crisp Rounded Triangular Bottom Bar:
 * - Top vertex: فاکتور (INVOICES, with cart badge strictly inside)
 * - Right side: نرخ (HOME)
 * - Left side: تنظیمات (TEMPLATE)
 * - Bottom center (between نرخ and تنظیمات): آیتم‌ها (SERVICES)
 *
 * Uses straight geometric triangle edges with polished rounded vertex fillets.
 * All icons, labels, badges, and indicator/magnifier are strictly inscribed and clipped
 * inside the exact same rounded triangle path.
 *
 * Direct 2D jumps: tapping ANY tab flies the active indicator directly in a straight line
 * `(x1, y1) -> (x2, y2)` ignoring linear tab order (e.g., 1->3, 1->2, 2->4, 4->1).
 */
@Composable
private fun TriangularBottomDock(
    destinations: List<DockNavDestination>,
    activeTab: AppTab,
    cartCount: Int,
    usePersianDigits: Boolean,
    floating: Boolean,
    useMagnifier: Boolean,
    isPagerDragging: Boolean,
    indicatorPosition: () -> Float,
    spinProgress: List<Animatable<Float, *>>,
    hopPx: Float,
    pillShape: Shape,
    onTriggerIconSpin: (Int) -> Unit,
    onSelectTab: (AppTab) -> Unit,
    onScrubStart: () -> Unit = {},
    onScrubFraction: (Float) -> Unit = {},
    onScrubEnd: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var isScrubbingTri by remember { mutableStateOf(false) }

    val homeIdx = destinations.indexOfFirst { it.tab == AppTab.HOME }.coerceAtLeast(0)
    val servicesIdx = destinations.indexOfFirst { it.tab == AppTab.SERVICES }.coerceAtLeast(1)
    val invoicesIdx = destinations.indexOfFirst { it.tab == AppTab.INVOICES }.coerceAtLeast(2)
    val templateIdx = destinations.indexOfFirst { it.tab == AppTab.TEMPLATE }.coerceAtLeast(3)

    // Strictly inscribed visual anchor coordinates inside the crisp rounded triangle (LTR space)
    fun anchorFraction(tabIndex: Int): Offset = when (tabIndex) {
        invoicesIdx -> Offset(0.50f, 0.37f)  // Top vertex zone: فاکتور
        homeIdx -> Offset(0.71f, 0.78f)      // Right edge zone: نرخ
        servicesIdx -> Offset(0.50f, 0.78f)  // Bottom center: آیتم‌ها
        templateIdx -> Offset(0.29f, 0.78f)  // Left edge zone: تنظیمات
        else -> Offset(0.50f, 0.78f)
    }

    fun lerpVisualAnchor(pos: Float): Offset {
        val clamped = pos.coerceIn(0f, (destinations.size - 1).toFloat())
        val low = floor(clamped).toInt()
        val high = (low + 1).coerceAtMost(destinations.lastIndex)
        val frac = clamped - low
        val a = anchorFraction(low)
        val b = anchorFraction(high)
        return Offset(a.x + (b.x - a.x) * frac, a.y + (b.y - a.y) * frac)
    }

    val activeIdx = destinations.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)
    val directAnchor = remember {
        Animatable(anchorFraction(activeIdx), Offset.VectorConverter)
    }
    var scrubLiveAnchor by remember { mutableStateOf(anchorFraction(activeIdx)) }
    var directJob by remember { mutableStateOf<Job?>(null) }

    fun launchDirectJump(targetIdx: Int) {
        val from = directAnchor.value
        val to = anchorFraction(targetIdx)
        val dist = hypot(to.x - from.x, to.y - from.y)
        if (dist > 0.005f) {
            val crossed = mutableSetOf<Int>()
            crossed.add(targetIdx)
            for (i in destinations.indices) {
                if (i != targetIdx && pointToSegmentDist(anchorFraction(i), from, to) < 0.14f) {
                    crossed.add(i)
                }
            }
            crossed.forEach { onTriggerIconSpin(it) }

            directJob?.cancel()
            // Front-loaded fast EaseOut jump starts immediately on the tap frame!
            val durationMs = (95 + (dist * 120f)).roundToInt().coerceIn(95, 195)
            directJob = scope.launch {
                directAnchor.animateTo(
                    targetValue = to,
                    animationSpec = tween(durationMillis = durationMs, easing = EaseOutSnappy)
                )
            }
        }
    }

    // Keep synced on external programmatic tab changes or after manual drag settles
    LaunchedEffect(activeIdx, isPagerDragging, isScrubbingTri) {
        if (!isPagerDragging && !isScrubbingTri && directJob?.isActive != true) {
            val to = anchorFraction(activeIdx)
            if (hypot(to.x - directAnchor.value.x, to.y - directAnchor.value.y) > 0.005f) {
                launchDirectJump(activeIdx)
            }
        }
    }

    // During manual finger horizontal drag, sync the 2D indicator with the live pager offset
    LaunchedEffect(isPagerDragging, isScrubbingTri) {
        if (isPagerDragging && !isScrubbingTri) {
            directJob?.cancel()
            snapshotFlow { indicatorPosition() }.collect { pos ->
                directAnchor.snapTo(lerpVisualAnchor(pos))
            }
        }
    }

    val outerPadH = if (floating) 10.dp else 0.dp
    val outerPadBottom = if (floating) 10.dp else 0.dp
    val barHeight = if (floating) 164.dp else 156.dp
    val itemW = 62.dp
    val itemH = 48.dp
    val pillW = 56.dp
    val pillH = 42.dp
    val topCornerPx = with(density) { 22.dp.toPx() }
    val bottomFilletPx = with(density) { 15.dp.toPx() }

    val triShape = remember(topCornerPx, bottomFilletPx) {
        GenericShape { size, _ ->
            addPath(
                buildRoundedTrianglePath(
                    size = size,
                    topCornerRadius = topCornerPx,
                    bottomFilletRadius = bottomFilletPx
                )
            )
        }
    }

    val surfaceFill = p.dockBackground
    val strokeTop = if (p.isGlass) p.cardBorderTop else p.border
    val strokeBottom = if (p.isGlass) p.cardBorderBottom else p.border

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = outerPadH)
            .padding(top = 4.dp, bottom = outerPadBottom)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .let { base ->
                    if (floating) {
                        base.shadow(
                            elevation = if (p.isGlass) 16.dp else 12.dp,
                            shape = triShape,
                            ambientColor = Color.Black.copy(alpha = 0.40f),
                            spotColor = Color.Black.copy(alpha = 0.50f)
                        )
                    } else base
                }
                .clip(triShape)
                .drawWithCache {
                    val triPath = buildRoundedTrianglePath(
                        size = size,
                        topCornerRadius = topCornerPx,
                        bottomFilletRadius = bottomFilletPx
                    )
                    val fillBrush = if (p.isGlass) {
                        Brush.verticalGradient(
                            colors = listOf(Color(0x702B3B5A), Color(0x52162238), Color(0x780F182A))
                        )
                    } else {
                        SolidColor(surfaceFill)
                    }
                    val borderBrush = Brush.verticalGradient(colors = listOf(strokeTop, strokeBottom))
                    val insetPx = 1.5.dp.toPx()
                    val innerSpecPath = buildRoundedTrianglePath(
                        size = Size(size.width - insetPx * 2f, size.height - insetPx * 2f),
                        topCornerRadius = (topCornerPx - insetPx).coerceAtLeast(8f),
                        bottomFilletRadius = (bottomFilletPx - insetPx).coerceAtLeast(6f),
                        offsetX = insetPx,
                        offsetY = insetPx
                    )

                    onDrawBehind {
                        drawPath(path = triPath, brush = fillBrush)
                        drawPath(
                            path = triPath,
                            brush = borderBrush,
                            style = Stroke(width = if (p.isGlass) 2.2.dp.toPx() else 1.8.dp.toPx())
                        )
                        if (p.isGlass) {
                            drawPath(
                                path = innerSpecPath,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0x60FFFFFF), Color.Transparent, Color(0x2EA7CCFF))
                                ),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                }
                .pointerInput(destinations.size, isRtl) {
                    val scrubSlopPx = 8.dp.toPx()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val start = down.position
                        var scrubbing = false
                        var lastNearest = activeIdx
                        val w = size.width.coerceAtLeast(1).toFloat()
                        val h = size.height.coerceAtLeast(1).toFloat()

                        fun touchToAnchorAndPos(pt: Offset): Pair<Offset, Float> {
                            // Convert touch into LTR visual fraction space
                            val vx = (pt.x / w).coerceIn(0.22f, 0.78f)
                            val vy = (pt.y / h).coerceIn(0.28f, 0.84f)
                            val visualPt = Offset(vx, vy)
                            val nearestIdx = destinations.indices.minByOrNull { i ->
                                val a = anchorFraction(i)
                                hypot(visualPt.x - a.x, visualPt.y - a.y)
                            } ?: activeIdx
                            // Continuous tab fraction between the two closest anchors
                            val sorted = destinations.indices.sortedBy { i ->
                                val a = anchorFraction(i)
                                hypot(visualPt.x - a.x, visualPt.y - a.y)
                            }
                            val i0 = sorted[0]
                            val i1 = sorted.getOrElse(1) { i0 }
                            val a0 = anchorFraction(i0)
                            val a1 = anchorFraction(i1)
                            val abx = a1.x - a0.x
                            val aby = a1.y - a0.y
                            val abLenSq = abx * abx + aby * aby
                            val t = if (abLenSq > 0.0001f) {
                                (((visualPt.x - a0.x) * abx + (visualPt.y - a0.y) * aby) / abLenSq).coerceIn(0f, 1f)
                            } else 0f
                            val clampedPos = (i0 + (i1 - i0) * t).coerceIn(0f, (destinations.size - 1).toFloat())
                            val snappedPt = Offset(a0.x + abx * t, a0.y + aby * t)
                            return if (hypot(visualPt.x - snappedPt.x, visualPt.y - snappedPt.y) < 0.16f) {
                                snappedPt to clampedPos
                            } else {
                                visualPt to nearestIdx.toFloat()
                            }
                        }

                        var lastPos = activeIdx.toFloat()
                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                    ?: break
                                if (!change.pressed) {
                                    if (scrubbing) change.consume()
                                    break
                                }
                                if (!scrubbing) {
                                    if (hypot(change.position.x - start.x, change.position.y - start.y) >= scrubSlopPx) {
                                        scrubbing = true
                                        directJob?.cancel()
                                        val (startPt, startPos) = touchToAnchorAndPos(change.position)
                                        scrubLiveAnchor = startPt
                                        lastPos = startPos
                                        isScrubbingTri = true
                                        onScrubStart()
                                        onScrubFraction(startPos)
                                    }
                                }
                                if (scrubbing) {
                                    change.consume()
                                    val (anchorPt, pos) = touchToAnchorAndPos(change.position)
                                    lastPos = pos
                                    scrubLiveAnchor = anchorPt
                                    onScrubFraction(pos)
                                    val rounded = pos.roundToInt().coerceIn(0, destinations.lastIndex)
                                    if (rounded != lastNearest) {
                                        lastNearest = rounded
                                        onTriggerIconSpin(rounded)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            }
                        } finally {
                            if (scrubbing) {
                                val target = lastPos.roundToInt().coerceIn(0, destinations.lastIndex)
                                val releaseAnchor = scrubLiveAnchor
                                scope.launch {
                                    directAnchor.snapTo(releaseAnchor)
                                    isScrubbingTri = false
                                    launchDirectJump(target)
                                }
                                onScrubEnd(target)
                            }
                        }
                    }
                }
                .testTag("triangular_bottom_bar")
        ) {
            val wPx = with(density) { maxWidth.toPx() }
            val hPx = with(density) { maxHeight.toPx() }
            val itemWPx = with(density) { itemW.toPx() }
            val itemHPx = with(density) { itemH.toPx() }

            val pillWPx = with(density) { pillW.toPx() }
            val pillHPx = with(density) { pillH.toPx() }

            fun visualCenterToOffsetX(visualCenterX: Float, widthPx: Float): Int {
                return if (isRtl) {
                    (widthPx.let { wPx - visualCenterX - it / 2f }).roundToInt()
                } else {
                    (visualCenterX - widthPx / 2f).roundToInt()
                }
            }

            // Gliding indicator flies directly in 2D straight line from ANY edge to ANY edge!
            ActiveIndicatorPill(
                width = pillW,
                useMagnifier = useMagnifier,
                isFloating = true,
                pillShape = pillShape,
                modifier = Modifier
                    .height(pillH)
                    .offset {
                        val a = if (isScrubbingTri) scrubLiveAnchor else directAnchor.value
                        IntOffset(
                            x = visualCenterToOffsetX(a.x * wPx, pillWPx),
                            y = (a.y * hPx - pillHPx / 2f).roundToInt()
                        )
                    }
            )

            destinations.forEachIndexed { idx, dest ->
                val anchor = anchorFraction(idx)
                DockTabButton(
                    dest = dest,
                    selected = activeTab == dest.tab,
                    cartCount = cartCount,
                    usePersianDigits = usePersianDigits,
                    useMagnifier = useMagnifier,
                    proximity = {
                        val a = if (isScrubbingTri) scrubLiveAnchor else directAnchor.value
                        val d = hypot(a.x - anchor.x, a.y - anchor.y)
                        (1f - d * 3.8f).coerceIn(0f, 1f)
                    },
                    spinAnim = spinProgress[idx],
                    hopPx = hopPx,
                    pillShape = pillShape,
                    compactBadge = true,
                    onClick = {
                        // Start straight-line 2D flight on the exact same frame as haptic buzz!
                        launchDirectJump(idx)
                        onSelectTab(dest.tab)
                    },
                    modifier = Modifier
                        .width(itemW)
                        .height(itemH)
                        .offset {
                            IntOffset(
                                x = visualCenterToOffsetX(anchor.x * wPx, itemWPx),
                                y = (anchor.y * hPx - itemHPx / 2f).roundToInt()
                            )
                        }
                )
            }
        }
    }
}

@Composable
private fun ActiveIndicatorPill(
    width: Dp,
    useMagnifier: Boolean,
    isFloating: Boolean,
    pillShape: Shape,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    Box(
        modifier = modifier
            .width(width)
            .graphicsLayer {
                if (useMagnifier) {
                    scaleX = 1.0f
                    scaleY = 1.0f
                }
            }
            .clip(pillShape)
            .then(
                if (useMagnifier) {
                    val magnifierBgBrush = remember(p.primary) {
                        Brush.verticalGradient(
                            colors = listOf(Color(0x66FFFFFF), Color(0x28D6E8FF), p.primary.copy(alpha = 0.22f))
                        )
                    }
                    val magnifierBorderBrush = remember(p.primary) {
                        Brush.linearGradient(
                            colors = listOf(Color(0xE6FFFFFF), Color(0x66B4DCFF), p.primary.copy(alpha = 0.68f))
                        )
                    }
                    Modifier
                        .background(
                            brush = magnifierBgBrush,
                            shape = pillShape
                        )
                        .border(
                            width = 1.25.dp,
                            brush = magnifierBorderBrush,
                            shape = pillShape
                        )
                        .drawWithCache {
                            val lensHighlight = Brush.radialGradient(
                                colors = listOf(Color(0x52FFFFFF), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.14f),
                                radius = size.width * 0.55f
                            )
                            val caustic = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, p.primary.copy(alpha = 0.20f)),
                                startY = size.height * 0.62f,
                                endY = size.height
                            )
                            onDrawBehind {
                                drawRect(brush = lensHighlight)
                                drawRect(brush = caustic)
                            }
                        }
                } else {
                    Modifier
                        .background(p.navIndicator, pillShape)
                        .let {
                            if (p.isGlass) it.border(1.dp, p.primary.copy(alpha = 0.55f), pillShape)
                            else it
                        }
                }
            )
    )
}

@Composable
private fun DockTabButton(
    dest: DockNavDestination,
    selected: Boolean,
    cartCount: Int,
    usePersianDigits: Boolean,
    useMagnifier: Boolean,
    proximity: () -> Float,
    spinAnim: Animatable<Float, *>,
    hopPx: Float,
    pillShape: Shape,
    compactBadge: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.72f),
        label = "dock_press"
    )
    val tint by animateColorAsState(
        targetValue = if (selected) p.primary else p.textSecondary,
        animationSpec = tween(70, easing = EaseOutSnappy),
        label = "dock_tint"
    )

    val proxRaw = proximity().coerceIn(0f, 1f)
    val smoothProx = proxRaw * proxRaw * (3f - 2f * proxRaw)
    val liveTint = lerp(p.textSecondary, p.primary, smoothProx)
    val isVisuallyActive = smoothProx >= 0.5f

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                val magnify = if (useMagnifier) 1f + 0.08f * smoothProx else 1f
                val s = pressScale * magnify
                scaleX = s
                scaleY = s
            }
            .clip(pillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("nav_${dest.tab.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val iconModifier = Modifier
                .size(if (compactBadge) 21.dp else 22.dp)
                .graphicsLayer {
                    val t = spinAnim.value
                    if (t > 0f && t < 1f) {
                        val bell = ((1.0 - cos(2.0 * PI * t)) * 0.5).toFloat()
                        rotationZ = t * 360f
                        scaleX = 1f + 0.28f * bell
                        scaleY = 1f - 0.22f * bell
                        translationY = -hopPx * bell
                    } else {
                        rotationZ = 0f
                        scaleX = 1f
                        scaleY = 1f
                        translationY = 0f
                    }
                }

            val iconContent: @Composable () -> Unit = {
                Box(modifier = iconModifier, contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = dest.unselectedIcon,
                        contentDescription = if (!isVisuallyActive) dest.label else null,
                        tint = liveTint,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = (1f - smoothProx).coerceIn(0f, 1f) }
                    )
                    Icon(
                        imageVector = dest.selectedIcon,
                        contentDescription = if (isVisuallyActive) dest.label else null,
                        tint = liveTint,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = smoothProx.coerceIn(0f, 1f) }
                    )
                }
            }

            if (dest.tab == AppTab.INVOICES && cartCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = p.danger,
                            contentColor = Color.White,
                            modifier = if (compactBadge) Modifier.offset(x = 2.dp, y = 2.dp) else Modifier
                        ) {
                            Text(
                                Formatters.formatNumber(cartCount, usePersianDigits),
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compactBadge) 9.sp else 10.sp
                            )
                        }
                    }
                ) {
                    iconContent()
                }
            } else {
                iconContent()
            }
            Text(
                text = dest.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = if (compactBadge) 11.5.sp else 12.sp,
                    lineHeight = 14.sp
                ),
                color = liveTint,
                fontWeight = if (isVisuallyActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

private fun Modifier.liquidGlassBarSurface(shape: Shape): Modifier =
    this.background(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0x6E2B3A57), Color(0x52172238), Color(0x730F172A))
        ),
        shape = shape
    )

/**
 * Crisp geometric rounded triangle built from straight edges and uniformly polished
 * rounded vertices in BOTH floating and docked modes:
 * - Top vertex preserves the clean quadratic fillet.
 * - Left and right bottom vertices use exact tangent circular arc fillets so they
 *   match the top corner's smooth visual roundness instead of pinching sharp.
 */
private fun buildRoundedTrianglePath(
    size: Size,
    topCornerRadius: Float,
    bottomFilletRadius: Float,
    offsetX: Float = 0f,
    offsetY: Float = 0f
): Path {
    val w = size.width
    val h = size.height
    val top = Offset(offsetX + w * 0.50f, offsetY + h * 0.015f)
    val bottomRight = Offset(offsetX + w * 0.992f, offsetY + h * 0.985f)
    val bottomLeft = Offset(offsetX + w * 0.008f, offsetY + h * 0.985f)

    fun moveAlong(from: Offset, toward: Offset, dist: Float): Offset {
        val dx = toward.x - from.x
        val dy = toward.y - from.y
        val len = hypot(dx, dy).coerceAtLeast(1e-4f)
        val clamped = dist.coerceAtMost(len * 0.42f)
        return Offset(from.x + dx / len * clamped, from.y + dy / len * clamped)
    }

    val topStart = moveAlong(top, bottomLeft, topCornerRadius)
    val topEnd = moveAlong(top, bottomRight, topCornerRadius)

    val diagLen = hypot(bottomRight.x - top.x, bottomRight.y - top.y).coerceAtLeast(1e-4f)
    val baseLen = (bottomRight.x - bottomLeft.x).coerceAtLeast(1e-4f)
    val alpha = atan2(bottomRight.y - top.y, bottomRight.x - top.x).coerceAtLeast(0.05f)
    val tanHalf = tan(alpha / 2f).coerceAtLeast(0.05f)
    val d = (bottomFilletRadius / tanHalf).coerceAtMost(minOf(diagLen, baseLen) * 0.35f)
    val r = d * tanHalf

    val brStart = moveAlong(bottomRight, top, d)
    val brEnd = Offset(bottomRight.x - d, bottomRight.y)
    val cBR = Offset(brEnd.x, brEnd.y - r)
    val brStartAngle = Math.toDegrees(atan2((brStart.y - cBR.y).toDouble(), (brStart.x - cBR.x).toDouble())).toFloat()
    val brSweep = 90f - brStartAngle

    val blStart = Offset(bottomLeft.x + d, bottomLeft.y)
    val blEnd = moveAlong(bottomLeft, top, d)
    val cBL = Offset(blStart.x, blStart.y - r)
    val blEndAngleRaw = Math.toDegrees(atan2((blEnd.y - cBL.y).toDouble(), (blEnd.x - cBL.x).toDouble())).toFloat()
    val blEndAngle = if (blEndAngleRaw < 0f) blEndAngleRaw + 360f else blEndAngleRaw
    val blSweep = blEndAngle - 90f

    return Path().apply {
        moveTo(topStart.x, topStart.y)
        quadraticTo(top.x, top.y, topEnd.x, topEnd.y)

        lineTo(brStart.x, brStart.y)
        arcTo(
            rect = Rect(cBR.x - r, cBR.y - r, cBR.x + r, cBR.y + r),
            startAngleDegrees = brStartAngle,
            sweepAngleDegrees = brSweep,
            forceMoveTo = false
        )

        lineTo(blStart.x, blStart.y)
        arcTo(
            rect = Rect(cBL.x - r, cBL.y - r, cBL.x + r, cBL.y + r),
            startAngleDegrees = 90f,
            sweepAngleDegrees = blSweep,
            forceMoveTo = false
        )

        lineTo(topStart.x, topStart.y)
        close()
    }
}

private fun pointToSegmentDist(p: Offset, a: Offset, b: Offset): Float {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val lenSq = dx * dx + dy * dy
    if (lenSq < 1e-6f) return hypot(p.x - a.x, p.y - a.y)
    val t = (((p.x - a.x) * dx + (p.y - a.y) * dy) / lenSq).coerceIn(0f, 1f)
    val projX = a.x + t * dx
    val projY = a.y + t * dy
    return hypot(p.x - projX, p.y - projY)
}

/**
 * Smooth C1-continuous sausage capsule curving gently downward in the center like a smile.
 * Uses tangent-normal offsets along a parabolic centerline with true semicircular end caps.
 */
private fun buildSmileSausagePath(size: Size, thicknessPx: Float, dipPx: Float): Path {
    val path = Path()
    val w = size.width
    val h = size.height
    if (w <= 4f || h <= 4f) return path

    val halfT = (thicknessPx * 0.5f).coerceAtMost(h * 0.45f)
    val usableDip = dipPx.coerceAtMost((h - halfT * 2f).coerceAtLeast(0f))
    val leftX = halfT
    val rightX = (w - halfT).coerceAtLeast(leftX + 1f)
    val span = rightX - leftX

    val segments = 24
    val topPts = ArrayList<Offset>(segments + 1)
    val botPts = ArrayList<Offset>(segments + 1)

    for (i in 0..segments) {
        val t = i / segments.toFloat()
        val cx = leftX + span * t
        val cy = halfT + usableDip * (4f * t * (1f - t))
        val dx = span
        val dy = usableDip * (4f - 8f * t)
        val len = hypot(dx, dy).coerceAtLeast(1e-4f)
        // Normal pointing downward (+Y)
        val nx = -dy / len
        val ny = dx / len
        topPts.add(Offset(cx - nx * halfT, cy - ny * halfT))
        botPts.add(Offset(cx + nx * halfT, cy + ny * halfT))
    }

    path.moveTo(topPts[0].x, topPts[0].y)
    for (i in 1..segments) {
        path.lineTo(topPts[i].x, topPts[i].y)
    }

    // Right semicircular cap
    val rAngleBase = atan2(topPts[segments].y - halfT, topPts[segments].x - rightX)
    val capSteps = 12
    for (s in 1..capSteps) {
        val a = rAngleBase + (PI.toFloat() * s / capSteps)
        path.lineTo(rightX + cos(a) * halfT, halfT + kotlin.math.sin(a) * halfT)
    }

    for (i in segments downTo 0) {
        path.lineTo(botPts[i].x, botPts[i].y)
    }

    // Left semicircular cap
    val lAngleBase = atan2(botPts[0].y - halfT, botPts[0].x - leftX)
    for (s in 1..capSteps) {
        val a = lAngleBase + (PI.toFloat() * s / capSteps)
        path.lineTo(leftX + cos(a) * halfT, halfT + kotlin.math.sin(a) * halfT)
    }

    path.close()
    return path
}

