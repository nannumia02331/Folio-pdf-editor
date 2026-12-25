package com.example.attachments

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.example.model.AttachmentKind
import com.example.model.PdfAnnotation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class CopiedAttachment(
    val filePath: String,
    val displayName: String,
    val mimeType: String
)

object AttachmentHelper {
    private const val ATTACHMENTS_DIR = "attachments"

    private fun attachmentsDir(context: Context): File =
        File(context.filesDir, ATTACHMENTS_DIR).apply { if (!exists()) mkdirs() }

    suspend fun copyAttachmentFromUri(
        context: Context,
        uri: Uri,
        kind: AttachmentKind
    ): CopiedAttachment? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val resolvedMime = resolver.getType(uri)?.takeIf { it.isNotBlank() } ?: kind.mimeType
            val displayName = resolveDisplayName(context, uri, kind)
            val extFromName = displayName.substringAfterLast('.', "").lowercase()
                .takeIf { it.isNotBlank() && it.length <= 6 && it.all(Char::isLetterOrDigit) }
            val extFromMime = MimeTypeMap.getSingleton().getExtensionFromMimeType(resolvedMime)
            val ext = extFromName ?: extFromMime ?: defaultExt(kind)
            val dest = File(attachmentsDir(context), "${kind.name.lowercase()}_${UUID.randomUUID()}.$ext")
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { out ->
                    input.copyTo(out)
                }
            } ?: return@withContext null
            if (!dest.exists() || dest.length() == 0L) {
                dest.delete()
                return@withContext null
            }
            CopiedAttachment(
                filePath = dest.absolutePath,
                displayName = displayName,
                mimeType = resolvedMime
            )
        }.getOrNull()
    }

    /**
     * Opens an attachment with an external app (browser for links, gallery/player/audio app for files).
     * Returns null on success, or a short error message on failure.
     */
    fun openAttachmentExternally(context: Context, note: PdfAnnotation): String? {
        val kind = AttachmentKind.fromName(note.attachmentKind)
        val target = note.attachmentUriOrPath.trim()
        if (target.isEmpty()) return "Attachment target is missing."

        return when (kind) {
            AttachmentKind.LINK -> {
                val normalizedUrl = normalizeWebUrl(target)
                    ?: return "Invalid link URL."
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalizedUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                launchSafely(context, intent, "No browser app found to open link.")
            }
            AttachmentKind.IMAGE, AttachmentKind.VIDEO, AttachmentKind.AUDIO -> {
                val file = File(target)
                if (!file.exists()) return "Attached file no longer exists."
                val uri = runCatching {
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                }.getOrElse {
                    return "Could not share attachment safely."
                }
                val mime = note.attachmentMimeType.takeIf { it.isNotBlank() } ?: kind.mimeType
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, mime)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                launchSafely(context, intent, "No app installed to open this ${kind.labelEn.lowercase()}.")
            }
        }
    }

    fun normalizeWebUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val candidate = when {
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) ||
                trimmed.startsWith("mailto:", ignoreCase = true) ||
                trimmed.startsWith("tel:", ignoreCase = true) -> trimmed
            trimmed.contains('.') && !trimmed.contains(' ') -> "https://$trimmed"
            else -> return null
        }
        val parsed = runCatching { Uri.parse(candidate) }.getOrNull() ?: return null
        val scheme = parsed.scheme?.lowercase() ?: return null
        if (scheme !in setOf("http", "https", "mailto", "tel")) return null
        return candidate
    }

    private fun launchSafely(context: Context, intent: Intent, fallbackMsg: String): String? {
        return try {
            context.startActivity(intent)
            null
        } catch (_: ActivityNotFoundException) {
            fallbackMsg
        } catch (_: Exception) {
            "Could not open attachment."
        }
    }

    private fun defaultExt(kind: AttachmentKind): String = when (kind) {
        AttachmentKind.IMAGE -> "jpg"
        AttachmentKind.VIDEO -> "mp4"
        AttachmentKind.AUDIO -> "m4a"
        AttachmentKind.LINK -> "txt"
    }

    private fun resolveDisplayName(context: Context, uri: Uri, kind: AttachmentKind): String {
        var name: String? = null
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) name = c.getString(idx)
                }
            }
        }
        return name?.takeIf { it.isNotBlank() } ?: kind.labelEn
    }
}
