package com.example.ui.screens

import android.graphics.Bitmap
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.model.InvoiceTemplate
import com.example.data.model.PaperSize
import com.example.data.model.PaperTexture
import com.example.pdf.EncodedImageResult
import com.example.pdf.InvoiceExportHelper
import com.example.pdf.InvoicePdfGenerator
import com.example.ui.ExportFormat
import com.example.ui.PreviewTarget
import com.example.ui.components.EaseOutSnappy
import com.example.ui.components.OledOutlinedButton
import com.example.ui.components.SegmentedPillSelector
import com.example.ui.components.SkeuoSquareActionKey
import com.example.ui.components.SkeuoSwitch
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.components.skeuoHorizontalGroove
import com.example.ui.components.skeuoRecessedWell
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

private const val DEFAULT_IMAGE_QUALITY_SLIDER = 0.96f

@Composable
fun InvoicePreviewScreen(
    target: PreviewTarget,
    template: InvoiceTemplate,
    backEnabled: Boolean = true,
    onChangePaperSize: (PaperSize) -> Unit,
    onChangeExportFormat: (ExportFormat) -> Unit,
    onToggleUsdDetails: (Boolean) -> Unit,
    onSaveToHistory: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(enabled = backEnabled) { onClose() }

    val p = AppTheme.palette
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val useFa = template.usePersianDigits
    val defaultShowUsd = template.showUsdPrices || template.showUsdRate
    val showUsd = target.showUsdOverride ?: defaultShowUsd
    val effectiveTemplate = remember(template, showUsd) {
        template.copy(showUsdPrices = showUsd, showUsdRate = showUsd)
    }

    var pdfFile by remember { mutableStateOf<File?>(null) }
    var pageBitmaps by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var stitchedSource by remember { mutableStateOf<Bitmap?>(null) }
    var encodedImage by remember { mutableStateOf<EncodedImageResult?>(null) }
    var isRendering by remember { mutableStateOf(true) }
    var isSavingImage by remember { mutableStateOf(false) }
    var renderError by remember { mutableStateOf<String?>(null) }
    var selectedPaperTexture by remember { mutableStateOf(PaperTexture.NONE) }

    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    val legacySaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/jpeg")
    ) { destUri ->
        val src = encodedImage?.file ?: return@rememberLauncherForActivityResult
        if (destUri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isSavingImage = true
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(destUri)?.use { out ->
                        FileInputStream(src).use { input -> input.copyTo(out) }
                    } ?: error("خطا در نوشتن فایل")
                }.isSuccess
            }
            isSavingImage = false
            Toast.makeText(
                context,
                if (ok) "تصویر فاکتور با موفقیت ذخیره شد" else "ذخیره تصویر ناموفق بود",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(target.invoice, target.items, target.paperSize, effectiveTemplate) {
        isRendering = true
        renderError = null
        zoomScale = 1f
        panX = 0f
        panY = 0f
        try {
            val baseWidth = if (target.paperSize == PaperSize.A5) 1240 else 1440
            val (file, bitmaps, stitched) = withContext(Dispatchers.IO) {
                val f = InvoicePdfGenerator.generatePdfFile(
                    context = context,
                    invoice = target.invoice,
                    items = target.items,
                    template = effectiveTemplate,
                    paperSize = target.paperSize
                )
                val pages = InvoiceExportHelper.renderPdfPagesToBitmaps(f, targetWidthPx = baseWidth)
                val combined = InvoiceExportHelper.stitchPagesToSingleBitmap(pages, maxWidthPx = baseWidth)
                Triple(f, pages, combined)
            }
            pdfFile = file
            pageBitmaps = bitmaps
            stitchedSource = stitched
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            renderError = "خطا در تولید پیش‌نمایش فاکتور: ${e.message}"
        } finally {
            isRendering = false
        }
    }

    LaunchedEffect(stitchedSource, target.exportFormat, target.invoice.invoiceNumber, target.paperSize, selectedPaperTexture) {
        val source = stitchedSource ?: return@LaunchedEffect
        if (target.exportFormat != ExportFormat.IMAGE) return@LaunchedEffect
        try {
            val result = withContext(Dispatchers.Default) {
                InvoiceExportHelper.encodeJpegPreview(
                    context = context,
                    sourceBitmap = source,
                    invoiceNumber = target.invoice.invoiceNumber,
                    sliderValue = DEFAULT_IMAGE_QUALITY_SLIDER,
                    paperSize = target.paperSize,
                    paperTexture = selectedPaperTexture
                )
            }
            encodedImage = result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            renderError = "خطا در ساخت تصویر فاکتور: ${e.message}"
        }
    }

    // Release UI bitmap references safely on dispose without manual recycle(),
    // preventing HWUI/RenderThread "recycled bitmap" freezes during exit transitions.
    DisposableEffect(Unit) {
        onDispose {
            pageBitmaps = emptyList()
            stitchedSource = null
            encodedImage = null
        }
    }

    val isImageMode = target.exportFormat == ExportFormat.IMAGE

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = p.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
        // Top toolbar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.dockBackground)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeuoSquareActionKey(
                        onClick = onClose,
                        contentDescription = "بازگشت",
                        isPrimaryYellow = false,
                        sizeDp = 34.dp,
                        testTag = "close_preview_button"
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "بازگشت",
                            tint = p.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                target.isSample -> "پیش‌نمایش قالب نمونه"
                                isImageMode -> "پیش‌نمایش تصویر JPG"
                                else -> "پیش‌نمایش فایل PDF"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = p.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "شماره ${Formatters.formatDigits(target.invoice.invoiceNumber, useFa)}  •  ${target.paperSize.widthMm}×${target.paperSize.heightMm}mm",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.primary
                        )
                    }
                    if (target.isDraft && !target.isSample) {
                        Surface(
                            onClick = onSaveToHistory,
                            shape = RoundedCornerShape(p.wellRadius),
                            color = p.accentContainer,
                            border = BorderStroke(1.dp, p.primary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = p.primary, modifier = Modifier.size(16.dp))
                                Text("ذخیره", style = MaterialTheme.typography.labelSmall, color = p.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SegmentedPillSelector(
                        options = ExportFormat.entries,
                        selected = target.exportFormat,
                        onSelect = { fmt ->
                            if (fmt != target.exportFormat) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                zoomScale = 1f
                                panX = 0f
                                panY = 0f
                                onChangeExportFormat(fmt)
                            }
                        },
                        labelProvider = { it.label },
                        modifier = Modifier.weight(1.05f),
                        testTagPrefix = "preview_export_format"
                    )
                    SegmentedPillSelector(
                        options = PaperSize.entries,
                        selected = target.paperSize,
                        onSelect = onChangePaperSize,
                        labelProvider = { it.label },
                        modifier = Modifier.weight(0.75f),
                        testTagPrefix = "preview_paper_size"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .skeuoRecessedWell(cornerRadius = p.wellRadius)
                        .clip(RoundedCornerShape(p.wellRadius))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleUsdDetails(!showUsd)
                        }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("preview_usd_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AttachMoney,
                        contentDescription = null,
                        tint = if (showUsd) p.primary else p.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "نمایش نرخ و مبالغ دلاری",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showUsd) p.primary else p.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (showUsd) "حالت پیش‌فاکتور داخلی (همراه با دلار)" else "حالت مشتری (بدون نمایش دلار)",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.textSecondary
                        )
                    }
                    SkeuoSwitch(
                        checked = showUsd,
                        onCheckedChange = onToggleUsdDetails
                    )
                }
            }
        }

        // Actual Rendered Viewport (PDF Pages OR crisp JPG image)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(p.background)
                .onSizeChanged { viewportSize = it }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (zoomScale > 1.05f) {
                                zoomScale = 1f
                                panX = 0f
                                panY = 0f
                            } else {
                                zoomScale = 2f
                                panX = 0f
                                panY = 0f
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    // Only intercept multi-finger pinch gestures or single-finger panning while zoomed in.
                    // At zoomScale == 1f, single-finger drags pass through cleanly to scroll & edge back gestures.
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent()
                            val pressedCount = event.changes.count { it.pressed }
                            if (pressedCount >= 2) {
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()
                                val nextScale = (zoomScale * zoomChange).coerceIn(1f, 3.5f)
                                zoomScale = nextScale
                                if (nextScale > 1.01f) {
                                    val maxX = viewportSize.width * (nextScale - 1f) / 2f
                                    val maxY = viewportSize.height * (nextScale - 1f) / 2f
                                    panX = (panX + panChange.x).coerceIn(-maxX, maxX)
                                    panY = (panY + panChange.y).coerceIn(-maxY, maxY)
                                } else {
                                    panX = 0f
                                    panY = 0f
                                }
                                event.changes.forEach { it.consume() }
                            } else if (pressedCount == 1 && zoomScale > 1.01f) {
                                val panChange = event.calculatePan()
                                if (panChange.x != 0f || panChange.y != 0f) {
                                    val maxX = viewportSize.width * (zoomScale - 1f) / 2f
                                    val maxY = viewportSize.height * (zoomScale - 1f) / 2f
                                    panX = (panX + panChange.x).coerceIn(-maxX, maxX)
                                    panY = (panY + panChange.y).coerceIn(-maxY, maxY)
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            when {
                isRendering -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = p.primary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            if (isImageMode) "در حال آماده‌سازی تصویر ${target.paperSize.label}..."
                            else "در حال ساخت PDF ${target.paperSize.label}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textSecondary
                        )
                    }
                }
                renderError != null -> {
                    Text(
                        text = renderError.orEmpty(),
                        color = p.danger,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                else -> {
                    AnimatedContent(
                        targetState = isImageMode,
                        transitionSpec = {
                            (fadeIn(tween(85, easing = EaseOutSnappy)) +
                                scaleIn(tween(85, easing = EaseOutSnappy), initialScale = 0.985f)) togetherWith
                                fadeOut(tween(65, easing = EaseOutSnappy))
                        },
                        label = "preview_mode_switch"
                    ) { showImage ->
                        if (showImage) {
                            val currentEncoded = encodedImage
                            if (currentEncoded == null || currentEncoded.bitmap.isRecycled) {
                                CircularProgressIndicator(color = p.primary)
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(
                                            state = rememberScrollState(),
                                            enabled = zoomScale <= 1.01f
                                        )
                                        .graphicsLayer {
                                            scaleX = zoomScale
                                            scaleY = zoomScale
                                            translationX = panX
                                            translationY = panY
                                        }
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        bitmap = currentEncoded.bitmap.asImageBitmap(),
                                        contentDescription = "پیش‌نمایش تصویر فاکتور",
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier
                                            .fillMaxWidth(if (target.paperSize == PaperSize.A5) 0.90f else 1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(1.dp, p.border, RoundedCornerShape(10.dp))
                                            .testTag("image_export_live_preview")
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "برای بزرگ‌نمایی دو انگشت را باز کنید یا دوبار ضربه بزنید",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textTertiary
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = zoomScale
                                        scaleY = zoomScale
                                        translationX = panX
                                        translationY = panY
                                    },
                                userScrollEnabled = zoomScale <= 1.01f,
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                itemsIndexed(pageBitmaps) { index, bmp ->
                                    if (!bmp.isRecycled) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "صفحه ${index + 1} فاکتور",
                                                contentScale = ContentScale.FillWidth,
                                                modifier = Modifier
                                                    .fillMaxWidth(if (target.paperSize == PaperSize.A5) 0.90f else 1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .border(1.dp, p.border, RoundedCornerShape(8.dp))
                                            )
                                            if (pageBitmaps.size > 1) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "صفحه ${Formatters.formatNumber(index + 1, useFa)} از ${Formatters.formatNumber(pageBitmaps.size, useFa)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = p.textSecondary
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
        }

        // Bottom Export Dock (PDF vs Image actions) + Paper Texture selector in IMAGE mode
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.dockBackground)
                .skeuoHorizontalGroove()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isImageMode) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(PaperTexture.entries, key = { it.name }) { tex ->
                            val selected = selectedPaperTexture == tex
                            val swatchColor = when (tex) {
                                PaperTexture.NONE -> androidx.compose.ui.graphics.Color(0xFFFFFFFF)
                                PaperTexture.MODERN_MATTE -> androidx.compose.ui.graphics.Color(0xFFF1F3F6)
                                PaperTexture.LINEN -> androidx.compose.ui.graphics.Color(0xFFEBE6D9)
                                PaperTexture.CLASSIC_CREAM -> androidx.compose.ui.graphics.Color(0xFFEBDAB6)
                                PaperTexture.VINTAGE -> androidx.compose.ui.graphics.Color(0xFFD2B688)
                            }
                            Surface(
                                onClick = {
                                    if (!selected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedPaperTexture = tex
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) p.accentContainer else p.well,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) p.primary else p.border
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("paper_texture_${tex.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(
                                                1.dp,
                                                if (selected) p.primary else androidx.compose.ui.graphics.Color(0x44000000),
                                                CircleShape
                                            )
                                    )
                                    Text(
                                        text = tex.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) p.primary else p.textPrimary,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                if (isImageMode) {
                    YellowPrimaryButton(
                        text = "اشتراک‌گذاری JPG",
                        enabled = encodedImage != null && !isRendering,
                        onClick = {
                            encodedImage?.file?.let { file ->
                                InvoiceExportHelper.shareImage(context, file, target.invoice.invoiceNumber)
                            }
                        },
                        icon = {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier.weight(1.15f),
                        testTag = "share_image_button"
                    )
                    OledOutlinedButton(
                        text = if (isSavingImage) "در حال ذخیره..." else "ذخیره در گالری",
                        onClick = {
                            val file = encodedImage?.file ?: return@OledOutlinedButton
                            if (isSavingImage) return@OledOutlinedButton
                            val safeNumber = target.invoice.invoiceNumber
                                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                                .ifBlank { "factor" }
                            val fileName = "FACToR_${safeNumber}_${target.paperSize.name}.jpg"
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                scope.launch {
                                    isSavingImage = true
                                    val result = withContext(Dispatchers.IO) {
                                        InvoiceExportHelper.saveImageToGallery(context, file, fileName)
                                    }
                                    isSavingImage = false
                                    Toast.makeText(
                                        context,
                                        if (result.isSuccess) "در گالری (پوشه FACToR) ذخیره شد"
                                        else "ذخیره در گالری ناموفق بود",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } else {
                                legacySaveLauncher.launch(fileName)
                            }
                        },
                        icon = {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = p.textPrimary, modifier = Modifier.size(18.dp))
                        },
                        borderColor = p.border,
                        contentColor = p.textPrimary,
                        modifier = Modifier.weight(0.95f),
                        testTag = "save_image_gallery_button"
                    )
                } else {
                    YellowPrimaryButton(
                        text = "اشتراک‌گذاری PDF",
                        enabled = pdfFile != null && !isRendering,
                        onClick = {
                            pdfFile?.let { file ->
                                InvoiceExportHelper.sharePdf(context, file, target.invoice.invoiceNumber)
                            }
                        },
                        icon = {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier.weight(1.15f),
                        testTag = "share_pdf_button"
                    )
                    OledOutlinedButton(
                        text = "چاپ / ذخیره",
                        onClick = {
                            pdfFile?.let { file ->
                                InvoiceExportHelper.printOrSavePdf(
                                    context,
                                    file,
                                    target.invoice.invoiceNumber,
                                    target.paperSize
                                )
                            }
                        },
                        icon = {
                            Icon(Icons.Rounded.Print, contentDescription = null, tint = p.textPrimary, modifier = Modifier.size(18.dp))
                        },
                        borderColor = p.border,
                        contentColor = p.textPrimary,
                        modifier = Modifier.weight(0.95f),
                        testTag = "print_pdf_button"
                    )
                }
            }
            }
        }
        }
    }
}
