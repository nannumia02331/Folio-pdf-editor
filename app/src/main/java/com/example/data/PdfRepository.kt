package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.PdfDocumentDao
import com.example.data.local.PdfDocumentEntity
import com.example.data.local.SavedSignatureEntity
import com.example.data.local.SignatureDao
import com.example.model.CompressionPreset
import com.example.model.NormalizedPoint
import com.example.model.PageNumberConfig
import com.example.model.PageOperation
import com.example.model.PageTemplate
import com.example.model.PdfAnnotation
import com.example.model.WatermarkConfig
import com.example.pdf.AnnotationSerializer
import com.example.pdf.PdfBundleCodec
import com.example.pdf.PdfEngine
import com.example.pdf.SamplePdfFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class PdfRepository(
    private val context: Context,
    private val documentDao: PdfDocumentDao,
    private val signatureDao: SignatureDao
) {
    private val docsDir: File = File(context.filesDir, "documents").apply { mkdirs() }
    val exportsDir: File = File(context.filesDir, "exports").apply { mkdirs() }

    val allDocuments: Flow<List<PdfDocumentEntity>> = documentDao.observeAllDocuments()
    val allSignatures: Flow<List<SavedSignatureEntity>> = signatureDao.observeAllSignatures()

    fun observeDocument(id: String): Flow<PdfDocumentEntity?> = documentDao.observeDocumentById(id)

    suspend fun getDocument(id: String): PdfDocumentEntity? = documentDao.getDocumentById(id)

    suspend fun ensureStarterSampleIfEmpty() = withContext(Dispatchers.IO) {
        if (documentDao.count() > 0) return@withContext
        val id = "sample_guide_001"
        val outFile = File(docsDir, "$id.pdf")
        if (SamplePdfFactory.createQuickGuidePdf(outFile)) {
            val pages = PdfEngine.getPageCount(outFile)
            val thumb = PdfEngine.generateThumbnail(context, outFile, id)
            documentDao.upsert(
                PdfDocumentEntity(
                    id = id,
                    title = "TalGol PDF Quick Guide",
                    filePath = outFile.absolutePath,
                    pageCount = pages,
                    fileSizeBytes = outFile.length(),
                    isFavorite = true,
                    isSample = true,
                    thumbnailPath = thumb
                )
            )
        }
    }

    suspend fun importPdfFromUri(uri: Uri): PdfDocumentEntity? = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = resolveDisplayName(uri)?.removeSuffix(".pdf")?.removeSuffix(".PDF")
                ?.ifBlank { "Imported PDF" } ?: "Imported PDF"
            val id = UUID.randomUUID().toString()
            val outFile = File(docsDir, "$id.pdf")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            val pageCount = PdfEngine.getPageCount(outFile)
            if (pageCount <= 0) {
                outFile.delete()
                return@withContext null
            }
            // Restore all editable annotations, bookmarks, voice audio, images, video & fonts embedded in the PDF
            val extracted = PdfBundleCodec.extractBundleFromPdf(context, outFile, id)
            val annotationsJson = extracted?.annotationsMap
                ?.takeIf { it.isNotEmpty() }
                ?.let { AnnotationSerializer.encodeAnnotationsMap(it) }
                .orEmpty()
            val bookmarksJson = extracted?.bookmarks
                ?.takeIf { it.isNotEmpty() }
                ?.let { AnnotationSerializer.encodeBookmarks(it) }
                .orEmpty()
            val thumb = PdfEngine.generateThumbnail(context, outFile, id)
            val entity = PdfDocumentEntity(
                id = id,
                title = displayName,
                filePath = outFile.absolutePath,
                pageCount = pageCount,
                fileSizeBytes = outFile.length(),
                thumbnailPath = thumb,
                annotationsJson = annotationsJson,
                bookmarksJson = bookmarksJson
            )
            documentDao.upsert(entity)
            entity
        }.getOrNull()
    }

    suspend fun createTemplateDocument(
        title: String,
        template: PageTemplate,
        pageCount: Int
    ): PdfDocumentEntity? = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val outFile = File(docsDir, "$id.pdf")
        if (!PdfEngine.createTemplatePdf(outFile, template, title, pageCount)) return@withContext null
        val thumb = PdfEngine.generateThumbnail(context, outFile, id)
        val entity = PdfDocumentEntity(
            id = id,
            title = title.ifBlank { "${template.labelEn} Document" },
            filePath = outFile.absolutePath,
            pageCount = pageCount,
            fileSizeBytes = outFile.length(),
            thumbnailPath = thumb
        )
        documentDao.upsert(entity)
        entity
    }

    suspend fun createFromImages(uris: List<Uri>, title: String): PdfDocumentEntity? =
        withContext(Dispatchers.IO) {
            val id = UUID.randomUUID().toString()
            val outFile = File(docsDir, "$id.pdf")
            if (!PdfEngine.createPdfFromImages(context, uris, outFile)) return@withContext null
            val pages = PdfEngine.getPageCount(outFile)
            val thumb = PdfEngine.generateThumbnail(context, outFile, id)
            val entity = PdfDocumentEntity(
                id = id,
                title = title.ifBlank { "Image Bundle" },
                filePath = outFile.absolutePath,
                pageCount = pages,
                fileSizeBytes = outFile.length(),
                thumbnailPath = thumb
            )
            documentDao.upsert(entity)
            entity
        }

    suspend fun createFromScanBitmap(bitmap: Bitmap, title: String): PdfDocumentEntity? =
        withContext(Dispatchers.IO) {
            val id = UUID.randomUUID().toString()
            val outFile = File(docsDir, "$id.pdf")
            if (!PdfEngine.createPdfFromBitmap(bitmap, outFile)) return@withContext null
            val thumb = PdfEngine.generateThumbnail(context, outFile, id)
            val entity = PdfDocumentEntity(
                id = id,
                title = title.ifBlank { "Scanned Document" },
                filePath = outFile.absolutePath,
                pageCount = 1,
                fileSizeBytes = outFile.length(),
                thumbnailPath = thumb
            )
            documentDao.upsert(entity)
            entity
        }

    suspend fun createFromText(title: String, bodyText: String): PdfDocumentEntity? =
        withContext(Dispatchers.IO) {
            val id = UUID.randomUUID().toString()
            val outFile = File(docsDir, "$id.pdf")
            if (!PdfEngine.createPdfFromText(outFile, title, bodyText)) return@withContext null
            val pages = PdfEngine.getPageCount(outFile)
            val thumb = PdfEngine.generateThumbnail(context, outFile, id)
            val entity = PdfDocumentEntity(
                id = id,
                title = title.ifBlank { "Extracted Text" },
                filePath = outFile.absolutePath,
                pageCount = pages,
                fileSizeBytes = outFile.length(),
                thumbnailPath = thumb
            )
            documentDao.upsert(entity)
            entity
        }

    suspend fun saveDraftAnnotations(docId: String, map: Map<Int, List<PdfAnnotation>>) {
        documentDao.updateAnnotations(docId, AnnotationSerializer.encodeAnnotationsMap(map))
    }

    suspend fun saveBookmarks(docId: String, bookmarks: Set<Int>) {
        documentDao.updateBookmarks(docId, AnnotationSerializer.encodeBookmarks(bookmarks))
    }

    /**
     * Fast non-destructive save: persists editable annotations & bookmarks in Room
     * AND embeds the full self-contained bundle (including audio, video, images & fonts)
     * directly inside the PDF file without re-rendering any pages or losing quality.
     */
    suspend fun saveAndEmbedDocument(
        docId: String,
        annotations: Map<Int, List<PdfAnnotation>>,
        bookmarks: Set<Int>
    ): PdfDocumentEntity? = withContext(Dispatchers.IO) {
        val doc = documentDao.getDocumentById(docId) ?: return@withContext null
        val annotationsJson = AnnotationSerializer.encodeAnnotationsMap(annotations)
        val bookmarksJson = AnnotationSerializer.encodeBookmarks(bookmarks)
        val pdfFile = File(doc.filePath)
        val embedded = PdfBundleCodec.embedBundleInPdf(
            context = context,
            sourceFile = pdfFile,
            outputFile = pdfFile,
            annotationsMap = annotations,
            bookmarks = bookmarks
        )
        val updated = doc.copy(
            annotationsJson = annotationsJson,
            bookmarksJson = bookmarksJson,
            fileSizeBytes = if (embedded && pdfFile.exists()) pdfFile.length() else doc.fileSizeBytes
        )
        documentDao.upsert(updated)
        updated
    }

    /**
     * Ensures the PDF file on disk contains the latest Room annotations, bookmarks,
     * and embedded media before sharing externally.
     */
    suspend fun prepareBundleForShare(docId: String): PdfDocumentEntity? = withContext(Dispatchers.IO) {
        val doc = documentDao.getDocumentById(docId) ?: return@withContext null
        val annotations = AnnotationSerializer.decodeAnnotationsMap(doc.annotationsJson)
        val bookmarks = AnnotationSerializer.decodeBookmarks(doc.bookmarksJson)
        val pdfFile = File(doc.filePath)
        if (!pdfFile.exists()) return@withContext null
        if (annotations.isNotEmpty() || bookmarks.isNotEmpty()) {
            PdfBundleCodec.embedBundleInPdf(
                context = context,
                sourceFile = pdfFile,
                outputFile = pdfFile,
                annotationsMap = annotations,
                bookmarks = bookmarks
            )
            val updated = doc.copy(fileSizeBytes = pdfFile.length())
            documentDao.upsert(updated)
            return@withContext updated
        }
        doc
    }

    suspend fun flattenDocument(
        docId: String,
        annotations: Map<Int, List<PdfAnnotation>>,
        watermark: WatermarkConfig? = null,
        pageNumbers: PageNumberConfig? = null,
        saveAsCopy: Boolean = false
    ): PdfDocumentEntity? = withContext(Dispatchers.IO) {
        val doc = documentDao.getDocumentById(docId) ?: return@withContext null
        val srcFile = File(doc.filePath)
        val targetId = if (saveAsCopy) UUID.randomUUID().toString() else doc.id
        val outFile = File(docsDir, "$targetId.pdf")
        val annotationsToBurn = if (saveAsCopy) {
            annotations
        } else {
            annotations.mapValues { (_, list) ->
                list.filterNot {
                    it.type == com.example.model.AnnotationType.AUDIO_NOTE ||
                        it.type == com.example.model.AnnotationType.STICKY_NOTE ||
                        it.type == com.example.model.AnnotationType.ATTACHMENT
                }
            }
        }
        val preservedInteractiveNotes = if (saveAsCopy) {
            emptyMap()
        } else {
            annotations.mapValues { (_, list) ->
                list.filter {
                    it.type == com.example.model.AnnotationType.AUDIO_NOTE ||
                        it.type == com.example.model.AnnotationType.STICKY_NOTE ||
                        it.type == com.example.model.AnnotationType.ATTACHMENT
                }
            }.filterValues { it.isNotEmpty() }
        }
        if (!PdfEngine.flattenAndSavePdf(srcFile, outFile, annotationsToBurn, watermark, pageNumbers)) {
            return@withContext null
        }
        // Keep any remaining interactive notes/voice/attachments & bookmarks embedded inside the flattened PDF too
        val bookmarks = AnnotationSerializer.decodeBookmarks(doc.bookmarksJson)
        if (preservedInteractiveNotes.isNotEmpty() || bookmarks.isNotEmpty()) {
            PdfBundleCodec.embedBundleInPdf(
                context = context,
                sourceFile = outFile,
                outputFile = outFile,
                annotationsMap = preservedInteractiveNotes,
                bookmarks = bookmarks
            )
        }
        val thumb = PdfEngine.generateThumbnail(context, outFile, targetId)
        val pages = PdfEngine.getPageCount(outFile)
        val updated = doc.copy(
            id = targetId,
            title = if (saveAsCopy) "${doc.title} (Edited)" else doc.title,
            filePath = outFile.absolutePath,
            pageCount = pages,
            fileSizeBytes = outFile.length(),
            thumbnailPath = thumb,
            annotationsJson = AnnotationSerializer.encodeAnnotationsMap(preservedInteractiveNotes),
            lastOpenedAt = System.currentTimeMillis()
        )
        documentDao.upsert(updated)
        updated
    }

    suspend fun applyPageOrganization(docId: String, ops: List<PageOperation>): PdfDocumentEntity? =
        withContext(Dispatchers.IO) {
            val doc = documentDao.getDocumentById(docId) ?: return@withContext null
            val file = File(doc.filePath)
            if (!PdfEngine.organizePages(file, file, ops)) return@withContext null
            val thumb = PdfEngine.generateThumbnail(context, file, doc.id)
            val pages = PdfEngine.getPageCount(file)
            val updated = doc.copy(
                pageCount = pages,
                fileSizeBytes = file.length(),
                thumbnailPath = thumb,
                annotationsJson = "{}",
                lastOpenedAt = System.currentTimeMillis()
            )
            documentDao.upsert(updated)
            updated
        }

    suspend fun mergeDocuments(docIds: List<String>, outputTitle: String): PdfDocumentEntity? =
        withContext(Dispatchers.IO) {
            val files = docIds.mapNotNull { id -> documentDao.getDocumentById(id)?.let { File(it.filePath) } }
            if (files.size < 2) return@withContext null
            val id = UUID.randomUUID().toString()
            val outFile = File(docsDir, "$id.pdf")
            if (!PdfEngine.mergePdfs(files, outFile)) return@withContext null
            val pages = PdfEngine.getPageCount(outFile)
            val thumb = PdfEngine.generateThumbnail(context, outFile, id)
            val entity = PdfDocumentEntity(
                id = id,
                title = outputTitle.ifBlank { "Merged PDF" },
                filePath = outFile.absolutePath,
                pageCount = pages,
                fileSizeBytes = outFile.length(),
                thumbnailPath = thumb
            )
            documentDao.upsert(entity)
            entity
        }

    suspend fun extractPagesAsNewDoc(
        sourceDocId: String,
        pageIndices: List<Int>,
        outputTitle: String
    ): PdfDocumentEntity? = withContext(Dispatchers.IO) {
        val doc = documentDao.getDocumentById(sourceDocId) ?: return@withContext null
        val id = UUID.randomUUID().toString()
        val outFile = File(docsDir, "$id.pdf")
        if (!PdfEngine.extractPages(File(doc.filePath), outFile, pageIndices)) return@withContext null
        val pages = PdfEngine.getPageCount(outFile)
        val thumb = PdfEngine.generateThumbnail(context, outFile, id)
        val entity = PdfDocumentEntity(
            id = id,
            title = outputTitle.ifBlank { "${doc.title} (Split)" },
            filePath = outFile.absolutePath,
            pageCount = pages,
            fileSizeBytes = outFile.length(),
            thumbnailPath = thumb
        )
        documentDao.upsert(entity)
        entity
    }

    suspend fun compressDocument(
        sourceDocId: String,
        preset: CompressionPreset
    ): Pair<PdfDocumentEntity, Long>? = withContext(Dispatchers.IO) {
        val doc = documentDao.getDocumentById(sourceDocId) ?: return@withContext null
        val oldSize = doc.fileSizeBytes
        val id = UUID.randomUUID().toString()
        val outFile = File(docsDir, "$id.pdf")
        if (!PdfEngine.compressPdf(File(doc.filePath), outFile, preset)) return@withContext null
        val pages = PdfEngine.getPageCount(outFile)
        val thumb = PdfEngine.generateThumbnail(context, outFile, id)
        val entity = PdfDocumentEntity(
            id = id,
            title = "${doc.title} (Compressed)",
            filePath = outFile.absolutePath,
            pageCount = pages,
            fileSizeBytes = outFile.length(),
            thumbnailPath = thumb
        )
        documentDao.upsert(entity)
        entity to oldSize
    }

    suspend fun exportPagesToPng(sourceDocId: String, pageIndices: List<Int>): List<File> =
        withContext(Dispatchers.IO) {
            val doc = documentDao.getDocumentById(sourceDocId) ?: return@withContext emptyList()
            val safeName = doc.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32)
            PdfEngine.exportPagesAsPng(File(doc.filePath), exportsDir, safeName, pageIndices)
        }

    suspend fun duplicateDocument(docId: String): PdfDocumentEntity? = withContext(Dispatchers.IO) {
        val doc = documentDao.getDocumentById(docId) ?: return@withContext null
        val id = UUID.randomUUID().toString()
        val dest = File(docsDir, "$id.pdf")
        File(doc.filePath).copyTo(dest, overwrite = true)
        val thumb = PdfEngine.generateThumbnail(context, dest, id)
        val copy = doc.copy(
            id = id,
            title = "${doc.title} Copy",
            filePath = dest.absolutePath,
            fileSizeBytes = dest.length(),
            isSample = false,
            thumbnailPath = thumb,
            lastOpenedAt = System.currentTimeMillis(),
            createdAt = System.currentTimeMillis()
        )
        documentDao.upsert(copy)
        copy
    }

    suspend fun deleteDocument(docId: String) = withContext(Dispatchers.IO) {
        val doc = documentDao.getDocumentById(docId)
        doc?.filePath?.let { File(it).delete() }
        doc?.thumbnailPath?.let { File(it).delete() }
        PdfBundleCodec.deleteMediaForDoc(context, docId)
        documentDao.deleteById(docId)
    }

    suspend fun renameDocument(docId: String, newTitle: String) {
        if (newTitle.isNotBlank()) documentDao.rename(docId, newTitle.trim())
    }

    suspend fun setFavorite(docId: String, favorite: Boolean) {
        documentDao.setFavorite(docId, favorite)
    }

    suspend fun setLocked(docId: String, locked: Boolean) {
        documentDao.setLocked(docId, locked)
    }

    suspend fun touchOpened(docId: String) {
        documentDao.touchLastOpened(docId)
    }

    suspend fun saveDrawnSignature(label: String, strokes: List<List<NormalizedPoint>>, colorArgb: Long) {
        signatureDao.upsert(
            SavedSignatureEntity(
                id = UUID.randomUUID().toString(),
                label = label.ifBlank { "My Signature" },
                strokesJson = AnnotationSerializer.encodeStrokesString(strokes),
                isTyped = false,
                colorArgb = colorArgb
            )
        )
    }

    suspend fun saveTypedSignature(label: String, typedText: String, colorArgb: Long) {
        signatureDao.upsert(
            SavedSignatureEntity(
                id = UUID.randomUUID().toString(),
                label = label.ifBlank { typedText },
                typedText = typedText,
                isTyped = true,
                colorArgb = colorArgb
            )
        )
    }

    suspend fun deleteSignature(id: String) = signatureDao.deleteById(id)

    fun calculateTotalStorageBytes(): Long {
        val docs = docsDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        val exports = exportsDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        val media = File(context.filesDir, "talgol_media").takeIf { it.exists() }
            ?.walkTopDown()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        return docs + exports + media
    }

    fun clearThumbnailCache(): Long {
        val thumbDir = File(context.filesDir, "thumbs")
        val cleared = thumbDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        thumbDir.deleteRecursively()
        return cleared
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }
}
