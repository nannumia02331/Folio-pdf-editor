package com.example.pdf

import android.content.Context
import com.example.model.AttachmentKind
import com.example.model.PdfAnnotation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.util.Locale
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

data class ExtractedPdfBundle(
    val annotationsMap: Map<Int, List<PdfAnnotation>>,
    val bookmarks: Set<Int>
)

/**
 * Self-contained lossless PDF bundle codec.
 *
 * Embeds all editable TalGol PDF annotations, bookmarks, voice audio recordings,
 * comment images, image/video/audio attachments, and custom fonts directly inside
 * the PDF file itself using a classic PDF 1.4+ incremental update (zero page
 * re-rendering, zero quality loss, and instant save speed).
 *
 * Standard PDF readers safely ignore the embedded stream object while TalGol PDF
 * reads the footer pointer in O(1) time to restore every item as fully editable,
 * movable, erasable, viewable, and playable.
 */
object PdfBundleCodec {
    private const val MEDIA_DIR_NAME = "talgol_media"
    private const val MEDIA_URI_PREFIX = "bundle://media/"
    private const val ANNOTATIONS_ENTRY = "annotations.json"
    private const val BOOKMARKS_ENTRY = "bookmarks.json"
    private const val MARKER_PREFIX = "%TALGOL_BUNDLE_V1:"
    private const val MARKER_SUFFIX = ":END"
    private val MARKER_REGEX = Regex("""%TALGOL_BUNDLE_V1:(\d+):(\d+):(\d+):END""")
    private val STARTXREF_REGEX = Regex("""startxref\s+(\d+)""")
    private val TRAILER_REGEX = Regex("""trailer\s*<<([\s\S]*?)>>""")
    private val SIZE_REGEX = Regex("""/Size\s+(\d+)""")
    private val ROOT_REGEX = Regex("""/Root\s+(\d+\s+\d+\s+R)""")

    private data class BundlePointer(
        val zipStartOffset: Long,
        val zipLength: Long,
        val originalPdfLength: Long
    )

    private data class ClassicTrailer(
        val size: Int,
        val rootRef: String,
        val startXref: Long
    )

    fun mediaDirForDoc(context: Context, docId: String): File =
        File(File(context.filesDir, MEDIA_DIR_NAME), docId)

    fun deleteMediaForDoc(context: Context, docId: String) {
        runCatching {
            val dir = mediaDirForDoc(context, docId)
            if (dir.exists()) dir.deleteRecursively()
        }
    }

