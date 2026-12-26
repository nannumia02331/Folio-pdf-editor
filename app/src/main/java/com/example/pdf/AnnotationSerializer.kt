package com.example.pdf

import com.example.model.AnnotationType
import com.example.model.NormalizedPoint
import com.example.model.PdfAnnotation
import org.json.JSONArray
import org.json.JSONObject

object AnnotationSerializer {

    fun encodeAnnotationsMap(map: Map<Int, List<PdfAnnotation>>): String {
        val root = JSONObject()
        map.forEach { (page, list) ->
            if (list.isNotEmpty()) {
                val arr = JSONArray()
                list.forEach { ann -> arr.put(encodeAnnotation(ann)) }
                root.put(page.toString(), arr)
            }
        }
        return root.toString()
    }

    fun decodeAnnotationsMap(json: String): Map<Int, List<PdfAnnotation>> {
        if (json.isBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(json)
            val result = mutableMapOf<Int, List<PdfAnnotation>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val pageIdx = key.toIntOrNull() ?: continue
                val arr = root.optJSONArray(key) ?: continue
                val list = mutableListOf<PdfAnnotation>()
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { obj ->
                        decodeAnnotation(obj)?.let { list.add(it) }
                    }
                }
                if (list.isNotEmpty()) {
                    result[pageIdx] = list
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeAnnotation(ann: PdfAnnotation): JSONObject = JSONObject().apply {
        put("id", ann.id)
        put("type", ann.type.name)
        put("color", ann.colorArgb)
        put("sw", ann.strokeWidth.toDouble())
        put("a", ann.alpha.toDouble())
        put("x1", ann.x1.toDouble())
        put("y1", ann.y1.toDouble())
        put("x2", ann.x2.toDouble())
        put("y2", ann.y2.toDouble())
        put("text", ann.text)
        put("fs", ann.fontSizeRatio.toDouble())
        put("typedSig", ann.isTypedSignature)
        put("ts", ann.timestamp)
        if (ann.audioPath.isNotEmpty()) {
            put("audioPath", ann.audioPath)
            put("audioDur", ann.audioDurationMs)
        }
        if (ann.type == AnnotationType.AUDIO_NOTE) {
            put("audioSz", ann.audioSizeRatio.toDouble())
            put("showCircle", ann.showCircleBackground)
        }
        if (ann.type == AnnotationType.STICKY_NOTE) {
            put("cIcon", ann.commentIcon)
            put("cSz", ann.commentSizeRatio.toDouble())
            put("showCircle", ann.showCircleBackground)
            if (ann.fontPath.isNotEmpty()) put("fontPath", ann.fontPath)
            if (ann.noteImagePath.isNotEmpty()) put("noteImg", ann.noteImagePath)
        }
        if (ann.type == AnnotationType.TEXT_BOX) {
            if (ann.fontPath.isNotEmpty()) put("fontPath", ann.fontPath)
            put("filled", ann.isFilled)
            put("fillAlpha", ann.fillOpacity.toDouble())
            put("tBorder", ann.textBorderEnabled)
            put("tBorderC", ann.textBorderColorArgb)
            put("tFillC", ann.textFillColorArgb)
        }
        if (ann.type == AnnotationType.HIGHLIGHT) {
            put("hlStyle", ann.highlightStyle)
        }
        if (ann.type == AnnotationType.ATTACHMENT) {
            put("attKind", ann.attachmentKind)
            put("attPath", ann.attachmentUriOrPath)
            put("attSz", ann.attachmentSizeRatio.toDouble())
            put("attMime", ann.attachmentMimeType)
            put("showCircle", ann.showCircleBackground)
        }
        if (ann.type == AnnotationType.RECTANGLE || ann.type == AnnotationType.CIRCLE) {
            put("filled", ann.isFilled)
            put("fillAlpha", ann.fillOpacity.toDouble())
            if (ann.type == AnnotationType.RECTANGLE) {
                put("cr", ann.cornerRadiusRatio.toDouble())
            }
        }
        if (ann.type == AnnotationType.ARROW) {
            put("arrowStyle", ann.arrowStyle)
        }
        if (ann.type == AnnotationType.STAMP && ann.stampImagePath.isNotEmpty()) {
            put("stampImg", ann.stampImagePath)
        }
        if (ann.points.isNotEmpty()) {
            put("pts", encodePointList(ann.points))
        }
        if (ann.signatureStrokes.isNotEmpty()) {
            put("sig", encodeStrokes(ann.signatureStrokes))
        }
    }

    private fun decodeAnnotation(obj: JSONObject): PdfAnnotation? {
        val type = runCatching { AnnotationType.valueOf(obj.getString("type")) }.getOrNull() ?: return null
        return PdfAnnotation(
            id = obj.optString("id", java.util.UUID.randomUUID().toString()),
            type = type,
            colorArgb = obj.optLong("color", 0xFF161D29L),
            strokeWidth = obj.optDouble("sw", 0.006).toFloat(),
            alpha = obj.optDouble("a", 1.0).toFloat(),
            x1 = obj.optDouble("x1", 0.0).toFloat(),
            y1 = obj.optDouble("y1", 0.0).toFloat(),
            x2 = obj.optDouble("x2", 0.0).toFloat(),
            y2 = obj.optDouble("y2", 0.0).toFloat(),
            text = obj.optString("text", ""),
            fontSizeRatio = obj.optDouble("fs", 0.028).toFloat(),
            isTypedSignature = obj.optBoolean("typedSig", false),
            audioPath = obj.optString("audioPath", ""),
            audioDurationMs = obj.optLong("audioDur", 0L),
            audioSizeRatio = obj.optDouble("audioSz", 0.09).toFloat().coerceIn(0.028f, 0.28f),
            commentIcon = obj.optString("cIcon", com.example.model.CommentIconStyle.CHAT_BUBBLE.name),
            commentSizeRatio = obj.optDouble("cSz", 0.062).toFloat().coerceIn(0.022f, 0.18f),
            isFilled = obj.optBoolean("filled", false),
            fillOpacity = obj.optDouble("fillAlpha", 0.28).toFloat().coerceIn(0f, 1f),
            cornerRadiusRatio = obj.optDouble("cr", 0.0).toFloat().coerceIn(0f, 0.45f),
            arrowStyle = obj.optString("arrowStyle", com.example.model.ArrowStyle.STRAIGHT.name),
            showCircleBackground = obj.optBoolean("showCircle", true),
            highlightStyle = obj.optString("hlStyle", com.example.model.HighlightStyle.FREEHAND.name),
            fontPath = obj.optString("fontPath", ""),
            attachmentKind = obj.optString("attKind", com.example.model.AttachmentKind.LINK.name),
            attachmentUriOrPath = obj.optString("attPath", ""),
            attachmentSizeRatio = obj.optDouble("attSz", 0.085).toFloat().coerceIn(0.028f, 0.28f),
            attachmentMimeType = obj.optString("attMime", ""),
            noteImagePath = obj.optString("noteImg", ""),
            textBorderEnabled = obj.optBoolean("tBorder", false),
            textBorderColorArgb = obj.optLong("tBorderC", 0xFF161D29L),
            textFillColorArgb = obj.optLong("tFillC", 0xFFFFEB3BL),
            stampImagePath = obj.optString("stampImg", ""),
            timestamp = obj.optLong("ts", System.currentTimeMillis()),
            points = obj.optJSONArray("pts")?.let { decodePointList(it) }.orEmpty(),
            signatureStrokes = obj.optJSONArray("sig")?.let { decodeStrokes(it) }.orEmpty()
        )
    }

    fun encodeStrokes(strokes: List<List<NormalizedPoint>>): JSONArray {
        val outer = JSONArray()
        strokes.forEach { stroke ->
            outer.put(encodePointList(stroke))
        }
        return outer
    }

    fun encodeStrokesString(strokes: List<List<NormalizedPoint>>): String = encodeStrokes(strokes).toString()

    fun decodeStrokesString(json: String): List<List<NormalizedPoint>> {
        if (json.isBlank()) return emptyList()
        return runCatching { decodeStrokes(JSONArray(json)) }.getOrDefault(emptyList())
    }

    private fun decodeStrokes(arr: JSONArray): List<List<NormalizedPoint>> {
        val result = mutableListOf<List<NormalizedPoint>>()
        for (i in 0 until arr.length()) {
            arr.optJSONArray(i)?.let { inner ->
                val stroke = decodePointList(inner)
                if (stroke.isNotEmpty()) result.add(stroke)
            }
        }
        return result
    }

    private fun encodePointList(points: List<NormalizedPoint>): JSONArray {
        val arr = JSONArray()
        points.forEach { pt ->
            val p = JSONArray()
            p.put(pt.x.toDouble())
            p.put(pt.y.toDouble())
            arr.put(p)
        }
        return arr
    }

    private fun decodePointList(arr: JSONArray): List<NormalizedPoint> {
        val list = mutableListOf<NormalizedPoint>()
        for (i in 0 until arr.length()) {
            val pair = arr.optJSONArray(i) ?: continue
            if (pair.length() >= 2) {
                list.add(NormalizedPoint(pair.getDouble(0).toFloat(), pair.getDouble(1).toFloat()))
            }
        }
        return list
    }

    fun encodeBookmarks(pages: Set<Int>): String {
        val arr = JSONArray()
        pages.sorted().forEach { arr.put(it) }
        return arr.toString()
    }

    fun decodeBookmarks(json: String): Set<Int> {
        if (json.isBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(json)
            val set = mutableSetOf<Int>()
            for (i in 0 until arr.length()) {
                set.add(arr.getInt(i))
            }
            set
        }.getOrDefault(emptySet())
    }
}
