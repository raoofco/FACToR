package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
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
import com.example.data.model.businessPhones
import com.example.util.Formatters
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Generates crisp, RTL-accurate vector PDF invoices in A4 or A5 dimensions
 * applying all editable InvoiceTemplate settings, optional USD visibility,
 * vector contact/social icons, and strikethrough OFF discount layout.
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
        val tableHeaderText: Int,
        val discountBadgeBg: Int,
        val discountBadgeText: Int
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
                tableHeaderText = oledAccent,
                discountBadgeBg = 0xFFDC2626.toInt(),
                discountBadgeText = Color.WHITE
            )
        } else {
            val isVeryDarkAccent = Color.red(accent) + Color.green(accent) + Color.blue(accent) < 260
            val lum = (0.299 * Color.red(accent) + 0.587 * Color.green(accent) + 0.114 * Color.blue(accent))
            val onAccent = if (lum > 140 || (!isVeryDarkAccent && (accent == 0xFFD99B00.toInt() || accent == 0xFFFCD535.toInt() || accent == 0xFF00E676.toInt() || accent == 0xFFB388FF.toInt()))) Color.BLACK else Color.WHITE
            // Ultra-light ink-saving header tint (8% accent over white) with crisp dark ink
            val lightHeaderTint = blendRgb(Color.WHITE, accent, 0.08f)
            PdfPalette(
                bg = Color.WHITE,
                cardBg = 0xFFF8F9FB.toInt(),
                altRowBg = 0xFFFCFCFE.toInt(),
                textPrimary = 0xFF111827.toInt(),
                textSecondary = 0xFF5B6270.toInt(),
                border = 0xFFDDE1E8.toInt(),
                accent = accent,
                onAccent = onAccent,
                tableHeaderBg = if (isVeryDarkAccent) 0xFFF2F3F6.toInt() else lightHeaderTint,
                tableHeaderText = 0xFF111827.toInt(),
                discountBadgeBg = 0xFFDC2626.toInt(),
                discountBadgeText = Color.WHITE
            )
        }
    }

    private fun blendRgb(base: Int, overlay: Int, fraction: Float): Int {
        val inv = 1f - fraction
        val r = (Color.red(base) * inv + Color.red(overlay) * fraction).toInt().coerceIn(0, 255)
        val g = (Color.green(base) * inv + Color.green(overlay) * fraction).toInt().coerceIn(0, 255)
        val b = (Color.blue(base) * inv + Color.blue(overlay) * fraction).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun normalizeHandle(raw: String): String {
        val clean = raw.trim().removePrefix("@")
        return if (clean.isBlank()) "" else "@$clean"
    }

    // ===== Crisp Vector Brand & Contact Icons =====
    private fun drawPhoneIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, fill: Paint, stroke: Paint, bgColor: Int) {
        fill.color = 0xFF2E7D32.toInt()
        canvas.drawCircle(cx, cy, r, fill)
        stroke.color = Color.WHITE
        stroke.strokeWidth = r * 0.22f
        stroke.strokeCap = Paint.Cap.ROUND
        val path = Path().apply {
            moveTo(cx - r * 0.35f, cy - r * 0.28f)
            quadTo(cx - r * 0.08f, cy + r * 0.32f, cx + r * 0.36f, cy + r * 0.28f)
        }
        canvas.drawPath(path, stroke)
        fill.color = Color.WHITE
        canvas.drawCircle(cx - r * 0.34f, cy - r * 0.28f, r * 0.14f, fill)
        canvas.drawCircle(cx + r * 0.36f, cy + r * 0.27f, r * 0.14f, fill)
    }

    private fun drawSmsIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, fill: Paint) {
        fill.color = 0xFF2563EB.toInt()
        canvas.drawCircle(cx, cy, r, fill)
        fill.color = Color.WHITE
        val bubble = RectF(cx - r * 0.52f, cy - r * 0.38f, cx + r * 0.52f, cy + r * 0.24f)
        canvas.drawRoundRect(bubble, r * 0.2f, r * 0.2f, fill)
        val tail = Path().apply {
            moveTo(cx - r * 0.22f, cy + r * 0.20f)
            lineTo(cx - r * 0.35f, cy + r * 0.48f)
            lineTo(cx + r * 0.02f, cy + r * 0.20f)
            close()
        }
        canvas.drawPath(tail, fill)
        fill.color = 0xFF2563EB.toInt()
        val dotY = bubble.centerY()
        val dotR = r * 0.09f
        canvas.drawCircle(cx - r * 0.25f, dotY, dotR, fill)
        canvas.drawCircle(cx, dotY, dotR, fill)
        canvas.drawCircle(cx + r * 0.25f, dotY, dotR, fill)
    }

    private fun drawWhatsappIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, fill: Paint, stroke: Paint) {
        fill.color = 0xFF25D366.toInt()
        canvas.drawCircle(cx, cy, r, fill)
        stroke.color = Color.WHITE
        stroke.strokeWidth = r * 0.17f
        canvas.drawCircle(cx, cy - r * 0.02f, r * 0.52f, stroke)
        val tail = Path().apply {
            moveTo(cx - r * 0.38f, cy + r * 0.30f)
            lineTo(cx - r * 0.52f, cy + r * 0.56f)
            lineTo(cx - r * 0.18f, cy + r * 0.44f)
            close()
        }
        fill.color = Color.WHITE
        canvas.drawPath(tail, fill)
        stroke.strokeWidth = r * 0.16f
        stroke.strokeCap = Paint.Cap.ROUND
        val phonePath = Path().apply {
            moveTo(cx - r * 0.22f, cy - r * 0.20f)
            quadTo(cx - r * 0.02f, cy + r * 0.18f, cx + r * 0.24f, cy + r * 0.15f)
        }
        canvas.drawPath(phonePath, stroke)
    }

    private fun drawTelegramIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, fill: Paint) {
        fill.color = 0xFF229ED9.toInt()
        canvas.drawCircle(cx, cy, r, fill)
        fill.color = Color.WHITE
        val plane = Path().apply {
            moveTo(cx - r * 0.52f, cy + r * 0.02f)
            lineTo(cx + r * 0.48f, cy - r * 0.38f)
            lineTo(cx + r * 0.26f, cy + r * 0.46f)
            lineTo(cx - r * 0.06f, cy + r * 0.20f)
            lineTo(cx - r * 0.16f, cy + r * 0.38f)
            lineTo(cx - r * 0.20f, cy + r * 0.12f)
            close()
        }
        canvas.drawPath(plane, fill)
    }

    private fun drawInstagramIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, fill: Paint, stroke: Paint) {
        fill.color = 0xFFE1306C.toInt()
        val outer = RectF(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(outer, r * 0.45f, r * 0.45f, fill)
        stroke.color = Color.WHITE
        stroke.strokeWidth = r * 0.15f
        val inner = RectF(cx - r * 0.62f, cy - r * 0.62f, cx + r * 0.62f, cy + r * 0.62f)
        canvas.drawRoundRect(inner, r * 0.3f, r * 0.3f, stroke)
        canvas.drawCircle(cx, cy, r * 0.27f, stroke)
        fill.color = Color.WHITE
        canvas.drawCircle(cx + r * 0.34f, cy - r * 0.34f, r * 0.09f, fill)
    }

    private fun hasAnyChannelIcon(template: InvoiceTemplate): Boolean =
        template.showPhoneIcon || template.showSmsIcon || template.showWhatsappIcon || template.showTelegramIcon

    private fun drawContactRowLeft(
        canvas: Canvas,
        template: InvoiceTemplate,
        useFa: Boolean,
        xLeft: Float,
        yTop: Float,
        maxWidth: Float,
        textPaint: TextPaint,
        fillPaint: Paint,
        strokePaint: Paint
    ): Float {
        val phones = if (template.showBusinessPhone) template.businessPhones() else emptyList()
        val showPhone = phones.isNotEmpty()
        val igHandle = if (template.showInstagram) normalizeHandle(template.instagramHandle) else ""
        if (!showPhone && igHandle.isBlank()) return 0f

        var curY = yTop
        val iconRadius = textPaint.textSize * 0.52f
        val iconGap = iconRadius * 2f + 2.8f

        if (showPhone) {
            val iconsCount = listOf(
                template.showPhoneIcon,
                template.showSmsIcon,
                template.showWhatsappIcon,
                template.showTelegramIcon
            ).count { it }
            val iconsTotalW = if (iconsCount > 0) iconsCount * iconGap + 2.5f else 0f

            phones.forEachIndexed { idx, rawPhone ->
                val phoneStr = Formatters.formatDigits(rawPhone, useFa)
                val rowIconsW = if (idx == 0) iconsTotalW else 0f
                val rowH = max(textPaint.textSize * 1.32f, if (idx == 0) iconRadius * 2.15f else textPaint.textSize * 1.32f)
                val cy = curY + rowH / 2f

                var iconCx = xLeft + iconRadius
                if (idx == 0) {
                    if (template.showPhoneIcon) {
                        drawPhoneIcon(canvas, iconCx, cy, iconRadius, fillPaint, strokePaint, Color.WHITE)
                        iconCx += iconGap
                    }
                    if (template.showSmsIcon) {
                        drawSmsIcon(canvas, iconCx, cy, iconRadius, fillPaint)
                        iconCx += iconGap
                    }
                    if (template.showWhatsappIcon) {
                        drawWhatsappIcon(canvas, iconCx, cy, iconRadius, fillPaint, strokePaint)
                        iconCx += iconGap
                    }
                    if (template.showTelegramIcon) {
                        drawTelegramIcon(canvas, iconCx, cy, iconRadius, fillPaint)
                        iconCx += iconGap
                    }
                }

                val textLeftPos = (xLeft + rowIconsW).coerceAtMost(xLeft + maxWidth)
                canvas.drawText(phoneStr, textLeftPos, cy + textPaint.textSize * 0.34f, textPaint)
                curY += rowH + 1.8f
            }
        }

        if (igHandle.isNotBlank()) {
            val iconW = iconRadius * 2f + 3.5f
            val rowH = max(textPaint.textSize * 1.32f, iconRadius * 2.15f)
            val cy = curY + rowH / 2f

            drawInstagramIcon(canvas, xLeft + iconRadius, cy, iconRadius, fillPaint, strokePaint)
            canvas.drawText(igHandle, xLeft + iconW, cy + textPaint.textSize * 0.34f, textPaint)
            curY += rowH + 1.8f
        }

        return curY - yTop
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
        val actualPageW = paperSize.widthPt.toFloat()
        val actualPageH = paperSize.heightPt.toFloat()
        val pageW = PaperSize.A4.widthPt.toFloat()
        val pageH = PaperSize.A4.heightPt.toFloat()
        val scaleX = actualPageW / pageW
        val scaleY = actualPageH / pageH
        val isA5 = false
        val margin = 32f
        val contentW = pageW - margin * 2f
        val scale = template.fontScalePreset.factor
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

        fun drawLtrText(
            canvas: Canvas,
            text: String,
            xLeft: Float,
            yTop: Float,
            width: Float,
            paint: TextPaint,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
            maxLines: Int = 1
        ): Float {
            if (text.isEmpty() || width <= 4f) return 0f
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt())
                .setAlignment(align)
                .setTextDirection(TextDirectionHeuristics.LTR)
                .setIncludePad(false)
                .setMaxLines(maxLines)
                .setLineSpacing(1.2f, 1.12f)
                .build()
            canvas.withTranslation(xLeft, yTop) {
                layout.draw(this)
            }
            return layout.height.toFloat()
        }

        // Table columns (right to left visually in RTL)
        val colIdxW = contentW * 0.06f
        val colQtyW = contentW * 0.10f
        val colUsdW = if (template.showUsdPrices) contentW * 0.13f else 0f
        val colUnitW = contentW * 0.18f
        val colTotalW = contentW * 0.21f
        val colTitleW = contentW - colIdxW - colQtyW - colUsdW - colUnitW - colTotalW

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
        val totalLeft = margin

        val bottomLimit = pageH - margin - (if (isA5) 16f else 22f)

        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(paperSize.widthPt, paperSize.heightPt, pageNum).create())
        var canvas = page.canvas

        fun startPageBackground(c: Canvas) {
            if (paperSize != PaperSize.A4) {
                c.scale(scaleX, scaleY)
            }
            fillPaint.color = palette.bg
            c.drawRect(0f, 0f, pageW, pageH, fillPaint)
            if (template.headerStyle == HeaderStyle.MODERN) {
                fillPaint.color = palette.accent
                c.drawRect(0f, 0f, pageW, 7f, fillPaint)
            }
        }

        fun drawFooterPageNumber(c: Canvas, pNum: Int) {
            val footerPaint = makeTextPaint(7.5f, palette.textSecondary)
            val label = "صفحه ${Formatters.formatNumber(pNum, useFa)}  |  ${paperSize.label}"
            drawRtlText(c, label, margin, pageH - margin - 12f, contentW, footerPaint, Layout.Alignment.ALIGN_CENTER, maxLines = 1)
        }

        startPageBackground(canvas)
        var cursorY = margin + (if (template.headerStyle == HeaderStyle.MODERN) 4f else 0f)

        // ===== HEADER =====
        val titlePaint = makeTextPaint(16.5f, palette.textPrimary, bold = true)
        val subPaint = makeTextPaint(9.2f, palette.textSecondary)
        val metaLabelPaint = makeTextPaint(8.4f, palette.textSecondary)
        val metaValuePaint = makeTextPaint(9.2f, palette.textPrimary, bold = true)
        val contactPaint = makeTextPaint(8.6f, palette.textPrimary)

        val showTitle = template.showBusinessName && template.businessName.isNotBlank()
        val logoBitmap = if (template.showBusinessLogo && template.businessLogoPath.isNotBlank()) {
            runCatching {
                val f = File(template.businessLogoPath)
                if (f.exists()) android.graphics.BitmapFactory.decodeFile(f.absolutePath) else null
            }.getOrNull()
        } else null
        val logoSize = if (isA5) 34f else 44f
        val logoGap = if (isA5) 7f else 9f

        // Helper: draws optional logo anchored to the RIGHT edge of the RTL identity block
        fun drawHeaderLogoRight(c: Canvas, rightEdgeX: Float, topY: Float): Float {
            val bmp = logoBitmap ?: return 0f
            val ratio = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
            val drawW: Float
            val drawH: Float
            if (ratio >= 1f) {
                drawW = logoSize
                drawH = (logoSize / ratio).coerceAtLeast(1f)
            } else {
                drawH = logoSize
                drawW = (logoSize * ratio).coerceAtLeast(1f)
            }
            val offsetY = topY + (logoSize - drawH) / 2f
            val drawLeft = rightEdgeX - drawW
            val dst = RectF(drawLeft, offsetY, rightEdgeX, offsetY + drawH)
            c.drawBitmap(bmp, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            return logoSize + logoGap
        }

        // Shared left-aligned LTR contact + economic code stack helper
        fun drawLeftMetaContacts(
            c: Canvas,
            xLeft: Float,
            startY: Float,
            colW: Float
        ): Float {
            var y = startY
            y += drawContactRowLeft(
                c, template, useFa, xLeft, y, colW, contactPaint, fillPaint, strokePaint
            )
            if (template.economicCode.isNotBlank()) {
                val codeText = Formatters.formatDigits(template.economicCode, useFa)
                y += drawLtrText(c, codeText, xLeft, y + 1f, colW, metaLabelPaint, Layout.Alignment.ALIGN_NORMAL, 1) + 1f
            }
            return y - startY
        }

        // Shared right-aligned RTL store identity helper (optional logo on far right)
        fun drawRightIdentity(
            c: Canvas,
            rightEdgeX: Float,
            topY: Float,
            maxColW: Float,
            headingPaint: TextPaint,
            maxTitleLines: Int = 2
        ): Float {
            val logoShift = drawHeaderLogoRight(c, rightEdgeX, topY)
            val textRight = rightEdgeX - logoShift
            val textW = (maxColW - logoShift).coerceAtLeast(40f)
            val textLeft = textRight - textW
            var y = topY
            if (showTitle) {
                y += drawRtlText(c, template.businessName, textLeft, y, textW, headingPaint, Layout.Alignment.ALIGN_NORMAL, maxLines = maxTitleLines) + 2.5f
            }
            if (template.businessSubtitle.isNotBlank()) {
                y += drawRtlText(c, template.businessSubtitle, textLeft, y, textW, subPaint, Layout.Alignment.ALIGN_NORMAL, maxLines = 1) + 2.5f
            }
            if (template.businessAddress.isNotBlank()) {
                y += drawRtlText(c, template.businessAddress, textLeft, y, textW, metaLabelPaint, Layout.Alignment.ALIGN_NORMAL, maxLines = 2) + 1.5f
            }
            val logoBottom = if (logoShift > 0f) topY + logoSize else topY
            return max(y, logoBottom) - topY
        }

        val isDarkPdf = template.pdfTheme == PdfTheme.OLED_DARK
        val modernTitlePaint = makeTextPaint(17.5f, palette.textPrimary, bold = true)
        val minimalTitlePaint = makeTextPaint(18f, palette.textPrimary, bold = true)
        val invNumText = Formatters.formatDigits(invoice.invoiceNumber, useFa)
        val invDateText = Formatters.formatDigits(invoice.jalaliDate, useFa)

        when (template.headerStyle) {
            HeaderStyle.MODERN -> {
                // Stripe/Linear-inspired modern header:
                // LEFT (LTR): crisp soft-tinted invoice badge + left-aligned phones/@instagram/code
                // RIGHT (RTL): logo (far right) + business name, subtitle, address
                val leftColW = contentW * 0.37f
                val colGap = 16f
                val rightColW = contentW - leftColW - colGap
                val rightEdge = margin + contentW

                val badgeH = 56f
                val badgeRect = RectF(margin, cursorY, margin + leftColW, cursorY + badgeH)
                if (isDarkPdf) {
                    fillPaint.color = palette.accent
                    canvas.drawRoundRect(badgeRect, 7f, 7f, fillPaint)
                    val bTitle = makeTextPaint(9.5f, palette.onAccent, bold = true)
                    val bNum = makeTextPaint(10.5f, palette.onAccent, bold = true)
                    val bDate = makeTextPaint(8.0f, palette.onAccent)
                    drawRtlText(canvas, "فاکتور فروش", badgeRect.left + 9f, badgeRect.top + 6f, badgeRect.width() - 18f, bTitle, Layout.Alignment.ALIGN_OPPOSITE, 1)
                    drawLtrText(canvas, invNumText, badgeRect.left + 9f, badgeRect.top + 22f, badgeRect.width() - 18f, bNum, Layout.Alignment.ALIGN_NORMAL, 1)
                    drawLtrText(canvas, invDateText, badgeRect.left + 9f, badgeRect.top + 38f, badgeRect.width() - 18f, bDate, Layout.Alignment.ALIGN_NORMAL, 1)
                } else {
                    // Ink-saving tinted card with a sharp left accent bar
                    fillPaint.color = blendRgb(Color.WHITE, palette.accent, 0.08f)
                    canvas.drawRoundRect(badgeRect, 7f, 7f, fillPaint)
                    strokePaint.color = blendRgb(palette.border, palette.accent, 0.35f)
                    strokePaint.strokeWidth = 0.8f
                    canvas.drawRoundRect(badgeRect, 7f, 7f, strokePaint)
                    fillPaint.color = palette.accent
                    canvas.drawRoundRect(RectF(badgeRect.left, badgeRect.top + 6f, badgeRect.left + 3.2f, badgeRect.bottom - 6f), 2f, 2f, fillPaint)

                    val bTitle = makeTextPaint(8.2f, palette.textSecondary, bold = true)
                    val bNum = makeTextPaint(10.8f, palette.textPrimary, bold = true)
                    val bDate = makeTextPaint(8.2f, palette.textSecondary)
                    drawRtlText(canvas, "فاکتور فروش", badgeRect.left + 10f, badgeRect.top + 6.5f, badgeRect.width() - 18f, bTitle, Layout.Alignment.ALIGN_OPPOSITE, 1)
                    drawLtrText(canvas, invNumText, badgeRect.left + 10f, badgeRect.top + 21f, badgeRect.width() - 18f, bNum, Layout.Alignment.ALIGN_NORMAL, 1)
                    drawLtrText(canvas, invDateText, badgeRect.left + 10f, badgeRect.top + 38f, badgeRect.width() - 18f, bDate, Layout.Alignment.ALIGN_NORMAL, 1)
                }

                val leftContactsH = drawLeftMetaContacts(canvas, margin, badgeRect.bottom + 6f, leftColW)
                val leftBottom = badgeRect.bottom + 6f + leftContactsH
                val rightH = drawRightIdentity(canvas, rightEdge, cursorY + 2f, rightColW, modernTitlePaint, maxTitleLines = 2)
                val rightBottom = cursorY + 2f + rightH

                cursorY = max(leftBottom, rightBottom) + 12f
            }

            HeaderStyle.CLASSIC -> {
                // Swiss executive framed header:
                // Crisp outer frame + thin vertical rule separating LEFT (LTR metadata) and RIGHT (RTL identity)
                val boxStart = cursorY
                val innerPad = 12f
                val innerW = contentW - innerPad * 2f
                val leftColW = innerW * 0.37f
                val divGap = 14f
                val rightColW = innerW - leftColW - divGap * 2f
                val topY = cursorY + innerPad
                val leftX = margin + innerPad
                val rightEdge = margin + contentW - innerPad

                // Framed invoice number/date box on the LEFT
                val docH = 50f
                val docRect = RectF(leftX, topY, leftX + leftColW, topY + docH)
                strokePaint.color = palette.accent
                strokePaint.strokeWidth = 1.15f
                canvas.drawRoundRect(docRect, 5f, 5f, strokePaint)

                val cTitle = makeTextPaint(8.0f, palette.textSecondary, bold = true)
                val cNum = makeTextPaint(10.0f, palette.textPrimary, bold = true)
                val cDate = makeTextPaint(8.0f, palette.textSecondary)
                drawRtlText(canvas, "فاکتور فروش", docRect.left + 8f, docRect.top + 5.5f, docRect.width() - 16f, cTitle, Layout.Alignment.ALIGN_OPPOSITE, 1)
                drawLtrText(canvas, invNumText, docRect.left + 8f, docRect.top + 19f, docRect.width() - 16f, cNum, Layout.Alignment.ALIGN_NORMAL, 1)
                drawLtrText(canvas, invDateText, docRect.left + 8f, docRect.top + 34.5f, docRect.width() - 16f, cDate, Layout.Alignment.ALIGN_NORMAL, 1)

                val leftContactsH = drawLeftMetaContacts(canvas, leftX, docRect.bottom + 6f, leftColW)
                val leftBottom = docRect.bottom + 6f + leftContactsH

                val rightH = drawRightIdentity(canvas, rightEdge, topY + 2f, rightColW, titlePaint, maxTitleLines = 2)
                val rightBottom = topY + 2f + rightH

                val boxBottom = max(leftBottom, rightBottom) + innerPad

                // Thin vertical divider between LTR metadata & RTL identity columns
                val sepX = leftX + leftColW + divGap
                strokePaint.color = palette.border
                strokePaint.strokeWidth = 0.7f
                canvas.drawLine(sepX, boxStart + 10f, sepX, boxBottom - 10f, strokePaint)

                // Outer frame
                strokePaint.color = palette.border
                strokePaint.strokeWidth = 0.95f
                canvas.drawRoundRect(RectF(margin, boxStart, margin + contentW, boxBottom), 6f, 6f, strokePaint)
                cursorY = boxBottom + 12f
            }

            HeaderStyle.MINIMAL -> {
                // Ultra-clean European typographic minimal header:
                // Generous breathing room, LEFT (LTR invoice meta + contacts), RIGHT (RTL store identity), thin accent underline
                val topY = cursorY + 4f
                val leftColW = contentW * 0.37f
                val colGap = 16f
                val rightColW = contentW - leftColW - colGap
                val rightEdge = margin + contentW

                var leftY = topY
                val mNumPaint = makeTextPaint(11.5f, palette.textPrimary, bold = true)
                val mDatePaint = makeTextPaint(8.4f, palette.textSecondary)
                leftY += drawLtrText(canvas, invNumText, margin, leftY, leftColW, mNumPaint, Layout.Alignment.ALIGN_NORMAL, 1) + 2f
                leftY += drawLtrText(canvas, invDateText, margin, leftY, leftColW, mDatePaint, Layout.Alignment.ALIGN_NORMAL, 1) + 5f
                leftY += drawLeftMetaContacts(canvas, margin, leftY, leftColW)

                val rightH = drawRightIdentity(canvas, rightEdge, topY, rightColW, minimalTitlePaint, maxTitleLines = 2)
                val rightBottom = topY + rightH

                val lineY = max(leftY, rightBottom) + 8f
                fillPaint.color = palette.accent
                canvas.drawRect(margin, lineY, margin + contentW, lineY + 1.8f, fillPaint)
                cursorY = lineY + 12f
            }
        }
        logoBitmap?.let { if (!it.isRecycled) it.recycle() }

        // ===== CUSTOMER & OPTIONAL USD RATE STRIP =====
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

        // ===== TABLE HEADER =====
        val tableHeaderH = if (isA5) 22f else 28f
        val thPaint = makeTextPaint(8.5f, palette.tableHeaderText, bold = true)

        fun drawTableHeader(c: Canvas, yTop: Float): Float {
            val rect = RectF(margin, yTop, margin + contentW, yTop + tableHeaderH)
            fillPaint.color = palette.tableHeaderBg
            c.drawRoundRect(rect, 5f, 5f, fillPaint)
            if (template.pdfTheme != PdfTheme.OLED_DARK) {
                // Thin bottom accent rule replaces heavy black fill for ink-saving prints
                fillPaint.color = palette.accent
                c.drawRect(margin + 2f, yTop + tableHeaderH - 1.5f, margin + contentW - 2f, yTop + tableHeaderH, fillPaint)
            }
            val ty = yTop + (tableHeaderH - thPaint.textSize) / 2f - 1f

            drawRtlText(c, "ردیف", idxLeft + 2f, ty, colIdxW - 4f, thPaint, Layout.Alignment.ALIGN_CENTER, 1)
            drawRtlText(c, "شرح آیتم", titleLeft + 6f, ty, colTitleW - 12f, thPaint, Layout.Alignment.ALIGN_NORMAL, 1)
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

        val hasDiscount = template.showDiscountAndTax && invoice.discountAmountToman > 0L
        val showProfitRow = invoice.showProfitInInvoice && items.any { it.costUsdUnitPrice > 0.0 }
        val neededBottomH = (if (template.showSignatureBox) (if (isA5) 136f else 175f) else (if (isA5) 95f else 125f)) +
            (if (showProfitRow) 18f else 0f)
        if (cursorY + neededBottomH > bottomLimit) {
            drawFooterPageNumber(canvas, pageNum)
            pdf.finishPage(page)
            pageNum += 1
            page = pdf.startPage(PdfDocument.PageInfo.Builder(paperSize.widthPt, paperSize.heightPt, pageNum).create())
            canvas = page.canvas
            startPageBackground(canvas)
            cursorY = margin + 8f
        }

        // ===== SUMMARY TOTALS BOX + STRIKETHROUGH OFF BADGE =====
        val totalsW = contentW * (if (isA5) 0.54f else 0.46f)
        val notesW = contentW - totalsW - 14f
        val totalsLeft = margin
        val notesLeft = margin + totalsW + 14f

        val rowSummaryLabel = makeTextPaint(8.6f, palette.textSecondary)
        val rowSummaryValue = makeTextPaint(9.0f, palette.textPrimary, bold = true)
        val grandLabelPaint = makeTextPaint(9.5f, palette.onAccent, bold = true)
        val grandValuePaint = makeTextPaint(12f, palette.onAccent, bold = true)

        val preDiscountTotal = if (template.showDiscountAndTax) invoice.subtotalToman + invoice.taxAmountToman else invoice.subtotalToman
        val effDiscountPct = if (preDiscountTotal > 0L && invoice.discountAmountToman > 0L) {
            (invoice.discountAmountToman.toDouble() * 100.0) / preDiscountTotal.toDouble()
        } else invoice.discountPercent

        val summaryRows = buildList {
            add("جمع کل اقلام" to Formatters.formatToman(invoice.subtotalToman, useFa, withUnit = true))
            if (template.showDiscountAndTax && invoice.taxAmountToman > 0L) {
                add("مالیات (${Formatters.formatPercent(invoice.taxPercent, useFa)})" to Formatters.formatToman(invoice.taxAmountToman, useFa, withUnit = true))
            }
            if (hasDiscount) {
                add("مبلغ تخفیف" to "-${Formatters.formatToman(invoice.discountAmountToman, useFa, withUnit = true)}")
            }
            if (showProfitRow) {
                add("میزان سود" to Formatters.formatToman(invoice.profitToman, useFa, withUnit = true))
            }
        }

        val sumRectTop = cursorY
        val sumRowH = if (isA5) 18f else 22f
        val totalStripH = if (hasDiscount) (if (isA5) 44f else 54f) else (if (isA5) 28f else 34f)
        val totalBoxH = summaryRows.size * sumRowH + totalStripH + 8f

        fillPaint.color = palette.cardBg
        canvas.drawRoundRect(RectF(totalsLeft, sumRectTop, totalsLeft + totalsW, sumRectTop + totalBoxH), 8f, 8f, fillPaint)
        strokePaint.color = palette.border
        strokePaint.strokeWidth = 0.7f
        canvas.drawRoundRect(RectF(totalsLeft, sumRectTop, totalsLeft + totalsW, sumRectTop + totalBoxH), 8f, 8f, strokePaint)

        var sy = sumRectTop + 6f
        summaryRows.forEach { (label, value) ->
            drawRtlText(canvas, label, totalsLeft + totalsW * 0.45f, sy + 2f, totalsW * 0.50f, rowSummaryLabel, Layout.Alignment.ALIGN_NORMAL, 1)
            drawRtlText(canvas, value, totalsLeft + 8f, sy + 2f, totalsW * 0.48f, rowSummaryValue, Layout.Alignment.ALIGN_OPPOSITE, 1)
            sy += sumRowH
        }

        val grandRect = RectF(totalsLeft, sumRectTop + totalBoxH - totalStripH, totalsLeft + totalsW, sumRectTop + totalBoxH)
        fillPaint.color = palette.accent
        canvas.drawRoundRect(grandRect, 8f, 8f, fillPaint)

        if (hasDiscount) {
            // Top line inside final block: strikethrough original total (after tax) + "XX% OFF" badge
            val strikeText = Formatters.formatToman(preDiscountTotal, useFa, withUnit = true)
            val strikePaint = makeTextPaint(8.8f, palette.onAccent, bold = false).apply {
                alpha = 185
            }
            val offText = Formatters.formatOffBadge(effDiscountPct)
            val offPaint = makeTextPaint(7.8f, palette.discountBadgeText, bold = true)

            val strikeW = strikePaint.measureText(strikeText)
            val offTextW = offPaint.measureText(offText)
            val badgePadH = if (isA5) 5f else 7f
            val badgeH = if (isA5) 13f else 16f
            val badgeW = offTextW + badgePadH * 2f

            val topRowY = grandRect.top + (if (isA5) 7f else 9f)
            val badgeLeft = grandRect.left + 8f
            val badgeRect = RectF(badgeLeft, topRowY, badgeLeft + badgeW, topRowY + badgeH)
            fillPaint.color = palette.discountBadgeBg
            canvas.drawRoundRect(badgeRect, 4f, 4f, fillPaint)
            canvas.drawText(offText, badgeLeft + badgePadH, badgeRect.centerY() + offPaint.textSize * 0.34f, offPaint)

            val strikeX = badgeRect.right + 7f
            val strikeBaseline = badgeRect.centerY() + strikePaint.textSize * 0.34f
            canvas.drawText(strikeText, strikeX, strikeBaseline, strikePaint)

            // Crisp diagonal/horizontal strike line across original price
            strokePaint.color = palette.discountBadgeBg
            strokePaint.strokeWidth = if (isA5) 1.0f else 1.3f
            val lineY = strikeBaseline - strikePaint.textSize * 0.32f
            canvas.drawLine(strikeX - 2f, lineY, strikeX + strikeW + 2f, lineY, strokePaint)

            // Bottom line inside final block: new payable price!
            val newY = badgeRect.bottom + (if (isA5) 5f else 7f)
            drawRtlText(canvas, "قابل پرداخت", grandRect.left + totalsW * 0.58f, newY + 2f, totalsW * 0.36f, grandLabelPaint, Layout.Alignment.ALIGN_NORMAL, 1)
            drawRtlText(
                canvas,
                Formatters.formatToman(invoice.totalToman, useFa, withUnit = true),
                grandRect.left + 8f,
                newY,
                totalsW * 0.58f,
                grandValuePaint,
                Layout.Alignment.ALIGN_OPPOSITE,
                1
            )
        } else {
            val gy = grandRect.top + (totalStripH - grandValuePaint.textSize) / 2f - 1f
            drawRtlText(canvas, "قابل پرداخت", grandRect.left + totalsW * 0.58f, gy + 1f, totalsW * 0.36f, grandLabelPaint, Layout.Alignment.ALIGN_NORMAL, 1)
            drawRtlText(
                canvas,
                Formatters.formatToman(invoice.totalToman, useFa, withUnit = true),
                grandRect.left + 8f,
                gy,
                totalsW * 0.58f,
                grandValuePaint,
                Layout.Alignment.ALIGN_OPPOSITE,
                1
            )
        }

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
