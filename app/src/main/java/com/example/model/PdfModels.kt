package com.example.model

import androidx.compose.ui.graphics.Color

enum class AnnotationType {
    INK,
    HIGHLIGHT,
    UNDERLINE,
    STRIKETHROUGH,
    RECTANGLE,
    CIRCLE,
    LINE,
    ARROW,
    TEXT_BOX,
    STICKY_NOTE,
    STAMP,
    SIGNATURE,
    REDACTION,
    AUDIO_NOTE,
    ATTACHMENT
}

enum class ArrowStyle(val labelEn: String) {
    ELBOW("Elbow"),
    CURVED("Curved"),
    STRAIGHT("Straight");

    companion object {
        fun fromName(name: String?): ArrowStyle =
            entries.firstOrNull { it.name == name } ?: STRAIGHT
    }
}

enum class HighlightStyle(val labelEn: String) {
    FREEHAND("Free"),
    STRAIGHT("Straight");

    companion object {
        fun fromName(name: String?): HighlightStyle =
            entries.firstOrNull { it.name == name } ?: FREEHAND
    }
}

enum class AttachmentKind(val labelEn: String, val labelBn: String, val mimeType: String) {
    IMAGE("Image", "ছবি", "image/*"),
    VIDEO("Video", "ভিডিও", "video/*"),
    AUDIO("Audio", "অডিও", "audio/*"),
    LINK("Link", "লিঙ্ক", "text/uri-list");

    companion object {
        fun fromName(name: String?): AttachmentKind =
            entries.firstOrNull { it.name == name } ?: LINK
    }
}

data class CustomFontItem(
    val id: String,
    val name: String,
    val filePath: String
)

enum class EditorTool(val labelEn: String, val labelBn: String) {
    VIEW("View", "দেখুন"),
    TAL("Tal", "তাল"),
    INK("Pen", "কলম"),
    HIGHLIGHT("Highlight", "হাইলাইট"),
    UNDERLINE("Underline", "আন্ডারলাইন"),
    STRIKETHROUGH("Strike", "স্ট্রাইক"),
    SHAPE_RECT("Box", "আয়ত"),
    SHAPE_CIRCLE("Oval", "বৃত্ত"),
    SHAPE_ARROW("Arrow", "তীর"),
    TEXT_BOX("Text", "টেক্সট"),
    STICKY_NOTE("Note", "নোট"),
    VOICE("Voice", "ভয়েস"),
    STAMP("Stamp", "স্ট্যাম্প"),
    SIGNATURE("Sign", "স্বাক্ষর"),
    REDACT("Redact", "রিড্যাক্ট"),
    ERASER("Erase", "মুছুন"),
    ATTACHMENT("Attach", "সংযুক্তি")
}

enum class ReadingTheme(val labelEn: String, val labelBn: String) {
    PAPER("Paper", "কাগজ"),
    SEPIA("Sepia", "সেপিয়া"),
    NIGHT("Night", "রাত")
}

enum class PageTemplate(val labelEn: String, val labelBn: String, val description: String) {
    BLANK("Blank", "সাদা পৃষ্ঠা", "Clean ivory sheet"),
    LINED("Lined", "দাগ টানা", "Ruled writing lines"),
    GRID("Grid", "গ্রিড", "Engineering graph grid"),
    DOTTED("Dotted", "ডটেড", "Minimal dot matrix"),
    MEETING_NOTES("Meeting Notes", "মিটিং নোটস", "Agenda & action items"),
    INVOICE("Invoice", "ইনভয়েস", "Clean billing layout")
}

enum class CompressionPreset(
    val labelEn: String,
    val labelBn: String,
    val dpiScale: Float,
    val jpegQuality: Int,
    val detail: String
) {
    HIGH("High Quality", "উচ্চ মান", 1.5f, 88, "Best for printing"),
    BALANCED("Balanced", "মাঝারি", 1.15f, 68, "Ideal for sharing"),
    SMALL("Max Compress", "সর্বোচ্চ কমপ্রেস", 0.85f, 45, "Smallest file size")
}

enum class ThemeMode(val labelEn: String, val labelBn: String) {
    SYSTEM("System", "সিস্টেম"),
    LIGHT("Light", "লাইট"),
    DARK("Dark", "ডার্ক")
}

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    BENGALI("bn", "বাংলা")
}

data class NormalizedPoint(
    val x: Float,
    val y: Float
)

