package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import com.example.data.local.BottomBarStyle
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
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
import androidx.compose.material.icons.automirrored.rounded.Undo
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
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.cloud.onGoogleSignInClicked
import com.example.data.cloud.signOutGoogleAccount
import com.example.data.model.AppThemeMode
import com.example.ui.components.AuroraAmbientBackground
import com.example.ui.components.CurrencyFlipSplash
import com.example.ui.components.DockNavDestination
import com.example.ui.components.EaseOutSnappy
import com.example.ui.components.ExportFormatPickerSheet
import com.example.ui.components.FactorBottomDock
import com.example.ui.components.MorphingIcon
import com.example.ui.components.SwipeableToastBanner
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InvoicePreviewScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.TemplateEditorScreen
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Dynamic bottom scroll clearance provided to tab lists / FABs when the bottom bar floats
 * directly on top of menu content (0.dp when docked or on tablet NavigationRail).
 */
val LocalFloatingBottomClearance = staticCompositionLocalOf { 0.dp }

private val Destinations = listOf(
    DockNavDestination(AppTab.HOME, "نرخ", Icons.Rounded.CurrencyExchange, Icons.Outlined.CurrencyExchange),
    DockNavDestination(AppTab.SERVICES, "آیتم‌ها", Icons.Rounded.DesignServices, Icons.Outlined.DesignServices),
    DockNavDestination(AppTab.INVOICES, "فاکتور", Icons.AutoMirrored.Rounded.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
    DockNavDestination(AppTab.TEMPLATE, "تنظیمات", Icons.Rounded.Tune, Icons.Outlined.Tune)
)

@Composable
fun FactorApp(viewModel: MainViewModel = viewModel()) {
    val p = AppTheme.palette
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Lazily create CredentialManager only when user taps Google Sign-In (avoids cold-start stall)
    val credentialManager = remember(context) { lazy(LazyThreadSafetyMode.NONE) { CredentialManager.create(context) } }

    val rateState by viewModel.rateState.collectAsStateWithLifecycle()
    val services by viewModel.services.collectAsStateWithLifecycle()
    val template by viewModel.template.collectAsStateWithLifecycle()
    val templateResetVersion by viewModel.templateResetVersion.collectAsStateWithLifecycle()
    val appThemeMode by viewModel.appThemeMode.collectAsStateWithLifecycle()
    val githubRepoUrl by viewModel.githubRepoUrl.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val cloudState by viewModel.cloudState.collectAsStateWithLifecycle()
    val invoices by viewModel.invoices.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val previewTarget by viewModel.previewTarget.collectAsStateWithLifecycle()
    val pendingExportTarget by viewModel.pendingExportTarget.collectAsStateWithLifecycle()
    val bottomBarStyle by viewModel.bottomBarStyle.collectAsStateWithLifecycle()
    val bottomBarFloating by viewModel.bottomBarFloating.collectAsStateWithLifecycle()
    val effectiveBottomBarFloating = if (bottomBarStyle == BottomBarStyle.SMILE) true else bottomBarFloating
    val triangularBottomBar = bottomBarStyle == BottomBarStyle.TRIANGULAR
    val liquidGlassMagnifier by viewModel.liquidGlassMagnifier.collectAsStateWithLifecycle()
    val splashScreenEnabled by viewModel.splashScreenEnabled.collectAsStateWithLifecycle()
    val startupSplashAllowed by viewModel.startupSplashAllowed.collectAsStateWithLifecycle()
    val savedAccentPreset by viewModel.appAccentPreset.collectAsStateWithLifecycle()
    val livePreviewAccent by viewModel.livePreviewAccent.collectAsStateWithLifecycle()
    val savedAppFont by viewModel.appFontFamily.collectAsStateWithLifecycle()
    val livePreviewFont by viewModel.livePreviewFont.collectAsStateWithLifecycle()
    val appFontSizePreset by viewModel.appFontSizePreset.collectAsStateWithLifecycle()
    val appFontBold by viewModel.appFontBold.collectAsStateWithLifecycle()
    val effectiveAppFont = livePreviewFont ?: savedAppFont
    val effectiveAccentColor = androidx.compose.ui.graphics.Color(
        (livePreviewAccent ?: savedAccentPreset ?: com.example.ui.theme.defaultAccentForMode(appThemeMode)).primaryHex
    )
    val savedAccentColor = androidx.compose.ui.graphics.Color(
        (savedAccentPreset ?: com.example.ui.theme.defaultAccentForMode(appThemeMode)).primaryHex
    )
    val customCategories by viewModel.customCategories.collectAsStateWithLifecycle()
    val addServiceDraft by viewModel.addServiceDraft.collectAsStateWithLifecycle()
    val radialPopupState = remember { com.example.ui.components.RadialAccentPopupState() }
    val radialFontPopupState = remember { com.example.ui.components.RadialFontPopupState() }
    var isDockScrubbing by remember { mutableStateOf(false) }
    val scrubTargetPos = remember { mutableFloatStateOf(0f) }
    var splashDismissed by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }

    val currentTabState by rememberUpdatedState(activeTab)
    val haptic = LocalHapticFeedback.current

    val activeToast = remember { mutableStateOf<Pair<Long, SnackbarEvent>?>(null) }
    val nextToastId = remember { mutableStateOf(1L) }
    LaunchedEffect(Unit) {
        viewModel.snackbar.collect { event ->
            val id = nextToastId.value
            nextToastId.value = id + 1L
            activeToast.value = id to event
        }
    }

    val totals = remember(draft, rateState.activeRateToman, template.roundingMode, template.defaultTaxPercent) {
        viewModel.computeDraftTotals(draft, rateState.activeRateToman, template)
    }
    val cartCount = remember(draft.items) { draft.items.sumOf { it.quantity } }

    val isPreviewOpen = previewTarget != null
    val isPreviewOpenState by rememberUpdatedState(isPreviewOpen)
    val isExportPickerOpen = pendingExportTarget != null
    var lastPreviewTarget by remember { mutableStateOf<PreviewTarget?>(null) }
    if (previewTarget != null) {
        lastPreviewTarget = previewTarget
    }

    val tabs = remember { AppTab.entries }
    val pagerState = rememberPagerState(
        initialPage = tabs.indexOf(activeTab).coerceAtLeast(0),
        pageCount = { tabs.size }
    )
    var pagerScrollJob by remember { mutableStateOf<Job?>(null) }

    var isProgrammaticTriJump by remember { mutableStateOf(false) }
    val triangularState by rememberUpdatedState(triangularBottomBar)

    // Smooth glide transition on direct tap for BOTH linear and triangular modes,
    // matching finger-swipe fluidity while keeping the dock indicator instant and snappy.
    val selectTabSnappy: (AppTab) -> Unit = remember(viewModel, haptic, scope, pagerState) {
        { tab ->
            val targetIdx = tabs.indexOf(tab).coerceAtLeast(0)
            val currentIdx = pagerState.currentPage
            val distance = kotlin.math.abs(targetIdx - currentIdx).coerceAtLeast(1)
            val durationMs = 180 + distance * 75
            if (tab != currentTabState) {
                viewModel.selectTab(tab)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            if (currentIdx != targetIdx || pagerState.currentPageOffsetFraction != 0f) {
                pagerScrollJob?.cancel()
                pagerScrollJob = scope.launch {
                    isProgrammaticTriJump = true
                    try {
                        pagerState.animateScrollToPage(
                            page = targetIdx,
                            animationSpec = tween(
                                durationMillis = durationMs,
                                easing = EaseOutSnappy
                            )
                        )
                    } finally {
                        isProgrammaticTriJump = false
                    }
                }
            }
        }
    }

    // Keep ViewModel activeTab synced when user settles a swipe gesture
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                if (!isPreviewOpenState && !isDockScrubbing) {
                    val tab = tabs[page]
                    if (tab != currentTabState) {
                        viewModel.selectTab(tab)
                    }
                }
            }
    }

    // Instagram-style live page scrubbing when dragging finger across the bottom dock
    LaunchedEffect(isDockScrubbing) {
        if (isDockScrubbing) {
            pagerScrollJob?.cancel()
            snapshotFlow { scrubTargetPos.floatValue }.collect { rawPos ->
                if (!isDockScrubbing) return@collect
                val clamped = rawPos.coerceIn(0f, (tabs.size - 1).toFloat())
                val page = clamped.roundToInt().coerceIn(0, tabs.lastIndex)
                val offsetFrac = (clamped - page).coerceIn(-0.499f, 0.499f)
                pagerState.scrollToPage(page = page, pageOffsetFraction = offsetFrac)
            }
        }
    }

    // Magnetic release helper: always snaps cleanly to the nearest tab even if dropped mid-way
    val magneticSnapToTab: (Int) -> Unit = remember(viewModel, haptic, scope, pagerState) {
        { rawTargetIdx ->
            val targetIdx = rawTargetIdx.coerceIn(0, tabs.lastIndex)
            val tab = tabs[targetIdx]
            isDockScrubbing = false
            if (tab != currentTabState) {
                viewModel.selectTab(tab)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            pagerScrollJob?.cancel()
            pagerScrollJob = scope.launch {
                isProgrammaticTriJump = true
                try {
                    // Wait one frame so the scrub collector finishes canceling before animating
                    androidx.compose.runtime.withFrameNanos { }
                    pagerState.animateScrollToPage(
                        page = targetIdx,
                        pageOffsetFraction = 0f,
                        animationSpec = spring(
                            stiffness = 420f,
                            dampingRatio = 0.86f
                        )
                    )
                } finally {
                    isProgrammaticTriJump = false
                }
            }
        }
    }

    // Only react to external programmatic tab changes (skip if a tap scroll is already running)
    LaunchedEffect(activeTab) {
        val targetIdx = tabs.indexOf(activeTab).coerceAtLeast(0)
        if (!isPreviewOpenState && !isDockScrubbing && !pagerState.isScrollInProgress && pagerScrollJob?.isActive != true && pagerState.currentPage != targetIdx) {
            val distance = kotlin.math.abs(targetIdx - pagerState.currentPage).coerceAtLeast(1)
            pagerScrollJob = launch {
                pagerState.animateScrollToPage(
                    page = targetIdx,
                    animationSpec = tween(
                        durationMillis = 115 + distance * 85,
                        easing = androidx.compose.animation.core.FastOutSlowInEasing
                    )
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        AuroraAmbientBackground()

        val useRail = maxWidth >= 600.dp
        val isOverlayBottomBar = (effectiveBottomBarFloating || bottomBarStyle != BottomBarStyle.LINEAR) && !useRail
        val floatingClearance = when {
            !isOverlayBottomBar -> 0.dp
            bottomBarStyle == BottomBarStyle.SMILE -> 100.dp
            triangularBottomBar && effectiveBottomBarFloating -> 178.dp
            triangularBottomBar -> 164.dp
            else -> 92.dp
        }

        // Keep Scaffold + HorizontalPager permanently mounted so opening/closing InvoicePreviewScreen
        // never tears down or glitches pager scroll state or touch dispatchers.
        CompositionLocalProvider(
            LocalFloatingBottomClearance provides floatingClearance,
            com.example.ui.components.LocalRadialAccentPopupState provides radialPopupState,
            com.example.ui.components.LocalRadialFontPopupState provides radialFontPopupState
        ) {
        Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = if (isOverlayBottomBar) {
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    } else {
                        WindowInsets.safeDrawing
                    },
                    snackbarHost = {
                        val toast = activeToast.value
                        if (toast != null) {
                            SwipeableToastBanner(
                                toastId = toast.first,
                                event = toast.second,
                                swipeToDismissEnabled = true,
                                onAction = { toast.second.onAction?.invoke() },
                                onDismiss = {
                                    if (activeToast.value?.first == toast.first) {
                                        activeToast.value = null
                                    }
                                },
                                modifier = if (isOverlayBottomBar) {
                                    Modifier
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                        .padding(bottom = floatingClearance)
                                } else Modifier
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail && !isOverlayBottomBar) {
                            FactorBottomDock(
                                destinations = Destinations,
                                activeTab = activeTab,
                                cartCount = cartCount,
                                usePersianDigits = template.usePersianDigits,
                                floating = false,
                                style = bottomBarStyle,
                                liquidGlassMagnifier = liquidGlassMagnifier,
                                isPagerDragging = pagerState.isScrollInProgress && !isProgrammaticTriJump && !isDockScrubbing,
                                indicatorPosition = {
                                    (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                        .coerceIn(0f, (tabs.size - 1).toFloat())
                                },
                                onSelectTab = selectTabSnappy,
                                onScrubStart = {
                                    scrubTargetPos.floatValue = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                        .coerceIn(0f, (tabs.size - 1).toFloat())
                                    isDockScrubbing = true
                                },
                                onScrubFraction = { pos ->
                                    scrubTargetPos.floatValue = pos
                                },
                                onScrubEnd = magneticSnapToTab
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
                                        onClick = { selectTabSnappy(dest.tab) },
                                        icon = {
                                            MorphingIcon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                                tint = if (selected) p.primary else p.textSecondary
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

                        // Finger-following HorizontalPager in RTL:
                        // Elevated touchSlop ONLY on the pager lets vertical scrolling absorb gentle diagonal
                        // drift naturally, while real horizontal swipes engage smoothly and never cancel mid-gesture.
                        val baseViewConfig = LocalViewConfiguration.current
                        val pagerViewConfig = remember(baseViewConfig) {
                            object : ViewConfiguration by baseViewConfig {
                                override val touchSlop: Float = baseViewConfig.touchSlop * 1.7f
                            }
                        }
                        CompositionLocalProvider(LocalViewConfiguration provides pagerViewConfig) {
                            HorizontalPager(
                                state = pagerState,
                                beyondViewportPageCount = if (splashDismissed || !startupSplashAllowed) 1 else 0,
                                userScrollEnabled = !isPreviewOpen && !isExportPickerOpen && !radialPopupState.isOpen && !isDockScrubbing,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("tab_swipe_container")
                            ) { page ->
                                CompositionLocalProvider(LocalViewConfiguration provides baseViewConfig) {
                                val tab = tabs[page]
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .widthIn(max = 760.dp)
                                    ) {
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
                                        onOpenInvoices = { selectTabSnappy(AppTab.INVOICES) },
                                        onOpenServices = { selectTabSnappy(AppTab.SERVICES) },
                                        onScanBarcodeToCart = viewModel::addServiceByBarcode,
                                        plusSpinAnimationEnabled = true
                                    )

                                    AppTab.SERVICES -> ServicesScreen(
                                        services = services,
                                        customCategories = customCategories,
                                        rateState = rateState,
                                        template = template,
                                        serviceEstimator = viewModel.serviceEstimator,
                                        addServiceDraft = addServiceDraft,
                                        triangularBottomBar = triangularBottomBar,
                                        bottomBarFloating = effectiveBottomBarFloating,
                                        onUpdateAddServiceDraft = viewModel::updateAddServiceDraft,
                                        onClearAddServiceDraft = viewModel::clearAddServiceDraft,
                                        onSaveService = viewModel::saveService,
                                        onDeleteService = viewModel::deleteService,
                                        onDuplicateService = viewModel::duplicateService,
                                        onToggleServiceStar = viewModel::toggleServiceStar,
                                        onAddCategory = viewModel::addCategory,
                                        onRenameCategory = viewModel::renameCategory,
                                        onDeleteCategory = viewModel::deleteCategory,
                                        onAddServiceToCart = { viewModel.addServiceToDraft(it) },
                                        plusSpinAnimationEnabled = true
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
                                        onUpdateItemPricing = viewModel::updateDraftItemPricing,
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
                                        activeAccentColor = effectiveAccentColor,
                                        onPreviewAccent = viewModel::setLivePreviewAccent,
                                        onCommitAccent = viewModel::commitAppAccentPreset,
                                        rateState = rateState,
                                        githubRepoUrl = githubRepoUrl,
                                        updateState = updateState,
                                        cloudState = cloudState,
                                        onSelectTheme = viewModel::setAppThemeMode,
                                        onUpdateTemplate = viewModel::updateTemplate,
                                        onSetAutoFetch = viewModel::setAutoFetchOnStart,
                                        bottomBarStyle = bottomBarStyle,
                                        onSetBottomBarStyle = viewModel::setBottomBarStyle,
                                        bottomBarFloating = effectiveBottomBarFloating,
                                        onSetBottomBarFloating = viewModel::setBottomBarFloating,
                                        triangularBottomBar = triangularBottomBar,
                                        onSetTriangularBottomBar = viewModel::setTriangularBottomBar,
                                        liquidGlassMagnifier = liquidGlassMagnifier,
                                        onSetLiquidGlassMagnifier = viewModel::setLiquidGlassMagnifier,
                                        splashScreenEnabled = splashScreenEnabled,
                                        onSetSplashScreenEnabled = viewModel::setSplashScreenEnabled,
                                        activeAppFont = effectiveAppFont,
                                        onPreviewAppFont = viewModel::setLivePreviewFont,
                                        onCommitAppFont = viewModel::commitAppFontFamily,
                                        appFontSizePreset = appFontSizePreset,
                                        onSetAppFontSizePreset = viewModel::setAppFontSizePreset,
                                        appFontBold = appFontBold,
                                        onSetAppFontBold = viewModel::setAppFontBold,
                                        onSaveGithubRepoUrl = viewModel::saveGithubRepoUrl,
                                        onCheckForUpdate = viewModel::checkForGithubUpdate,
                                        onBuildBackupJson = viewModel::buildBackupJson,
                                        onImportBackupJson = viewModel::importBackupJson,
                                        onSignInGoogle = {
                                            viewModel.setAuthBusy(true)
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager.value,
                                                scope = scope,
                                                onAuthSuccess = {
                                                    viewModel.setAuthBusy(false)
                                                    viewModel.onAuthSignedIn()
                                                },
                                                onAuthError = { msg ->
                                                    viewModel.setAuthBusy(false)
                                                    viewModel.setCloudError(msg)
                                                },
                                                onAuthCancelled = {
                                                    viewModel.setAuthBusy(false)
                                                }
                                            )
                                        },
                                        onSignOutGoogle = {
                                            viewModel.prepareForSignOut()
                                            signOutGoogleAccount(
                                                credentialManager = credentialManager.value,
                                                scope = scope,
                                                onComplete = { viewModel.onAuthSignedOut() }
                                            )
                                        },
                                        onRedeemLicense = viewModel::redeemSupporterLicense,
                                        onSaveDonateUrl = viewModel::saveDonateUrl,
                                        onUploadCloudBackup = viewModel::uploadCloudBackup,
                                        onRestoreCloudBackup = viewModel::restoreCloudBackup,
                                        onSaveWebDavConfig = viewModel::saveWebDavConfig,
                                        onTestWebDav = viewModel::testWebDavConnection,
                                        onUploadWebDav = viewModel::uploadWebDavBackup,
                                        onRestoreWebDav = viewModel::restoreWebDavBackup,
                                        onOpenSamplePreview = viewModel::openSampleTemplatePreview,
                                        onResetDefaults = viewModel::resetTemplateToDefaults,
                                        onSaveBusinessLogo = viewModel::saveBusinessLogoFromUri,
                                        onClearBusinessLogo = viewModel::clearBusinessLogo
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

        // Overlay Bottom Bar: used for floating linear, smile (always floating), and both floating & docked triangular docks
        // so the real page background & cards remain visible around the empty sides of the bar.
        if (isOverlayBottomBar && !isPreviewOpen) {
            FactorBottomDock(
                destinations = Destinations,
                activeTab = activeTab,
                cartCount = cartCount,
                usePersianDigits = template.usePersianDigits,
                floating = effectiveBottomBarFloating,
                style = bottomBarStyle,
                liquidGlassMagnifier = liquidGlassMagnifier,
                isPagerDragging = pagerState.isScrollInProgress && !isProgrammaticTriJump && !isDockScrubbing,
                indicatorPosition = {
                    (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                        .coerceIn(0f, (tabs.size - 1).toFloat())
                },
                onSelectTab = selectTabSnappy,
                onScrubStart = {
                    scrubTargetPos.floatValue = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                        .coerceIn(0f, (tabs.size - 1).toFloat())
                    isDockScrubbing = true
                },
                onScrubFraction = { pos ->
                    scrubTargetPos.floatValue = pos
                },
                onScrubEnd = magneticSnapToTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        AnimatedVisibility(
            visible = isPreviewOpen,
            enter = fadeIn(tween(95, easing = EaseOutSnappy)) +
                scaleIn(tween(95, easing = EaseOutSnappy), initialScale = 0.975f),
            exit = fadeOut(tween(65, easing = EaseOutSnappy)) +
                scaleOut(tween(65, easing = EaseOutSnappy), targetScale = 0.99f),
            modifier = Modifier.fillMaxSize()
        ) {
            val activeTarget = previewTarget ?: lastPreviewTarget
            if (activeTarget != null) {
                InvoicePreviewScreen(
                    target = activeTarget,
                    template = template,
                    backEnabled = isPreviewOpen,
                    onChangePaperSize = viewModel::updatePreviewPaperSize,
                    onChangeExportFormat = viewModel::updatePreviewExportFormat,
                    onToggleUsdDetails = viewModel::togglePreviewUsdDetails,
                    onSaveToHistory = viewModel::savePreviewTargetToHistory,
                    onClose = viewModel::closePreview
                )
            }
        }

        if (pendingExportTarget != null) {
            ExportFormatPickerSheet(
                invoiceNumber = pendingExportTarget!!.invoice.invoiceNumber,
                usePersianDigits = template.usePersianDigits,
                onSelectFormat = viewModel::confirmExportFormat,
                onDismiss = viewModel::dismissExportFormatPicker
            )
        }

        if (!splashDismissed && startupSplashAllowed) {
            CurrencyFlipSplash(
                onFinished = { splashDismissed = true }
            )
        }

        // Unclipped full-screen radial accent picker popup rendered above all content and dock
        com.example.ui.components.RadialAccentPopupOverlay(
            state = radialPopupState,
            savedAccentColor = savedAccentColor
        )

        // Unclipped full-screen radial font picker popup rendered above all content and dock
        com.example.ui.components.RadialFontPopupOverlay(
            state = radialFontPopupState,
            savedFont = savedAppFont
        )
    }
}

