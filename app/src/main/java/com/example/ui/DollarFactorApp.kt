package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.skeuoHorizontalGroove
import com.example.ui.components.skeuoRaisedSurface
import com.example.ui.components.skeuoRecessedWell
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InvoicePreviewScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.TemplateEditorScreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.DockBottom
import com.example.ui.theme.DockTop
import com.example.ui.theme.OledBlack
import com.example.ui.theme.OnYellowText
import com.example.ui.theme.SignalYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowNavIndicator
import com.example.util.Formatters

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
    NavDestination(AppTab.TEMPLATE, "قالب", Icons.Rounded.Tune, Icons.Outlined.Tune)
)

@Composable
fun DollarFactorApp(viewModel: MainViewModel = viewModel()) {
    val rateState by viewModel.rateState.collectAsStateWithLifecycle()
    val services by viewModel.services.collectAsStateWithLifecycle()
    val template by viewModel.template.collectAsStateWithLifecycle()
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
    ) {
        val useRail = maxWidth >= 600.dp

        if (previewTarget != null) {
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
                containerColor = OledBlack,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .skeuoRaisedSurface(
                                    cornerRadius = 14.dp,
                                    topColor = Color(0xFF23232C),
                                    bottomColor = Color(0xFF141419),
                                    rimColor = SignalYellow.copy(alpha = 0.45f),
                                    elevationDp = 5.dp,
                                    bottomLipDp = 2.dp
                                )
                        ) {
                            Snackbar(
                                snackbarData = data,
                                containerColor = Color.Transparent,
                                contentColor = TextPrimary,
                                actionColor = SignalYellow,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        SkeuoHardwareDock(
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
                            containerColor = CarbonSurface,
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
                                        selectedIconColor = SignalYellow,
                                        selectedTextColor = SignalYellow,
                                        indicatorColor = YellowNavIndicator,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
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
                                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(120))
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
                                    cartCount = cartCount,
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
                                    rateState = rateState,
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

@Composable
private fun SkeuoHardwareDock(
    activeTab: AppTab,
    cartCount: Int,
    usePersianDigits: Boolean,
    onSelectTab: (AppTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(DockTop, DockBottom)))
            .skeuoHorizontalGroove()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Destinations.forEach { dest ->
                val selected = activeTab == dest.tab
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val pressOffset by animateDpAsState(
                    targetValue = if (pressed) 1.5.dp else 0.dp,
                    animationSpec = spring(stiffness = 900f),
                    label = "dock_press"
                )
                val tint by animateColorAsState(
                    targetValue = if (selected) SignalYellow else TextSecondary,
                    animationSpec = spring(stiffness = 500f),
                    label = "dock_tint"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .offset(y = pressOffset)
                        .let {
                            if (selected) {
                                it.skeuoRecessedWell(
                                    cornerRadius = 14.dp,
                                    topColor = Color(0xFF060608),
                                    bottomColor = Color(0xFF151204),
                                    bottomRimColor = SignalYellow.copy(alpha = 0.25f)
                                )
                            } else {
                                it
                            }
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onSelectTab(dest.tab) }
                        .padding(vertical = 8.dp)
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
                                        containerColor = SignalYellow,
                                        contentColor = OnYellowText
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
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .drawBehind {
                                            drawCircle(SignalYellow.copy(alpha = 0.4f), size.minDimension * 0.9f)
                                            drawCircle(SignalYellow, size.minDimension * 0.5f)
                                        }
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
