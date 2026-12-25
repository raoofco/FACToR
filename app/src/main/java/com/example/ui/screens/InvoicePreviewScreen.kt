package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.BookmarkAdd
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.InvoiceTemplate
import com.example.data.model.PaperSize
import com.example.pdf.InvoiceExportHelper
import com.example.pdf.InvoicePdfGenerator
import com.example.ui.PreviewTarget
import com.example.ui.components.OledOutlinedButton
import com.example.ui.components.SegmentedPillSelector
import com.example.ui.components.SkeuoSquareActionKey
import com.example.ui.components.SkeuoSwitch
import com.example.ui.components.YellowPrimaryButton
import com.example.ui.components.skeuoHorizontalGroove
import com.example.ui.components.skeuoRecessedWell
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun InvoicePreviewScreen(
    target: PreviewTarget,
    template: InvoiceTemplate,
    onChangePaperSize: (PaperSize) -> Unit,
    onToggleUsdDetails: (Boolean) -> Unit,
    onSaveToHistory: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val p = AppTheme.palette
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val defaultShowUsd = template.showUsdPrices || template.showUsdRate
    val showUsd = target.showUsdOverride ?: defaultShowUsd
    val effectiveTemplate = remember(template, showUsd) {
        template.copy(showUsdPrices = showUsd, showUsdRate = showUsd)
    }

    var pdfFile by remember { mutableStateOf<File?>(null) }
    var pageBitmaps by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isRendering by remember { mutableStateOf(true) }
    var renderError by remember { mutableStateOf<String?>(null) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(target.invoice, target.items, target.paperSize, effectiveTemplate) {
        isRendering = true
        renderError = null
        zoomScale = 1f
        panX = 0f
        panY = 0f
        try {
            val (file, bitmaps) = withContext(Dispatchers.IO) {
                val f = InvoicePdfGenerator.generatePdfFile(
                    context = context,
                    invoice = target.invoice,
                    items = target.items,
                    template = effectiveTemplate,
                    paperSize = target.paperSize
                )
                val pages = InvoiceExportHelper.renderPdfPagesToBitmaps(f, targetWidthPx = 1080)
                f to pages
            }
            val previous = pageBitmaps
            pdfFile = file
            pageBitmaps = bitmaps
            previous.forEach { if (!it.isRecycled) it.recycle() }
        } catch (e: Exception) {
            renderError = "خطا در تولید پیش‌نمایش PDF: ${e.message}"
        } finally {
            isRendering = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pageBitmaps.forEach { if (!it.isRecycled) it.recycle() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background)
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
                            text = if (target.isSample) "پیش‌نمایش قالب نمونه" else "پیش‌نمایش فاکتور",
                            style = MaterialTheme.typography.titleMedium,
                            color = p.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "شماره ${Formatters.formatDigits(target.invoice.invoiceNumber, template.usePersianDigits)}  •  ${target.paperSize.widthMm}×${target.paperSize.heightMm}mm",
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
                SegmentedPillSelector(
                    options = PaperSize.entries,
                    selected = target.paperSize,
                    onSelect = onChangePaperSize,
                    labelProvider = { "قالب ${it.label} (${it.widthMm}×${it.heightMm})" },
                    testTagPrefix = "preview_paper_size"
                )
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

        // Actual Rendered PDF Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(p.background)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (zoomScale * zoom).coerceIn(1f, 3f)
                        zoomScale = nextScale
                        if (nextScale > 1f) {
                            panX += pan.x
                            panY += pan.y
                        } else {
                            panX = 0f
                            panY = 0f
                        }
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
                            "در حال ساخت PDF ${target.paperSize.label}...",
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
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = zoomScale
                                scaleY = zoomScale
                                translationX = panX
                                translationY = panY
                            },
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        itemsIndexed(pageBitmaps) { index, bmp ->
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
                                        text = "صفحه ${Formatters.formatNumber(index + 1, template.usePersianDigits)} از ${Formatters.formatNumber(pageBitmaps.size, template.usePersianDigits)}",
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

        // Bottom Export Dock (Zero-Permission Share & Print/Save PDF)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.dockBackground)
                .skeuoHorizontalGroove()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
