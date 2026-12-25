package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.withTranslation
import com.example.R
import com.example.data.model.HeaderStyle
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItemEntity
import com.example.data.model.InvoiceTemplate
import com.example.data.model.PaperSize
import com.example.data.model.PdfTheme
import com.example.util.Formatters
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Generates crisp, RTL-accurate vector PDF invoices in A4 or A5 dimensions
 * applying all editable InvoiceTemplate settings.
 */
object InvoicePdfGenerator {

    fun generatePdfFile(
        context: Context,
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
        template: InvoiceTemplate,
        paperSize: PaperSize
    ): File {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeNumber = invoice.invoiceNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(dir, "invoice_${safeNumber}_${paperSize.name}.pdf")

        val baseTypeface = ResourcesCompat.getFont(context, R.font.vazirmatn) ?: Typeface.SANS_SERIF
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

        val pdf = PdfDocument()
        try {
            renderPages(
                pdf = pdf,
                invoice = invoice,
                items = items,
                template = template,
                paperSize = paperSize,
                normalTypeface = baseTypeface,
                boldTypeface = boldTypeface
            )
            FileOutputStream(file).use { out ->
                pdf.writeTo(out)
            }
        } finally {
            pdf.close()
        }
        return file
    }

    private data class PdfPalette(
        val bg: Int,
        val cardBg: Int,
        val altRowBg: Int,
        val textPrimary: Int,
        val textSecondary: Int,
        val border: Int,
        val accent: Int,
        val onAccent: Int,
        val tableHeaderBg: Int,
        val tableHeaderText: Int
    )

    private fun buildPalette(template: InvoiceTemplate): PdfPalette {
        val accent = template.accentColorHex.toInt()
        return if (template.pdfTheme == PdfTheme.OLED_DARK) {
            val oledAccent = if (accent == 0xFF18181B.toInt()) 0xFFFFD600.toInt() else accent
            PdfPalette(
                bg = Color.BLACK,
                cardBg = 0xFF121215.toInt(),
                altRowBg = 0xFF0D0D10.toInt(),
                textPrimary = Color.WHITE,
                textSecondary = 0xFFA8A8B2.toInt(),
                border = 0xFF2B2B32.toInt(),
                accent = oledAccent,
                onAccent = Color.BLACK,
                tableHeaderBg = 0xFF1E1A00.toInt(),
                tableHeaderText = oledAccent
            )
        } else {
            val isVeryDarkAccent = Color.red(accent) + Color.green(accent) + Color.blue(accent) < 260
            val lum = (0.299 * Color.red(accent) + 0.587 * Color.green(accent) + 0.114 * Color.blue(accent))
            val onAccent = if (lum > 150 || (!isVeryDarkAccent && accent == 0xFFD99B00.toInt())) Color.BLACK else Color.WHITE
            PdfPalette(
                bg = Color.WHITE,
                cardBg = 0xFFF8F8FA.toInt(),
                altRowBg = 0xFFFAFAFC.toInt(),
                textPrimary = 0xFF111114.toInt(),
                textSecondary = 0xFF5A5A66.toInt(),
                border = 0xFFDCDCE2.toInt(),
                accent = accent,
                onAccent = onAccent,
                tableHeaderBg = if (isVeryDarkAccent) accent else 0xFF141416.toInt(),
                tableHeaderText = if (isVeryDarkAccent) Color.WHITE else 0xFFFFD600.toInt()
            )
        }
    }

    private fun renderPages(
        pdf: PdfDocument,
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
        template: InvoiceTemplate,
        paperSize: PaperSize,
        normalTypeface: Typeface,
        boldTypeface: Typeface
    ) {
        val pageW = paperSize.widthPt.toFloat()
        val pageH = paperSize.heightPt.toFloat()
        val isA5 = paperSize == PaperSize.A5
        val margin = if (isA5) 20f else 32f
        val contentW = pageW - margin * 2f
        val scale = (if (isA5) 0.78f else 1.0f) * template.fontScalePreset.factor
        val palette = buildPalette(template)
        val useFa = template.usePersianDigits

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (isA5) 0.6f else 0.8f
        }

