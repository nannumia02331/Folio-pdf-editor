package com.example.fonts

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.text.font.FontFamily
import com.example.model.CustomFontItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.ZipInputStream

object CustomFontManager {
    private const val FONTS_DIR = "custom_fonts"
    private const val INDEX_FILE = "fonts_index.json"

    private val typefaceCache = ConcurrentHashMap<String, Typeface>()
    private val composeFontCache = ConcurrentHashMap<String, FontFamily>()

    private fun fontsDir(context: Context): File =
        File(context.filesDir, FONTS_DIR).apply { if (!exists()) mkdirs() }

    private fun indexFile(context: Context): File = File(fontsDir(context), INDEX_FILE)

    fun listFonts(context: Context): List<CustomFontItem> {
        val idxFile = indexFile(context)
        if (!idxFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(idxFile.readText())
            val out = mutableListOf<CustomFontItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val path = obj.optString("path", "")
                if (path.isNotBlank() && File(path).exists()) {
                    out.add(
                        CustomFontItem(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = obj.optString("name", "Custom Font"),
                            filePath = path
                        )
                    )
                }
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun saveFontsIndex(context: Context, items: List<CustomFontItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("path", item.filePath)
                }
            )
        }
        runCatching { indexFile(context).writeText(arr.toString()) }
    }

    suspend fun importFontFromUri(context: Context, uri: Uri): List<CustomFontItem> = withContext(Dispatchers.IO) {
        val dir = fontsDir(context)
        val displayName = resolveDisplayName(context, uri)
        val lower = displayName.lowercase()
        val imported = mutableListOf<CustomFontItem>()

        runCatching {
            if (lower.endsWith(".zip")) {
                val canonicalDir = dir.canonicalFile
                context.contentResolver.openInputStream(uri)?.use { rawIn ->
                    ZipInputStream(rawIn).use { zis ->
                        var entry = zis.nextEntry
                        while (entry != null) {
                            val entryName = entry.name
                            val entryLower = entryName.lowercase()
                            if (!entry.isDirectory &&
                                !entryName.contains("__MACOSX") &&
                                (entryLower.endsWith(".ttf") || entryLower.endsWith(".otf"))
                            ) {
                                val baseName = entryName.substringAfterLast('/').substringAfterLast('\\')
                                val ext = if (entryLower.endsWith(".otf")) "otf" else "ttf"
                                val safeFileName = "${UUID.randomUUID()}.$ext"
                                val dest = File(dir, safeFileName).canonicalFile
                                // Zip-slip protection
                                if (dest.path.startsWith(canonicalDir.path + File.separator)) {
                                    FileOutputStream(dest).use { out ->
                                        zis.copyTo(out)
                                    }
                                    if (isValidFontFile(dest)) {
                                        imported.add(
                                            CustomFontItem(
                                                id = UUID.randomUUID().toString(),
                                                name = prettifyFontName(baseName),
                                                filePath = dest.absolutePath
                                            )
                                        )
                                    } else {
                                        dest.delete()
                                    }
                                }
                            }
                            zis.closeEntry()
                            entry = zis.nextEntry
                        }
                    }
                }
            } else {
                val ext = when {
                    lower.endsWith(".otf") -> "otf"
                    lower.endsWith(".ttf") -> "ttf"
                    else -> {
                        val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
                        if (mime.contains("otf") || mime.contains("opentype")) "otf" else "ttf"
                    }
                }
                val dest = File(dir, "${UUID.randomUUID()}.$ext")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { out ->
                        input.copyTo(out)
                    }
                }
                if (dest.exists() && isValidFontFile(dest)) {
                    imported.add(
                        CustomFontItem(
                            id = UUID.randomUUID().toString(),
                            name = prettifyFontName(displayName),
                            filePath = dest.absolutePath
                        )
                    )
                } else {
                    dest.delete()
                }
            }
        }

        if (imported.isNotEmpty()) {
            val current = listFonts(context)
            saveFontsIndex(context, current + imported)
        }
        imported
    }

    fun deleteFont(context: Context, item: CustomFontItem): List<CustomFontItem> {
        typefaceCache.remove(item.filePath)
        composeFontCache.remove(item.filePath)
        runCatching { File(item.filePath).delete() }
        val updated = listFonts(context).filterNot { it.id == item.id }
        saveFontsIndex(context, updated)
        return updated
    }

    fun loadAndroidTypeface(path: String): Typeface? {
        if (path.isBlank()) return null
        typefaceCache[path]?.let { return it }
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            Typeface.createFromFile(file).also { typefaceCache[path] = it }
        }.getOrNull()
    }

    fun loadComposeFontFamily(path: String): FontFamily? {
        if (path.isBlank()) return null
        composeFontCache[path]?.let { return it }
        val tf = loadAndroidTypeface(path) ?: return null
        return runCatching {
            FontFamily(tf).also { composeFontCache[path] = it }
        }.getOrNull()
    }

    fun resolveFontDisplayName(fonts: List<CustomFontItem>, path: String): String {
        if (path.isBlank()) return "Default"
        return fonts.firstOrNull { it.filePath == path }?.name ?: "Default"
    }

    private fun isValidFontFile(file: File): Boolean = runCatching {
        if (file.length() < 128L) return false
        Typeface.createFromFile(file) != null
    }.getOrDefault(false)

    private fun prettifyFontName(raw: String): String {
        val noExt = raw
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .substringBeforeLast('.')
        return noExt
            .replace('_', ' ')
            .replace('-', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { "Custom Font" }
            .take(36)
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        var name: String? = null
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) name = c.getString(idx)
                }
            }
        }
        return name ?: uri.lastPathSegment?.substringAfterLast('/') ?: "font.ttf"
    }
}
