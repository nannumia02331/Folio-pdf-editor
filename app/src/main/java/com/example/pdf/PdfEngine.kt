package com.example.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.model.AnnotationType
import com.example.model.CompressionPreset
import com.example.model.PageNumberConfig
import com.example.model.PageOperation
import com.example.model.PageTemplate
import com.example.model.PdfAnnotation
import com.example.model.WatermarkConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object PdfEngine {

    private const val A4_WIDTH = 595
    private const val A4_HEIGHT = 842

    suspend fun getPageCount(file: File): Int = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext 0
        runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                PdfRenderer(fd).use { renderer -> renderer.pageCount }
            }
        }.getOrDefault(0)
    }

    suspend fun renderPageBitmap(
        file: File,
        pageIndex: Int,
        targetWidthPx: Int = 1080,
        rotationDegrees: Int = 0
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null
        runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                PdfRenderer(fd).use { renderer ->
                    if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withContext null
                    renderer.openPage(pageIndex).use { page ->
                        val scale = targetWidthPx.toFloat() / page.width.coerceAtLeast(1)
                        val w = (page.width * scale).toInt().coerceIn(64, 2400)
                        val h = (page.height * scale).toInt().coerceIn(64, 3400)
                        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        if (rotationDegrees % 360 != 0) {
                            val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
                            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                            if (rotated !== bitmap) bitmap.recycle()
                            rotated
                        } else {
                            bitmap
                        }
                    }
                }
            }
        }.getOrNull()
    }

    suspend fun renderForAi(file: File, pageIndex: Int): Bitmap? =
        renderPageBitmap(file, pageIndex, targetWidthPx = 1024)

    suspend fun generateThumbnail(context: Context, pdfFile: File, docId: String): String? =
        withContext(Dispatchers.IO) {
            val bmp = renderPageBitmap(pdfFile, 0, targetWidthPx = 360) ?: return@withContext null
            val thumbDir = File(context.filesDir, "thumbs").apply { mkdirs() }
            val thumbFile = File(thumbDir, "$docId.jpg")
            runCatching {
                FileOutputStream(thumbFile).use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 82, out)
                }
                bmp.recycle()
                thumbFile.absolutePath
            }.getOrNull()
        }

    suspend fun createTemplatePdf(
        outputFile: File,
        template: PageTemplate,
        title: String,
        pageCount: Int = 1
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val pdf = PdfDocument()
            for (i in 0 until pageCount.coerceIn(1, 50)) {
                val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, i + 1).create()
                val page = pdf.startPage(pageInfo)
                drawTemplateBackground(page.canvas, template, title, i + 1, pageCount)
                pdf.finishPage(page)
            }
            outputFile.parentFile?.mkdirs()
            FileOutputStream(outputFile).use { pdf.writeTo(it) }
            pdf.close()
            true
        }.getOrDefault(false)
    }

    private fun drawTemplateBackground(
        canvas: Canvas,
        template: PageTemplate,
        title: String,
        pageNumber: Int,
        totalPages: Int
    ) {
        canvas.drawColor(Color.WHITE)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E3DDD3")
            strokeWidth = 0.8f
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E05219")
            strokeWidth = 2f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#161D29")
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6B7280")
            textSize = 10f
        }

        when (template) {
            PageTemplate.BLANK -> Unit
            PageTemplate.LINED -> {
                var y = 76f
                while (y < A4_HEIGHT - 48) {
                    canvas.drawLine(40f, y, A4_WIDTH - 40f, y, linePaint)
                    y += 26f
                }
                val marginPaint = Paint(linePaint).apply { color = Color.parseColor("#F2B8A2") }
                canvas.drawLine(72f, 52f, 72f, A4_HEIGHT - 48f, marginPaint)
            }
            PageTemplate.GRID -> {
                var x = 36f
                while (x <= A4_WIDTH - 36f) {
                    canvas.drawLine(x, 36f, x, A4_HEIGHT - 36f, linePaint)
                    x += 20f
                }
                var y = 36f
                while (y <= A4_HEIGHT - 36f) {
                    canvas.drawLine(36f, y, A4_WIDTH - 36f, y, linePaint)
                    y += 20f
                }
            }
            PageTemplate.DOTTED -> {
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#CFC7BA")
                }
                var y = 40f
                while (y <= A4_HEIGHT - 40f) {
                    var x = 40f
                    while (x <= A4_WIDTH - 40f) {
                        canvas.drawCircle(x, y, 1.4f, dotPaint)
                        x += 20f
                    }
                    y += 20f
                }
            }
            PageTemplate.MEETING_NOTES -> {
                canvas.drawRect(0f, 0f, A4_WIDTH.toFloat(), 6f, accentPaint)
                canvas.drawText(title.ifBlank { "Meeting Notes" }, 44f, 58f, textPaint)
                canvas.drawText("Date: ___________________   Attendees: _____________________________", 44f, 84f, mutedPaint)
                canvas.drawLine(44f, 96f, A4_WIDTH - 44f, 96f, accentPaint)
                val secPaint = Paint(textPaint).apply { textSize = 12f; color = Color.parseColor("#E05219") }
                canvas.drawText("AGENDA & KEY DISCUSSION", 44f, 126f, secPaint)
                var y = 148f
                while (y < 520f) {
                    canvas.drawLine(44f, y, A4_WIDTH - 44f, y, linePaint)
                    y += 24f
                }
                canvas.drawText("ACTION ITEMS", 44f, 560f, secPaint)
                var ay = 584f
                while (ay < A4_HEIGHT - 60f) {
                    canvas.drawRect(44f, ay - 9f, 54f, ay + 1f, linePaint.apply { style = Paint.Style.STROKE })
                    canvas.drawLine(64f, ay + 2f, A4_WIDTH - 44f, ay + 2f, linePaint)
                    ay += 28f
                }
            }
            PageTemplate.INVOICE -> {
                canvas.drawRect(0f, 0f, A4_WIDTH.toFloat(), 84f, Paint().apply { color = Color.parseColor("#161D29") })
                canvas.drawText("INVOICE", 44f, 50f, Paint(textPaint).apply { color = Color.WHITE; textSize = 26f })
                canvas.drawText(title.ifBlank { "Business Statement" }, 44f, 68f, Paint(mutedPaint).apply { color = Color.parseColor("#D1D5DB") })
                canvas.drawText("Invoice #: INV-2026-001", A4_WIDTH - 200f, 44f, Paint(mutedPaint).apply { color = Color.WHITE; textSize = 11f })
                canvas.drawText("Date: Dec 24, 2026", A4_WIDTH - 200f, 62f, Paint(mutedPaint).apply { color = Color.parseColor("#F26D3D") })
                canvas.drawText("BILL TO", 44f, 124f, Paint(textPaint).apply { textSize = 10f; color = Color.parseColor("#E05219") })
                canvas.drawLine(44f, 146f, 250f, 146f, linePaint)
                canvas.drawLine(44f, 168f, 250f, 168f, linePaint)
                canvas.drawRect(44f, 208f, A4_WIDTH - 44f, 236f, Paint().apply { color = Color.parseColor("#F5F1EB") })
                val th = Paint(textPaint).apply { textSize = 10f }
                canvas.drawText("DESCRIPTION", 56f, 226f, th)
                canvas.drawText("QTY", 350f, 226f, th)
                canvas.drawText("RATE", 415f, 226f, th)
                canvas.drawText("AMOUNT", 488f, 226f, th)
                var ry = 272f
                repeat(8) {
                    canvas.drawLine(44f, ry, A4_WIDTH - 44f, ry, linePaint)
                    ry += 38f
                }
                canvas.drawRect(360f, 608f, A4_WIDTH - 44f, 648f, accentPaint)
                canvas.drawText("TOTAL DUE", 374f, 633f, Paint(textPaint).apply { color = Color.WHITE; textSize = 13f })
                canvas.drawText("Signature / Stamp", 44f, 754f, mutedPaint)
                canvas.drawLine(44f, 738f, 220f, 738f, linePaint)
            }
        }
        if (totalPages > 1) {
            canvas.drawText("$pageNumber / $totalPages", A4_WIDTH - 68f, A4_HEIGHT - 22f, mutedPaint)
        }
    }

    suspend fun createPdfFromImages(
        context: Context,
        imageUris: List<Uri>,
        outputFile: File
    ): Boolean = withContext(Dispatchers.IO) {
        if (imageUris.isEmpty()) return@withContext false
        runCatching {
            val pdf = PdfDocument()
            imageUris.forEachIndexed { idx, uri ->
                val bmp = decodeScaledBitmap(context, uri, maxDim = 1600) ?: return@forEachIndexed
                val fitWidth = A4_WIDTH
                val fitHeight = A4_HEIGHT
                val pageInfo = PdfDocument.PageInfo.Builder(fitWidth, fitHeight, idx + 1).create()
                val page = pdf.startPage(pageInfo)
                page.canvas.drawColor(Color.WHITE)
                val pad = 20f
                val availW = fitWidth - pad * 2
                val availH = fitHeight - pad * 2
                val scale = min(availW / bmp.width, availH / bmp.height)
                val dw = bmp.width * scale
                val dh = bmp.height * scale
                val left = (fitWidth - dw) / 2f
                val top = (fitHeight - dh) / 2f
                page.canvas.drawBitmap(bmp, null, RectF(left, top, left + dw, top + dh), Paint(Paint.FILTER_BITMAP_FLAG))
                pdf.finishPage(page)
                bmp.recycle()
            }
            if (pdf.pages.isEmpty()) {
                pdf.close()
                return@withContext false
            }
            outputFile.parentFile?.mkdirs()
            FileOutputStream(outputFile).use { pdf.writeTo(it) }
            pdf.close()
            true
        }.getOrDefault(false)
    }

    suspend fun createPdfFromBitmap(bitmap: Bitmap, outputFile: File): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                val pdf = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
                val page = pdf.startPage(pageInfo)
                page.canvas.drawColor(Color.WHITE)
                val pad = 16f
                val scale = min((A4_WIDTH - pad * 2) / bitmap.width, (A4_HEIGHT - pad * 2) / bitmap.height)
                val dw = bitmap.width * scale
                val dh = bitmap.height * scale
                val left = (A4_WIDTH - dw) / 2f
                val top = (A4_HEIGHT - dh) / 2f
                page.canvas.drawBitmap(bitmap, null, RectF(left, top, left + dw, top + dh), Paint(Paint.FILTER_BITMAP_FLAG))
                pdf.finishPage(page)
                outputFile.parentFile?.mkdirs()
                FileOutputStream(outputFile).use { pdf.writeTo(it) }
                pdf.close()
                true
            }.getOrDefault(false)
        }

    suspend fun createPdfFromText(
        outputFile: File,
        title: String,
        bodyText: String
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val pdf = PdfDocument()
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#161D29")
                textSize = 11.5f
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#161D29")
                textSize = 18f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val contentWidth = A4_WIDTH - 88
            val layout = StaticLayout.Builder.obtain(
                bodyText.ifBlank { " " }, 0, bodyText.length.coerceAtLeast(1), textPaint, contentWidth
            )
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1.15f)
                .build()

            val linesPerPage = 40
            var currentLine = 0
            var pageNum = 1
            while (currentLine < layout.lineCount || pageNum == 1) {
                val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create()
                val page = pdf.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)
                var topY = 52f
                if (pageNum == 1) {
                    canvas.drawRect(0f, 0f, A4_WIDTH.toFloat(), 5f, Paint().apply { color = Color.parseColor("#E05219") })
                    canvas.drawText(title.take(44), 44f, 54f, titlePaint)
                    canvas.drawLine(44f, 68f, A4_WIDTH - 44f, 68f, Paint().apply { color = Color.parseColor("#E3DDD3"); strokeWidth = 1f })
                    topY = 88f
                }
                val startLine = currentLine
                val endLine = min(startLine + linesPerPage, layout.lineCount)
                canvas.save()
                canvas.translate(44f, topY - (if (startLine < layout.lineCount) layout.getLineTop(startLine) else 0))
                val bottomClip = if (endLine > startLine && endLine - 1 < layout.lineCount) {
                    layout.getLineBottom(endLine - 1).toFloat()
                } else {
                    (A4_HEIGHT - 120).toFloat()
                }
                canvas.clipRect(
                    0f,
                    if (startLine < layout.lineCount) layout.getLineTop(startLine).toFloat() else 0f,
                    contentWidth.toFloat(),
                    bottomClip
                )
                layout.draw(canvas)
                canvas.restore()
                pdf.finishPage(page)
                currentLine = endLine
                if (currentLine >= layout.lineCount) break
                pageNum++
            }
            outputFile.parentFile?.mkdirs()
            FileOutputStream(outputFile).use { pdf.writeTo(it) }
            pdf.close()
            true
        }.getOrDefault(false)
    }

    suspend fun flattenAndSavePdf(
        sourceFile: File,
        outputFile: File,
        annotationsByPage: Map<Int, List<PdfAnnotation>>,
        watermark: WatermarkConfig? = null,
        pageNumbers: PageNumberConfig? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (!sourceFile.exists()) return@withContext false
        runCatching {
            val hasVisualEdits = watermark?.text?.isNotBlank() == true ||
                pageNumbers?.let { it.enabled || it.headerText.isNotBlank() } == true ||
                annotationsByPage.values.flatten().any { it.type != AnnotationType.ATTACHMENT }

            // Fast path: if only interactive attachments or no visual edits exist, skip re-rendering
            if (!hasVisualEdits) {
                outputFile.parentFile?.mkdirs()
                if (sourceFile.canonicalPath != outputFile.canonicalPath) {
                    sourceFile.copyTo(outputFile, overwrite = true)
                }
                return@withContext true
            }

            val tmpFile = File(outputFile.parentFile, "${outputFile.name}.tmp")
            tmpFile.parentFile?.mkdirs()
            ParcelFileDescriptor.open(sourceFile, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                PdfRenderer(fd).use { renderer ->
                    val count = renderer.pageCount
                    if (count <= 0) return@withContext false
                    // Preserve full crisp PDF quality unless user explicitly runs manual Compress PDF
                    val targetMaxSide = 2200f
                    val jpegQuality = 95
                    val baos = ByteArrayOutputStream(256 * 1024)

                    FastJpegPdfWriter(tmpFile, count).use { writer ->
                        for (idx in 0 until count) {
                            renderer.openPage(idx).use { srcPage ->
                                val w = srcPage.width.coerceAtLeast(1)
                                val h = srcPage.height.coerceAtLeast(1)
                                val scale = (targetMaxSide / max(w, h)).coerceIn(1.5f, 2.5f)
                                val bmpW = (w * scale).toInt().coerceIn(64, 2400)
                                val bmpH = (h * scale).toInt().coerceIn(64, 3400)
                                val bmp = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(Color.WHITE)
                                srcPage.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)

                                val canvas = Canvas(bmp)
                                canvas.save()
                                canvas.scale(bmpW.toFloat() / w.toFloat(), bmpH.toFloat() / h.toFloat())
                                val anns = annotationsByPage[idx].orEmpty()
                                drawAnnotationsOnCanvas(canvas, w.toFloat(), h.toFloat(), anns)
                                watermark?.takeIf { it.text.isNotBlank() }?.let {
                                    drawWatermark(canvas, w.toFloat(), h.toFloat(), it)
                                }
                                pageNumbers?.takeIf { it.enabled || it.headerText.isNotBlank() }?.let {
                                    drawHeaderFooter(canvas, w.toFloat(), h.toFloat(), idx + 1, count, it)
                                }
                                canvas.restore()

                                baos.reset()
                                bmp.compress(Bitmap.CompressFormat.JPEG, jpegQuality, baos)
                                bmp.recycle()
                                writer.writePage(
                                    pageIndex = idx,
                                    pageWidthPt = w,
                                    pageHeightPt = h,
                                    imageWidthPx = bmpW,
                                    imageHeightPx = bmpH,
                                    jpegBytes = baos.toByteArray()
                                )
                            }
                        }
                    }
                }
            }
            if (tmpFile.exists()) {
                outputFile.parentFile?.mkdirs()
                if (!tmpFile.renameTo(outputFile)) {
                    tmpFile.copyTo(outputFile, overwrite = true)
                    tmpFile.delete()
                }
            }
            true
        }.getOrDefault(false)
    }

    suspend fun organizePages(
        sourceFile: File,
        outputFile: File,
        operations: List<PageOperation>
    ): Boolean = withContext(Dispatchers.IO) {
        if (!sourceFile.exists() || operations.isEmpty()) return@withContext false
        runCatching {
            val tmpFile = File(outputFile.parentFile, "${outputFile.name}.tmp")
            ParcelFileDescriptor.open(sourceFile, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                PdfRenderer(fd).use { renderer ->
                    val pdf = PdfDocument()
                    operations.forEachIndexed { outIdx, op ->
                        when (op) {
                            is PageOperation.Blank -> {
                                val info = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, outIdx + 1).create()
                                val p = pdf.startPage(info)
                                p.canvas.drawColor(Color.WHITE)
                                pdf.finishPage(p)
                            }
                            is PageOperation.Existing -> {
                                if (op.originalIndex !in 0 until renderer.pageCount) return@forEachIndexed
                                renderer.openPage(op.originalIndex).use { src ->
                                    val rot = ((op.rotationDegrees % 360) + 360) % 360
                                    val swap = rot == 90 || rot == 270
                                    val pw = if (swap) src.height else src.width
                                    val ph = if (swap) src.width else src.height
                                    val bmpScale = 2f
                                    val bmp = Bitmap.createBitmap(
                                        (src.width * bmpScale).toInt().coerceIn(64, 2000),
                                        (src.height * bmpScale).toInt().coerceIn(64, 2600),
                                        Bitmap.Config.ARGB_8888
                                    )
                                    bmp.eraseColor(Color.WHITE)
                                    src.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                                    val finalBmp = if (rot != 0) {
                                        val m = Matrix().apply { postRotate(rot.toFloat()) }
                                        Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true).also {
                                            if (it !== bmp) bmp.recycle()
                                        }
                                    } else bmp
                                    val info = PdfDocument.PageInfo.Builder(pw, ph, outIdx + 1).create()
                                    val out = pdf.startPage(info)
                                    out.canvas.drawBitmap(finalBmp, null, Rect(0, 0, pw, ph), Paint(Paint.FILTER_BITMAP_FLAG))
                                    pdf.finishPage(out)
                                    finalBmp.recycle()
                                }
                            }
                        }
                    }
                    FileOutputStream(tmpFile).use { pdf.writeTo(it) }
                    pdf.close()
                }
            }
            tmpFile.copyTo(outputFile, overwrite = true)
            tmpFile.delete()
            true
        }.getOrDefault(false)
    }

    suspend fun mergePdfs(sourceFiles: List<File>, outputFile: File): Boolean =
        withContext(Dispatchers.IO) {
            if (sourceFiles.size < 2) return@withContext false
            runCatching {
                val pdf = PdfDocument()
                var pageCounter = 1
                sourceFiles.forEach { file ->
                    if (!file.exists()) return@forEach
                    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                        PdfRenderer(fd).use { renderer ->
                            for (i in 0 until renderer.pageCount) {
                                renderer.openPage(i).use { src ->
                                    val bmp = Bitmap.createBitmap(
                                        (src.width * 1.6f).toInt().coerceIn(64, 1800),
                                        (src.height * 1.6f).toInt().coerceIn(64, 2400),
                                        Bitmap.Config.ARGB_8888
                                    )
                                    bmp.eraseColor(Color.WHITE)
                                    src.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                                    val info = PdfDocument.PageInfo.Builder(src.width, src.height, pageCounter++).create()
                                    val out = pdf.startPage(info)
                                    out.canvas.drawBitmap(bmp, null, Rect(0, 0, src.width, src.height), Paint(Paint.FILTER_BITMAP_FLAG))
                                    pdf.finishPage(out)
                                    bmp.recycle()
                                }
                            }
                        }
                    }
                }
                if (pageCounter == 1) {
                    pdf.close()
                    return@withContext false
                }
                outputFile.parentFile?.mkdirs()
                FileOutputStream(outputFile).use { pdf.writeTo(it) }
                pdf.close()
                true
            }.getOrDefault(false)
        }

    suspend fun extractPages(
        sourceFile: File,
        outputFile: File,
        pageIndices: List<Int>
    ): Boolean = organizePages(
        sourceFile = sourceFile,
        outputFile = outputFile,
        operations = pageIndices.map { PageOperation.Existing(it) }
    )

    suspend fun compressPdf(
        sourceFile: File,
        outputFile: File,
        preset: CompressionPreset
    ): Boolean = withContext(Dispatchers.IO) {
        if (!sourceFile.exists()) return@withContext false
        runCatching {
            val tmpFile = File(outputFile.parentFile, "${outputFile.name}.tmp")
            tmpFile.parentFile?.mkdirs()
            ParcelFileDescriptor.open(sourceFile, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                PdfRenderer(fd).use { renderer ->
                    val count = renderer.pageCount
                    if (count <= 0) return@withContext false
                    FastJpegPdfWriter(tmpFile, count).use { writer ->
                        for (i in 0 until count) {
                            renderer.openPage(i).use { src ->
                                val bw = (src.width * preset.dpiScale).toInt().coerceIn(120, 1280)
                                val bh = (src.height * preset.dpiScale).toInt().coerceIn(160, 1760)
                                val raw = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
                                raw.eraseColor(Color.WHITE)
                                src.render(raw, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                val baos = ByteArrayOutputStream(48 * 1024)
                                raw.compress(Bitmap.CompressFormat.JPEG, preset.jpegQuality, baos)
                                raw.recycle()
                                writer.writePage(
                                    pageIndex = i,
                                    pageWidthPt = src.width,
                                    pageHeightPt = src.height,
                                    imageWidthPx = bw,
                                    imageHeightPx = bh,
                                    jpegBytes = baos.toByteArray()
                                )
                            }
                        }
                    }
                }
            }
            if (tmpFile.exists()) {
                outputFile.parentFile?.mkdirs()
                if (!tmpFile.renameTo(outputFile)) {
                    tmpFile.copyTo(outputFile, overwrite = true)
                    tmpFile.delete()
                }
            }
            true
        }.getOrDefault(false)
    }

    suspend fun exportPagesAsPng(
        sourceFile: File,
        outputDir: File,
        baseName: String,
        pageIndices: List<Int>
    ): List<File> = withContext(Dispatchers.IO) {
        outputDir.mkdirs()
        val exported = mutableListOf<File>()
        pageIndices.forEach { idx ->
            val bmp = renderPageBitmap(sourceFile, idx, targetWidthPx = 1440) ?: return@forEach
            val outFile = File(outputDir, "${baseName}_p${idx + 1}.png")
            runCatching {
                FileOutputStream(outFile).use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                exported.add(outFile)
            }
            bmp.recycle()
        }
        exported
    }

    private fun drawWatermark(canvas: Canvas, width: Float, height: Float, config: WatermarkConfig) {
        val alphaInt = (config.opacity.coerceIn(0.05f, 0.9f) * 255).toInt()
        val baseColor = config.colorArgb.toInt()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(alphaInt, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
            textSize = min(width, height) * config.sizeRatio
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.save()
        canvas.translate(width / 2f, height / 2f)
        canvas.rotate(config.angleDegrees)
        canvas.drawText(config.text, 0f, 0f, paint)
        canvas.restore()
    }

    private fun drawHeaderFooter(
        canvas: Canvas,
        width: Float,
        height: Float,
        pageNum: Int,
        totalPages: Int,
        config: PageNumberConfig
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5E6673")
            textSize = 9.5f
            textAlign = if (config.centerAligned) Paint.Align.CENTER else Paint.Align.RIGHT
        }
        val x = if (config.centerAligned) width / 2f else width - 28f
        if (config.headerText.isNotBlank()) {
            canvas.drawText(config.headerText, x, 24f, paint)
        }
        if (config.enabled) {
            val label = "${config.prefix}$pageNum / $totalPages"
            val y = if (config.atBottom) height - 16f else 36f
            canvas.drawText(label, x, y, paint)
        }
    }

    private fun drawAnnotationsOnCanvas(
        canvas: Canvas,
        w: Float,
        h: Float,
        annotations: List<PdfAnnotation>
    ) {
        annotations.forEach { ann ->
            val rawColor = ann.colorArgb.toInt()
            val a = (ann.alpha * 255).toInt().coerceIn(0, 255)
            val colorInt = Color.argb(a, Color.red(rawColor), Color.green(rawColor), Color.blue(rawColor))
            when (ann.type) {
                AnnotationType.INK, AnnotationType.HIGHLIGHT -> {
                    if (ann.type == AnnotationType.HIGHLIGHT &&
                        (com.example.model.HighlightStyle.fromName(ann.highlightStyle) == com.example.model.HighlightStyle.STRAIGHT || ann.points.isEmpty())
                    ) {
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = colorInt
                            style = Paint.Style.STROKE
                            strokeWidth = max(4f, ann.strokeWidth * w)
                            strokeCap = Paint.Cap.BUTT
                        }
                        canvas.drawLine(ann.x1 * w, ann.y1 * h, ann.x2 * w, ann.y2 * h, paint)
                    } else {
                        if (ann.points.size < 2) return@forEach
                        val path = Path().apply {
                            moveTo(ann.points.first().x * w, ann.points.first().y * h)
                            for (i in 1 until ann.points.size) {
                                lineTo(ann.points[i].x * w, ann.points[i].y * h)
                            }
                        }
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = colorInt
                            style = Paint.Style.STROKE
                            strokeWidth = ann.strokeWidth * w
                            strokeCap = if (ann.type == AnnotationType.HIGHLIGHT) Paint.Cap.SQUARE else Paint.Cap.ROUND
                            strokeJoin = Paint.Join.ROUND
                        }
                        canvas.drawPath(path, paint)
                    }
                }
                AnnotationType.UNDERLINE, AnnotationType.STRIKETHROUGH, AnnotationType.LINE -> {
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = colorInt
                        style = Paint.Style.STROKE
                        strokeWidth = max(1.5f, ann.strokeWidth * w)
                        strokeCap = Paint.Cap.ROUND
                    }
                    canvas.drawLine(ann.x1 * w, ann.y1 * h, ann.x2 * w, ann.y2 * h, paint)
                }
                AnnotationType.ARROW -> {
                    val sw = max(1f, ann.strokeWidth * w)
                    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = colorInt
                        style = Paint.Style.STROKE
                        strokeWidth = sw
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                    }
                    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = colorInt
                        style = Paint.Style.FILL
                    }
                    val sx = ann.x1 * w
                    val sy = ann.y1 * h
                    val ex = ann.x2 * w
                    val ey = ann.y2 * h
                    val headLen = max(10f, sw * 4.2f).coerceAtMost(max(12f, w * 0.045f))
                    val headAngle: Double
                    val arrowStyle = com.example.model.ArrowStyle.fromName(ann.arrowStyle)
                    when (arrowStyle) {
                        com.example.model.ArrowStyle.ELBOW -> {
                            val midX = (sx + ex) / 2f
                            val path = Path().apply {
                                moveTo(sx, sy)
                                lineTo(midX, sy)
                                lineTo(midX, ey)
                                lineTo(ex, ey)
                            }
                            canvas.drawPath(path, strokePaint)
                            headAngle = if (ex >= midX) 0.0 else Math.PI
                        }
                        com.example.model.ArrowStyle.CURVED -> {
                            val dx = ex - sx
                            val dy = ey - sy
                            val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
                            val curveOffset = (len * 0.28f) * if (dx >= 0f) -1f else 1f
                            val nx = -dy / len
                            val ny = dx / len
                            val ctrlX = (sx + ex) / 2f + nx * curveOffset
                            val ctrlY = (sy + ey) / 2f + ny * curveOffset
                            val path = Path().apply {
                                moveTo(sx, sy)
                                quadTo(ctrlX, ctrlY, ex, ey)
                            }
                            canvas.drawPath(path, strokePaint)
                            headAngle = atan2((ey - ctrlY).toDouble(), (ex - ctrlX).toDouble())
                        }
                        com.example.model.ArrowStyle.STRAIGHT -> {
                            canvas.drawLine(sx, sy, ex, ey, strokePaint)
                            headAngle = atan2((ey - sy).toDouble(), (ex - sx).toDouble())
                        }
                    }
                    val ax1 = (ex - headLen * cos(headAngle - 0.5)).toFloat()
                    val ay1 = (ey - headLen * sin(headAngle - 0.5)).toFloat()
                    val ax2 = (ex - headLen * cos(headAngle + 0.5)).toFloat()
                    val ay2 = (ey - headLen * sin(headAngle + 0.5)).toFloat()
                    val tipPath = Path().apply {
                        moveTo(ex, ey)
                        lineTo(ax1, ay1)
                        lineTo(ax2, ay2)
                        close()
                    }
                    canvas.drawPath(tipPath, fillPaint)
                }
                AnnotationType.RECTANGLE -> {
                    val rect = RectF(
                        min(ann.x1, ann.x2) * w,
                        min(ann.y1, ann.y2) * h,
                        max(ann.x1, ann.x2) * w,
                        max(ann.y1, ann.y2) * h
                    )
                    val radiusPx = (ann.cornerRadiusRatio.coerceIn(0f, 0.45f) * min(rect.width(), rect.height())).coerceAtLeast(0f)
                    if (ann.isFilled && ann.fillOpacity > 0f) {
                        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = rawColor
                            alpha = (ann.fillOpacity.coerceIn(0f, 1f) * 255).toInt()
                            style = Paint.Style.FILL
                        }
                        if (radiusPx > 0f) {
                            canvas.drawRoundRect(rect, radiusPx, radiusPx, fillPaint)
                        } else {
                            canvas.drawRect(rect, fillPaint)
                        }
                    }
                    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = colorInt
                        style = Paint.Style.STROKE
                        strokeWidth = max(0.8f, ann.strokeWidth * w)
                    }
                    if (radiusPx > 0f) {
                        canvas.drawRoundRect(rect, radiusPx, radiusPx, strokePaint)
                    } else {
                        canvas.drawRect(rect, strokePaint)
                    }
                }
                AnnotationType.CIRCLE -> {
                    val rect = RectF(
                        min(ann.x1, ann.x2) * w,
                        min(ann.y1, ann.y2) * h,
                        max(ann.x1, ann.x2) * w,
                        max(ann.y1, ann.y2) * h
                    )
                    if (ann.isFilled && ann.fillOpacity > 0f) {
                        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = rawColor
                            alpha = (ann.fillOpacity.coerceIn(0f, 1f) * 255).toInt()
                            style = Paint.Style.FILL
                        }
                        canvas.drawOval(rect, fillPaint)
                    }
                    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = colorInt
                        style = Paint.Style.STROKE
                        strokeWidth = max(0.8f, ann.strokeWidth * w)
                    }
                    canvas.drawOval(rect, strokePaint)
                }
                AnnotationType.REDACTION -> {
                    // Permanent redaction box burned into PDF bitmap layer with chosen color & opacity
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = colorInt
                        style = Paint.Style.FILL
                    }
                    canvas.drawRect(
                        min(ann.x1, ann.x2) * w,
                        min(ann.y1, ann.y2) * h,
                        max(ann.x1, ann.x2) * w,
                        max(ann.y1, ann.y2) * h,
                        paint
                    )
                }
                AnnotationType.TEXT_BOX -> {
                    val customTf = com.example.fonts.CustomFontManager.loadAndroidTypeface(ann.fontPath)
                    val textSizePx = (ann.fontSizeRatio * w).coerceAtLeast(10f)
                    val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = colorInt
                        textSize = textSizePx
                        typeface = customTf ?: Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    }
                    val lines = ann.text.split("\n").ifEmpty { listOf("") }
                    val fm = tp.fontMetrics
                    val lineHeight = (fm.descent - fm.ascent).coerceAtLeast(textSizePx * 1.15f)
                    val maxLineW = lines.maxOfOrNull { tp.measureText(it) } ?: 0f
                    val totalH = lineHeight * lines.size
                    val baseX = ann.x1 * w
                    val bottomY = ann.y1 * h
                    val boxTop = bottomY - totalH
                    if (ann.isFilled || ann.textBorderEnabled) {
                        val padX = textSizePx * 0.34f
                        val padY = textSizePx * 0.2f
                        val rect = RectF(
                            baseX - padX,
                            boxTop - padY,
                            baseX + maxLineW + padX,
                            bottomY + padY
                        )
                        val cornerR = textSizePx * 0.2f
                        if (ann.isFilled && ann.fillOpacity > 0f) {
                            val rawFill = ann.textFillColorArgb.toInt()
                            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = Color.argb(
                                    (ann.fillOpacity.coerceIn(0f, 1f) * 255).toInt(),
                                    Color.red(rawFill),
                                    Color.green(rawFill),
                                    Color.blue(rawFill)
                                )
                                style = Paint.Style.FILL
                            }
                            canvas.drawRoundRect(rect, cornerR, cornerR, fillPaint)
                        }
                        if (ann.textBorderEnabled) {
                            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = ann.textBorderColorArgb.toInt()
                                style = Paint.Style.STROKE
                                strokeWidth = max(1f, ann.strokeWidth * w)
                            }
                            canvas.drawRoundRect(rect, cornerR, cornerR, borderPaint)
                        }
                    }
                    lines.forEachIndexed { idx, line ->
                        val baselineY = boxTop + (idx * lineHeight) - fm.ascent
                        canvas.drawText(line, baseX, baselineY, tp)
                    }
                }
                AnnotationType.STICKY_NOTE -> {
                    val cx = ann.x1 * w
                    val cy = ann.y1 * h
                    val r = (ann.commentSizeRatio * w / 2f).coerceAtLeast(8f)
                    if (ann.showCircleBackground) {
                        canvas.drawCircle(cx, cy, r * 1.2f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.argb(55, Color.red(rawColor), Color.green(rawColor), Color.blue(rawColor))
                        })
                        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = rawColor
                            style = Paint.Style.FILL
                        })
                        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.WHITE
                            style = Paint.Style.STROKE
                            strokeWidth = max(1.5f, r * 0.14f)
                        })
                        val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.WHITE
                            style = Paint.Style.STROKE
                            strokeWidth = max(1.4f, r * 0.14f)
                            strokeCap = Paint.Cap.ROUND
                        }
                        canvas.drawLine(cx - r * 0.4f, cy - r * 0.2f, cx + r * 0.4f, cy - r * 0.2f, lineP)
                        canvas.drawLine(cx - r * 0.4f, cy + r * 0.18f, cx + r * 0.16f, cy + r * 0.18f, lineP)
                    } else {
                        // Bare colored note glyph without circle background
                        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = rawColor
                            style = Paint.Style.FILL
                        }
                        canvas.drawRoundRect(
                            RectF(cx - r * 0.72f, cy - r * 0.62f, cx + r * 0.72f, cy + r * 0.56f),
                            r * 0.25f, r * 0.25f, notePaint
                        )
                        val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.WHITE
                            style = Paint.Style.STROKE
                            strokeWidth = max(1.3f, r * 0.14f)
                            strokeCap = Paint.Cap.ROUND
                        }
                        canvas.drawLine(cx - r * 0.36f, cy - r * 0.16f, cx + r * 0.36f, cy - r * 0.16f, lineP)
                        canvas.drawLine(cx - r * 0.36f, cy + r * 0.18f, cx + r * 0.14f, cy + r * 0.18f, lineP)
                    }
                    if (ann.text.isNotBlank()) {
                        val commentTf = com.example.fonts.CustomFontManager.loadAndroidTypeface(ann.fontPath)
                        canvas.drawText(
                            ann.text.take(32),
                            cx + r + 5f,
                            cy + 3f,
                            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = Color.parseColor("#2A231C")
                                textSize = max(8f, w * 0.015f)
                                typeface = commentTf ?: Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                            }
                        )
                    }
                }
                AnnotationType.STAMP -> {
                    val sx = ann.x1 * w
                    val sy = ann.y1 * h
                    val scaleFactor = (ann.fontSizeRatio / 0.032f).coerceIn(0.45f, 3.5f)
                    val stampImgFile = if (ann.stampImagePath.isNotBlank()) File(ann.stampImagePath) else null
                    val stampBmp = if (stampImgFile != null && stampImgFile.exists()) {
                        runCatching { BitmapFactory.decodeFile(stampImgFile.absolutePath) }.getOrNull()
                    } else null
                    if (stampBmp != null) {
                        val targetW = (w * 0.18f * scaleFactor).coerceIn(24f, w * 0.72f)
                        val aspect = stampBmp.height.toFloat() / stampBmp.width.coerceAtLeast(1).toFloat()
                        val targetH = targetW * aspect
                        val dst = RectF(sx, sy - targetH, sx + targetW, sy)
                        val bmpPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG).apply {
                            alpha = (ann.alpha.coerceIn(0.1f, 1f) * 255).toInt()
                        }
                        canvas.drawBitmap(stampBmp, null, dst, bmpPaint)
                        stampBmp.recycle()
                    } else {
                        val isSymbol = ann.text == "✓" || ann.text == "✘" || ann.text == "✕"
                        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = colorInt
                            textSize = if (isSymbol) w * 0.06f * scaleFactor else max(11f, w * 0.03f * scaleFactor)
                            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        }
                        if (isSymbol) {
                            canvas.drawText(ann.text, sx, sy, tp)
                        } else {
                            val tw = tp.measureText(ann.text)
                            val pad = 8f
                            val rect = RectF(sx - pad, sy - tp.textSize - pad / 2, sx + tw + pad, sy + pad / 2 + 4f)
                            canvas.drawRoundRect(rect, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = Color.argb((30 * ann.alpha).toInt().coerceIn(5, 80), Color.red(rawColor), Color.green(rawColor), Color.blue(rawColor))
                            })
                            canvas.drawRoundRect(rect, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = colorInt; style = Paint.Style.STROKE; strokeWidth = 2f
                                pathEffect = DashPathEffect(floatArrayOf(6f, 2f), 0f)
                            })
                            canvas.drawText(ann.text, sx, sy, tp)
                        }
                    }
                }
                AnnotationType.SIGNATURE -> {
                    val left = min(ann.x1, ann.x2) * w
                    val top = min(ann.y1, ann.y2) * h
                    val boxW = (max(ann.x1, ann.x2) - min(ann.x1, ann.x2)).coerceAtLeast(0.18f) * w
                    val boxH = (max(ann.y1, ann.y2) - min(ann.y1, ann.y2)).coerceAtLeast(0.06f) * h
                    if (ann.isTypedSignature) {
                        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = rawColor
                            textSize = boxH * 0.65f
                            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
                        }
                        canvas.drawText(ann.text, left + 4f, top + boxH * 0.72f, sp)
                    } else {
                        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = rawColor
                            style = Paint.Style.STROKE
                            strokeWidth = max(2f, boxH * 0.05f)
                            strokeCap = Paint.Cap.ROUND
                            strokeJoin = Paint.Join.ROUND
                        }
                        ann.signatureStrokes.forEach { stroke ->
                            if (stroke.size < 2) return@forEach
                            val path = Path().apply {
                                moveTo(left + stroke.first().x * boxW, top + stroke.first().y * boxH)
                                for (i in 1 until stroke.size) {
                                    lineTo(left + stroke[i].x * boxW, top + stroke[i].y * boxH)
                                }
                            }
                            canvas.drawPath(path, sp)
                        }
                    }
                }
                AnnotationType.AUDIO_NOTE -> {
                    val cx = ann.x1 * w
                    val cy = ann.y1 * h
                    val r = (ann.audioSizeRatio * w / 2f).coerceAtLeast(10f)
                    val glyphColor = if (ann.showCircleBackground) Color.WHITE else rawColor
                    if (ann.showCircleBackground) {
                        canvas.drawCircle(cx, cy, r * 1.15f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.argb(60, Color.red(rawColor), Color.green(rawColor), Color.blue(rawColor))
                        })
                        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = rawColor
                            style = Paint.Style.FILL
                        })
                        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.WHITE
                            style = Paint.Style.STROKE
                            strokeWidth = max(1.5f, r * 0.1f)
                        })
                    }
                    val micPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = glyphColor
                        style = Paint.Style.FILL
                    }
                    val strokeMic = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = glyphColor
                        style = Paint.Style.STROKE
                        strokeWidth = max(1.2f, r * 0.11f)
                        strokeCap = Paint.Cap.ROUND
                    }
                    val scale = if (ann.showCircleBackground) 1f else 1.28f
                    val capW = r * 0.28f * scale
                    val capH = r * 0.52f * scale
                    canvas.drawRoundRect(
                        RectF(cx - capW, cy - capH * 0.72f, cx + capW, cy + capH * 0.28f),
                        capW, capW, micPaint
                    )
                    canvas.drawArc(
                        RectF(cx - r * 0.44f * scale, cy - r * 0.3f * scale, cx + r * 0.44f * scale, cy + r * 0.34f * scale),
                        0f, 180f, false, strokeMic
                    )
                    canvas.drawLine(cx, cy + r * 0.34f * scale, cx, cy + r * 0.56f * scale, strokeMic)
                    canvas.drawLine(cx - r * 0.24f * scale, cy + r * 0.56f * scale, cx + r * 0.24f * scale, cy + r * 0.56f * scale, strokeMic)
                }
                // Interactive attachment badges remain editable inside TalGol PDF
                AnnotationType.ATTACHMENT -> Unit
            }
        }
    }

    /**
     * Streaming pure-Kotlin PDF 1.4 writer embedding pages as native /DCTDecode JPEG XObjects.
     * Much faster and dramatically smaller than Android's PdfDocument uncompressed bitmap stream.
     */
    private class FastJpegPdfWriter(outputFile: File, private val totalPages: Int) : java.io.Closeable {
        private val out = CountingOutputStream(BufferedOutputStream(FileOutputStream(outputFile), 64 * 1024))
        private val maxObjId = 2 + totalPages * 3
        private val offsets = LongArray(maxObjId + 1)

        init {
            writeAscii("%PDF-1.4\n")
            out.write(byteArrayOf('%'.code.toByte(), 0xE2.toByte(), 0xE3.toByte(), 0xCF.toByte(), 0xD3.toByte(), '\n'.code.toByte()))
            offsets[1] = out.bytesWritten
            writeAscii("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")

            val kids = buildString {
                for (i in 0 until totalPages) {
                    if (i > 0) append(' ')
                    append(3 + i * 3).append(" 0 R")
                }
            }
            offsets[2] = out.bytesWritten
            writeAscii("2 0 obj\n<< /Type /Pages /Kids [ $kids ] /Count $totalPages >>\nendobj\n")
        }

        fun writePage(
            pageIndex: Int,
            pageWidthPt: Int,
            pageHeightPt: Int,
            imageWidthPx: Int,
            imageHeightPx: Int,
            jpegBytes: ByteArray
        ) {
            val pageObj = 3 + pageIndex * 3
            val imgObj = 4 + pageIndex * 3
            val contentObj = 5 + pageIndex * 3

            offsets[pageObj] = out.bytesWritten
            writeAscii(
                "$pageObj 0 obj\n" +
                    "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 $pageWidthPt $pageHeightPt] " +
                    "/Resources << /XObject << /Im0 $imgObj 0 R >> >> " +
                    "/Contents $contentObj 0 R >>\nendobj\n"
            )

            offsets[imgObj] = out.bytesWritten
            writeAscii(
                "$imgObj 0 obj\n" +
                    "<< /Type /XObject /Subtype /Image /Width $imageWidthPx /Height $imageHeightPx " +
                    "/ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length ${jpegBytes.size} >>\nstream\n"
            )
            out.write(jpegBytes)
            writeAscii("\nendstream\nendobj\n")

            val cmd = "q $pageWidthPt 0 0 $pageHeightPt 0 0 cm /Im0 Do Q".toByteArray(Charsets.US_ASCII)
            offsets[contentObj] = out.bytesWritten
            writeAscii("$contentObj 0 obj\n<< /Length ${cmd.size} >>\nstream\n")
            out.write(cmd)
            writeAscii("\nendstream\nendobj\n")
        }

        override fun close() {
            val xrefStart = out.bytesWritten
            writeAscii("xref\n0 ${maxObjId + 1}\n")
            writeAscii("0000000000 65535 f \n")
            for (id in 1..maxObjId) {
                writeAscii(String.format(Locale.US, "%010d 00000 n \n", offsets[id]))
            }
            writeAscii(
                "trailer\n<< /Size ${maxObjId + 1} /Root 1 0 R >>\n" +
                    "startxref\n$xrefStart\n%%EOF\n"
            )
            out.flush()
            out.close()
        }

        private fun writeAscii(text: String) {
            out.write(text.toByteArray(Charsets.US_ASCII))
        }
    }

    private class CountingOutputStream(private val delegate: OutputStream) : OutputStream() {
        var bytesWritten: Long = 0L
            private set

        override fun write(b: Int) {
            delegate.write(b)
            bytesWritten++
        }

        override fun write(b: ByteArray) {
            delegate.write(b)
            bytesWritten += b.size
        }

        override fun write(b: ByteArray, off: Int, len: Int) {
            delegate.write(b, off, len)
            bytesWritten += len
        }

        override fun flush() = delegate.flush()
        override fun close() = delegate.close()
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()
    }
}