    /**
     * Embeds [annotationsMap], [bookmarks], and every referenced local media file
     * directly inside [outputFile] without re-rendering any PDF pages.
     * Any previous TalGol bundle in [sourceFile] is replaced cleanly so the file never bloats.
     */
    suspend fun embedBundleInPdf(
        context: Context,
        sourceFile: File,
        outputFile: File,
        annotationsMap: Map<Int, List<PdfAnnotation>>,
        bookmarks: Set<Int>
    ): Boolean = withContext(Dispatchers.IO) {
        if (!sourceFile.exists()) return@withContext false
        var tmpZip: File? = null
        var tmpOut: File? = null
        runCatching {
            val existingPtr = findBundlePointer(sourceFile)
            val origLen = existingPtr?.originalPdfLength
                ?.takeIf { it in 1L..sourceFile.length() }
                ?: sourceFile.length()

            val hasAnnotations = annotationsMap.values.any { it.isNotEmpty() }
            val hasBookmarks = bookmarks.isNotEmpty()

            // If nothing to embed, restore clean original PDF bytes (stripping any old bundle)
            if (!hasAnnotations && !hasBookmarks) {
                if (existingPtr != null || sourceFile.canonicalPath != outputFile.canonicalPath) {
                    val cleanTmp = File(outputFile.parentFile ?: context.cacheDir, "${outputFile.name}.clean.tmp")
                    tmpOut = cleanTmp
                    cleanTmp.parentFile?.mkdirs()
                    copyPrefix(sourceFile, cleanTmp, origLen)
                    replaceFileAtomically(cleanTmp, outputFile)
                    tmpOut = null
                }
                return@withContext true
            }

            // Build portable annotations JSON + deduplicated media list
            val mediaFilesToPack = mutableListOf<Pair<String, File>>()
            val pathToEntryName = mutableMapOf<String, String>()
            var mediaCounter = 0

            fun registerMediaFile(rawPath: String, fallbackExt: String): String {
                val trimmed = rawPath.trim()
                if (trimmed.isEmpty()) return ""
                if (trimmed.startsWith(MEDIA_URI_PREFIX)) return trimmed
                val existing = pathToEntryName[trimmed]
                if (existing != null) return existing
                val file = File(trimmed)
                if (!file.exists() || !file.isFile || file.length() <= 0L) return trimmed
                val rawExt = file.extension.lowercase(Locale.US)
                    .takeIf { it.isNotBlank() && it.length <= 6 && it.all(Char::isLetterOrDigit) }
                    ?: fallbackExt
                val fileName = "m_${mediaCounter++}.$rawExt"
                val entryRef = "$MEDIA_URI_PREFIX$fileName"
                pathToEntryName[trimmed] = entryRef
                mediaFilesToPack.add("media/$fileName" to file)
                return entryRef
            }

            val portableMap = annotationsMap.mapValues { (_, list) ->
                list.map { ann ->
                    val newAudio = if (ann.audioPath.isNotBlank()) {
                        registerMediaFile(ann.audioPath, "m4a")
                    } else ann.audioPath

                    val newNoteImg = if (ann.noteImagePath.isNotBlank()) {
                        registerMediaFile(ann.noteImagePath, "jpg")
                    } else ann.noteImagePath

                    val newAttUri = if (
                        ann.attachmentUriOrPath.isNotBlank() &&
                        AttachmentKind.fromName(ann.attachmentKind) != AttachmentKind.LINK
                    ) {
                        val ext = when (AttachmentKind.fromName(ann.attachmentKind)) {
                            AttachmentKind.IMAGE -> "jpg"
                            AttachmentKind.VIDEO -> "mp4"
                            AttachmentKind.AUDIO -> "m4a"
                            AttachmentKind.LINK -> "txt"
                        }
                        registerMediaFile(ann.attachmentUriOrPath, ext)
                    } else ann.attachmentUriOrPath

                    val newFont = if (ann.fontPath.isNotBlank()) {
                        registerMediaFile(ann.fontPath, "ttf")
                    } else ann.fontPath

                    val newStampImg = if (ann.stampImagePath.isNotBlank()) {
                        registerMediaFile(ann.stampImagePath, "png")
                    } else ann.stampImagePath

                    ann.copy(
                        audioPath = newAudio,
                        noteImagePath = newNoteImg,
                        attachmentUriOrPath = newAttUri,
                        fontPath = newFont,
                        stampImagePath = newStampImg
                    )
                }
            }

            val annotationsBytes = AnnotationSerializer.encodeAnnotationsMap(portableMap).toByteArray(Charsets.UTF_8)
            val bookmarksBytes = AnnotationSerializer.encodeBookmarks(bookmarks).toByteArray(Charsets.UTF_8)

            // Write bundle zip into a temporary file so exact byte length is known before writing PDF header
            val zipFile = File.createTempFile("talgol_bundle_", ".zip", context.cacheDir)
            tmpZip = zipFile
            ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile), 64 * 1024)).use { zos ->
                // JSON entries: compressed
                zos.putNextEntry(ZipEntry(ANNOTATIONS_ENTRY))
                zos.write(annotationsBytes)
                zos.closeEntry()

                zos.putNextEntry(ZipEntry(BOOKMARKS_ENTRY))
                zos.write(bookmarksBytes)
                zos.closeEntry()

                // Media entries: STORED (zero CPU re-compression on jpg/mp4/m4a/mp3/webp!)
                val buffer = ByteArray(64 * 1024)
                mediaFilesToPack.forEach { (entryName, file) ->
                    val crc = CRC32()
                    var totalSize = 0L
                    BufferedInputStream(FileInputStream(file), 64 * 1024).use { input ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            crc.update(buffer, 0, read)
                            totalSize += read
                        }
                    }
                    val entry = ZipEntry(entryName).apply {
                        method = ZipEntry.STORED
                        size = totalSize
                        compressedSize = totalSize
                        this.crc = crc.value
                    }
                    zos.putNextEntry(entry)
                    BufferedInputStream(FileInputStream(file), 64 * 1024).use { input ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            zos.write(buffer, 0, read)
                        }
                    }
                    zos.closeEntry()
                }
            }

            val zipLen = zipFile.length()
            val classicTrailer = parseClassicTrailer(sourceFile, origLen)
            val fallbackStartXref = if (classicTrailer == null) parseLastStartXref(sourceFile, origLen) else null

            val outTmp = File(outputFile.parentFile ?: context.cacheDir, "${outputFile.name}.bundle.tmp")
            tmpOut = outTmp
            outTmp.parentFile?.mkdirs()

            val needsLeadingNewline = lastByteBefore(sourceFile, origLen) !in setOf('\n'.code, '\r'.code)

            CountingOutputStream(BufferedOutputStream(FileOutputStream(outTmp), 64 * 1024)).use { out ->
                // 1) Copy untouched original PDF bytes (ZERO re-rendering, 100% original quality!)
                copyPrefixToStream(sourceFile, origLen, out)
                if (needsLeadingNewline) out.write('\n'.code)

                if (classicTrailer != null) {
                    // 2a) Strict ISO 32000-1 classic incremental update
                    val objId = classicTrailer.size
                    val objOffset = out.bytesWritten
                    writeAscii(
                        out,
                        "$objId 0 obj\n" +
                            "<< /Type /EmbeddedFile /Subtype /application#2Fvnd.talgol.bundle /Length $zipLen >>\n" +
                            "stream\n"
                    )
                    val zipStart = out.bytesWritten
                    copyFileToStream(zipFile, out)
                    writeAscii(
                        out,
                        "\nendstream\nendobj\n" +
                            "$MARKER_PREFIX$zipStart:$zipLen:$origLen$MARKER_SUFFIX\n"
                    )
                    val newXrefOffset = out.bytesWritten
                    writeAscii(out, "xref\n$objId 1\n")
                    writeAscii(out, String.format(Locale.US, "%010d 00000 n \n", objOffset))
                    writeAscii(
                        out,
                        "trailer\n<< /Size ${objId + 1} /Root ${classicTrailer.rootRef} /Prev ${classicTrailer.startXref} >>\n" +
                            "startxref\n$newXrefOffset\n%%EOF\n"
                    )
                } else {
                    // 2b) Safe tail fallback for PDF 1.5+ cross-reference stream PDFs
                    writeAscii(out, "%TALGOL_DATA_V1\n")
                    val zipStart = out.bytesWritten
                    copyFileToStream(zipFile, out)
                    writeAscii(out, "\n$MARKER_PREFIX$zipStart:$zipLen:$origLen$MARKER_SUFFIX\n")
                    if (fallbackStartXref != null) {
                        writeAscii(out, "startxref\n$fallbackStartXref\n%%EOF\n")
                    } else {
                        writeAscii(out, "%%EOF\n")
                    }
                }
                out.flush()
            }

            zipFile.delete()
            tmpZip = null
            replaceFileAtomically(outTmp, outputFile)
            tmpOut = null
            true
        }.getOrElse {
            tmpZip?.delete()
            tmpOut?.delete()
            false
        }
    }

    /**
     * Checks [pdfFile] for an embedded TalGol PDF bundle. If found, extracts all media
     * files into [mediaDirForDoc] and returns the restored annotations & bookmarks with
     * local file paths ready for editing, viewing, moving, erasing, and playback.
     */
    suspend fun extractBundleFromPdf(
        context: Context,
        pdfFile: File,
        targetDocId: String
    ): ExtractedPdfBundle? = withContext(Dispatchers.IO) {
        if (!pdfFile.exists()) return@withContext null
        var tmpZip: File? = null
        runCatching {
            val ptr = findBundlePointer(pdfFile) ?: return@withContext null
            if (ptr.zipStartOffset < 0L || ptr.zipLength <= 0L ||
                ptr.zipStartOffset + ptr.zipLength > pdfFile.length()
            ) {
                return@withContext null
            }

            val zipFile = File.createTempFile("talgol_extract_", ".zip", context.cacheDir)
            tmpZip = zipFile
            RandomAccessFile(pdfFile, "r").use { raf ->
                raf.seek(ptr.zipStartOffset)
                BufferedOutputStream(FileOutputStream(zipFile), 64 * 1024).use { out ->
                    var remaining = ptr.zipLength
                    val buffer = ByteArray(64 * 1024)
                    while (remaining > 0L) {
                        val toRead = minOf(remaining, buffer.size.toLong()).toInt()
                        val read = raf.read(buffer, 0, toRead)
                        if (read <= 0) break
                        out.write(buffer, 0, read)
                        remaining -= read
                    }
                }
            }

            val destMediaDir = mediaDirForDoc(context, targetDocId).apply { mkdirs() }
            val canonicalMediaDir = destMediaDir.canonicalFile
            val extractedPaths = mutableMapOf<String, String>()
            var annotationsJson = ""
            var bookmarksJson = ""

            ZipFile(zipFile).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    if (entry.isDirectory) continue
                    val name = entry.name
                    if (name.contains("..")) continue
                    when {
                        name == ANNOTATIONS_ENTRY -> {
                            annotationsJson = zip.getInputStream(entry).bufferedReader(Charsets.UTF_8).use { it.readText() }
                        }
                        name == BOOKMARKS_ENTRY -> {
                            bookmarksJson = zip.getInputStream(entry).bufferedReader(Charsets.UTF_8).use { it.readText() }
                        }
                        name.startsWith("media/") -> {
                            val fileName = name.removePrefix("media/")
                            if (fileName.isBlank() || fileName.contains('/') || fileName.contains('\\')) continue
                            val targetFile = File(destMediaDir, fileName).canonicalFile
                            if (!targetFile.path.startsWith(canonicalMediaDir.path + File.separator)) continue
                            zip.getInputStream(entry).use { input ->
                                BufferedOutputStream(FileOutputStream(targetFile), 64 * 1024).use { output ->
                                    input.copyTo(output)
                                }
                            }
                            extractedPaths["$MEDIA_URI_PREFIX$fileName"] = targetFile.absolutePath
                        }
                    }
                }
            }

            zipFile.delete()
            tmpZip = null

            val rawMap = AnnotationSerializer.decodeAnnotationsMap(annotationsJson)
            val restoredMap = rawMap.mapValues { (_, list) ->
                list.map { ann ->
                    ann.copy(
                        audioPath = extractedPaths[ann.audioPath] ?: ann.audioPath,
                        noteImagePath = extractedPaths[ann.noteImagePath] ?: ann.noteImagePath,
                        attachmentUriOrPath = extractedPaths[ann.attachmentUriOrPath] ?: ann.attachmentUriOrPath,
                        fontPath = extractedPaths[ann.fontPath] ?: ann.fontPath,
                        stampImagePath = extractedPaths[ann.stampImagePath] ?: ann.stampImagePath
                    )
                }
            }
            val bookmarks = AnnotationSerializer.decodeBookmarks(bookmarksJson)
            ExtractedPdfBundle(annotationsMap = restoredMap, bookmarks = bookmarks)
        }.getOrElse {
            tmpZip?.delete()
            null
        }
    }

    private fun findBundlePointer(file: File): BundlePointer? {
        val len = file.length()
        if (len < 32L) return null
        val tailSize = minOf(len, 2048L).toInt()
        val buf = ByteArray(tailSize)
        RandomAccessFile(file, "r").use { raf ->
            raf.seek(len - tailSize)
            raf.readFully(buf)
        }
        val tailStr = String(buf, Charsets.ISO_8859_1)
        val match = MARKER_REGEX.findAll(tailStr).lastOrNull() ?: return null
        val zipStart = match.groupValues[1].toLongOrNull() ?: return null
        val zipLen = match.groupValues[2].toLongOrNull() ?: return null
        val origLen = match.groupValues[3].toLongOrNull() ?: return null
        if (origLen <= 0L || origLen > len || zipStart + zipLen > len) return null
        return BundlePointer(zipStart, zipLen, origLen)
    }

    private fun parseClassicTrailer(file: File, origLen: Long): ClassicTrailer? {
        val tailSize = minOf(origLen, 8192L).toInt()
        if (tailSize <= 0) return null
        val buf = ByteArray(tailSize)
        RandomAccessFile(file, "r").use { raf ->
            raf.seek(origLen - tailSize)
            raf.readFully(buf)
        }
        val tail = String(buf, Charsets.ISO_8859_1)
        val startXref = STARTXREF_REGEX.findAll(tail).lastOrNull()
            ?.groupValues?.get(1)?.toLongOrNull() ?: return null
        val trailerBody = TRAILER_REGEX.findAll(tail).lastOrNull()
            ?.groupValues?.get(1) ?: return null
        val size = SIZE_REGEX.find(trailerBody)?.groupValues?.get(1)?.toIntOrNull() ?: return null
        val rootRef = ROOT_REGEX.find(trailerBody)?.groupValues?.get(1)?.trim() ?: return null
        if (size <= 0 || rootRef.isBlank()) return null
        return ClassicTrailer(size = size, rootRef = rootRef, startXref = startXref)
    }

    private fun parseLastStartXref(file: File, origLen: Long): Long? {
        val tailSize = minOf(origLen, 2048L).toInt()
        if (tailSize <= 0) return null
        val buf = ByteArray(tailSize)
        RandomAccessFile(file, "r").use { raf ->
            raf.seek(origLen - tailSize)
            raf.readFully(buf)
        }
        val tail = String(buf, Charsets.ISO_8859_1)
        return STARTXREF_REGEX.findAll(tail).lastOrNull()?.groupValues?.get(1)?.toLongOrNull()
    }

    private fun lastByteBefore(file: File, length: Long): Int {
        if (length <= 0L) return '\n'.code
        return RandomAccessFile(file, "r").use { raf ->
            raf.seek(length - 1L)
            raf.read()
        }
    }

    private fun copyPrefix(source: File, dest: File, length: Long) {
        BufferedOutputStream(FileOutputStream(dest), 64 * 1024).use { out ->
            copyPrefixToStream(source, length, out)
        }
    }

    private fun copyPrefixToStream(source: File, length: Long, out: OutputStream) {
        BufferedInputStream(FileInputStream(source), 64 * 1024).use { input ->
            val buf = ByteArray(64 * 1024)
            var remaining = length
            while (remaining > 0L) {
                val toRead = minOf(remaining, buf.size.toLong()).toInt()
                val read = input.read(buf, 0, toRead)
                if (read <= 0) break
                out.write(buf, 0, read)
                remaining -= read
            }
        }
    }

    private fun copyFileToStream(source: File, out: OutputStream) {
        BufferedInputStream(FileInputStream(source), 64 * 1024).use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                out.write(buf, 0, read)
            }
        }
    }

    private fun replaceFileAtomically(tempFile: File, targetFile: File) {
        targetFile.parentFile?.mkdirs()
        if (!tempFile.renameTo(targetFile)) {
            tempFile.copyTo(targetFile, overwrite = true)
            tempFile.delete()
        }
    }

    private fun writeAscii(out: OutputStream, text: String) {
        out.write(text.toByteArray(Charsets.US_ASCII))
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
}
