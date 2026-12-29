package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.SubcomposeAsyncImage
import com.example.BuildConfig
import com.example.data.cloud.CloudAccountUiState
import com.example.data.model.AppAccentPreset
import com.example.data.model.AppFontFamily
import com.example.data.model.AppFontSizePreset
import com.example.data.model.AppThemeMode
import com.example.data.model.FontScalePreset
import com.example.data.model.HeaderStyle
import com.example.data.model.InvoiceAccentPalette
import com.example.data.model.InvoiceTemplate
import com.example.ui.components.RadialAccentOrbAnchor
import com.example.ui.components.RadialFontOrbAnchor
import com.example.data.model.PaperSize
import com.example.data.model.PdfTheme
import com.example.data.model.RateState
import com.example.data.model.RoundingMode
import com.example.data.model.businessPhones
import com.example.data.network.DeveloperAvatarCache
import com.example.data.network.UpdateCheckResult
import com.example.ui.components.CloudBackupSection
import com.example.ui.components.EaseOutSnappy
import com.example.ui.components.FactorOutlinedTextField
import com.example.ui.components.GithubBrandIcon
import com.example.ui.components.InstagramBrandIcon
import com.example.ui.components.OledCard
import com.example.ui.components.OledOutlinedButton
import com.example.ui.components.PhoneBrandIcon
import com.example.ui.components.SegmentedPillSelector
import com.example.ui.components.SkeuoSwitch
import com.example.ui.components.SmsBrandIcon
import com.example.ui.components.TelegramBrandIcon
import com.example.ui.components.WhatsappBrandIcon
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.components.skeuoRecessedWell
import com.example.ui.theme.AppTheme
import com.example.ui.theme.UbuntuFamily
import com.example.ui.theme.paletteForMode
import com.example.util.Formatters
import java.io.File

