package com.example.audio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class AudioAssetResult(
    val filePath: String,
    val label: String,
    val durationMs: Long
)

class VoiceRecorderManager(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startedAtMs: Long = 0L

    fun startRecording(): File? {
        stopAndReleaseOnly()
        val audioDir = File(context.filesDir, "audio").apply { mkdirs() }
        val outFile = File(audioDir, "voice_${UUID.randomUUID()}.m4a")
        return runCatching {
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(96_000)
            mr.setAudioSamplingRate(44_100)
            mr.setOutputFile(outFile.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            currentFile = outFile
            startedAtMs = System.currentTimeMillis()
            outFile
        }.getOrElse {
            outFile.delete()
            stopAndReleaseOnly()
            null
        }
    }

    fun stopRecording(): AudioAssetResult? {
        val file = currentFile ?: return null
        val elapsed = (System.currentTimeMillis() - startedAtMs).coerceAtLeast(300L)
        return runCatching {
            recorder?.stop()
            recorder?.release()
            recorder = null
            currentFile = null
            val duration = getAudioDurationMs(file.absolutePath).takeIf { it > 0L } ?: elapsed
            AudioAssetResult(
                filePath = file.absolutePath,
                label = "Voice Note",
                durationMs = duration
            )
        }.getOrElse {
            stopAndReleaseOnly()
            if (file.exists() && file.length() > 100L) {
                AudioAssetResult(file.absolutePath, "Voice Note", elapsed)
            } else {
                file.delete()
                null
            }
        }
    }

    fun cancelRecording() {
        val file = currentFile
        stopAndReleaseOnly()
        file?.delete()
    }

    fun release() {
        stopAndReleaseOnly()
    }

    private fun stopAndReleaseOnly() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        currentFile = null
    }
}

suspend fun copyAudioFromUri(context: Context, uri: Uri): AudioAssetResult? =
    withContext(Dispatchers.IO) {
        runCatching {
            val rawName = resolveAudioName(context, uri) ?: "Audio Clip"
            val ext = rawName.substringAfterLast('.', "m4a")
                .lowercase()
                .takeIf { it.length in 2..5 && it.all(Char::isLetterOrDigit) } ?: "m4a"
            val cleanLabel = rawName.substringBeforeLast('.').ifBlank { "Audio Clip" }.take(36)
            val audioDir = File(context.filesDir, "audio").apply { mkdirs() }
            val outFile = File(audioDir, "clip_${UUID.randomUUID()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            if (!outFile.exists() || outFile.length() == 0L) {
                outFile.delete()
                return@withContext null
            }
            val duration = getAudioDurationMs(outFile.absolutePath)
            AudioAssetResult(
                filePath = outFile.absolutePath,
                label = cleanLabel,
                durationMs = duration
            )
        }.getOrNull()
    }

fun getAudioDurationMs(path: String): Long {
    if (path.isBlank()) return 0L
    val retriever = MediaMetadataRetriever()
    return runCatching {
        retriever.setDataSource(path)
        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
    }.getOrDefault(0L).also {
        runCatching { retriever.release() }
    }
}

private fun resolveAudioName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()
}

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format("%02d:%02d", mins, secs)
}
