package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppThemeMode
import com.example.ui.AppTab
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class DockNavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val DockRubberyEasing = CubicBezierEasing(0.32f, 0.0f, 0.18f, 1.0f)

/**
 * High-performance bottom navigation bar supporting:
 * - Floating (default) or Docked mode
 * - Classic Linear or Experimental Soft-Edge Triangular layout
 * - Liquid Glass refractive/magnifying optical lens active indicator
 * - Distance-proportional smooth indicator glide
 * - Rubbery 360° tire-squash spin + subtle upward hop on every crossed tab icon
 *
 * All indicator, magnification, spin, and lift transforms run strictly inside
 * graphicsLayer / offset lambdas to avoid recomposition churn.
 */
@Composable
fun FactorBottomDock(
    destinations: List<DockNavDestination>,
    activeTab: AppTab,
    cartCount: Int,
    usePersianDigits: Boolean,
    floating: Boolean,
    triangular: Boolean,
    liquidGlassMagnifier: Boolean,
    indicatorPosition: () -> Float,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val useMagnifier = p.isGlass && liquidGlassMagnifier

    // One independent rubbery spin+hop Animatable per tab icon (GPU-only transform)
    val spinProgress = remember(destinations.size) {
        List(destinations.size) { Animatable(0f) }
    }

    // Trigger rubbery spin + lift whenever the gliding indicator sweeps past a tab index
    LaunchedEffect(destinations.size) {
        var prevPos = indicatorPosition()
        snapshotFlow { indicatorPosition() }.collect { curr ->
            if (abs(curr - prevPos) > 0.0005f) {
                val movingForward = curr > prevPos
                for (i in destinations.indices) {
                    val threshold = i.toFloat()
                    val crossed = if (movingForward) {
                        prevPos < threshold && curr >= threshold
                    } else {
                        prevPos > threshold && curr <= threshold
                    }
                    if (crossed) {
                        val anim = spinProgress[i]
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
                }
                prevPos = curr
            }
        }
    }

    val hopPx = with(density) { 8.dp.toPx() }
    val dockShape = remember(p.dockRadius, p.mode, floating) {
        if (floating) RoundedCornerShape(p.dockRadius.coerceAtLeast(28.dp))
        else RoundedCornerShape(0.dp)
    }
    val pillShape = remember(p.mode, useMagnifier) {
        when {
            useMagnifier -> CircleShape
            p.mode == AppThemeMode.BINANCE || p.mode == AppThemeMode.RUST -> RoundedCornerShape(14.dp)
            else -> CircleShape
        }
    }

    if (triangular) {
        TriangularBottomDock(
            destinations = destinations,
            activeTab = activeTab,
            cartCount = cartCount,
            usePersianDigits = usePersianDigits,
            floating = floating,
            useMagnifier = useMagnifier,
            indicatorPosition = indicatorPosition,
            spinProgress = spinProgress,
            hopPx = hopPx,
            pillShape = pillShape,
            onSelectTab = onSelectTab,
            modifier = modifier
        )
        return
    }

    val outerPadH = if (floating) {
        when (p.mode) {
            AppThemeMode.SOFT_GLASS -> 16.dp
            else -> 12.dp
        }
    } else 0.dp
    val outerPadV = if (floating) 8.dp else 0.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .let {
                if (!floating) {
                    it.background(
                        if (p.isGlass) p.dockBackground else p.dockBackground
                    ).skeuoHorizontalGroove()
                } else it
            }
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = outerPadH, vertical = outerPadV)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (floating) 66.dp else 62.dp)
                .let { base ->
                    if (floating) {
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
        ) {
            val itemWidth = maxWidth / destinations.size
            val indicatorW = if (floating) itemWidth else itemWidth

            // Active gliding indicator / Liquid Glass magnifying droplet
            ActiveIndicatorPill(
                width = indicatorW,
                useMagnifier = useMagnifier,
                isFloating = floating,
                pillShape = pillShape,
                modifier = Modifier
                    .fillMaxHeight()
                    .offset {
                        val wPx = with(density) { itemWidth.toPx() }
                        IntOffset((indicatorPosition() * wPx).roundToInt(), 0)
                    }
            )

            Row(modifier = Modifier.fillMaxSize()) {
                destinations.forEachIndexed { idx, dest ->
                    val selected = activeTab == dest.tab
                    DockTabButton(
                        dest = dest,
                        index = idx,
                        selected = selected,
                        cartCount = cartCount,
                        usePersianDigits = usePersianDigits,
                        useMagnifier = useMagnifier,
                        indicatorPosition = indicatorPosition,
                        spinAnim = spinProgress[idx],
                        hopPx = hopPx,
                        pillShape = pillShape,
                        onClick = { onSelectTab(dest.tab) },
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
 * Experimental Soft-Edge Triangular Bottom Bar:
 * - Top vertex: فاکتور (INVOICES, with cart badge)
 * - Right edge: نرخ (HOME)
 * - Left edge: تنظیمات (TEMPLATE)
 * - Bottom center (between نرخ and تنظیمات): آیتم‌ها (SERVICES)
 *
 * Uses absolute visual coordinates so left/right match the user's exact specification
 * even inside an RTL CompositionLocal.
 */
@Composable
private fun TriangularBottomDock(
    destinations: List<DockNavDestination>,
    activeTab: AppTab,
    cartCount: Int,
    usePersianDigits: Boolean,
    floating: Boolean,
    useMagnifier: Boolean,
    indicatorPosition: () -> Float,
    spinProgress: List<Animatable<Float, *>>,
    hopPx: Float,
    pillShape: androidx.compose.ui.graphics.Shape,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val homeDest = destinations.first { it.tab == AppTab.HOME }
    val servicesDest = destinations.first { it.tab == AppTab.SERVICES }
    val invoicesDest = destinations.first { it.tab == AppTab.INVOICES }
    val templateDest = destinations.first { it.tab == AppTab.TEMPLATE }

    val homeIdx = destinations.indexOfFirst { it.tab == AppTab.HOME }.coerceAtLeast(0)
    val servicesIdx = destinations.indexOfFirst { it.tab == AppTab.SERVICES }.coerceAtLeast(1)
    val invoicesIdx = destinations.indexOfFirst { it.tab == AppTab.INVOICES }.coerceAtLeast(2)
    val templateIdx = destinations.indexOfFirst { it.tab == AppTab.TEMPLATE }.coerceAtLeast(3)

    // Visual anchor coordinates as fractions of (width, height) in LTR visual space
    fun anchorFraction(tabIndex: Int): Offset = when (tabIndex) {
        homeIdx -> Offset(0.83f, 0.72f)      // Right edge: نرخ
        servicesIdx -> Offset(0.50f, 0.74f)  // Bottom center: آیتم‌ها
        invoicesIdx -> Offset(0.50f, 0.25f)  // Top vertex: فاکتور
        templateIdx -> Offset(0.17f, 0.72f)  // Left edge: تنظیمات
        else -> Offset(0.50f, 0.74f)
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

    val outerPadH = if (floating) 18.dp else 0.dp
    val outerPadBottom = if (floating) 8.dp else 0.dp
    val barHeight = if (floating) 136.dp else 132.dp
    val itemW = 78.dp
    val itemH = 54.dp

    val surfaceFill = if (p.isGlass) p.dockBackground else p.dockBackground
    val strokeTop = if (p.isGlass) p.cardBorderTop else p.border
    val strokeBottom = if (p.isGlass) p.cardBorderBottom else p.border
    val glassBgTop = Color(0x6E273654)
    val glassBgMid = Color(0x52152036)
    val glassBgBot = Color(0x780F182A)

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
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val cornerR = if (floating) 34.dp.toPx() else 28.dp.toPx()
                    val pad = if (floating) 2.dp.toPx() else 0f

                    val vTop = Offset(w * 0.50f, pad)
                    val vRight = Offset(w - pad, h - pad)
                    val vLeft = Offset(pad, h - pad)

                    val triPath = buildSoftTrianglePath(
                        p0 = vTop,
                        p1 = vRight,
                        p2 = vLeft,
                        radius = cornerR,
                        flatBottom = !floating
                    )
                    val fillBrush = if (p.isGlass) {
                        Brush.verticalGradient(
                            colors = listOf(glassBgTop, glassBgMid, glassBgBot)
                        )
                    } else {
                        SolidColor(surfaceFill)
                    }
                    val borderBrush = Brush.verticalGradient(
                        colors = listOf(strokeTop, strokeBottom)
                    )
                    val innerSpecPath = buildSoftTrianglePath(
                        p0 = Offset(vTop.x, vTop.y + 1.5.dp.toPx()),
                        p1 = Offset(vRight.x - 2.dp.toPx(), vRight.y - 1.5.dp.toPx()),
                        p2 = Offset(vLeft.x + 2.dp.toPx(), vLeft.y - 1.5.dp.toPx()),
                        radius = (cornerR - 2.dp.toPx()).coerceAtLeast(10f),
                        flatBottom = !floating
                    )

                    onDrawBehind {
                        // Soft elevation drop shadow under triangle
                        if (floating) {
                            drawPath(
                                path = triPath,
                                color = Color.Black.copy(alpha = 0.28f),
                                style = Stroke(width = 8.dp.toPx())
                            )
                        }
                        drawPath(path = triPath, brush = fillBrush)
                        drawPath(
                            path = triPath,
                            brush = borderBrush,
                            style = Stroke(width = if (p.isGlass) 1.3.dp.toPx() else 1.dp.toPx())
                        )
                        if (p.isGlass) {
                            drawPath(
                                path = innerSpecPath,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0x55FFFFFF),
                                        Color.Transparent,
                                        Color(0x28A7CCFF)
                                    )
                                ),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                }
                .testTag("triangular_bottom_bar")
        ) {
            val wPx = with(density) { maxWidth.toPx() }
            val hPx = with(density) { maxHeight.toPx() }
            val itemWPx = with(density) { itemW.toPx() }
            val itemHPx = with(density) { itemH.toPx() }

            // Convert visual LTR x into Compose offset x (in RTL, positive offset shifts LEFT from right edge)
            fun visualCenterToOffsetX(visualCenterX: Float): Int {
                return if (isRtl) {
                    (wPx - visualCenterX - itemWPx / 2f).roundToInt()
                } else {
                    (visualCenterX - itemWPx / 2f).roundToInt()
                }
            }

            // Gliding indicator droplet / pill smoothly traversing triangle edges
            ActiveIndicatorPill(
                width = itemW,
                useMagnifier = useMagnifier,
                isFloating = floating,
                pillShape = pillShape,
                modifier = Modifier
                    .height(itemH)
                    .offset {
                        val a = lerpVisualAnchor(indicatorPosition())
                        val cx = a.x * wPx
                        val cy = a.y * hPx
                        IntOffset(
                            x = visualCenterToOffsetX(cx),
                            y = (cy - itemHPx / 2f).roundToInt()
                        )
                    }
            )

            val entries = listOf(
                homeDest to homeIdx,
                servicesDest to servicesIdx,
                invoicesDest to invoicesIdx,
                templateDest to templateIdx
            )

            entries.forEach { (dest, idx) ->
                val anchor = anchorFraction(idx)
                DockTabButton(
                    dest = dest,
                    index = idx,
                    selected = activeTab == dest.tab,
                    cartCount = cartCount,
                    usePersianDigits = usePersianDigits,
                    useMagnifier = useMagnifier,
                    indicatorPosition = indicatorPosition,
                    spinAnim = spinProgress[idx],
                    hopPx = hopPx,
                    pillShape = pillShape,
                    onClick = { onSelectTab(dest.tab) },
                    modifier = Modifier
                        .width(itemW)
                        .height(itemH)
                        .offset {
                            IntOffset(
                                x = visualCenterToOffsetX(anchor.x * wPx),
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
    pillShape: androidx.compose.ui.graphics.Shape,
    modifier: Modifier = Modifier
) {
    val p = AppTheme.palette
    Box(
        modifier = modifier
            .width(width)
            .let { if (!isFloating && !useMagnifier) it.padding(horizontal = 8.dp, vertical = 2.dp) else it }
            .graphicsLayer {
                if (useMagnifier) {
                    scaleX = 1.05f
                    scaleY = 1.09f
                }
            }
            .clip(pillShape)
            .then(
                if (useMagnifier) {
                    Modifier
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x66FFFFFF),
                                    Color(0x28D6E8FF),
                                    Color(0x36FCD535)
                                )
                            ),
                            shape = pillShape
                        )
                        .border(
                            width = 1.25.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xE6FFFFFF),
                                    Color(0x66B4DCFF),
                                    Color(0xAAFCD535)
                                )
                            ),
                            shape = pillShape
                        )
                        .drawWithCache {
                            val lensHighlight = Brush.radialGradient(
                                colors = listOf(Color(0x52FFFFFF), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.14f),
                                radius = size.width * 0.55f
                            )
                            onDrawBehind {
                                // Top curved droplet specular reflection
                                drawRect(brush = lensHighlight)
                                // Bottom subtle caustic yellow tint rim
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, p.primary.copy(alpha = 0.20f)),
                                        startY = size.height * 0.62f,
                                        endY = size.height
                                    )
                                )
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
    index: Int,
    selected: Boolean,
    cartCount: Int,
    usePersianDigits: Boolean,
    useMagnifier: Boolean,
    indicatorPosition: () -> Float,
    spinAnim: Animatable<Float, *>,
    hopPx: Float,
    pillShape: androidx.compose.ui.graphics.Shape,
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

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                // Optical Liquid Glass magnifying scale when droplet passes over this tab
                val magnify = if (useMagnifier) {
                    val dist = abs(indicatorPosition() - index.toFloat())
                    val prox = (1f - dist * 1.15f).coerceIn(0f, 1f)
                    1f + 0.14f * prox
                } else 1f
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
                .size(21.dp)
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

            if (dest.tab == AppTab.INVOICES && cartCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = p.danger,
                            contentColor = Color.White
                        ) {
                            Text(
                                Formatters.formatNumber(cartCount, usePersianDigits),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = tint,
                        modifier = iconModifier
                    )
                }
            } else {
                Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                    tint = tint,
                    modifier = iconModifier
                )
            }
            Text(
                text = dest.label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

private fun Modifier.liquidGlassBarSurface(shape: androidx.compose.ui.graphics.Shape): Modifier =
    this.background(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0x6E2B3A57),
                Color(0x52172238),
                Color(0x730F172A)
            )
        ),
        shape = shape
    )

/**
 * Builds a smooth rounded triangle path using quadratic Bezier corner fillets.
 * When flatBottom is true (Docked mode), bottom corners keep a gentler edge flush to the bottom.
 */
private fun buildSoftTrianglePath(
    p0: Offset, // top
    p1: Offset, // bottom-right
    p2: Offset, // bottom-left
    radius: Float,
    flatBottom: Boolean
): Path {
    fun unitVec(from: Offset, to: Offset): Offset {
        val dx = to.x - from.x
        val dy = to.y - from.y
        val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        return Offset(dx / len, dy / len)
    }

    val topR = radius * 1.15f
    val bottomR = if (flatBottom) radius * 0.45f else radius * 0.95f

    val u01 = unitVec(p0, p1)
    val u02 = unitVec(p0, p2)
    val u10 = unitVec(p1, p0)
    val u12 = unitVec(p1, p2)
    val u21 = unitVec(p2, p1)
    val u20 = unitVec(p2, p0)

    // Smooth curved shoulder around top vertex for comfortable room around "فاکتور"
    val topRight = Offset(p0.x + u01.x * topR, p0.y + u01.y * topR)
    val topLeft = Offset(p0.x + u02.x * topR, p0.y + u02.y * topR)

    val rightTop = Offset(p1.x + u10.x * bottomR, p1.y + u10.y * bottomR)
    val rightBot = Offset(p1.x + u12.x * bottomR, p1.y + u12.y * bottomR)

    val leftBot = Offset(p2.x + u21.x * bottomR, p2.y + u21.y * bottomR)
    val leftTop = Offset(p2.x + u20.x * bottomR, p2.y + u20.y * bottomR)

    return Path().apply {
        moveTo(topLeft.x, topLeft.y)
        quadraticTo(p0.x, p0.y, topRight.x, topRight.y)
        lineTo(rightTop.x, rightTop.y)
        if (flatBottom) {
            quadraticTo(p1.x, p1.y, p1.x, p1.y)
            lineTo(p2.x, p2.y)
            quadraticTo(p2.x, p2.y, leftTop.x, leftTop.y)
        } else {
            quadraticTo(p1.x, p1.y, rightBot.x, rightBot.y)
            lineTo(leftBot.x, leftBot.y)
            quadraticTo(p2.x, p2.y, leftTop.x, leftTop.y)
        }
        close()
    }
}