@Composable
fun TemplateEditorScreen(
    template: InvoiceTemplate,
    resetVersion: Int,
    appThemeMode: AppThemeMode,
    activeAccentColor: Color = Color(0xFFFCD535),
    onPreviewAccent: (AppAccentPreset?) -> Unit = {},
    onCommitAccent: (AppAccentPreset) -> Unit = {},
    rateState: RateState,
    githubRepoUrl: String,
    updateState: UpdateCheckResult,
    cloudState: CloudAccountUiState,
    onSelectTheme: (AppThemeMode) -> Unit,
    onUpdateTemplate: ((InvoiceTemplate) -> InvoiceTemplate) -> Unit,
    onSetAutoFetch: (Boolean) -> Unit,
    bottomBarStyle: com.example.data.local.BottomBarStyle = com.example.data.local.BottomBarStyle.SMILE,
    onSetBottomBarStyle: (com.example.data.local.BottomBarStyle) -> Unit = {},
    bottomBarFloating: Boolean = true,
    onSetBottomBarFloating: (Boolean) -> Unit = {},
    triangularBottomBar: Boolean = false,
    onSetTriangularBottomBar: (Boolean) -> Unit = {},
    liquidGlassMagnifier: Boolean = true,
    onSetLiquidGlassMagnifier: (Boolean) -> Unit = {},
    splashScreenEnabled: Boolean = true,
    onSetSplashScreenEnabled: (Boolean) -> Unit = {},
    activeAppFont: AppFontFamily = AppFontFamily.VAZIRMATN,
    onPreviewAppFont: (AppFontFamily?) -> Unit = {},
    onCommitAppFont: (AppFontFamily) -> Unit = {},
    appFontSizePreset: AppFontSizePreset = AppFontSizePreset.NORMAL,
    onSetAppFontSizePreset: (AppFontSizePreset) -> Unit = {},
    appFontBold: Boolean = false,
    onSetAppFontBold: (Boolean) -> Unit = {},
    onSaveGithubRepoUrl: (String) -> Unit,
    onCheckForUpdate: (String) -> Unit,
    onBuildBackupJson: () -> String,
    onImportBackupJson: (String) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onRedeemLicense: (String) -> Unit,
    onSaveDonateUrl: (String) -> Unit,
    onUploadCloudBackup: () -> Unit,
    onRestoreCloudBackup: () -> Unit,
    onSaveWebDavConfig: (String, String, String, Boolean) -> Unit,
    onTestWebDav: (String, String, String) -> Unit,
    onUploadWebDav: (String, String, String) -> Unit,
    onRestoreWebDav: (String, String, String) -> Unit,
    onOpenSamplePreview: () -> Unit,
    onResetDefaults: () -> Unit,
    onSaveBusinessLogo: (Uri) -> Unit = {},
    onClearBusinessLogo: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val useFa = template.usePersianDigits
    var showResetWarning by remember { mutableStateOf(false) }
    var repoDraft by remember(githubRepoUrl, resetVersion) { mutableStateOf(githubRepoUrl) }
    var backupStatus by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = onBuildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("خطا در باز کردن مسیر خروجی")
            }.onSuccess {
                backupStatus = "فایل پشتیبان با موفقیت ذخیره شد"
            }.onFailure {
                backupStatus = "ذخیره فایل پشتیبان ناموفق بود"
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: error("خطا در خواندن فایل")
            }.onSuccess { content ->
                onImportBackupJson(content)
                backupStatus = "عملیات بازیابی فایل پشتیبان انجام شد"
            }.onFailure {
                backupStatus = "خواندن فایل پشتیبان ناموفق بود"
            }
        }
    }
    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSaveBusinessLogo(uri)
        }
    }

    // Sync numeric text fields ONLY on initial load / explicit reset / invoice counter bump
    var defaultTaxText by remember(resetVersion) {
        mutableStateOf(if (template.defaultTaxPercent > 0.0) template.defaultTaxPercent.toString().removeSuffix(".0") else "")
    }
    var nextNumText by remember(resetVersion) {
        mutableStateOf(template.nextInvoiceNumber.toString())
    }
    var phoneRows by remember(resetVersion) {
        val parsed = template.businessPhones()
        mutableStateOf(if (parsed.isEmpty()) listOf("") else parsed)
    }

    val listState = rememberLazyListState()
    val density = LocalDensity.current

    // Plain non-state anchor array so layout/scroll measurements NEVER recompose TemplateEditorScreen:
    // [0] rootLeft, [1] rootTop, [2] rootWidth, [3] inlineLeftRel,
    // [4] inlineWidth, [5] inlineHeight, [6] inlineOffsetInCardY, [7] floatingImgOffsetInCardY
    val previewAnchor = remember { FloatArray(8) }
    val rootCoordsRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val liveCardCoordsRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val floatingCardCoordsRef = remember { arrayOfNulls<LayoutCoordinates>(1) }

    // Offscreen GraphicsLayers + cached ImageBitmap so the floating card only re-renders
    // when template settings or the active dollar rate actually change.
    val inlineGraphicsLayer = rememberGraphicsLayer()
    val floatingGraphicsLayer = rememberGraphicsLayer()
    var cachedPreviewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var cachedPreviewTemplate by remember { mutableStateOf<InvoiceTemplate?>(null) }
    var cachedPreviewRate by remember { mutableStateOf<Long?>(null) }
    var cachedIsFullRes by remember { mutableStateOf(false) }
    var inlineCaptureTick by remember { mutableIntStateOf(0) }
    var resumeCaptureEpoch by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Invalidate hardware-backed GraphicsLayer snapshot across app background/resume (Recents)
    // so the floating preview never displays a stale white or solid-color corrupted texture.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP || event == Lifecycle.Event.ON_RESUME) {
                cachedPreviewBitmap = null
                cachedPreviewTemplate = null
                cachedPreviewRate = null
                cachedIsFullRes = false
                resumeCaptureEpoch++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activeAspectRatio = if (template.defaultPaperSize == PaperSize.A4) 595f / 842f else 420f / 595f
    val floatingTargetWidthPx = with(density) { 142.dp.toPx() }
    val floatingInnerPadHPx = with(density) { 4.dp.toPx() }
    val floatingImageWidthPx = (floatingTargetWidthPx - floatingInnerPadHPx * 2f).coerceAtLeast(1f)
    val floatingPadTopPx = with(density) { 10.dp.toPx() }
    val floatingPadLeftPx = with(density) { 12.dp.toPx() } // RTL TopEnd == visual left
    val floatingTriggerLeadPx = with(density) { 64.dp.toPx() }
    val floatingCrossfadePx = with(density) { 14.dp.toPx() }
    val floatingDefaultImgTopInCardPx = with(density) { 20.dp.toPx() }
    val floatingElevationPx = with(density) { 12.dp.toPx() }
    val floatingShape = remember { RoundedCornerShape(14.dp) }
    val smoothedFloatingProgress = remember { mutableFloatStateOf(0f) }

    // Critically damped sub-pixel progress filter: eliminates 1px integer-offset jitter during very slow scroll
    LaunchedEffect(listState, floatingTriggerLeadPx) {
        snapshotFlow {
            val info = listState.layoutInfo
            val visible = info.visibleItemsInfo
            if (visible.isEmpty()) return@snapshotFlow 0f
            val firstIdx = listState.firstVisibleItemIndex
            val liveItem = visible.firstOrNull { it.key == "live_preview" }
            val inH = previewAnchor[5]
            val inlineOffsetInCard = previewAnchor[6]
            val travelDist = (inH * 0.65f).coerceAtLeast(190f)
            when {
                liveItem != null -> {
                    val inlineTopNow = liveItem.offset + info.beforeContentPadding + inlineOffsetInCard
                    ((floatingTriggerLeadPx - inlineTopNow) / travelDist).coerceIn(0f, 1f)
                }
                firstIdx >= 1 || visible.first().index >= 1 -> 1f
                else -> 0f
            }
        }.collect { target ->
            var current = smoothedFloatingProgress.floatValue
            if (kotlin.math.abs(target - current) < 0.002f) {
                smoothedFloatingProgress.floatValue = target
                return@collect
            }
            while (kotlin.math.abs(target - current) >= 0.0015f) {
                withFrameNanos { }
                current += (target - current) * 0.36f
                smoothedFloatingProgress.floatValue = current
            }
            smoothedFloatingProgress.floatValue = target
        }
    }

    val isFloatingInteractive by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val visible = info.visibleItemsInfo
            if (visible.isEmpty()) return@derivedStateOf false

            val firstIdx = listState.firstVisibleItemIndex
            val liveItem = visible.firstOrNull { it.key == "live_preview" }
            val behaviorItem = visible.firstOrNull { it.key == "app_behavior" }
            val vpH = info.viewportEndOffset.coerceAtLeast(1).toFloat()

            val enterAlpha = when {
                liveItem != null -> {
                    val inlineOffsetInCard = previewAnchor[6]
                    val inlineTopNow = liveItem.offset + info.beforeContentPadding + inlineOffsetInCard
                    val scrolledPast = floatingTriggerLeadPx - inlineTopNow
                    (scrolledPast / floatingCrossfadePx).coerceIn(0f, 1f)
                }
                firstIdx >= 1 || visible.first().index >= 1 -> 1f
                else -> 0f
            }

            val exitAlpha = when {
                behaviorItem != null -> {
                    val itemTop = (behaviorItem.offset + info.beforeContentPadding).toFloat()
                    val fadeStart = vpH * 0.85f
                    val fadeEnd = vpH * 0.50f
                    ((itemTop - fadeEnd) / (fadeStart - fadeEnd)).coerceIn(0f, 1f)
                }
                firstIdx >= 6 || visible.any { it.index >= 6 } -> 0f
                else -> 1f
            }

            (enterAlpha * exitAlpha) > 0.05f
        }
    }

    // Re-capture cached bitmap from the inline preview on settings/rate change or after resume.
    LaunchedEffect(template, rateState.activeRateToman, inlineCaptureTick, resumeCaptureEpoch) {
        withFrameNanos { }
        withFrameNanos { }
        withFrameNanos { }
        val inW = previewAnchor[4]
        val inH = previewAnchor[5]
        if (inW > 1f && inH > 1f && inlineGraphicsLayer.size.width > 0 && inlineGraphicsLayer.size.height > 0) {
            val bmp = runCatching { inlineGraphicsLayer.toImageBitmap() }.getOrNull()?.let(::sanitizePreviewBitmap)
            if (bmp != null) {
                cachedPreviewBitmap = bmp
                cachedPreviewTemplate = template
                cachedPreviewRate = rateState.activeRateToman
                cachedIsFullRes = true
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootCoordsRef[0] = coords
                val rootPos = coords.positionInRoot()
                previewAnchor[0] = rootPos.x
                previewAnchor[1] = rootPos.y
                previewAnchor[2] = coords.size.width.toFloat()
            }
    ) {
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val floatClearance = com.example.ui.LocalFloatingBottomClearance.current
        val extraBottom = if (floatClearance > 0.dp) floatClearance + navBarBottom else 0.dp

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp + extraBottom),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Title Row
            item(key = "title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "تنظیمات و قالب فاکتور",
                        style = MaterialTheme.typography.headlineMedium,
                        color = p.textPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "تمام تغییرات بلافاصله ذخیره می‌شوند",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.primary
                    )
                }
                TextButton(
                    onClick = { showResetWarning = true },
                    modifier = Modifier.testTag("reset_defaults_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = p.danger, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("پیش‌فرض", color = p.danger, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Visual 5-Theme Switcher Card (Binance / SoftGlass / Flutter / Rust / React)
        item(key = "theme") {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = p.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "تم ظاهری برنامه",
                        style = MaterialTheme.typography.titleSmall,
                        color = p.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                val rows = remember { AppThemeMode.entries.chunked(2) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowModes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowModes.forEach { mode ->
                                ThemePreviewCard(
                                    mode = mode,
                                    isSelected = appThemeMode == mode,
                                    unselectedBorder = p.border,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectTheme(mode)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowModes.size == 1) {
                                // Directly underneath the Rust theme card: draggable radial accent color popup orb
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    RadialAccentOrbAnchor(
                                        activeColor = activeAccentColor,
                                        onPreviewAccent = onPreviewAccent,
                                        onCommitAccent = onCommitAccent,
                                        modifier = Modifier.size(72.dp)
                                    )
                                    Text(
                                        text = "انتخاب رنگ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Mini A4/A5 Template Preview (moved ABOVE "اطلاعات فروشگاه شما")
        item(key = "live_preview") {
            OledCard(
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.onGloballyPositioned { cardCoords ->
                    liveCardCoordsRef[0] = cardCoords
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "پیش‌نمایش زنده (${template.defaultPaperSize.label})",
                        style = MaterialTheme.typography.titleSmall,
                        color = p.textPrimary
                    )
                    Surface(
                        onClick = onOpenSamplePreview,
                        shape = RoundedCornerShape(10.dp),
                        color = p.primary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = p.onPrimary, modifier = Modifier.size(15.dp))
                            Text(
                                "پیش‌نمایش واقعی",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .skeuoRecessedWell(cornerRadius = p.wellRadius)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LaunchedEffect(cachedIsFullRes) {
                        if (!cachedIsFullRes) {
                            inlineCaptureTick++
                        }
                    }
                    LiveMiniInvoicePreview(
                        template = template,
                        rateToman = rateState.activeRateToman,
                        modifier = Modifier
                            .fillMaxWidth(if (template.defaultPaperSize == PaperSize.A4) 0.88f else 0.72f)
                            .aspectRatio(activeAspectRatio)
                            .drawWithContent {
                                inlineGraphicsLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(inlineGraphicsLayer)
                            }
                            .onGloballyPositioned { coords ->
                                val prevW = previewAnchor[4]
                                val prevH = previewAnchor[5]
                                val newW = coords.size.width.toFloat()
                                val newH = coords.size.height.toFloat()
                                previewAnchor[4] = newW
                                previewAnchor[5] = newH

                                val rootCoords = rootCoordsRef[0]
                                if (rootCoords != null && rootCoords.isAttached && coords.isAttached) {
                                    previewAnchor[3] = rootCoords.localPositionOf(coords, Offset.Zero).x
                                } else {
                                    previewAnchor[3] = coords.positionInRoot().x - previewAnchor[0]
                                }

                                val cardCoords = liveCardCoordsRef[0]
                                if (cardCoords != null && cardCoords.isAttached && coords.isAttached) {
                                    val measuredY = cardCoords.localPositionOf(coords, Offset.Zero).y
                                    if (previewAnchor[6] <= 1f || kotlin.math.abs(measuredY - previewAnchor[6]) > 2.5f) {
                                        previewAnchor[6] = measuredY
                                    }
                                }

                                if (kotlin.math.abs(newW - prevW) > 1f || kotlin.math.abs(newH - prevH) > 1f) {
                                    inlineCaptureTick++
                                }
                            }
                    )
                }
            }
        }

        // Seller & Business Info ("اطلاعات فروشگاه شما") — grouped with Logo & 2x2 Contact Icons
        item(key = "business_info") {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Text("اطلاعات فروشگاه شما", style = MaterialTheme.typography.titleSmall, color = p.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Business Logo Picker & Toggle (zero-permission Android Photo Picker)
                    val logoFile = remember(template.businessLogoPath) {
                        template.businessLogoPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                    }
                    TemplateSwitchRow("نمایش لوگوی فروشگاه در فاکتور", template.showBusinessLogo) { v ->
                        onUpdateTemplate { it.copy(showBusinessLogo = v) }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .skeuoRecessedWell(cornerRadius = p.wellRadius)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.surfaceElevated)
                                .border(1.dp, if (logoFile != null) p.primary.copy(alpha = 0.6f) else p.border, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (logoFile != null) {
                                SubcomposeAsyncImage(
                                    model = logoFile,
                                    contentDescription = "لوگوی فروشگاه",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "لوگوی انتخاب نشده",
                                    tint = p.textTertiary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (logoFile != null) "لوگوی انتخاب‌شده آماده نمایش است" else "افزودن لوگو برای نمایش در سربرگ",
                                style = MaterialTheme.typography.labelMedium,
                                color = p.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (logoFile != null) "برای تغییر یا حذف از دکمه‌های روبه‌رو استفاده کنید" else "فرمت پیشنهادی: PNG یا JPG مربع",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                logoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = p.primary,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("pick_business_logo_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = p.onPrimary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (logoFile != null) "تغییر" else "انتخاب",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (logoFile != null) {
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onClearBusinessLogo()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = p.surfaceElevated,
                                border = BorderStroke(1.dp, p.danger.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("clear_business_logo_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف لوگو",
                                        tint = p.danger,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = p.border)

                    TemplateSwitchRow("نمایش نام فروشگاه / شرکت", template.showBusinessName) { v ->
                        onUpdateTemplate { it.copy(showBusinessName = v) }
                    }
                    AnimatedVisibility(visible = template.showBusinessName) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FactorOutlinedTextField(
                                value = template.businessName,
                                onValueChange = { v -> onUpdateTemplate { it.copy(businessName = v) } },
                                label = { Text("نام فروشگاه") },
                                singleLine = true,
                                shape = RoundedCornerShape(p.wellRadius),
                                colors = oledTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .testTag("tpl_business_name_input")
                            )
                            FactorOutlinedTextField(
                                value = template.businessSubtitle,
                                onValueChange = { v -> onUpdateTemplate { it.copy(businessSubtitle = v) } },
                                label = { Text("شعار یا توضیح") },
                                singleLine = true,
                                shape = RoundedCornerShape(p.wellRadius),
                                colors = oledTextFieldColors(),
                                modifier = Modifier.fillMaxWidth(0.7f)
                            )
                        }
                    }

                    HorizontalDivider(color = p.border)

                    TemplateSwitchRow("نمایش شماره تلفن فروشگاه", template.showBusinessPhone) { v ->
                        onUpdateTemplate { it.copy(showBusinessPhone = v) }
                    }
                    AnimatedVisibility(visible = template.showBusinessPhone) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            phoneRows.forEachIndexed { idx, phoneValue ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FactorOutlinedTextField(
                                        value = phoneValue,
                                        onValueChange = { v ->
                                            val updated = phoneRows.toMutableList().apply { this[idx] = v }
                                            phoneRows = updated
                                            val joined = updated.map { it.trim() }.filter { it.isNotBlank() }.joinToString("\n")
                                            onUpdateTemplate { it.copy(businessPhone = joined) }
                                        },
                                        label = {
                                            Text(
                                                if (phoneRows.size == 1) "شماره تلفن فروشگاه"
                                                else "شماره تماس ${Formatters.formatNumber(idx + 1, useFa)}"
                                            )
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        shape = RoundedCornerShape(p.wellRadius),
                                        colors = oledTextFieldColors(),
                                        forceLtr = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag(if (idx == 0) "tpl_business_phone_input" else "tpl_business_phone_input_$idx")
                                    )
                                    if (phoneRows.size > 1) {
                                        Surface(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                val updated = phoneRows.toMutableList().apply { removeAt(idx) }
                                                phoneRows = if (updated.isEmpty()) listOf("") else updated
                                                val joined = phoneRows.map { it.trim() }.filter { it.isNotBlank() }.joinToString("\n")
                                                onUpdateTemplate { it.copy(businessPhone = joined) }
                                            },
                                            shape = RoundedCornerShape(p.wellRadius),
                                            color = p.surfaceElevated,
                                            border = BorderStroke(1.dp, p.danger.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("remove_business_phone_$idx")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "حذف شماره تماس",
                                                    tint = p.danger,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (phoneRows.size < 6) {
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        phoneRows = phoneRows + ""
                                    },
                                    shape = RoundedCornerShape(p.wellRadius),
                                    color = p.accentContainer,
                                    border = BorderStroke(1.dp, p.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("add_business_phone_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "افزودن شماره تماس",
                                            tint = p.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "افزودن شماره تماس جدید",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = p.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "لوگوهای کنار شماره تماس",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.textSecondary
                            )
                            // 2-column × 2-row icon-only toggle grid (no text labels next to icons)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ContactIconOnlyTile(
                                        checked = template.showPhoneIcon,
                                        contentDescription = "تلفن",
                                        activeColor = Color(0xFF16A34A),
                                        onToggle = { onUpdateTemplate { it.copy(showPhoneIcon = !it.showPhoneIcon) } },
                                        testTag = "contact_toggle_phone",
                                        modifier = Modifier.weight(1f)
                                    ) { alpha -> PhoneBrandIcon(size = 28.dp, alpha = alpha) }
                                    ContactIconOnlyTile(
                                        checked = template.showSmsIcon,
                                        contentDescription = "پیامک",
                                        activeColor = Color(0xFF2563EB),
                                        onToggle = { onUpdateTemplate { it.copy(showSmsIcon = !it.showSmsIcon) } },
                                        testTag = "contact_toggle_sms",
                                        modifier = Modifier.weight(1f)
                                    ) { alpha -> SmsBrandIcon(size = 28.dp, alpha = alpha) }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ContactIconOnlyTile(
                                        checked = template.showWhatsappIcon,
                                        contentDescription = "واتساپ",
                                        activeColor = Color(0xFF25D366),
                                        onToggle = { onUpdateTemplate { it.copy(showWhatsappIcon = !it.showWhatsappIcon) } },
                                        testTag = "contact_toggle_whatsapp",
                                        modifier = Modifier.weight(1f)
                                    ) { alpha -> WhatsappBrandIcon(size = 28.dp, alpha = alpha) }
                                    ContactIconOnlyTile(
                                        checked = template.showTelegramIcon,
                                        contentDescription = "تلگرام",
                                        activeColor = Color(0xFF26A5E4),
                                        onToggle = { onUpdateTemplate { it.copy(showTelegramIcon = !it.showTelegramIcon) } },
                                        testTag = "contact_toggle_telegram",
                                        modifier = Modifier.weight(1f)
                                    ) { alpha -> TelegramBrandIcon(size = 28.dp, alpha = alpha) }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = p.border)

                    BrandIconToggleRow(
                        iconContent = { alpha -> InstagramBrandIcon(size = 26.dp, alpha = alpha) },
                        title = "نمایش پیج اینستاگرام و لوگو",
                        checked = template.showInstagram
                    ) { v -> onUpdateTemplate { it.copy(showInstagram = v) } }
                    AnimatedVisibility(visible = template.showInstagram) {
                        FactorOutlinedTextField(
                            value = template.instagramHandle,
                            onValueChange = { v -> onUpdateTemplate { it.copy(instagramHandle = v) } },
                            label = { Text("آیدی اینستاگرام") },
                            singleLine = true,
                            shape = RoundedCornerShape(p.wellRadius),
                            colors = oledTextFieldColors(),
                            forceLtr = true,
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .testTag("tpl_instagram_input")
                        )
                    }

                    HorizontalDivider(color = p.border)

                    FactorOutlinedTextField(
                        value = template.economicCode,
                        onValueChange = { v -> onUpdateTemplate { it.copy(economicCode = v) } },
                        label = { Text("کد اقتصادی") },
                        singleLine = true,
                        shape = RoundedCornerShape(p.wellRadius),
                        colors = oledTextFieldColors(),
                        forceLtr = true,
                        modifier = Modifier.fillMaxWidth(0.7f)
                    )
                    FactorOutlinedTextField(
                        value = template.businessAddress,
                        onValueChange = { v -> onUpdateTemplate { it.copy(businessAddress = v) } },
                        label = { Text("آدرس") },
                        singleLine = true,
                        shape = RoundedCornerShape(p.wellRadius),
                        colors = oledTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(0.7f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FactorOutlinedTextField(
                            value = template.invoicePrefix,
                            onValueChange = { v -> onUpdateTemplate { it.copy(invoicePrefix = v) } },
                            label = { Text("پیشوند شماره") },
                            singleLine = true,
                            shape = RoundedCornerShape(p.wellRadius),
                            colors = oledTextFieldColors(),
                            forceLtr = true,
                            modifier = Modifier.weight(1f)
                        )
                        FactorOutlinedTextField(
                            value = nextNumText,
                            onValueChange = { v ->
                                val clean = Formatters.sanitizeNumberInput(v)
                                nextNumText = clean
                                clean.toIntOrNull()?.takeIf { it > 0 }?.let { n ->
                                    onUpdateTemplate { it.copy(nextInvoiceNumber = n) }
                                }
                            },
                            label = { Text("شماره بعدی") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(p.wellRadius),
                            colors = oledTextFieldColors(),
                            forceLtr = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    FactorOutlinedTextField(
                        value = template.footerNote,
                        onValueChange = { v -> onUpdateTemplate { it.copy(footerNote = v) } },
                        label = { Text("پاورقی فاکتور") },
                        maxLines = 3,
                        shape = RoundedCornerShape(p.wellRadius),
                        colors = oledTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(0.7f)
                    )
                }
            }
        }

        // Visual & Paper Settings + Modern Paper-Textured Accent Swatches
        item(key = "pdf_appearance") {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Text("ظاهر و صفحه‌بندی فاکتور", style = MaterialTheme.typography.titleSmall, color = p.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                Text("اندازه پیش‌فرض کاغذ", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = PaperSize.entries,
                    selected = template.defaultPaperSize,
                    onSelect = { size -> onUpdateTemplate { it.copy(defaultPaperSize = size) } },
                    labelProvider = { "برگه ${it.label}" },
                    testTagPrefix = "tpl_paper"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("تم خروجی فاکتور", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = PdfTheme.entries,
                    selected = template.pdfTheme,
                    onSelect = { theme -> onUpdateTemplate { it.copy(pdfTheme = theme) } },
                    labelProvider = { it.label },
                    testTagPrefix = "tpl_theme"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("سبک سربرگ", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = HeaderStyle.entries,
                    selected = template.headerStyle,
                    onSelect = { hs -> onUpdateTemplate { it.copy(headerStyle = hs) } },
                    labelProvider = { it.label },
                    testTagPrefix = "tpl_header"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("اندازه فونت فاکتور", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = FontScalePreset.entries,
                    selected = template.fontScalePreset,
                    onSelect = { fp -> onUpdateTemplate { it.copy(fontScalePreset = fp) } },
                    labelProvider = { it.label },
                    testTagPrefix = "tpl_font"
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("رنگ تاکیدی فاکتور", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                val accentRows = remember { InvoiceAccentPalette.chunked(4) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    accentRows.forEachIndexed { rowIdx, rowOptions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowOptions.forEachIndexed { colIdx, option ->
                                val idx = rowIdx * 4 + colIdx
                                val isSelected = template.accentColorHex == option.hex
                                PaperTexturedAccentSwatch(
                                    baseColor = Color(option.hex),
                                    isSelected = isSelected,
                                    contentDescription = option.name,
                                    seedOffset = idx * 97 + 13,
                                    darkCheck = option.darkCheck,
                                    unselectedBorder = p.border,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onUpdateTemplate { it.copy(accentColorHex = option.hex) }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("accent_${option.hex}")
                                )
                            }
                            repeat(4 - rowOptions.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Invoice Display & Calculation Settings
        item(key = "invoice_calc") {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Text("اجزای فاکتور و محاسبات", style = MaterialTheme.typography.titleSmall, color = p.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "به‌صورت پیش‌فرض موارد دلاری در فاکتور مشتری مخفی هستند و می‌توانید در صفحه پیش‌نمایش هم موقتاً آن‌ها را روشن کنید.",
                    style = MaterialTheme.typography.labelSmall,
                    color = p.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                TemplateSwitchRow("نمایش قیمت دلاری در جدول (اختیاری)", template.showUsdPrices) { v ->
                    onUpdateTemplate { it.copy(showUsdPrices = v) }
                }
                HorizontalDivider(color = p.border)
                TemplateSwitchRow("نمایش نرخ دلارِ مبنا روی فاکتور (اختیاری)", template.showUsdRate) { v ->
                    onUpdateTemplate { it.copy(showUsdRate = v) }
                }
                HorizontalDivider(color = p.border)
                TemplateSwitchRow("نمایش ردیف تخفیف و مالیات", template.showDiscountAndTax) { v ->
                    onUpdateTemplate { it.copy(showDiscountAndTax = v) }
                }
                HorizontalDivider(color = p.border)
                TemplateSwitchRow("نمایش توضیحات زیر نام آیتم", template.showItemDescriptions) { v ->
                    onUpdateTemplate { it.copy(showItemDescriptions = v) }
                }
                HorizontalDivider(color = p.border)
                TemplateSwitchRow("نمایش کادر مهر و امضا", template.showSignatureBox) { v ->
                    onUpdateTemplate { it.copy(showSignatureBox = v) }
                }
                HorizontalDivider(color = p.border)
                TemplateSwitchRow("نمایش خطوط عمودی جدول", template.showTableBorders) { v ->
                    onUpdateTemplate { it.copy(showTableBorders = v) }
                }
                HorizontalDivider(color = p.border)
                TemplateSwitchRow("نمایش اعداد فارسی", template.usePersianDigits) { v ->
                    onUpdateTemplate { it.copy(usePersianDigits = v) }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("رند کردن مبالغ تومانی در کل برنامه", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = RoundingMode.entries,
                    selected = template.roundingMode,
                    onSelect = { rm -> onUpdateTemplate { it.copy(roundingMode = rm) } },
                    labelProvider = { it.label }
                )

                Spacer(modifier = Modifier.height(12.dp))
                FactorOutlinedTextField(
                    value = defaultTaxText,
                    onValueChange = { v ->
                        val clean = Formatters.sanitizeNumberInput(v, allowDecimal = true)
                        defaultTaxText = clean
                        onUpdateTemplate {
                            it.copy(defaultTaxPercent = (clean.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0))
                        }
                    },
                    label = { Text("مالیات پیش‌فرض ٪") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(p.wellRadius),
                    colors = oledTextFieldColors(),
                    forceLtr = true,
                    modifier = Modifier.fillMaxWidth(0.7f)
                )
            }
        }

        // App Behavior & Animations Card
        item(key = "app_behavior") {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Text("رفتار برنامه و انیمیشن‌ها", style = MaterialTheme.typography.titleSmall, color = p.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                TemplateSwitchRow("بروزرسانی خودکار قیمت دلار هنگام باز شدن", rateState.autoFetchOnStart) { v ->
                    onSetAutoFetch(v)
                }
                HorizontalDivider(color = p.border)
                TemplateSwitchRow("انیمیشن ورود", splashScreenEnabled) { v ->
                    onSetSplashScreenEnabled(v)
                }
                HorizontalDivider(color = p.border)
                Spacer(modifier = Modifier.height(10.dp))

                // App-wide Font Settings (independent from exported PDF invoice font)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "فونت کل برنامه",
                        style = MaterialTheme.typography.titleSmall,
                        color = p.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    RadialFontOrbAnchor(
                        activeFont = activeAppFont,
                        onPreviewFont = onPreviewAppFont,
                        onCommitFont = onCommitAppFont,
                        modifier = Modifier.size(72.dp)
                    )
                    Text(
                        text = "انتخاب فونت",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "فونت فعال: ${activeAppFont.label} (انگشت را از دایره بکشید)",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textTertiary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                TemplateSwitchRow("ضخامت Bold فونت برنامه", appFontBold) { v ->
                    onSetAppFontBold(v)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "اندازه فونت برنامه",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textPrimary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(p.wellRadius))
                        .background(p.well, RoundedCornerShape(p.wellRadius))
                        .border(1.dp, p.border, RoundedCornerShape(p.wellRadius))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppFontSizePreset.entries.forEach { preset ->
                        val isSelected = preset == appFontSizePreset
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape((p.wellRadius - 2.dp).coerceAtLeast(6.dp)))
                                .background(
                                    if (isSelected) p.primary else Color.Transparent,
                                    RoundedCornerShape((p.wellRadius - 2.dp).coerceAtLeast(6.dp))
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSetAppFontSizePreset(preset)
                                }
                                .testTag("app_font_size_${preset.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset.label,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSelected) p.onPrimary else p.textSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = p.border)
                Spacer(modifier = Modifier.height(8.dp))

                // 1) First: Select Bottom Bar Model (خطی | مثلثی | لبخند)
                Text(
                    text = "مدل نوار پایین",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textPrimary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedPillSelector(
                    options = com.example.data.local.BottomBarStyle.entries.toList(),
                    selected = bottomBarStyle,
                    onSelect = { style ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        // Single atomic DataStore write (avoids race that bounced Smile back to Linear)
                        onSetBottomBarStyle(style)
                    },
                    labelProvider = { it.label }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (bottomBarStyle) {
                        com.example.data.local.BottomBarStyle.LINEAR -> "چیدمان کلاسیک افقی در پایین صفحه"
                        com.example.data.local.BottomBarStyle.TRIANGULAR -> "فاکتور بالا • نرخ راست • تنظیمات چپ • آیتم‌ها پایین"
                        com.example.data.local.BottomBarStyle.SMILE -> "کپسول قوسی‌شکل پایین وسط برای دسترسی سریع‌تر شست"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = p.textTertiary
                )

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = p.border)
                Spacer(modifier = Modifier.height(8.dp))

                // 2) Second: Navigation Mode (شناور / ثابت) — Smile is floating-only
                val isSmileMode = bottomBarStyle == com.example.data.local.BottomBarStyle.SMILE
                Text(
                    text = "حالت ناوبری",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textPrimary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = if (isSmileMode) 0.58f else 1f }
                ) {
                    SegmentedPillSelector(
                        options = listOf(true, false),
                        selected = if (isSmileMode) true else bottomBarFloating,
                        onSelect = { floating ->
                            if (!isSmileMode) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSetBottomBarFloating(floating)
                            }
                        },
                        labelProvider = { if (it) "شناور (Floating)" else "ثابت (Docked)" }
                    )
                }
                if (isSmileMode) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "مدل «لبخند» فقط به‌صورت شناور فعال می‌شود",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.primary
                    )
                }
            }
        }

        item(key = "sample_preview_btn") {
            YellowPrimaryButton(
                text = "مشاهده خروجی واقعی (${template.defaultPaperSize.label})",
                onClick = onOpenSamplePreview,
                icon = {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Backup Export / Import Card
        item(key = "local_backup") {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Text(
                    text = "پشتیبان‌گیری و بازیابی (Import / Export)",
                    style = MaterialTheme.typography.titleSmall,
                    color = p.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "خروجی کامل JSON شامل تمام دسته‌بندی‌ها، آیتم‌ها، تم، قالب فاکتور و تنظیمات برنامه.",
                    style = MaterialTheme.typography.labelSmall,
                    color = p.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    YellowPrimaryButton(
                        text = "خروجی (Export)",
                        onClick = {
                            exportLauncher.launch("FACToR_backup.json")
                        },
                        icon = {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "export_backup_button"
                    )
                    OledOutlinedButton(
                        text = "ورودی (Import)",
                        onClick = {
                            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        icon = {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, tint = p.textPrimary, modifier = Modifier.size(18.dp))
                        },
                        borderColor = p.border,
                        contentColor = p.textPrimary,
                        modifier = Modifier.weight(1f),
                        testTag = "import_backup_button"
                    )
                }
                backupStatus?.let { status ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = status,
                        style = MaterialTheme.typography.labelSmall,
                        color = p.positive,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Online Account, Supporter License, Cloud Sync & WebDAV Hub
        item(key = "cloud_backup") {
            CloudBackupSection(
                cloudState = cloudState,
                usePersianDigits = useFa,
                onSignInGoogle = onSignInGoogle,
                onSignOutGoogle = onSignOutGoogle,
                onRedeemLicense = onRedeemLicense,
                onSaveDonateUrl = onSaveDonateUrl,
                onUploadCloudBackup = onUploadCloudBackup,
                onRestoreCloudBackup = onRestoreCloudBackup,
                onSaveWebDavConfig = onSaveWebDavConfig,
                onTestWebDav = onTestWebDav,
                onUploadWebDav = onUploadWebDav,
                onRestoreWebDav = onRestoreWebDav
            )
        }

        // Developer Credit & GitHub Update Check Card
        item(key = "developer_about") {
            OledCard(contentPadding = PaddingValues(14.dp)) {
                Text(
                    text = "سازنده و توسعه‌دهنده",
                    style = MaterialTheme.typography.titleSmall,
                    color = p.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Centered GitHub Avatar above developer username: raoofco
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .skeuoRecessedWell(cornerRadius = p.wellRadius)
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(p.accentContainer)
                            .border(2.dp, p.primary.copy(alpha = 0.75f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val avatarBitmap by produceState<android.graphics.Bitmap?>(initialValue = null, context) {
                            value = DeveloperAvatarCache.loadOnce(context)
                        }
                        val bmp = avatarBitmap
                        if (bmp != null) {
                            androidx.compose.foundation.Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "آواتار گیت‌هاب raoofco",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .testTag("developer_github_avatar")
                            )
                        } else {
                            Text(
                                text = "R",
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = UbuntuFamily),
                                color = p.primary,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.testTag("developer_github_avatar")
                            )
                        }
                    }
                    Text(
                        text = "raoofco",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = UbuntuFamily),
                        color = p.textPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "رئوف نصرتی",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "2027",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = UbuntuFamily),
                            color = p.textSecondary
                        )
                        Text(
                            text = "FACToR ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = UbuntuFamily),
                            color = p.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(p.accentContainer)
                                .border(0.8.dp, p.primary.copy(alpha = 0.4f), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Project GitHub link underneath
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(p.wellRadius))
                        .background(p.well)
                        .border(1.dp, p.border, RoundedCornerShape(p.wellRadius))
                        .clickable {
                            val target = repoDraft.trim().ifBlank { githubRepoUrl }
                            val safeUrl = if (target.startsWith("http")) target else "https://github.com/$target"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("github_repo_link"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GithubBrandIcon(size = 28.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "لینک گیت‌هاب پروژه",
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = repoDraft.ifBlank { githubRepoUrl },
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDirection = TextDirection.Ltr,
                                textAlign = TextAlign.Left
                            ),
                            color = p.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Icon(Icons.Rounded.OpenInNew, contentDescription = "باز کردن گیت‌هاب", tint = p.textSecondary, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Developer Instagram: hexxow
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(p.wellRadius))
                        .background(p.well)
                        .border(1.dp, p.border, RoundedCornerShape(p.wellRadius))
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/hexxow")))
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("developer_instagram_link"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InstagramBrandIcon(size = 28.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "اینستاگرام توسعه‌دهنده",
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "@hexxow",
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDirection = TextDirection.Ltr,
                                textAlign = TextAlign.Left
                            ),
                            color = p.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Icon(Icons.Rounded.OpenInNew, contentDescription = "باز کردن اینستاگرام", tint = p.textSecondary, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Update Check button (GitHub repository URL field intentionally hidden)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "نسخه فعلی: ${Formatters.formatDigits(BuildConfig.VERSION_NAME, useFa)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = { onCheckForUpdate(BuildConfig.VERSION_NAME) },
                        shape = RoundedCornerShape(10.dp),
                        color = p.primary,
                        enabled = updateState !is UpdateCheckResult.Checking,
                        modifier = Modifier.testTag("check_github_update_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (updateState is UpdateCheckResult.Checking) {
                                CircularProgressIndicator(
                                    color = p.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(14.dp)
                                )
                            } else {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = p.onPrimary, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = if (updateState is UpdateCheckResult.Checking) "در حال بررسی..." else "بررسی آپدیت از گیت‌هاب",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                when (updateState) {
                    is UpdateCheckResult.UpToDate -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "برنامه به‌روز است (نسخه ${updateState.currentVersion}).",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.positive,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    is UpdateCheckResult.UpdateAvailable -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.accentContainer)
                                .border(1.dp, p.primary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "نسخه جدید موجود است: ${updateState.latestVersion}",
                                style = MaterialTheme.typography.labelMedium,
                                color = p.primary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (updateState.releaseNotes.isNotBlank()) {
                                Text(
                                    text = updateState.releaseNotes,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.textSecondary,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val directApkUrl = updateState.apkDownloadUrl
                            if (!directApkUrl.isNullOrBlank()) {
                                YellowPrimaryButton(
                                    text = "دانلود مستقیم APK",
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(directApkUrl)))
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                TextButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(updateState.releaseUrl)))
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text("مشاهده صفحه Release در گیت‌هاب", style = MaterialTheme.typography.labelSmall, color = p.primary)
                                }
                            } else {
                                YellowPrimaryButton(
                                    text = "مشاهده و دانلود از گیت‌هاب",
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(updateState.releaseUrl)))
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    is UpdateCheckResult.Error -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = updateState.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = p.gold
                        )
                    }
                    else -> {}
                }
            }
        }

        item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
        }

        // Zero-recomposition GPU-layer Floating Live Mini Invoice Preview:
        // Permanently mounted floating invoice preview:
        // - Reads scroll state ONLY inside graphicsLayer (zero recomposition during scroll)
        // - Lifts off 1:1 from the real inline invoice preview position and size
        // - Renders cached ImageBitmap while scrolling; only refreshes when settings or rate change
        // - Smoothly fades out as "رفتار برنامه و انیمیشن‌ها" reaches the middle of the screen
        val isSnapshotFresh = cachedPreviewBitmap != null &&
            cachedPreviewTemplate == template &&
            cachedPreviewRate == rateState.activeRateToman

        // If the user edits settings while scrolled down (inline preview off-screen), capture from
        // the floating live render once and validate pixel variance before switching to cached bitmap.
        LaunchedEffect(isSnapshotFresh, template, rateState.activeRateToman, resumeCaptureEpoch) {
            if (!isSnapshotFresh) {
                withFrameNanos { }
                withFrameNanos { }
                withFrameNanos { }
                if (floatingGraphicsLayer.size.width > 0 && floatingGraphicsLayer.size.height > 0) {
                    val bmp = runCatching { floatingGraphicsLayer.toImageBitmap() }.getOrNull()?.let(::sanitizePreviewBitmap)
                    if (bmp != null) {
                        cachedPreviewBitmap = bmp
                        cachedPreviewTemplate = template
                        cachedPreviewRate = rateState.activeRateToman
                        cachedIsFullRes = false
                    }
                }
            }
        }

        // Non-blocking Box when hidden (ZERO pointer interception over Rust / Liquid Glass / Accent Orb!)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 12.dp)
                .width(142.dp)
                .onGloballyPositioned { coords ->
                    floatingCardCoordsRef[0] = coords
                }
                .graphicsLayer {
                    val info = listState.layoutInfo
                    val visible = info.visibleItemsInfo
                    if (visible.isEmpty()) {
                        alpha = 0f
                        shadowElevation = 0f
                        return@graphicsLayer
                    }

                    val firstIdx = listState.firstVisibleItemIndex
                    val liveItem = visible.firstOrNull { it.key == "live_preview" }
                    val behaviorItem = visible.firstOrNull { it.key == "app_behavior" }
                    val vpH = info.viewportEndOffset.coerceAtLeast(1).toFloat()

                    val rootW = previewAnchor[2]
                    val inW = previewAnchor[4]
                    val inH = previewAnchor[5]
                    val inlineOffsetInCard = previewAnchor[6]
                    val imgTopInCard = if (previewAnchor[7] > 1f) previewAnchor[7] else floatingDefaultImgTopInCardPx
                    val inLeft = if (inW > 1f && rootW > 1f) {
                        previewAnchor[3]
                    } else {
                        (rootW - inW) * 0.5f
                    }

                    val inlineTopNow = if (liveItem != null) {
                        liveItem.offset + info.beforeContentPadding + inlineOffsetInCard
                    } else {
                        -inH
                    }

                    val scrolledPast = floatingTriggerLeadPx - inlineTopNow
                    val enterAlpha = when {
                        liveItem != null -> (scrolledPast / floatingCrossfadePx).coerceIn(0f, 1f)
                        firstIdx >= 1 || visible.first().index >= 1 -> 1f
                        else -> 0f
                    }

                    val exitAlpha = when {
                        behaviorItem != null -> {
                            val itemTop = (behaviorItem.offset + info.beforeContentPadding).toFloat()
                            val fadeStart = vpH * 0.85f
                            val fadeEnd = vpH * 0.50f
                            ((itemTop - fadeEnd) / (fadeStart - fadeEnd)).coerceIn(0f, 1f)
                        }
                        firstIdx >= 6 || visible.any { it.index >= 6 } -> 0f
                        else -> 1f
                    }

                    val combinedAlpha = (enterAlpha * exitAlpha).coerceIn(0f, 1f)
                    // Use frame-damped sub-pixel progress to eliminate slow-scroll vertical jitter
                    val rawProgress = smoothedFloatingProgress.floatValue.coerceIn(0f, 1f)
                    val smooth = rawProgress * rawProgress * (3f - 2f * rawProgress)

                    val startScale = if (inW > 1f) {
                        (inW / floatingImageWidthPx).coerceIn(1f, 3.2f)
                    } else 1.4f
                    val scale = startScale + (1f - startScale) * smooth

                    // Fixed lift-off anchor at floatingTriggerLeadPx (no feedback oscillation against scroll offset)
                    val startCardLeft = inLeft - floatingInnerPadHPx * startScale
                    val startCardTop = (floatingTriggerLeadPx - imgTopInCard * startScale).coerceAtLeast(floatingPadTopPx)
                    val startTx = if (inW > 1f && rootW > 1f) (startCardLeft - floatingPadLeftPx) else 0f
                    val startTy = if (inW > 1f) (startCardTop - floatingPadTopPx) else 0f

                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = scale
                    scaleY = scale
                    translationX = startTx * (1f - smooth)
                    translationY = startTy * (1f - smooth)
                    alpha = combinedAlpha
                    shape = floatingShape
                    shadowElevation = floatingElevationPx * combinedAlpha * (0.25f + 0.75f * smooth)
                    clip = true
                }
                .background(p.surfaceSolid.copy(alpha = 0.96f), floatingShape)
                .border(1.2.dp, p.primary.copy(alpha = 0.65f), floatingShape)
                .then(
                    if (isFloatingInteractive) Modifier.clickable(onClick = onOpenSamplePreview)
                    else Modifier
                )
                .testTag("floating_live_invoice_preview")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(p.positive)
                        )
                        Text(
                            text = "زنده",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = p.primary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = template.defaultPaperSize.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = p.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(activeAspectRatio)
                        .onGloballyPositioned { imgCoords ->
                            val cardCoords = floatingCardCoordsRef[0]
                            if (cardCoords != null && cardCoords.isAttached && imgCoords.isAttached) {
                                val measuredY = cardCoords.localPositionOf(imgCoords, Offset.Zero).y
                                if (previewAnchor[7] <= 1f || kotlin.math.abs(measuredY - previewAnchor[7]) > 2.5f) {
                                    previewAnchor[7] = measuredY
                                }
                            }
                        }
                ) {
                    val snap = cachedPreviewBitmap
                    if (isSnapshotFresh && snap != null) {
                        Image(
                            bitmap = snap,
                            contentDescription = "پیش‌نمایش زنده فاکتور",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LiveMiniInvoicePreview(
                            template = template,
                            rateToman = rateState.activeRateToman,
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    floatingGraphicsLayer.record {
                                        this@drawWithContent.drawContent()
                                    }
                                    drawLayer(floatingGraphicsLayer)
                                }
                        )
                    }
                }
            }
        }
    }

    if (showResetWarning) {
        AlertDialog(
            onDismissRequest = { showResetWarning = false },
            containerColor = p.surfaceSolid,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = p.danger,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "هشدار بازگشت به پیش‌فرض",
                    color = p.textPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = "با تایید این گزینه، تمام تنظیمات برنامه، تم ظاهری، قالب فاکتور و لیست آیتم‌ها به حالت اولیه کارخانه برمی‌گردند. مطمئن هستید؟",
                    color = p.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showResetWarning = false
                        onResetDefaults()
                    },
                    modifier = Modifier.testTag("confirm_reset_defaults_button")
                ) {
                    Text("بله، برگردون به اول", color = p.danger, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetWarning = false }) {
                    Text("انصراف", color = p.textPrimary)
                }
            }
        )
    }
}

@Composable
private fun TemplateSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = p.textPrimary,
            modifier = Modifier.weight(1f)
        )
        SkeuoSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun ContactIconOnlyTile(
    checked: Boolean,
    contentDescription: String,
    activeColor: Color,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    iconContent: @Composable (alpha: Float) -> Unit
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    val semanticsLabel = contentDescription
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggle()
        },
        shape = RoundedCornerShape(p.wellRadius),
        color = if (checked) activeColor.copy(alpha = 0.14f) else p.well,
        border = BorderStroke(
            width = if (checked) 1.5.dp else 1.dp,
            color = if (checked) activeColor.copy(alpha = 0.85f) else p.border
        ),
        modifier = modifier
            .height(52.dp)
            .semantics { this.contentDescription = semanticsLabel }
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            iconContent(if (checked) 1f else 0.30f)
        }
    }
}

@Composable
private fun PaperTexturedAccentSwatch(
    baseColor: Color,
    isSelected: Boolean,
    contentDescription: String,
    seedOffset: Int,
    darkCheck: Boolean,
    unselectedBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(14.dp) }
    val lightTint = remember(baseColor) {
        Color(
            red = (baseColor.red * 1.18f + 0.06f).coerceAtMost(1f),
            green = (baseColor.green * 1.18f + 0.06f).coerceAtMost(1f),
            blue = (baseColor.blue * 1.18f + 0.06f).coerceAtMost(1f),
            alpha = 1f
        )
    }
    val darkTint = remember(baseColor) {
        Color(
            red = (baseColor.red * 0.76f).coerceAtLeast(0f),
            green = (baseColor.green * 0.76f).coerceAtLeast(0f),
            blue = (baseColor.blue * 0.76f).coerceAtLeast(0f),
            alpha = 1f
        )
    }

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) Color.White else unselectedBorder,
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(lightTint, baseColor, darkTint),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
            )
            // Subtle laid paper fiber lines
            val step = 5.dp.toPx()
            var y = step
            while (y < size.height) {
                drawLine(
                    color = Color.White.copy(alpha = 0.07f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 0.8f
                )
                y += step
            }
            // Deterministic fine paper grain speckles
            var seed = seedOffset.toLong() * 1103515245L + 12345L
            repeat(42) {
                seed = seed * 6364136223846793005L + 1442695040888963407L
                val fx = (((seed ushr 33).toInt() and 0x7FFF) / 32767f) * size.width
                seed = seed * 6364136223846793005L + 1442695040888963407L
                val fy = (((seed ushr 33).toInt() and 0x7FFF) / 32767f) * size.height
                val isLight = (it % 2 == 0)
                drawCircle(
                    color = if (isLight) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.12f),
                    radius = 0.85.dp.toPx(),
                    center = Offset(fx, fy)
                )
            }
            // Crisp top paper edge highlight
            drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(0f, 1f),
                end = Offset(size.width, 1f),
                strokeWidth = 1.5f
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = contentDescription,
                tint = if (darkCheck) Color.Black else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun BrandIconToggleRow(
    iconContent: @Composable (alpha: Float) -> Unit,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val p = AppTheme.palette
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        iconContent(if (checked) 1f else 0.4f)
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = p.textPrimary,
            modifier = Modifier.weight(1f)
        )
        SkeuoSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun LiveMiniInvoicePreview(
    template: InvoiceTemplate,
    rateToman: Long,
    modifier: Modifier = Modifier
) {
    val isDark = template.pdfTheme == PdfTheme.OLED_DARK
    val bg = if (isDark) Color(0xFF000000) else Color.White
    val cardBg = if (isDark) Color(0xFF131317) else Color(0xFFF6F6F9)
    val ink = if (isDark) Color.White else Color(0xFF111114)
    val muted = if (isDark) Color(0xFFA0A0AA) else Color(0xFF666672)
    val border = if (isDark) Color(0xFF2B2B32) else Color(0xFFDCDCE2)
    val rawAccent = Color(template.accentColorHex)
    val pdfYellow = Color(0xFFFCD535)
    val accent = if (isDark && template.accentColorHex == 0xFF18181BL) pdfYellow else rawAccent
    val onAccent = if (accent.luminance() > 0.45f) Color.Black else Color.White
    val useFa = template.usePersianDigits
    val sampleToman = Formatters.convertUsdToToman(35.0, rateToman, template.roundingMode)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
    ) {
        if (template.headerStyle == HeaderStyle.MODERN) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(accent)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val phoneList = template.businessPhones()
            val hasContactIcons = template.showBusinessPhone && phoneList.isNotEmpty()
            val hasInsta = template.showInstagram && template.instagramHandle.isNotBlank()
            val invNumStr = Formatters.formatDigits("${template.invoicePrefix}${template.nextInvoiceNumber}", useFa)
            val invDateStr = Formatters.formatDigits("1405/10/03", useFa)
            val isVeryDarkAccent = template.accentColorHex == 0xFF18181BL
            val lightTintBg = if (isVeryDarkAccent) Color(0xFFF2F3F6) else lerp(Color.White, accent, 0.08f)

            val leftContactsBlock: @Composable () -> Unit = {
                if (hasContactIcons || hasInsta || template.economicCode.isNotBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            if (hasContactIcons) {
                                phoneList.take(2).forEachIndexed { idx, ph ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        if (idx == 0) {
                                            if (template.showPhoneIcon) MiniContactDot(Color(0xFF16A34A))
                                            if (template.showSmsIcon) MiniContactDot(Color(0xFF2563EB))
                                            if (template.showWhatsappIcon) MiniContactDot(Color(0xFF25D366))
                                            if (template.showTelegramIcon) MiniContactDot(Color(0xFF26A5E4))
                                        }
                                        Text(
                                            text = Formatters.formatDigits(ph, useFa),
                                            color = muted,
                                            fontSize = 5.sp,
                                            style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (hasInsta) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    MiniContactDot(Color(0xFFE1306C))
                                    val handle = template.instagramHandle.trim().let { if (it.startsWith("@")) it else "@$it" }
                                    Text(
                                        text = handle,
                                        color = muted,
                                        fontSize = 5.sp,
                                        style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (template.economicCode.isNotBlank()) {
                                Text(
                                    text = Formatters.formatDigits(template.economicCode, useFa),
                                    color = muted,
                                    fontSize = 4.6.sp,
                                    style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            val rightIdentityBlock: @Composable (titleSize: Float, weight: FontWeight) -> Unit = { titleSize, weight ->
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        if (template.showBusinessName && template.businessName.isNotBlank()) {
                            Text(
                                text = template.businessName,
                                color = ink,
                                fontSize = titleSize.sp,
                                fontWeight = weight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = "فاکتور فروش",
                                color = ink,
                                fontSize = titleSize.sp,
                                fontWeight = weight,
                                maxLines = 1
                            )
                        }
                        if (template.businessSubtitle.isNotBlank()) {
                            Text(
                                text = template.businessSubtitle,
                                color = muted,
                                fontSize = 5.8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (template.businessAddress.isNotBlank()) {
                            Text(
                                text = template.businessAddress,
                                color = muted.copy(alpha = 0.85f),
                                fontSize = 4.8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Always LTR outer row: LEFT = invoice metadata & contacts (LTR), RIGHT = Persian store identity (RTL)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                when (template.headerStyle) {
                    HeaderStyle.MODERN -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(0.42f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isDark) accent else lightTintBg)
                                        .let {
                                            if (isDark) it
                                            else it.border(0.6.dp, lerp(border, accent, 0.35f), RoundedCornerShape(4.dp))
                                        }
                                ) {
                                    if (!isDark) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.5.dp)
                                                .height(24.dp)
                                                .background(accent)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        Text(
                                            text = "فاکتور فروش",
                                            color = if (isDark) onAccent.copy(alpha = 0.85f) else muted,
                                            fontSize = 4.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = invNumStr,
                                            color = if (isDark) onAccent else ink,
                                            fontSize = 6.2.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = invDateStr,
                                            color = if (isDark) onAccent.copy(alpha = 0.82f) else muted,
                                            fontSize = 4.6.sp
                                        )
                                    }
                                }
                                leftContactsBlock()
                            }
                            Box(modifier = Modifier.weight(0.58f)) {
                                rightIdentityBlock(10f, FontWeight.ExtraBold)
                            }
                        }
                    }

                    HeaderStyle.CLASSIC -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.7.dp, border, RoundedCornerShape(4.dp))
                                .padding(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(0.42f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(0.8.dp, accent, RoundedCornerShape(3.5.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.5.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text("فاکتور فروش", color = muted, fontSize = 4.4.sp, fontWeight = FontWeight.Bold)
                                    Text(invNumStr, color = ink, fontSize = 5.8.sp, fontWeight = FontWeight.Bold)
                                    Text(invDateStr, color = muted, fontSize = 4.5.sp)
                                }
                                leftContactsBlock()
                            }
                            Box(
                                modifier = Modifier
                                    .width(0.6.dp)
                                    .height(38.dp)
                                    .background(border)
                            )
                            Box(modifier = Modifier.weight(0.58f)) {
                                rightIdentityBlock(9.2f, FontWeight.Bold)
                            }
                        }
                    }

                    HeaderStyle.MINIMAL -> {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(0.42f),
                                    verticalArrangement = Arrangement.spacedBy(1.5.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(invNumStr, color = ink, fontSize = 6.5.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(invDateStr, color = muted, fontSize = 4.8.sp)
                                    Spacer(modifier = Modifier.height(1.dp))
                                    leftContactsBlock()
                                }
                                Box(modifier = Modifier.weight(0.58f)) {
                                    rightIdentityBlock(10.2f, FontWeight.ExtraBold)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.4.dp)
                                    .background(accent)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(5.dp))
                    .background(cardBg)
                    .border(0.6.dp, border, RoundedCornerShape(5.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("مشتری: شرکت نمونه", color = ink, fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold)
                if (template.showUsdRate) {
                    Text(
                        "دلار: ${Formatters.formatToman(rateToman, useFa)}",
                        color = accent,
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val thBg = if (isDark) Color(0xFF1F1A00) else lightTintBg
            val thText = if (isDark) pdfYellow else Color(0xFF111827)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(thBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("شرح آیتم", color = thText, fontSize = 6.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                    if (template.showUsdPrices) {
                        Text("دلاری", color = thText, fontSize = 6.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                    }
                    Text("جمع کل", color = thText, fontSize = 6.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                }
                if (!isDark) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.2.dp)
                            .background(accent)
                    )
                }
            }

            listOf("نصب نئون سفارشی" to 35.0, "میکس و مسترینگ" to 65.0).forEach { (title, usd) ->
                val t = Formatters.convertUsdToToman(usd, rateToman, template.roundingMode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { if (template.showTableBorders) it.border(0.5.dp, border) else it }
                        .padding(horizontal = 5.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text(title, color = ink, fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        if (template.showItemDescriptions) {
                            Text("توضیحات نمونه", color = muted, fontSize = 5.sp, maxLines = 1)
                        }
                    }
                    if (template.showUsdPrices) {
                        Text(Formatters.formatUsd(usd, useFa), color = muted, fontSize = 6.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                    }
                    Text(Formatters.formatToman(t, useFa), color = ink, fontSize = 6.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .clip(RoundedCornerShape(5.dp))
                    .background(accent)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .align(Alignment.End),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (template.showDiscountAndTax) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = Formatters.formatToman(sampleToman * 2 + 50_000L, useFa),
                            color = onAccent.copy(alpha = 0.72f),
                            fontSize = 5.sp,
                            textDecoration = TextDecoration.LineThrough
                        )
                        Text(
                            text = "10% OFF",
                            color = Color.White,
                            fontSize = 4.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFFDC2626))
                                .padding(horizontal = 3.dp, vertical = 0.5.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("قابل پرداخت:", color = onAccent, fontSize = 6.5.sp, fontWeight = FontWeight.Bold)
                    Text(Formatters.formatToman(sampleToman * 2, useFa, true), color = onAccent, fontSize = 6.5.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            if (template.footerNote.isNotBlank()) {
                Text(
                    text = template.footerNote,
                    color = muted,
                    fontSize = 5.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (template.showSignatureBox) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(2) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(18.dp)
                                .border(0.6.dp, border, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Text(
                                text = if (idx == 0) "مهر فروشنده" else "امضای خریدار",
                                color = muted,
                                fontSize = 5.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniContactDot(color: Color) {
    Box(
        modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun ThemePreviewCard(
    mode: AppThemeMode,
    isSelected: Boolean,
    unselectedBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preview = paletteForMode(mode)
    val cardShape = remember(preview.cardRadius) {
        RoundedCornerShape(if (preview.cardRadius > 18.dp) 18.dp else preview.cardRadius)
    }
    Column(
        modifier = modifier
            .clip(cardShape)
            .let { base ->
                if (preview.isGlass) {
                    base.background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF283A60), Color(0xFF372C5C), Color(0xFF1D384B))
                        ),
                        cardShape
                    )
                } else {
                    base.background(preview.surfaceSolid, cardShape)
                }
            }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) preview.primary else unselectedBorder,
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(11.dp)
            .testTag("theme_option_${mode.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        if (preview.mode == AppThemeMode.SOFT_GLASS || preview.mode == AppThemeMode.FLUTTER) {
                            preview.primaryBrush
                        } else {
                            Brush.linearGradient(listOf(preview.primary, preview.primary))
                        }
                    )
            )
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(preview.positive)
            )
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(if (preview.isGlass) preview.secondary else preview.danger)
            )
            Spacer(modifier = Modifier.weight(1f))
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(preview.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "فعال",
                        tint = preview.onPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        // Tiny frosted/card strip preview inside each swatch card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(if (preview.isGlass) Color(0x4DFFFFFF) else preview.surfaceElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(preview.primaryBrush)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelLarge,
                color = preview.textPrimary,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = preview.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Ensures captured GraphicsLayer snapshots are valid, non-uniform software bitmaps.
 * Rejects blank white/black/transparent frames produced when the GPU RenderNode context
 * is transiently invalidated after returning from Recent Apps.
 */
private fun sanitizePreviewBitmap(raw: ImageBitmap): ImageBitmap? {
    if (raw.width < 8 || raw.height < 8) return null
    return runCatching {
        val rawBmp = raw.asAndroidBitmap()
        val safe = if (rawBmp.config == android.graphics.Bitmap.Config.HARDWARE) {
            rawBmp.copy(android.graphics.Bitmap.Config.ARGB_8888, false) ?: return null
        } else {
            rawBmp
        }
        val w = safe.width
        val h = safe.height
        val xs = intArrayOf(w / 6, w / 2, (w * 5) / 6)
        val ys = intArrayOf(h / 6, h / 2, (h * 5) / 6)
        var firstColor: Int? = null
        var hasVisiblePixel = false
        var hasVariance = false
        for (x in xs) {
            for (y in ys) {
                val c = safe.getPixel(x.coerceIn(0, w - 1), y.coerceIn(0, h - 1))
                val a = android.graphics.Color.alpha(c)
                if (a > 12) hasVisiblePixel = true
                if (firstColor == null) {
                    firstColor = c
                } else if (c != firstColor) {
                    hasVariance = true
                }
            }
        }
        if (hasVisiblePixel && hasVariance) safe.asImageBitmap() else null
    }.getOrNull()
}