        fun makeTextPaint(sizePt: Float, color: Int, bold: Boolean = false): TextPaint {
            return TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = sizePt * scale
                this.color = color
                typeface = if (bold) boldTypeface else normalTypeface
            }
        }

        fun drawRtlText(
            canvas: Canvas,
            text: String,
            xLeft: Float,
            yTop: Float,
            width: Float,
            paint: TextPaint,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
            maxLines: Int = 10
        ): Float {
            if (text.isEmpty() || width <= 4f) return 0f
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt())
                .setAlignment(align)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setIncludePad(false)
                .setMaxLines(maxLines)
                .setLineSpacing(1.5f, 1.15f)
                .build()
            canvas.withTranslation(xLeft, yTop) {
                layout.draw(this)
            }
            return layout.height.toFloat()
        }

        // Compute table column widths (right to left visually in RTL layout)
        // Columns: [idx] [title+desc] [qty] [usdUnit?] [tomanUnit] [lineTotal]
        val colIdxW = contentW * 0.06f
        val colQtyW = contentW * 0.10f
        val colUsdW = if (template.showUsdPrices) contentW * 0.13f else 0f
        val colUnitW = contentW * 0.18f
        val colTotalW = contentW * 0.21f
        val colTitleW = contentW - colIdxW - colQtyW - colUsdW - colUnitW - colTotalW

        // Column X bounds (left coordinate of each column, arranged right-to-left)
        val idxRight = margin + contentW
        val idxLeft = idxRight - colIdxW
        val titleRight = idxLeft
        val titleLeft = titleRight - colTitleW
        val qtyRight = titleLeft
        val qtyLeft = qtyRight - colQtyW
        val usdRight = qtyLeft
        val usdLeft = usdRight - colUsdW
        val unitRight = usdLeft
        val unitLeft = unitRight - colUnitW
        val totalRight = unitLeft
        val totalLeft = margin

        val bottomLimit = pageH - margin - (if (isA5) 16f else 22f)

        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(paperSize.widthPt, paperSize.heightPt, pageNum).create())
        var canvas = page.canvas

        fun startPageBackground(c: Canvas) {
            fillPaint.color = palette.bg
            c.drawRect(0f, 0f, pageW, pageH, fillPaint)
            // Subtle top accent strip on OLED or modern style
            if (template.headerStyle == HeaderStyle.MODERN) {
                fillPaint.color = palette.accent
                c.drawRect(0f, 0f, pageW, if (isA5) 5f else 7f, fillPaint)
            }
        }

        fun drawFooterPageNumber(c: Canvas, pNum: Int) {
            val footerPaint = makeTextPaint(7.5f, palette.textSecondary)
            val label = if (template.footerNote.isNotBlank()) {
                "صفحه ${Formatters.formatNumber(pNum, useFa)}  |  ${paperSize.label}"
            } else {
                "صفحه ${Formatters.formatNumber(pNum, useFa)}"
            }
            drawRtlText(c, label, margin, pageH - margin - 12f, contentW, footerPaint, Layout.Alignment.ALIGN_CENTER, maxLines = 1)
        }

        startPageBackground(canvas)
        var cursorY = margin + (if (template.headerStyle == HeaderStyle.MODERN) 4f else 0f)

        // ===== HEADER =====
        val titlePaint = makeTextPaint(17f, palette.textPrimary, bold = true)
        val subPaint = makeTextPaint(9.5f, palette.textSecondary)
        val metaLabelPaint = makeTextPaint(8.5f, palette.textSecondary)
        val metaValuePaint = makeTextPaint(9.5f, palette.textPrimary, bold = true)

        when (template.headerStyle) {
            HeaderStyle.MODERN -> {
                val badgeW = contentW * 0.34f
                val badgeH = if (isA5) 54f else 66f
                val badgeRect = RectF(margin, cursorY, margin + badgeW, cursorY + badgeH)
                fillPaint.color = palette.accent
                canvas.drawRoundRect(badgeRect, 8f, 8f, fillPaint)

                val badgeTitlePaint = makeTextPaint(11f, palette.onAccent, bold = true)
                val badgeSubPaint = makeTextPaint(8.5f, palette.onAccent)
                drawRtlText(
                    canvas,
                    "فاکتور فروش",
                    badgeRect.left + 8f,
                    badgeRect.top + 8f,
                    badgeRect.width() - 16f,
                    badgeTitlePaint,
                    Layout.Alignment.ALIGN_CENTER,
                    1
                )
                drawRtlText(
                    canvas,
                    "شماره: ${Formatters.formatDigits(invoice.invoiceNumber, useFa)}",
                    badgeRect.left + 8f,
                    badgeRect.top + (if (isA5) 24f else 28f),
                    badgeRect.width() - 16f,
                    badgeSubPaint,
                    Layout.Alignment.ALIGN_CENTER,
                    1
                )
                drawRtlText(
                    canvas,
                    "تاریخ: ${Formatters.formatDigits(invoice.jalaliDate, useFa)}",
                    badgeRect.left + 8f,
                    badgeRect.top + (if (isA5) 38f else 44f),
                    badgeRect.width() - 16f,
                    badgeSubPaint,
                    Layout.Alignment.ALIGN_CENTER,
                    1
                )

                val infoLeft = badgeRect.right + 12f
                val infoW = contentW - badgeW - 12f
                var infoY = cursorY + 2f
                infoY += drawRtlText(canvas, template.businessName, infoLeft, infoY, infoW, titlePaint, maxLines = 2) + 3f
                if (template.businessSubtitle.isNotBlank()) {
                    infoY += drawRtlText(canvas, template.businessSubtitle, infoLeft, infoY, infoW, subPaint, maxLines = 1) + 2f
                }
                val contactLine = buildString {
                    if (template.businessPhone.isNotBlank()) append("تلفن: ${Formatters.formatDigits(template.businessPhone, useFa)}")
                    if (template.economicCode.isNotBlank()) {
                        if (isNotEmpty()) append("   |   ")
                        append("شناسه: ${Formatters.formatDigits(template.economicCode, useFa)}")
                    }
                }
                if (contactLine.isNotBlank()) {
                    infoY += drawRtlText(canvas, contactLine, infoLeft, infoY, infoW, metaLabelPaint, maxLines = 1) + 2f
                }
                if (template.businessAddress.isNotBlank()) {
                    infoY += drawRtlText(canvas, template.businessAddress, infoLeft, infoY, infoW, metaLabelPaint, maxLines = 1) + 2f
                }
                cursorY = max(badgeRect.bottom, infoY) + (if (isA5) 10f else 14f)
            }

            HeaderStyle.CLASSIC -> {
                val boxStart = cursorY
                var y = cursorY + 10f
                y += drawRtlText(canvas, template.businessName, margin + 12f, y, contentW - 24f, titlePaint, Layout.Alignment.ALIGN_CENTER, 2) + 3f
                if (template.businessSubtitle.isNotBlank()) {
                    y += drawRtlText(canvas, template.businessSubtitle, margin + 12f, y, contentW - 24f, subPaint, Layout.Alignment.ALIGN_CENTER, 1) + 4f
                }
                val meta = listOfNotNull(
                    template.businessPhone.takeIf { it.isNotBlank() }?.let { "تلفن: ${Formatters.formatDigits(it, useFa)}" },
                    template.businessAddress.takeIf { it.isNotBlank() },
                    template.economicCode.takeIf { it.isNotBlank() }?.let { "شناسه: ${Formatters.formatDigits(it, useFa)}" }
                ).joinToString("  •  ")
                if (meta.isNotBlank()) {
                    y += drawRtlText(canvas, meta, margin + 12f, y, contentW - 24f, metaLabelPaint, Layout.Alignment.ALIGN_CENTER, 2) + 6f
                }
                strokePaint.color = palette.accent
                strokePaint.strokeWidth = 1.5f
                canvas.drawLine(margin + 12f, y, margin + contentW - 12f, y, strokePaint)
                y += 6f
                val docLine = "فاکتور فروش   |   شماره: ${Formatters.formatDigits(invoice.invoiceNumber, useFa)}   |   تاریخ: ${Formatters.formatDigits(invoice.jalaliDate, useFa)}"
                y += drawRtlText(canvas, docLine, margin + 12f, y, contentW - 24f, metaValuePaint, Layout.Alignment.ALIGN_CENTER, 1) + 10f

                strokePaint.color = palette.border
                strokePaint.strokeWidth = 1f
                canvas.drawRoundRect(RectF(margin, boxStart, margin + contentW, y), 6f, 6f, strokePaint)
                cursorY = y + (if (isA5) 10f else 14f)
            }

            HeaderStyle.MINIMAL -> {
                var y = cursorY
                y += drawRtlText(canvas, template.businessName, margin + contentW * 0.35f, y, contentW * 0.65f, titlePaint, maxLines = 1)
                drawRtlText(
                    canvas,
                    "شماره ${Formatters.formatDigits(invoice.invoiceNumber, useFa)}  •  ${Formatters.formatDigits(invoice.jalaliDate, useFa)}",
                    margin,
                    cursorY + 5f,
                    contentW * 0.42f,
                    metaLabelPaint,
                    Layout.Alignment.ALIGN_OPPOSITE,
                    1
                )
                y += 4f
                if (template.businessSubtitle.isNotBlank()) {
                    y += drawRtlText(canvas, template.businessSubtitle, margin, y, contentW, subPaint, maxLines = 1) + 6f
                }
                fillPaint.color = palette.accent
                canvas.drawRect(margin, y, margin + contentW, y + 2f, fillPaint)
                cursorY = y + (if (isA5) 10f else 14f)
            }
        }

        // ===== CUSTOMER & RATE INFO STRIP =====
        val cardTop = cursorY
        val customerBoxPad = if (isA5) 7f else 10f
        val rateColW = if (template.showUsdRate) contentW * 0.34f else 0f
        val custColW = contentW - rateColW - customerBoxPad * 2f - (if (rateColW > 0f) 10f else 0f)

        val custTitlePaint = makeTextPaint(8.5f, palette.accent, bold = true)
        val custBodyPaint = makeTextPaint(9.5f, palette.textPrimary)
        val custMutedPaint = makeTextPaint(8.5f, palette.textSecondary)

        val custNameText = invoice.customerName.ifBlank { "مشتری گرامی" }
        val custExtra = buildString {
            if (invoice.customerPhone.isNotBlank()) append("تلفن: ${Formatters.formatDigits(invoice.customerPhone, useFa)}")
            if (invoice.customerAddress.isNotBlank()) {
                if (isNotEmpty()) append("   •   ")
                append(invoice.customerAddress)
            }
        }

        // Measure dynamic height
        val estCardH = if (isA5) 42f else 52f
        val cardRect = RectF(margin, cardTop, margin + contentW, cardTop + estCardH)
        fillPaint.color = palette.cardBg
        canvas.drawRoundRect(cardRect, 8f, 8f, fillPaint)
        strokePaint.color = palette.border
        strokePaint.strokeWidth = 0.7f
        canvas.drawRoundRect(cardRect, 8f, 8f, strokePaint)

        val custX = margin + contentW - customerBoxPad - custColW
        var cy = cardTop + customerBoxPad - 1f
        cy += drawRtlText(canvas, "مشخصات مشتری", custX, cy, custColW, custTitlePaint, maxLines = 1) + 2f
        cy += drawRtlText(canvas, custNameText, custX, cy, custColW, custBodyPaint, maxLines = 1) + 1f
        if (custExtra.isNotBlank()) {
            drawRtlText(canvas, custExtra, custX, cy, custColW, custMutedPaint, maxLines = 1)
        }

        if (template.showUsdRate) {
            val sepX = margin + rateColW + 6f
            strokePaint.color = palette.border
            canvas.drawLine(sepX, cardTop + 8f, sepX, cardRect.bottom - 8f, strokePaint)

            var ry = cardTop + customerBoxPad - 1f
            ry += drawRtlText(canvas, "نرخ مبنای دلار", margin + 8f, ry, rateColW - 10f, custTitlePaint, Layout.Alignment.ALIGN_CENTER, 1) + 3f
            val rateValuePaint = makeTextPaint(10.5f, palette.textPrimary, bold = true)
            ry += drawRtlText(
                canvas,
                Formatters.formatToman(invoice.usdRateToman, useFa, withUnit = true),
                margin + 8f,
                ry,
                rateColW - 10f,
                rateValuePaint,
                Layout.Alignment.ALIGN_CENTER,
                1
            )
            drawRtlText(
                canvas,
                "منبع: ${invoice.rateSource}",
                margin + 8f,
                ry + 1f,
                rateColW - 10f,
                custMutedPaint,
                Layout.Alignment.ALIGN_CENTER,
                1
            )
        }

        cursorY = cardRect.bottom + (if (isA5) 10f else 14f)

        // ===== TABLE HEADER FUNCTION =====
        val tableHeaderH = if (isA5) 22f else 28f
        val thPaint = makeTextPaint(8.5f, palette.tableHeaderText, bold = true)

        fun drawTableHeader(c: Canvas, yTop: Float): Float {
            val rect = RectF(margin, yTop, margin + contentW, yTop + tableHeaderH)
            fillPaint.color = palette.tableHeaderBg
            c.drawRoundRect(rect, 5f, 5f, fillPaint)
            val ty = yTop + (tableHeaderH - thPaint.textSize) / 2f - 1f

            drawRtlText(c, "ردیف", idxLeft + 2f, ty, colIdxW - 4f, thPaint, Layout.Alignment.ALIGN_CENTER, 1)
            drawRtlText(c, "شرح خدمت / کالا", titleLeft + 6f, ty, colTitleW - 12f, thPaint, Layout.Alignment.ALIGN_NORMAL, 1)
            drawRtlText(c, "تعداد", qtyLeft + 2f, ty, colQtyW - 4f, thPaint, Layout.Alignment.ALIGN_CENTER, 1)
            if (template.showUsdPrices) {
                drawRtlText(c, "دلاری", usdLeft + 2f, ty, colUsdW - 4f, thPaint, Layout.Alignment.ALIGN_CENTER, 1)
            }
            drawRtlText(c, "فی (تومان)", unitLeft + 2f, ty, colUnitW - 4f, thPaint, Layout.Alignment.ALIGN_CENTER, 1)
            drawRtlText(c, "جمع کل", totalLeft + 4f, ty, colTotalW - 8f, thPaint, Layout.Alignment.ALIGN_CENTER, 1)
            return yTop + tableHeaderH
        }

        cursorY = drawTableHeader(canvas, cursorY)

        // ===== ITEMS =====
        val cellPaint = makeTextPaint(8.8f, palette.textPrimary)
        val cellBoldPaint = makeTextPaint(8.8f, palette.textPrimary, bold = true)
        val descPaint = makeTextPaint(7.4f, palette.textSecondary)

        val minRowH = if (isA5) 22f else 28f
        val rowPadV = if (isA5) 5f else 7f

        items.forEachIndexed { index, item ->
            val showDesc = template.showItemDescriptions && item.description.isNotBlank()
            val titleMeasure = StaticLayout.Builder.obtain(
                item.title, 0, item.title.length, cellBoldPaint, (colTitleW - 12f).toInt().coerceAtLeast(10)
            )
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setIncludePad(false)
                .setMaxLines(2)
                .build()
            val descH = if (showDesc) {
                StaticLayout.Builder.obtain(
                    item.description, 0, item.description.length, descPaint, (colTitleW - 12f).toInt().coerceAtLeast(10)
                )
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setTextDirection(TextDirectionHeuristics.RTL)
                    .setIncludePad(false)
                    .setMaxLines(2)
                    .build().height.toFloat() + 2f
            } else 0f

            val rowH = max(minRowH, titleMeasure.height + descH + rowPadV * 2f)

            if (cursorY + rowH > bottomLimit - (if (isA5) 24f else 32f)) {
                drawFooterPageNumber(canvas, pageNum)
                pdf.finishPage(page)
                pageNum += 1
                page = pdf.startPage(PdfDocument.PageInfo.Builder(paperSize.widthPt, paperSize.heightPt, pageNum).create())
                canvas = page.canvas
                startPageBackground(canvas)
                cursorY = drawTableHeader(canvas, margin)
            }

            if (index % 2 == 1) {
                fillPaint.color = palette.altRowBg
                canvas.drawRect(margin, cursorY, margin + contentW, cursorY + rowH, fillPaint)
            }

            if (template.showTableBorders) {
                strokePaint.color = palette.border
                strokePaint.strokeWidth = 0.55f
                canvas.drawRect(margin, cursorY, margin + contentW, cursorY + rowH, strokePaint)
                canvas.drawLine(idxLeft, cursorY, idxLeft, cursorY + rowH, strokePaint)
                canvas.drawLine(titleLeft, cursorY, titleLeft, cursorY + rowH, strokePaint)
                canvas.drawLine(qtyLeft, cursorY, qtyLeft, cursorY + rowH, strokePaint)
                if (template.showUsdPrices) {
                    canvas.drawLine(usdLeft, cursorY, usdLeft, cursorY + rowH, strokePaint)
                }
                canvas.drawLine(unitLeft, cursorY, unitLeft, cursorY + rowH, strokePaint)
            } else {
                strokePaint.color = palette.border
                strokePaint.strokeWidth = 0.5f
                canvas.drawLine(margin, cursorY + rowH, margin + contentW, cursorY + rowH, strokePaint)
            }

            val centerY = cursorY + (rowH - cellPaint.textSize) / 2f - 1f
            drawRtlText(canvas, Formatters.formatNumber(index + 1, useFa), idxLeft + 2f, centerY, colIdxW - 4f, cellPaint, Layout.Alignment.ALIGN_CENTER, 1)

            var ty = cursorY + rowPadV
            ty += drawRtlText(canvas, item.title, titleLeft + 6f, ty, colTitleW - 12f, cellBoldPaint, Layout.Alignment.ALIGN_NORMAL, 2)
            if (showDesc) {
                drawRtlText(canvas, item.description, titleLeft + 6f, ty + 1.5f, colTitleW - 12f, descPaint, Layout.Alignment.ALIGN_NORMAL, 2)
            }

            val qtyText = if (item.unit.isNotBlank()) "${Formatters.formatNumber(item.quantity, useFa)} ${item.unit}" else Formatters.formatNumber(item.quantity, useFa)
            drawRtlText(canvas, qtyText, qtyLeft + 2f, centerY, colQtyW - 4f, cellPaint, Layout.Alignment.ALIGN_CENTER, 1)

            if (template.showUsdPrices) {
                val usdStr = if (item.usdUnitPrice > 0.0) Formatters.formatUsd(item.usdUnitPrice, useFa) else "—"
                drawRtlText(canvas, usdStr, usdLeft + 2f, centerY, colUsdW - 4f, cellPaint, Layout.Alignment.ALIGN_CENTER, 1)
            }

            drawRtlText(canvas, Formatters.formatToman(item.tomanUnitPrice, useFa), unitLeft + 2f, centerY, colUnitW - 4f, cellPaint, Layout.Alignment.ALIGN_CENTER, 1)
            drawRtlText(canvas, Formatters.formatToman(item.lineTotalToman, useFa), totalLeft + 4f, centerY, colTotalW - 8f, cellBoldPaint, Layout.Alignment.ALIGN_CENTER, 1)

            cursorY += rowH
        }

        cursorY += if (isA5) 12f else 18f

        // Check space for totals + footer + signatures
        val neededBottomH = (if (template.showSignatureBox) (if (isA5) 120f else 155f) else (if (isA5) 85f else 110f))
        if (cursorY + neededBottomH > bottomLimit) {
            drawFooterPageNumber(canvas, pageNum)
            pdf.finishPage(page)
            pageNum += 1
            page = pdf.startPage(PdfDocument.PageInfo.Builder(paperSize.widthPt, paperSize.heightPt, pageNum).create())
            canvas = page.canvas
            startPageBackground(canvas)
            cursorY = margin + 8f
        }

        // ===== SUMMARY TOTALS BOX + NOTES =====
        val totalsW = contentW * (if (isA5) 0.52f else 0.44f)
        val notesW = contentW - totalsW - 14f
        val totalsLeft = margin
        val notesLeft = margin + totalsW + 14f

        val rowSummaryLabel = makeTextPaint(8.8f, palette.textSecondary)
        val rowSummaryValue = makeTextPaint(9.2f, palette.textPrimary, bold = true)
        val grandLabelPaint = makeTextPaint(10f, palette.onAccent, bold = true)
        val grandValuePaint = makeTextPaint(11.5f, palette.onAccent, bold = true)

        var sy = cursorY
        val sumRectTop = sy
        val sumRowH = if (isA5) 18f else 22f

        val summaryRows = buildList {
            add("جمع کل اقلام" to Formatters.formatToman(invoice.subtotalToman, useFa, withUnit = true))
            if (template.showDiscountAndTax && invoice.discountAmountToman > 0L) {
                val discLabel = if (invoice.discountPercent > 0.0) {
                    "تخفیف (${Formatters.formatPercent(invoice.discountPercent, useFa)})"
                } else "تخفیف"
                add(discLabel to "-${Formatters.formatToman(invoice.discountAmountToman, useFa, withUnit = true)}")
            }
            if (template.showDiscountAndTax && invoice.taxAmountToman > 0L) {
                add("مالیات (${Formatters.formatPercent(invoice.taxPercent, useFa)})" to Formatters.formatToman(invoice.taxAmountToman, useFa, withUnit = true))
            }
        }

        val totalStripH = if (isA5) 26f else 32f
        val totalBoxH = summaryRows.size * sumRowH + totalStripH + 8f
        fillPaint.color = palette.cardBg
        canvas.drawRoundRect(RectF(totalsLeft, sumRectTop, totalsLeft + totalsW, sumRectTop + totalBoxH), 8f, 8f, fillPaint)
        strokePaint.color = palette.border
        strokePaint.strokeWidth = 0.7f
        canvas.drawRoundRect(RectF(totalsLeft, sumRectTop, totalsLeft + totalsW, sumRectTop + totalBoxH), 8f, 8f, strokePaint)

        sy += 6f
        summaryRows.forEach { (label, value) ->
            drawRtlText(canvas, label, totalsLeft + totalsW * 0.45f, sy + 2f, totalsW * 0.50f, rowSummaryLabel, Layout.Alignment.ALIGN_NORMAL, 1)
            drawRtlText(canvas, value, totalsLeft + 8f, sy + 2f, totalsW * 0.48f, rowSummaryValue, Layout.Alignment.ALIGN_OPPOSITE, 1)
            sy += sumRowH
        }

        val grandRect = RectF(totalsLeft, sumRectTop + totalBoxH - totalStripH, totalsLeft + totalsW, sumRectTop + totalBoxH)
        fillPaint.color = palette.accent
        canvas.drawRoundRect(grandRect, 8f, 8f, fillPaint)
        val gy = grandRect.top + (totalStripH - grandValuePaint.textSize) / 2f - 1f
        drawRtlText(canvas, "قابل پرداخت", totalsLeft + totalsW * 0.58f, gy + 1f, totalsW * 0.36f, grandLabelPaint, Layout.Alignment.ALIGN_NORMAL, 1)
        drawRtlText(
            canvas,
            Formatters.formatToman(invoice.totalToman, useFa, withUnit = true),
            totalsLeft + 8f,
            gy,
            totalsW * 0.58f,
            grandValuePaint,
            Layout.Alignment.ALIGN_OPPOSITE,
            1
        )

        // Notes / Terms block on the right
        var ny = cursorY + 2f
        val notesTitlePaint = makeTextPaint(8.8f, palette.accent, bold = true)
        val notesBodyPaint = makeTextPaint(8.2f, palette.textSecondary)
        if (invoice.notes.isNotBlank()) {
            ny += drawRtlText(canvas, "توضیحات فاکتور", notesLeft, ny, notesW, notesTitlePaint, maxLines = 1) + 2f
            ny += drawRtlText(canvas, invoice.notes, notesLeft, ny, notesW, notesBodyPaint, maxLines = 3) + 6f
        }
        if (template.footerNote.isNotBlank()) {
            ny += drawRtlText(canvas, "شرایط و پاورقی", notesLeft, ny, notesW, notesTitlePaint, maxLines = 1) + 2f
            ny += drawRtlText(canvas, template.footerNote, notesLeft, ny, notesW, notesBodyPaint, maxLines = 4)
        }

        cursorY = max(sumRectTop + totalBoxH, ny) + (if (isA5) 14f else 22f)

        // ===== SIGNATURE BOXES =====
        if (template.showSignatureBox) {
            val sigH = if (isA5) 48f else 62f
            val sigW = (contentW - 14f) / 2f
            val sigTitlePaint = makeTextPaint(8.5f, palette.textSecondary, bold = true)

            val sellerRect = RectF(margin + sigW + 14f, cursorY, margin + contentW, cursorY + sigH)
            val buyerRect = RectF(margin, cursorY, margin + sigW, cursorY + sigH)

            strokePaint.color = palette.border
            strokePaint.strokeWidth = 0.7f
            canvas.drawRoundRect(sellerRect, 6f, 6f, strokePaint)
            canvas.drawRoundRect(buyerRect, 6f, 6f, strokePaint)

            drawRtlText(canvas, "مهر و امضای فروشنده", sellerRect.left + 8f, sellerRect.top + 6f, sigW - 16f, sigTitlePaint, Layout.Alignment.ALIGN_CENTER, 1)
            drawRtlText(canvas, "امضای خریدار", buyerRect.left + 8f, buyerRect.top + 6f, sigW - 16f, sigTitlePaint, Layout.Alignment.ALIGN_CENTER, 1)
        }

        drawFooterPageNumber(canvas, pageNum)
        pdf.finishPage(page)
    }
}