data class PdfAnnotation(
    val id: String,
    val type: AnnotationType,
    val colorArgb: Long,
    val strokeWidth: Float = 0.006f,
    val alpha: Float = 1f,
    val points: List<NormalizedPoint> = emptyList(),
    val x1: Float = 0f,
    val y1: Float = 0f,
    val x2: Float = 0f,
    val y2: Float = 0f,
    val text: String = "",
    val fontSizeRatio: Float = 0.028f,
    val signatureStrokes: List<List<NormalizedPoint>> = emptyList(),
    val isTypedSignature: Boolean = false,
    val audioPath: String = "",
    val audioDurationMs: Long = 0L,
    val audioSizeRatio: Float = 0.11f,
    val commentIcon: String = CommentIconStyle.CHAT_BUBBLE.name,
    val commentSizeRatio: Float = 0.072f,
    val isFilled: Boolean = false,
    val fillOpacity: Float = 0.28f,
    val cornerRadiusRatio: Float = 0f,
    val arrowStyle: String = ArrowStyle.STRAIGHT.name,
    val showCircleBackground: Boolean = true,
    val highlightStyle: String = HighlightStyle.FREEHAND.name,
    val fontPath: String = "",
    val attachmentKind: String = AttachmentKind.LINK.name,
    val attachmentUriOrPath: String = "",
    val attachmentSizeRatio: Float = 0.085f,
    val attachmentMimeType: String = "",
    val noteImagePath: String = "",
    val textBorderEnabled: Boolean = false,
    val textBorderColorArgb: Long = 0xFF161D29L,
    val textFillColorArgb: Long = 0xFFFFEB3BL,
    val timestamp: Long = System.currentTimeMillis()
)

data class WatermarkConfig(
    val text: String,
    val opacity: Float = 0.22f,
    val angleDegrees: Float = -35f,
    val colorArgb: Long = 0xFFE05219,
    val sizeRatio: Float = 0.09f
)

data class PageNumberConfig(
    val enabled: Boolean = false,
    val headerText: String = "",
    val prefix: String = "Page ",
    val atBottom: Boolean = true,
    val centerAligned: Boolean = true
)

sealed interface PageOperation {
    data class Existing(val originalIndex: Int, val rotationDegrees: Int = 0) : PageOperation
    data object Blank : PageOperation
}

val AvailableStamps = listOf(
    "APPROVED" to 0xFF1E7E63L,
    "CONFIDENTIAL" to 0xFFC62828L,
    "DRAFT" to 0xFFC77700L,
    "REVIEWED" to 0xFF2D5BD6L,
    "FINAL" to 0xFF161D29L,
    "PAID" to 0xFF1E7E63L,
    "URGENT" to 0xFFE05219L,
    "✓" to 0xFF1E7E63L,
    "✘" to 0xFFC62828L,
)

val AttachmentBadgeColors = listOf(
    0xFF2D5BD6L, // Cobalt (Image)
    0xFFE91E63L, // Rose (Video)
    0xFFE05219L, // Terracotta (Audio)
    0xFF1E7E63L, // Emerald (Link)
    0xFF7B1FA2L, // Violet
    0xFFFF9800L, // Amber
    0xFF00897BL, // Teal
    0xFF37474FL, // Deep Slate
)

val VoiceBadgeColors = listOf(
    0xFFE05219L, // Terracotta Coral
    0xFF2D5BD6L, // Electric Cobalt
    0xFF1E7E63L, // Emerald Green
    0xFFE91E63L, // Vibrant Rose
    0xFF8E24AAL, // Royal Violet
    0xFFFF9800L, // Warm Amber
    0xFF00897BL, // Deep Teal
    0xFF3949ABL, // Indigo
)

enum class CommentIconStyle(val labelEn: String, val labelBn: String) {
    CHAT_BUBBLE("Bubble", "মেসেজ"),
    STICKY_NOTE("Note", "নোট"),
    PIN("Pin", "পিন"),
    STAR("Star", "স্টার"),
    FLAG("Flag", "পতাকা"),
    BOOKMARK("Bookmark", "বুকমার্ক"),
    IDEA("Idea", "আইডিয়া"),
    INFO("Info", "তথ্য"),
    WARNING("Alert", "সতর্কতা"),
    QUESTION("Question", "প্রশ্ন"),
    HEART("Heart", "পছন্দ"),
    CHECK("Check", "সম্পন্ন");

    companion object {
        fun fromName(name: String?): CommentIconStyle =
            entries.firstOrNull { it.name == name } ?: CHAT_BUBBLE
    }
}

val CommentBadgeColors = listOf(
    0xFFFFA000L, // Warm Amber
    0xFFE05219L, // Terracotta
    0xFF2D5BD6L, // Cobalt
    0xFF1E7E63L, // Emerald
    0xFFD81B60L, // Rose
    0xFF7B1FA2L, // Violet
    0xFF00897BL, // Teal
    0xFF37474FL, // Deep Slate
)

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
        else -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
    }
}

fun Color.toArgbLong(): Long {
    val a = (alpha * 255).toInt().coerceIn(0, 255)
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return ((a.toLong() shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong())
}

fun withColorAlpha(argb: Long, opacity: Float): Long {
    val a = (opacity.coerceIn(0.15f, 1f) * 255f).toInt().coerceIn(38, 255).toLong()
    return (argb and 0x00FFFFFFL) or (a shl 24)
}

fun extractColorAlpha(argb: Long): Float =
    (((argb ushr 24) and 0xFFL).toFloat() / 255f).coerceIn(0.15f, 1f)

fun stripColorAlpha(argb: Long): Long = (argb and 0x00FFFFFFL) or 0xFF000000L

fun localized(lang: AppLanguage, en: String, bn: String): String =
    if (lang == AppLanguage.BENGALI) bn else en
