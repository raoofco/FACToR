package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DesignServices
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppThemeMode
import com.example.ui.components.AuroraAmbientBackground
import com.example.ui.components.skeuoHorizontalGroove
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InvoicePreviewScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.TemplateEditorScreen
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import kotlin.math.roundToInt

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val Destinations = listOf(
    NavDestination(AppTab.HOME, "نرخ", Icons.Rounded.CurrencyExchange, Icons.Outlined.CurrencyExchange),
    NavDestination(AppTab.SERVICES, "خدمات", Icons.Rounded.DesignServices, Icons.Outlined.DesignServices),
    NavDestination(AppTab.INVOICES, "فاکتور", Icons.AutoMirrored.Rounded.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
    NavDestination(AppTab.TEMPLATE, "تنظیمات", Icons.Rounded.Tune, Icons.Outlined.Tune)
)

@Composable
fun DollarFactorApp(viewModel: MainViewModel = viewModel()) {
    val p = AppTheme.palette
    val rateState by viewModel.rateState.collectAsStateWithLifecycle()
    val services by viewModel.services.collectAsStateWithLifecycle()
    val template by viewModel.template.collectAsStateWithLifecycle()
    val templateResetVersion by viewModel.templateResetVersion.collectAsStateWithLifecycle()
    val appThemeMode by viewModel.appThemeMode.collectAsStateWithLifecycle()
    val invoices by viewModel.invoices.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val previewTarget by viewModel.previewTarget.collectAsStateWithLifecycle()

    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.snackbar.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val totals = remember(draft, rateState.activeRateToman, template.roundingMode, template.defaultTaxPercent) {
        viewModel.computeDraftTotals(draft, rateState.activeRateToman, template)
    }
    val cartCount = remember(draft.items) { draft.items.sumOf { it.quantity } }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        AuroraAmbientBackground()

        val useRail = maxWidth >= 600.dp

        AnimatedContent(
            targetState = previewTarget != null,
            transitionSpec = {
                (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                    scaleIn(tween(240, easing = FastOutSlowInEasing), initialScale = 0.96f)) togetherWith
                    (fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.98f))
            },
            label = "preview_overlay_anim"
        ) { showingPreview ->
            if (showingPreview && previewTarget != null) {
                InvoicePreviewScreen(
                    target = previewTarget!!,
                    template = template,
                    onChangePaperSize = viewModel::updatePreviewPaperSize,
                    onToggleUsdDetails = viewModel::togglePreviewUsdDetails,
                    onSaveToHistory = viewModel::savePreviewTargetToHistory,
                    onClose = viewModel::closePreview
                )
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = p.surfaceSolid,
                                contentColor = p.textPrimary,
                                actionColor = p.primary,
                                shape = RoundedCornerShape(p.cardRadius),
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .border(1.dp, p.border, RoundedCornerShape(p.cardRadius))
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            ThemeAwareBottomDock(
                                activeTab = activeTab,
                                cartCount = cartCount,
                                usePersianDigits = template.usePersianDigits,
                                onSelectTab = { tab ->
                                    if (tab != activeTab) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.selectTab(tab)
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = p.dockBackground,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                Spacer(modifier = Modifier.weight(1f))
                                Destinations.forEach { dest ->
                                    val selected = activeTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            viewModel.selectTab(dest.tab)
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = p.primary,
                                            selectedTextColor = p.primary,
                                            indicatorColor = p.navIndicator,
                                            unselectedIconColor = p.textSecondary,
                                            unselectedTextColor = p.textSecondary
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            AnimatedContent(
                                targetState = activeTab,
                                transitionSpec = {
                                    val forward = targetState.ordinal >= initialState.ordinal
                                    val enterOffset: (Int) -> Int = { fullWidth ->
                                        if (forward) -fullWidth / 12 else fullWidth / 12
                                    }
                                    val exitOffset: (Int) -> Int = { fullWidth ->
                                        if (forward) fullWidth / 14 else -fullWidth / 14
                                    }
                                    (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                        slideInHorizontally(tween(240, easing = FastOutSlowInEasing), enterOffset)) togetherWith
                                        (fadeOut(tween(150)) +
                                            slideOutHorizontally(tween(180), exitOffset))
                                },
                                label = "tab_content",
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .widthIn(max = 760.dp)
                            ) { tab ->
                                when (tab) {
                                    AppTab.HOME -> HomeScreen(
                                        rateState = rateState,
                                        services = services,
                                        template = template,
                                        appThemeMode = appThemeMode,
                                        cartCount = cartCount,
                                        onCycleTheme = viewModel::cycleAppThemeMode,
                                        onRefreshTgju = { viewModel.refreshRateFromTgju(silentOnError = false) },
                                        onSwitchToTgju = viewModel::switchToTgjuSource,
                                        onSetManualRate = viewModel::setManualRate,
                                        onAddServiceToCart = { viewModel.addServiceToDraft(it) },
                                        onOpenInvoices = { viewModel.selectTab(AppTab.INVOICES) },
                                        onOpenServices = { viewModel.selectTab(AppTab.SERVICES) }
                                    )

                                    AppTab.SERVICES -> ServicesScreen(
                                        services = services,
                                        rateState = rateState,
                                        template = template,
                                        onSaveService = viewModel::saveService,
                                        onDeleteService = viewModel::deleteService,
                                        onAddServiceToCart = { viewModel.addServiceToDraft(it) }
                                    )

                                    AppTab.INVOICES -> InvoicesScreen(
                                        draft = draft,
                                        totals = totals,
                                        services = services,
                                        invoices = invoices,
                                        rateState = rateState,
                                        template = template,
                                        onUpdateDraftMeta = viewModel::updateDraftMeta,
                                        onAddServiceToDraft = { viewModel.addServiceToDraft(it, navigateToast = true) },
                                        onAddCustomItem = viewModel::addCustomItemToDraft,
                                        onUpdateItemQty = viewModel::updateDraftItemQuantity,
                                        onRemoveItem = viewModel::removeDraftItem,
                                        onClearDraft = viewModel::clearDraft,
                                        onOpenPreview = viewModel::openDraftPreview,
                                        onOpenHistoryInvoice = viewModel::openHistoryInvoicePreview,
                                        onDuplicateHistoryInvoice = viewModel::duplicateInvoiceToDraft,
                                        onDeleteHistoryInvoice = viewModel::deleteInvoice
                                    )

                                    AppTab.TEMPLATE -> TemplateEditorScreen(
                                        template = template,
                                        resetVersion = templateResetVersion,
                                        appThemeMode = appThemeMode,
                                        rateState = rateState,
                                        onSelectTheme = viewModel::setAppThemeMode,
                                        onUpdateTemplate = viewModel::updateTemplate,
                                        onSetAutoFetch = viewModel::setAutoFetchOnStart,
                                        onOpenSamplePreview = viewModel::openSampleTemplatePreview,
                                        onResetDefaults = viewModel::resetTemplateToDefaults
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Distinct bottom navigation style per theme:
 * - BINANCE: Full-width docked flat fintech bar with sharp top hairline & golden active icon/text.
 * - IPHONE_GLASS: Floating Liquid Glass translucent pill dock with bright specular rim.
 * - FLCLASH: Clean Material You / M3 dark navigation bar with rounded tonal capsule indicator.
 */
@Composable
private fun ThemeAwareBottomDock(
    activeTab: AppTab,
    cartCount: Int,
    usePersianDigits: Boolean,
    onSelectTab: (AppTab) -> Unit
) {
    val p = AppTheme.palette
    val activeIdx = Destinations.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)
    val density = LocalDensity.current

    val isFloating = p.mode != AppThemeMode.BINANCE
    val outerPadH = if (p.mode == AppThemeMode.IPHONE_GLASS) 16.dp else if (p.mode == AppThemeMode.FLCLASH) 10.dp else 0.dp
    val outerPadV = if (isFloating) 8.dp else 0.dp
    val dockShape = remember(p.dockRadius) { RoundedCornerShape(p.dockRadius) }
    val pillShape = remember(p.mode) {
        when (p.mode) {
            AppThemeMode.BINANCE -> RoundedCornerShape(10.dp)
            AppThemeMode.IPHONE_GLASS -> CircleShape
            AppThemeMode.FLCLASH -> CircleShape
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (!isFloating) it.background(p.dockBackground).skeuoHorizontalGroove() else it }
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = outerPadH, vertical = outerPadV)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (p.mode == AppThemeMode.BINANCE) 60.dp else 64.dp)
                .let { base ->
                    if (isFloating) {
                        base
                            .clip(dockShape)
                            .background(p.dockBackground, dockShape)
                            .border(1.dp, if (p.isGlass) p.cardBorderBrush else androidx.compose.ui.graphics.SolidColor(p.border), dockShape)
                            .padding(5.dp)
                    } else {
                        base.padding(horizontal = 4.dp, vertical = 4.dp)
                    }
                }
        ) {
            val itemWidth = maxWidth / Destinations.size
            val animatedIdx by animateFloatAsState(
                targetValue = activeIdx.toFloat(),
                animationSpec = spring(stiffness = 460f, dampingRatio = 0.78f),
                label = "dock_slide"
            )

            // Active gliding indicator
            if (p.mode == AppThemeMode.BINANCE) {
                Box(
                    modifier = Modifier
                        .width(itemWidth)
                        .fillMaxHeight()
                        .offset {
                            val wPx = with(density) { itemWidth.toPx() }
                            IntOffset((animatedIdx * wPx).roundToInt(), 0)
                        }
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                        .clip(pillShape)
                        .background(p.navIndicator, pillShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(itemWidth)
                        .fillMaxHeight()
                        .offset {
                            val wPx = with(density) { itemWidth.toPx() }
                            IntOffset((animatedIdx * wPx).roundToInt(), 0)
                        }
                        .clip(pillShape)
                        .background(p.navIndicator, pillShape)
                        .let {
                            if (p.isGlass) it.border(1.dp, Color.White.copy(alpha = 0.40f), pillShape)
                            else it
                        }
                )
            }

            Row(modifier = Modifier.fillMaxSize()) {
                Destinations.forEach { dest ->
                    val selected = activeTab == dest.tab
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val scale by animateFloatAsState(
                        targetValue = if (pressed) 0.90f else 1f,
                        animationSpec = spring(stiffness = 700f, dampingRatio = 0.6f),
                        label = "dock_item_scale"
                    )
                    val activeTint = if (p.mode == AppThemeMode.IPHONE_GLASS) Color.White else p.primary
                    val tint by animateColorAsState(
                        targetValue = if (selected) activeTint else p.textSecondary,
                        animationSpec = tween(180),
                        label = "dock_tint"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .minimumInteractiveComponentSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(pillShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) { onSelectTab(dest.tab) }
                            .testTag("nav_${dest.tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (dest.tab == AppTab.INVOICES && cartCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = p.danger,
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                Formatters.formatNumber(cartCount, usePersianDigits),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                        tint = tint,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label,
                                    tint = tint,
                                    modifier = Modifier.size(21.dp)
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
            }
        }
    }
}
