package com.example.pdf

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.PaperSize
import com.example.data.model.PaperTexture
import com.example.util.Formatters
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class EncodedImageResult(
    val file: File,
    val bitmap: Bitmap,
    val sizeBytes: Long,
    val quality: Int,
    val widthPx: Int,
    val heightPx: Int
)

object InvoiceExportHelper {

    /**
     * Renders PDF pages to crisp ARGB_8888 bitmaps on a solid white background.
     * Uses RENDER_MODE_FOR_DISPLAY for fast rendering and sharp text edges.
     */
    fun renderPdfPagesToBitmaps(file: File, targetWidthPx: Int = 1080): List<Bitmap> {
        val result = mutableListOf<Bitmap>()
        val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        PdfRenderer(fd).use { renderer ->
            for (i in 0 until renderer.pageCount) {
                renderer.openPage(i).use { page ->
                    val ratio = targetWidthPx.toFloat() / page.width.toFloat()
                    val h = (page.height * ratio).toInt().coerceAtLeast(1)
                    val bmp = Bitmap.createBitmap(targetWidthPx, h, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    result.add(bmp)
                }
            }
        }
        return result
    }

    /**
     * Combines one or more rendered PDF page bitmaps into a single shareable sheet bitmap,
     * safely bounded in total height to avoid excessive memory usage on long invoices.
     */
    fun stitchPagesToSingleBitmap(
        pages: List<Bitmap>,
        maxWidthPx: Int = 1440,
        maxTotalHeightPx: Int = 5200
    ): Bitmap {
        require(pages.isNotEmpty()) { "No pages to stitch" }
        if (pages.size == 1) {
            val single = pages.first()
            val scale = if (single.width > maxWidthPx) maxWidthPx.toFloat() / single.width.toFloat() else 1f
            val hScale = if ((single.height * scale) > maxTotalHeightPx) {
                maxTotalHeightPx.toFloat() / single.height.toFloat()
            } else {
                scale
            }
            return if (hScale < 0.999f) {
                Bitmap.createScaledBitmap(
                    single,
                    (single.width * hScale).roundToInt().coerceAtLeast(1),
                    (single.height * hScale).roundToInt().coerceAtLeast(1),
                    true
                )
            } else {
                single.copy(Bitmap.Config.ARGB_8888, false)
            }
        }

        val gapPx = 28
        val rawWidth = pages.maxOf { it.width }.coerceAtMost(maxWidthPx)
        val rawHeights = pages.map { page ->
            val ratio = rawWidth.toFloat() / page.width.toFloat()
            (page.height * ratio).roundToInt().coerceAtLeast(1)
        }
        val rawTotalHeight = rawHeights.sum() + gapPx * (pages.size - 1)
        val fitScale = if (rawTotalHeight > maxTotalHeightPx) {
            maxTotalHeightPx.toFloat() / rawTotalHeight.toFloat()
        } else {
            1f
        }
        val finalWidth = (rawWidth * fitScale).roundToInt().coerceAtLeast(1)
        val finalGap = max(8, (gapPx * fitScale).roundToInt())
        val finalHeights = rawHeights.map { (it * fitScale).roundToInt().coerceAtLeast(1) }
        val finalHeight = finalHeights.sum() + finalGap * (pages.size - 1)

        val canvasBitmap = Bitmap.createBitmap(finalWidth, finalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(canvasBitmap)
        canvas.drawColor(android.graphics.Color.parseColor("#ECEFF3"))

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#D0D7E2")
            strokeWidth = 2f
        }
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        var y = 0
        pages.forEachIndexed { index, page ->
            val destH = finalHeights[index]
            val dst = android.graphics.Rect(0, y, finalWidth, y + destH)
            canvas.drawBitmap(page, null, dst, bitmapPaint)
            if (index < pages.lastIndex) {
                val sepY = y + destH + (finalGap / 2f)
                canvas.drawLine(24f, sepY, finalWidth - 24f, sepY, dividerPaint)
            }
            y += destH + finalGap
        }
        return canvasBitmap
    }

    /**
     * Maps continuous silky slider position [0f..1f] to optimal native JPEG (quality, scaleFactor).
     * Keeps full crisp resolution above 0.35 and smoothly tapers scale below 0.35 so file size
     * responds smoothly and dramatically across the entire slider travel.
     */
    fun sliderToJpegParams(sliderValue: Float): Pair<Int, Float> {
        val v = sliderValue.coerceIn(0f, 1f)
        return if (v >= 0.35f) {
            val t = (v - 0.35f) / 0.65f
            val quality = (50f + t * 48f).roundToInt().coerceIn(50, 98)
            quality to 1f
        } else {
            val t = v / 0.35f
            val quality = (24f + t * 26f).roundToInt().coerceIn(24, 50)
            val scale = 0.56f + t * 0.44f
            quality to scale.coerceIn(0.56f, 1f)
        }
    }

    /**
     * Applies a lightweight, procedurally generated paper texture (from modern matte to aged vintage)
     * using MULTIPLY blending so invoice text stays razor sharp.
     */
    fun applyPaperTexture(source: Bitmap, texture: PaperTexture): Bitmap {
        if (texture == PaperTexture.NONE) return source
        val w = source.width
        val h = source.height
        val out = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(out)

        // Generate a crisp tileable 256x256 paper grain bitmap deterministically (fast, zero assets)
        val tileSize = 256
        val tile = Bitmap.createBitmap(tileSize, tileSize, Bitmap.Config.ARGB_8888)
        val tileCanvas = Canvas(tile)
        val baseTint = when (texture) {
            PaperTexture.MODERN_MATTE -> android.graphics.Color.rgb(248, 249, 251)
            PaperTexture.LINEN -> android.graphics.Color.rgb(246, 244, 238)
            PaperTexture.CLASSIC_CREAM -> android.graphics.Color.rgb(248, 240, 220)
            PaperTexture.VINTAGE -> android.graphics.Color.rgb(238, 222, 192)
            PaperTexture.NONE -> android.graphics.Color.WHITE
        }
        tileCanvas.drawColor(baseTint)

        val grainPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        var seed = 13379L
        fun nextRand(): Float {
            seed = (seed * 6364136223846793005L + 1442695040888963407L)
            return ((seed ushr 33).toInt() and 0x7FFFFFFF) / Int.MAX_VALUE.toFloat()
        }

        val speckleCount = when (texture) {
            PaperTexture.MODERN_MATTE -> 1400
            PaperTexture.LINEN -> 1100
            PaperTexture.CLASSIC_CREAM -> 1800
            PaperTexture.VINTAGE -> 2600
            PaperTexture.NONE -> 0
        }
        for (i in 0 until speckleCount) {
            val x = nextRand() * tileSize
            val y = nextRand() * tileSize
            val dark = nextRand() > 0.45f
            val alpha = when (texture) {
                PaperTexture.MODERN_MATTE -> (nextRand() * 14f).toInt()
                PaperTexture.LINEN -> (nextRand() * 16f).toInt()
                PaperTexture.CLASSIC_CREAM -> (nextRand() * 20f).toInt()
                PaperTexture.VINTAGE -> (nextRand() * 34f).toInt()
                PaperTexture.NONE -> 0
            }
            grainPaint.color = if (dark) {
                android.graphics.Color.argb(alpha, 98, 76, 48)
            } else {
                android.graphics.Color.argb(alpha / 2, 255, 252, 245)
            }
            val r = if (texture == PaperTexture.VINTAGE && i % 37 == 0) 1.5f + nextRand() * 1.6f else 0.7f + nextRand() * 0.9f
            tileCanvas.drawCircle(x, y, r, grainPaint)
        }

        if (texture == PaperTexture.LINEN) {
            val weavePaint = Paint().apply { strokeWidth = 1f }
            for (pos in 0 until tileSize step 4) {
                weavePaint.color = android.graphics.Color.argb(14, 120, 110, 95)
                tileCanvas.drawLine(0f, pos.toFloat(), tileSize.toFloat(), pos.toFloat(), weavePaint)
                weavePaint.color = android.graphics.Color.argb(10, 120, 110, 95)
                tileCanvas.drawLine(pos.toFloat(), 0f, pos.toFloat(), tileSize.toFloat(), weavePaint)
            }
        } else if (texture == PaperTexture.CLASSIC_CREAM || texture == PaperTexture.VINTAGE) {
            // Subtle laid horizontal paper fibers
            val fiberPaint = Paint().apply { strokeWidth = 0.8f }
            val step = if (texture == PaperTexture.VINTAGE) 6 else 8
            val alpha = if (texture == PaperTexture.VINTAGE) 16 else 10
            for (y in 0 until tileSize step step) {
                fiberPaint.color = android.graphics.Color.argb(alpha, 110, 82, 50)
                tileCanvas.drawLine(0f, y.toFloat(), tileSize.toFloat(), y.toFloat(), fiberPaint)
            }
        }

        val multiplyPaint = Paint().apply {
            shader = android.graphics.BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
            xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), multiplyPaint)

        // Vintage warm aged edge vignette using SRC_OVER so alpha stays 255 everywhere
        // (PorterDuff.Mode.MULTIPLY with transparent stops zeroes out RGB/alpha and turns JPEGs black!)
        if (texture == PaperTexture.VINTAGE || texture == PaperTexture.CLASSIC_CREAM) {
            val cx = w / 2f
            val cy = h / 2f
            val radius = max(w, h) * 0.72f
            val edgeAlpha = if (texture == PaperTexture.VINTAGE) 58 else 22
            val vigPaint = Paint().apply {
                shader = RadialGradient(
                    cx,
                    cy,
                    radius,
                    intArrayOf(
                        android.graphics.Color.argb(0, 168, 128, 72),
                        android.graphics.Color.argb(edgeAlpha / 3, 155, 115, 65),
                        android.graphics.Color.argb(edgeAlpha, 120, 82, 38)
                    ),
                    floatArrayOf(0.55f, 0.82f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), vigPaint)
        }

        tile.recycle()
        return out
    }

    /**
     * Encodes the source invoice bitmap using Android's built-in hardware/native JPEG encoder
     * (libjpeg-turbo), writes the exact file to cache, and decodes the JPEG bytes back into a
     * Bitmap so the live preview reflects the true output quality and sharpness.
     */
    fun encodeJpegPreview(
        context: Context,
        sourceBitmap: Bitmap,
        invoiceNumber: String,
        sliderValue: Float,
        paperSize: PaperSize,
        paperTexture: PaperTexture = PaperTexture.NONE
    ): EncodedImageResult {
        val (quality, scale) = sliderToJpegParams(sliderValue)
        val scaledBitmap = if (scale < 0.995f) {
            val w = (sourceBitmap.width * scale).roundToInt().coerceAtLeast(1)
            val h = (sourceBitmap.height * scale).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(sourceBitmap, w, h, true)
        } else {
            sourceBitmap
        }
        val texturedBitmap = applyPaperTexture(scaledBitmap, paperTexture)

        val baos = ByteArrayOutputStream(256 * 1024)
        texturedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        val bytes = baos.toByteArray()
        val widthPx = texturedBitmap.width
        val heightPx = texturedBitmap.height
        if (texturedBitmap !== scaledBitmap && texturedBitmap !== sourceBitmap && !texturedBitmap.isRecycled) {
            texturedBitmap.recycle()
        }
        if (scaledBitmap !== sourceBitmap && !scaledBitmap.isRecycled) {
            scaledBitmap.recycle()
        }

        val outDir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeNumber = invoiceNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "factor" }
        val outFile = File(outDir, "invoice_${safeNumber}_${paperSize.name}.jpg")
        FileOutputStream(outFile).use { it.write(bytes) }

        val previewBmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: sourceBitmap.copy(Bitmap.Config.RGB_565, false)

        return EncodedImageResult(
            file = outFile,
            bitmap = previewBmp,
            sizeBytes = bytes.size.toLong(),
            quality = quality,
            widthPx = widthPx,
            heightPx = heightPx
        )
    }

