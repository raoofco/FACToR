package com.example.ui

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.ui.components.EaseOutSnappy
import com.example.ui.components.MorphingIcon
import com.example.ui.components.skeuoHorizontalGroove
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InvoicePreviewScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.TemplateEditorScreen
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import kotlin.math.abs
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
fun FactorApp(viewModel: MainViewModel = viewModel()) {
    val p = AppTheme.palette
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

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

    val currentTabState by rememberUpdatedState(activeTab)
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val snackbarHostState = remember { SnackbarHostState() }
    val activeUndoState = remember { mutableStateOf<SnackbarEvent?>(null) }
    LaunchedEffect(Unit) {
        viewModel.snackbar.collect { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            activeUndoState.value = event
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.actionLabel,
                duration = if (event.isUndo) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                event.onAction?.invoke()
            }
        }
    }

    val totals = remember(draft, rateState.activeRateToman, template.roundingMode, template.defaultTaxPercent) {
        viewModel.computeDraftTotals(draft, rateState.activeRateToman, template)
    }
    val cartCount = remember(draft.items) { draft.items.sumOf { it.quantity } }

    // Instant, snappy tab selector: mutates active tab BEFORE emitting a subtle non-blocking tap cue
    val selectTabSnappy: (AppTab) -> Unit = remember(viewModel, haptic) {
        { tab ->
            if (tab != currentTabState) {
                viewModel.selectTab(tab)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        AuroraAmbientBackground()

        val useRail = maxWidth >= 600.dp

        AnimatedContent(
            targetState = previewTarget != null,
            transitionSpec = {
                (fadeIn(tween(190, easing = EaseOutSnappy)) +
                    scaleIn(tween(190, easing = EaseOutSnappy), initialScale = 0.965f)) togetherWith
                    (fadeOut(tween(140, easing = EaseOutSnappy)) + scaleOut(tween(140), targetScale = 0.985f))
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
                            val currentEvt = activeUndoState.value
                            val showUndoArrow = currentEvt?.isUndo == true && data.visuals.actionLabel != null
                            Snackbar(
                                containerColor = p.surfaceSolid,
                                contentColor = p.textPrimary,
                                shape = RoundedCornerShape(p.cardRadius),
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .border(1.dp, p.border, RoundedCornerShape(p.cardRadius)),
                                action = if (data.visuals.actionLabel != null) {
                                    {
                                        Row(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (showUndoArrow) p.primary else Color.Transparent)
                                                .clickable {
                                                    data.performAction()
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .testTag("snackbar_undo_button"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (showUndoArrow) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                                                    contentDescription = "برگرداندن",
                                                    tint = p.onPrimary,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            Text(
                                                text = data.visuals.actionLabel.orEmpty(),
                                                color = if (showUndoArrow) p.onPrimary else p.primary,
                                                fontWeight = FontWeight.ExtraBold,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                } else null
                            ) {
                                Text(
                                    text = data.visuals.message,
                                    color = p.textPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            ThemeAwareBottomDock(
                                activeTab = activeTab,
                                cartCount = cartCount,
                                usePersianDigits = template.usePersianDigits,
                                onSelectTab = selectTabSnappy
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

                        // Directional Safe-Zone horizontal swipe container between adjacent tabs (RTL aware)
                        val edgeSafePx = with(density) { 24.dp.toPx() }
                        val verticalLockPx = with(density) { 14.dp.toPx() }
                        val swipeTriggerPx = with(density) { 60.dp.toPx() }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("tab_swipe_container")
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(
                                            requireUnconsumed = false,
                                            pass = PointerEventPass.Initial
                                        )
                                        val startX = down.position.x
                                        val startY = down.position.y
                                        val containerWidth = size.width.toFloat()

                                        // Edge safe zone: never fight Android system back gestures
                                        if (startX < edgeSafePx || startX > containerWidth - edgeSafePx) {
                                            return@awaitEachGesture
                                        }

                                        var lockedVertical = false
                                        var triggered = false

                                        while (true) {
                                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                            if (!change.pressed) break

                                            val dx = change.position.x - startX
                                            val dy = change.position.y - startY
                                            val absDx = abs(dx)
                                            val absDy = abs(dy)

                                            if (lockedVertical || triggered) continue

                                            // Lock out horizontal tab switching if vertical scrolling starts first
                                            if (absDy > verticalLockPx && absDy > absDx * 0.85f) {
                                                lockedVertical = true
                                                continue
                                            }

                                            // Require clear horizontal dominance & minimum swipe distance
                                            if (absDx > swipeTriggerPx && absDx > absDy * 1.9f) {
                                                val tabs = AppTab.entries
                                                val idx = tabs.indexOf(currentTabState)
                                                // In RTL Persian layout: index 0 is rightmost, index 3 is leftmost.
                                                // Swiping finger LEFT (dx < 0) goes to next tab (idx + 1).
                                                // Swiping finger RIGHT (dx > 0) returns to previous tab (idx - 1).
                                                val targetIdx = if (dx < 0f) idx + 1 else idx - 1
                                                if (targetIdx in tabs.indices) {
                                                    selectTabSnappy(tabs[targetIdx])
                                                    triggered = true
                                                    change.consume()
                                                }
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.TopCenter
                        ) {
                            AnimatedContent(
                                targetState = activeTab,
                                transitionSpec = {
                                    val forward = targetState.ordinal >= initialState.ordinal
                                    val enterOffset: (Int) -> Int = { fullWidth ->
                                        if (forward) -fullWidth / 14 else fullWidth / 14
                                    }
                                    val exitOffset: (Int) -> Int = { fullWidth ->
                                        if (forward) fullWidth / 18 else -fullWidth / 18
                                    }
                                    (fadeIn(tween(155, easing = EaseOutSnappy)) +
                                        slideInHorizontally(tween(175, easing = EaseOutSnappy), enterOffset)) togetherWith
                                        (fadeOut(tween(110, easing = EaseOutSnappy)) +
                                            slideOutHorizontally(tween(125, easing = EaseOutSnappy), exitOffset))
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
                                        onOpenInvoices = { selectTabSnappy(AppTab.INVOICES) },
                                        onOpenServices = { selectTabSnappy(AppTab.SERVICES) }
                                    )

                                    AppTab.SERVICES -> ServicesScreen(
                                        services = services,
                                        rateState = rateState,
                                        template = template,
                                        serviceEstimator = viewModel.serviceEstimator,
                                        onSaveService = viewModel::saveService,
                                        onDeleteService = viewModel::deleteService,
                                        onRenameCategory = viewModel::renameCategory,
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
                                        githubRepoUrl = githubRepoUrl,
                                        updateState = updateState,
                                        cloudState = cloudState,
                                        onSelectTheme = viewModel::setAppThemeMode,
                                        onUpdateTemplate = viewModel::updateTemplate,
                                        onSetAutoFetch = viewModel::setAutoFetchOnStart,
                                        onSaveGithubRepoUrl = viewModel::saveGithubRepoUrl,
                                        onCheckForUpdate = viewModel::checkForGithubUpdate,
                                        onBuildBackupJson = viewModel::buildBackupJson,
                                        onImportBackupJson = viewModel::importBackupJson,
                                        onSignInGoogle = {
                                            viewModel.setAuthBusy(true)
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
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
                                                credentialManager = credentialManager,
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
 * Distinct bottom navigation bar with Ease-Out gliding indicator, morphing icons,
 * and instant snappy tab selection.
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

    val isFloating = p.mode != AppThemeMode.BINANCE && p.mode != AppThemeMode.RUST
    val outerPadH = when (p.mode) {
        AppThemeMode.SOFT_GLASS -> 16.dp
        AppThemeMode.FLUTTER, AppThemeMode.REACT -> 10.dp
        else -> 0.dp
    }
    val outerPadV = if (isFloating) 8.dp else 0.dp
    val dockShape = remember(p.dockRadius) { RoundedCornerShape(p.dockRadius) }
    val pillShape = remember(p.mode) {
        when (p.mode) {
            AppThemeMode.BINANCE, AppThemeMode.RUST -> RoundedCornerShape(10.dp)
            AppThemeMode.SOFT_GLASS, AppThemeMode.FLUTTER, AppThemeMode.REACT -> CircleShape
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
                .height(if (!isFloating) 60.dp else 64.dp)
                .let { base ->
                    if (isFloating) {
                        base
                            .clip(dockShape)
                            .let { d ->
                                if (p.isGlass) d.background(p.glassSurfaceBrush, dockShape)
                                else d.background(p.dockBackground, dockShape)
                            }
                            .border(
                                1.dp,
                                if (p.isGlass) p.cardBorderBrush else androidx.compose.ui.graphics.SolidColor(p.border),
                                dockShape
                            )
                            .padding(5.dp)
                    } else {
                        base.padding(horizontal = 4.dp, vertical = 4.dp)
                    }
                }
        ) {
            val itemWidth = maxWidth / Destinations.size
            val animatedIdx by animateFloatAsState(
                targetValue = activeIdx.toFloat(),
                animationSpec = tween(durationMillis = 190, easing = EaseOutSnappy),
                label = "dock_slide"
            )

            // Active gliding indicator (pure Ease-Out)
            if (!isFloating) {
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
                            if (p.isGlass) it.border(1.dp, Color.White.copy(alpha = 0.55f), pillShape)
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
                        targetValue = if (pressed) 0.92f else 1f,
                        animationSpec = spring(stiffness = 850f, dampingRatio = 0.7f),
                        label = "dock_item_scale"
                    )
                    val activeTint = if (p.mode == AppThemeMode.SOFT_GLASS) Color.White else p.primary
                    val tint by animateColorAsState(
                        targetValue = if (selected) activeTint else p.textSecondary,
                        animationSpec = tween(150, easing = EaseOutSnappy),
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
                                    MorphingIcon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                        tint = tint,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            } else {
                                MorphingIcon(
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
