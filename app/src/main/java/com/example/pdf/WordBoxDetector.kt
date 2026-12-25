package com.example.pdf

import android.graphics.Bitmap
import com.example.model.NormalizedPoint
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.math.hypot

data class NormalizedWordBox(
    val text: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

object WordBoxDetector {
    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val cache = ConcurrentHashMap<String, List<NormalizedWordBox>>()

    suspend fun findWordAt(
        bitmap: Bitmap,
        docCacheKey: String,
        pageIndex: Int,
        normPt: NormalizedPoint
    ): NormalizedWordBox? {
        val fullKey = "${docCacheKey}_p$pageIndex"
        val words = cache[fullKey] ?: detectWords(bitmap).also { detected ->
            if (detected.isNotEmpty()) {
                cache[fullKey] = detected
            }
        }
        if (words.isEmpty()) return null

        // First: exact hit inside word box (with tiny padding for finger width)
        val padX = 0.008f
        val padY = 0.008f
        words.firstOrNull { box ->
            normPt.x in (box.left - padX)..(box.right + padX) &&
                normPt.y in (box.top - padY)..(box.bottom + padY)
        }?.let { return it }

        // Second: closest word within a tight forgiving radius
        return words
            .map { box ->
                val cx = (box.left + box.right) / 2f
                val cy = (box.top + box.bottom) / 2f
                val dx = when {
                    normPt.x < box.left -> box.left - normPt.x
                    normPt.x > box.right -> normPt.x - box.right
                    else -> 0f
                }
                val dy = when {
                    normPt.y < box.top -> box.top - normPt.y
                    normPt.y > box.bottom -> normPt.y - box.bottom
                    else -> 0f
                }
                box to hypot(dx.coerceAtLeast(0f), dy.coerceAtLeast(0f)).coerceAtMost(hypot(cx - normPt.x, cy - normPt.y))
            }
            .filter { it.second <= 0.032f }
            .minByOrNull { it.second }
            ?.first
    }

    fun clearCache() {
        cache.clear()
    }

    private suspend fun detectWords(bitmap: Bitmap): List<NormalizedWordBox> = withContext(Dispatchers.Default) {
        val w = bitmap.width.coerceAtLeast(1).toFloat()
        val h = bitmap.height.coerceAtLeast(1).toFloat()
        runCatching {
            val image = InputImage.fromBitmap(bitmap, 0)
            suspendCancellableCoroutine<List<NormalizedWordBox>> { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        val boxes = mutableListOf<NormalizedWordBox>()
                        for (block in visionText.textBlocks) {
                            for (line in block.lines) {
                                for (element in line.elements) {
                                    val r = element.boundingBox ?: continue
                                    val txt = element.text.trim()
                                    if (txt.isEmpty()) continue
                                    boxes.add(
                                        NormalizedWordBox(
                                            text = txt,
                                            left = (r.left / w).coerceIn(0f, 1f),
                                            top = (r.top / h).coerceIn(0f, 1f),
                                            right = (r.right / w).coerceIn(0f, 1f),
                                            bottom = (r.bottom / h).coerceIn(0f, 1f)
                                        )
                                    )
                                }
                            }
                        }
                        if (cont.isActive) cont.resume(boxes)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(emptyList())
                    }
            }
        }.getOrDefault(emptyList())
    }
}