    fun formatFileSize(bytes: Long, usePersianDigits: Boolean): String {
        val safeBytes = bytes.coerceAtLeast(0L)
        val raw = when {
            safeBytes >= 1024L * 1024L -> {
                String.format(Locale.US, "%.2f MB", safeBytes / (1024.0 * 1024.0))
            }
            safeBytes >= 1024L -> {
                val kb = (safeBytes / 1024.0).roundToInt().coerceAtLeast(1)
                "$kb KB"
            }
            else -> "$safeBytes B"
        }
        return Formatters.formatDigits(raw, usePersianDigits)
    }

    fun sharePdf(context: Context, file: File, invoiceNumber: String) {
        val authority = context.getString(R.string.provider_authority)
        val uri = FileProvider.getUriForFile(context, authority, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "فاکتور شماره $invoiceNumber")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "اشتراک‌گذاری فاکتور PDF")
        context.startActivity(chooser)
    }

    fun shareImage(context: Context, file: File, invoiceNumber: String) {
        val authority = context.getString(R.string.provider_authority)
        val uri = FileProvider.getUriForFile(context, authority, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "فاکتور شماره $invoiceNumber")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "اشتراک‌گذاری تصویر فاکتور")
        context.startActivity(chooser)
    }

    /**
     * Zero-permission gallery save using MediaStore on Android 10+ (API 29+).
     * Callers on API 24-28 should fall back to ActivityResultContracts.CreateDocument("image/jpeg").
     */
    fun saveImageToGallery(context: Context, sourceFile: File, displayName: String): Result<Uri> {
        return runCatching {
            require(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                "MediaStore relative path requires API 29+"
            }
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/FACToR")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("ثبت تصویر در گالری ناموفق بود")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(sourceFile).use { input ->
                        input.copyTo(out)
                    }
                } ?: error("خطا در نوشتن فایل تصویر")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
        }
    }

    fun printOrSavePdf(context: Context, file: File, invoiceNumber: String, paperSize: PaperSize) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val mediaSize = when (paperSize) {
            PaperSize.A4 -> PrintAttributes.MediaSize.ISO_A4
            PaperSize.A5 -> PrintAttributes.MediaSize.ISO_A5
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(mediaSize)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("invoice_${invoiceNumber}_${paperSize.name}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }

        printManager.print("فاکتور $invoiceNumber", adapter, attrs)
    }
}
