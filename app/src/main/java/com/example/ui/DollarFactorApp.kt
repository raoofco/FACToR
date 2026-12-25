package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InvoicePreviewScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.TemplateEditorScreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.HairlineBorder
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
                onSaveToHistory = viewModel::savePreviewTargetToHistory,
                onClose = viewModel::closePreview
            )
        } else {
            Scaffold(
                containerColor = OledBlack,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = ElevatedSurface,
                            contentColor = TextPrimary,
                            actionColor = SignalYellow,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        Box(modifier = Modifier.background(CarbonSurface)) {
                            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                            NavigationBar(
                                containerColor = CarbonSurface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                Destinations.forEach { dest ->
                                    val selected = activeTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            if (dest.tab == AppTab.INVOICES && cartCount > 0) {
                                                BadgedBox(
                                                    badge = {
                                                        Badge(
                                                            containerColor = SignalYellow,
                                                            contentColor = OnYellowText
                                                        ) {
                                                            Text(
                                                                Formatters.formatNumber(cartCount, template.usePersianDigits),
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = dest.label
                                                )
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SignalYellow,
                                            selectedTextColor = SignalYellow,
                                            indicatorColor = YellowNavIndicator,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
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
                                    onClick = { viewModel.selectTab(dest.tab) },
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
