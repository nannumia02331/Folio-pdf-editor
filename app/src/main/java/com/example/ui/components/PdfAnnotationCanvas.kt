package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.fonts.CustomFontManager
import com.example.model.AnnotationType
import com.example.model.ArrowStyle
import com.example.model.HighlightStyle
import com.example.model.NormalizedPoint
import com.example.model.PdfAnnotation
import com.example.ui.theme.CobaltTertiary
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

val MovableAnnotationTypes = setOf(
    AnnotationType.INK,
    AnnotationType.RECTANGLE,
    AnnotationType.CIRCLE,
    AnnotationType.REDACTION,
    AnnotationType.LINE,
    AnnotationType.UNDERLINE,
    AnnotationType.HIGHLIGHT,
    AnnotationType.STRIKETHROUGH,
    AnnotationType.ARROW,
    AnnotationType.TEXT_BOX,
    AnnotationType.STAMP,
    AnnotationType.SIGNATURE
)

enum class ShapeResizeHandle {
    TOP_LEFT,
    TOP,
    TOP_RIGHT,
    RIGHT,
    BOTTOM_RIGHT,
    BOTTOM,
    BOTTOM_LEFT,
    LEFT,
    MOVE
}

fun isFreeformResizableShape(type: AnnotationType): Boolean =
    type == AnnotationType.RECTANGLE ||
        type == AnnotationType.CIRCLE ||
        type == AnnotationType.REDACTION

fun hitTestShapeHandle(
    ann: PdfAnnotation,
    pt: NormalizedPoint,
    handleRadiusNorm: Float = 0.048f
): ShapeResizeHandle? {
    if (!isFreeformResizableShape(ann.type)) return null
    val minX = min(ann.x1, ann.x2)
    val maxX = max(ann.x1, ann.x2)
    val minY = min(ann.y1, ann.y2)
    val maxY = max(ann.y1, ann.y2)
    val midX = (minX + maxX) / 2f
    val midY = (minY + maxY) / 2f

    // Corners first so small shapes still allow diagonal resizing easily
    val handles = listOf(
        ShapeResizeHandle.TOP_LEFT to NormalizedPoint(minX, minY),
        ShapeResizeHandle.TOP_RIGHT to NormalizedPoint(maxX, minY),
        ShapeResizeHandle.BOTTOM_LEFT to NormalizedPoint(minX, maxY),
        ShapeResizeHandle.BOTTOM_RIGHT to NormalizedPoint(maxX, maxY),
        ShapeResizeHandle.TOP to NormalizedPoint(midX, minY),
        ShapeResizeHandle.BOTTOM to NormalizedPoint(midX, maxY),
        ShapeResizeHandle.LEFT to NormalizedPoint(minX, midY),
        ShapeResizeHandle.RIGHT to NormalizedPoint(maxX, midY)
    )
    var best: Pair<ShapeResizeHandle, Float>? = null
    handles.forEach { (handle, pos) ->
        val d = hypot(pt.x - pos.x, pt.y - pos.y)
        if (d <= handleRadiusNorm && (best == null || d < best!!.second)) {
            best = handle to d
        }
    }
    if (best != null) return best!!.first

    val pad = 0.025f
    return if (pt.x in (minX - pad)..(maxX + pad) && pt.y in (minY - pad)..(maxY + pad)) {
        ShapeResizeHandle.MOVE
    } else null
}

fun resizeShapeByHandle(
    ann: PdfAnnotation,
    handle: ShapeResizeHandle,
    dx: Float,
    dy: Float
): PdfAnnotation {
    val minSize = 0.02f
    var left = min(ann.x1, ann.x2)
    var right = max(ann.x1, ann.x2)
    var top = min(ann.y1, ann.y2)
    var bottom = max(ann.y1, ann.y2)

    when (handle) {
        ShapeResizeHandle.MOVE -> {
            val w = right - left
            val h = bottom - top
            val nextLeft = (left + dx).coerceIn(0f, (1f - w).coerceAtLeast(0f))
            val nextTop = (top + dy).coerceIn(0f, (1f - h).coerceAtLeast(0f))
            left = nextLeft
            right = (nextLeft + w).coerceIn(0f, 1f)
            top = nextTop
            bottom = (nextTop + h).coerceIn(0f, 1f)
        }
        ShapeResizeHandle.TOP_LEFT -> {
            left = (left + dx).coerceIn(0f, right - minSize)
            top = (top + dy).coerceIn(0f, bottom - minSize)
        }
        ShapeResizeHandle.TOP -> {
            top = (top + dy).coerceIn(0f, bottom - minSize)
        }
        ShapeResizeHandle.TOP_RIGHT -> {
            right = (right + dx).coerceIn(left + minSize, 1f)
            top = (top + dy).coerceIn(0f, bottom - minSize)
        }
        ShapeResizeHandle.RIGHT -> {
            right = (right + dx).coerceIn(left + minSize, 1f)
        }
        ShapeResizeHandle.BOTTOM_RIGHT -> {
            right = (right + dx).coerceIn(left + minSize, 1f)
            bottom = (bottom + dy).coerceIn(top + minSize, 1f)
        }
        ShapeResizeHandle.BOTTOM -> {
            bottom = (bottom + dy).coerceIn(top + minSize, 1f)
        }
        ShapeResizeHandle.BOTTOM_LEFT -> {
            left = (left + dx).coerceIn(0f, right - minSize)
            bottom = (bottom + dy).coerceIn(top + minSize, 1f)
        }
        ShapeResizeHandle.LEFT -> {
            left = (left + dx).coerceIn(0f, right - minSize)
        }
    }
    return ann.copy(x1 = left, y1 = top, x2 = right, y2 = bottom)
}

fun findAnnotationNear(list: List<PdfAnnotation>, pt: NormalizedPoint): PdfAnnotation? {
    return list.findLast { ann ->
        when (ann.type) {
            AnnotationType.INK ->
                ann.points.any { hypot(it.x - pt.x, it.y - pt.y) < 0.045f }
            AnnotationType.HIGHLIGHT ->
                if (ann.points.isNotEmpty()) {
                    ann.points.any { hypot(it.x - pt.x, it.y - pt.y) < 0.045f }
                } else {
                    distToSegment(pt.x, pt.y, ann.x1, ann.y1, ann.x2, ann.y2) < 0.045f
                }
            AnnotationType.AUDIO_NOTE ->
                hypot(ann.x1 - pt.x, ann.y1 - pt.y) < max(0.06f, ann.audioSizeRatio * 0.6f)
            AnnotationType.ATTACHMENT ->
                hypot(ann.x1 - pt.x, ann.y1 - pt.y) < max(0.06f, ann.attachmentSizeRatio * 0.6f)
            AnnotationType.STICKY_NOTE ->
                hypot(ann.x1 - pt.x, ann.y1 - pt.y) < max(0.055f, ann.commentSizeRatio * 0.6f)
            AnnotationType.TEXT_BOX, AnnotationType.STAMP ->
                hypot(ann.x1 - pt.x, ann.y1 - pt.y) < 0.07f
            AnnotationType.ARROW -> isPointNearArrow(ann, pt)
            else -> isPointNearBoxOrLine(ann, pt)
        }
    }
}

fun findMovableAnnotationNear(list: List<PdfAnnotation>, pt: NormalizedPoint): PdfAnnotation? {
    return list.findLast { ann ->
        if (ann.type !in MovableAnnotationTypes) return@findLast false
        when (ann.type) {
            AnnotationType.INK ->
                ann.points.any { hypot(it.x - pt.x, it.y - pt.y) < 0.055f }
            AnnotationType.HIGHLIGHT ->
                if (ann.points.isNotEmpty()) {
                    ann.points.any { hypot(it.x - pt.x, it.y - pt.y) < 0.055f }
                } else {
                    distToSegment(pt.x, pt.y, ann.x1, ann.y1, ann.x2, ann.y2) < 0.048f
                }
            AnnotationType.UNDERLINE, AnnotationType.STRIKETHROUGH, AnnotationType.LINE ->
                distToSegment(pt.x, pt.y, ann.x1, ann.y1, ann.x2, ann.y2) < 0.048f
            AnnotationType.ARROW ->
                isPointNearArrow(ann, pt)
            AnnotationType.RECTANGLE, AnnotationType.CIRCLE, AnnotationType.REDACTION, AnnotationType.SIGNATURE ->
                isPointNearBoxOrLine(ann, pt)
            AnnotationType.STAMP -> {
                if (ann.stampImagePath.isNotBlank()) {
                    val imgW = (ann.fontSizeRatio * 5.2f).coerceIn(0.1f, 0.55f)
                    val cx = ann.x1 + imgW * 0.45f
                    val cy = ann.y1 - imgW * 0.35f
                    hypot(cx - pt.x, cy - pt.y) < max(0.09f, imgW * 0.65f)
                } else {
                    hypot(ann.x1 + 0.06f - pt.x, ann.y1 - 0.02f - pt.y) < 0.095f
                }
            }
            AnnotationType.TEXT_BOX ->
                hypot(ann.x1 + 0.06f - pt.x, ann.y1 - 0.02f - pt.y) < 0.095f
            else -> false
        }
    }
}

private fun isPointNearBoxOrLine(ann: PdfAnnotation, pt: NormalizedPoint): Boolean {
    val pad = 0.032f
    val minX = min(ann.x1, ann.x2) - pad
    val maxX = max(ann.x1, ann.x2) + pad
    val minY = min(ann.y1, ann.y2) - pad
    val maxY = max(ann.y1, ann.y2) + pad
    return pt.x in minX..maxX && pt.y in minY..maxY
}

private fun isPointNearArrow(ann: PdfAnnotation, pt: NormalizedPoint): Boolean {
    val style = ArrowStyle.fromName(ann.arrowStyle)
    val tol = 0.048f
    return when (style) {
        ArrowStyle.STRAIGHT -> distToSegment(pt.x, pt.y, ann.x1, ann.y1, ann.x2, ann.y2) < tol
        ArrowStyle.ELBOW -> {
            val midX = (ann.x1 + ann.x2) / 2f
            distToSegment(pt.x, pt.y, ann.x1, ann.y1, midX, ann.y1) < tol ||
                distToSegment(pt.x, pt.y, midX, ann.y1, midX, ann.y2) < tol ||
                distToSegment(pt.x, pt.y, midX, ann.y2, ann.x2, ann.y2) < tol
        }
        ArrowStyle.CURVED -> {
            val dx = ann.x2 - ann.x1
            val dy = ann.y2 - ann.y1
            val len = hypot(dx, dy).coerceAtLeast(0.001f)
            val curveOffset = (len * 0.28f) * if (dx >= 0f) -1f else 1f
            val nx = -dy / len
            val ny = dx / len
            val cx = (ann.x1 + ann.x2) / 2f + nx * curveOffset
            val cy = (ann.y1 + ann.y2) / 2f + ny * curveOffset
            (0..12).any { step ->
                val t = step / 12f
                val omt = 1f - t
                val bx = omt * omt * ann.x1 + 2f * omt * t * cx + t * t * ann.x2
                val by = omt * omt * ann.y1 + 2f * omt * t * cy + t * t * ann.y2
                hypot(bx - pt.x, by - pt.y) < tol
            }
        }
    }
}

private fun distToSegment(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
    val dx = x2 - x1
    val dy = y2 - y1
    val lenSq = dx * dx + dy * dy
    if (lenSq <= 0.000001f) return hypot(px - x1, py - y1)
    val t = (((px - x1) * dx + (py - y1) * dy) / lenSq).coerceIn(0f, 1f)
    return hypot(px - (x1 + t * dx), py - (y1 + t * dy))
}

fun transformAnnotationByGesture(
    ann: PdfAnnotation,
    panNormX: Float,
    panNormY: Float,
    zoom: Float
): PdfAnnotation {
    val safeZoom = zoom.coerceIn(0.6f, 1.8f)
    return when (ann.type) {
        AnnotationType.HIGHLIGHT, AnnotationType.INK -> {
            if (ann.points.isNotEmpty()) {
                val cx = ann.points.map { it.x }.average().toFloat()
                val cy = ann.points.map { it.y }.average().toFloat()
                val updatedPts = ann.points.map { p ->
                    NormalizedPoint(
                        x = (cx + (p.x - cx) * safeZoom + panNormX).coerceIn(0f, 1f),
                        y = (cy + (p.y - cy) * safeZoom + panNormY).coerceIn(0f, 1f)
                    )
                }
                val nextStroke = (ann.strokeWidth * if (safeZoom != 1f) (0.5f + 0.5f * safeZoom) else 1f)
                    .coerceIn(0.004f, 0.08f)
                ann.copy(points = updatedPts, strokeWidth = nextStroke)
            } else {
                // Straight highlight bar
                val cx = (ann.x1 + ann.x2) / 2f
                val cy = (ann.y1 + ann.y2) / 2f
                val halfW = (abs(ann.x2 - ann.x1) / 2f * safeZoom).coerceIn(0.015f, 0.49f)
                val newCx = (cx + panNormX).coerceIn(halfW, 1f - halfW)
                val newCy = (cy + panNormY).coerceIn(0.02f, 0.98f)
                val left = (newCx - halfW).coerceIn(0f, 1f)
                val right = (newCx + halfW).coerceIn(0f, 1f)
                ann.copy(
                    x1 = if (ann.x1 <= ann.x2) left else right,
                    y1 = newCy,
                    x2 = if (ann.x1 <= ann.x2) right else left,
                    y2 = newCy
                )
            }
        }
        AnnotationType.TEXT_BOX -> {
            val nextX = (ann.x1 + panNormX).coerceIn(0.01f, 0.94f)
            val nextY = (ann.y1 + panNormY).coerceIn(0.02f, 0.99f)
            val nextSize = (ann.fontSizeRatio * safeZoom).coerceIn(0.014f, 0.14f)
            ann.copy(x1 = nextX, y1 = nextY, fontSizeRatio = nextSize)
        }
        AnnotationType.STAMP -> {
            val nextX = (ann.x1 + panNormX).coerceIn(0.01f, 0.94f)
            val nextY = (ann.y1 + panNormY).coerceIn(0.02f, 0.99f)
            val curRatio = if (ann.fontSizeRatio > 0.01f) ann.fontSizeRatio else 0.032f
            val nextSize = (curRatio * safeZoom).coerceIn(0.018f, 0.14f)
            ann.copy(x1 = nextX, y1 = nextY, fontSizeRatio = nextSize)
        }
        AnnotationType.UNDERLINE, AnnotationType.STRIKETHROUGH -> {
            val cx = (ann.x1 + ann.x2) / 2f
            val cy = (ann.y1 + ann.y2) / 2f
            val halfW = (abs(ann.x2 - ann.x1) / 2f * safeZoom).coerceIn(0.018f, 0.49f)
            val newCx = (cx + panNormX).coerceIn(halfW, 1f - halfW)
            val newCy = (cy + panNormY).coerceIn(0.02f, 0.98f)
            val left = (newCx - halfW).coerceIn(0f, 1f)
            val right = (newCx + halfW).coerceIn(0f, 1f)
            ann.copy(
                x1 = if (ann.x1 <= ann.x2) left else right,
                y1 = newCy,
                x2 = if (ann.x1 <= ann.x2) right else left,
                y2 = newCy
            )
        }
        else -> {
            val cx = (ann.x1 + ann.x2) / 2f
            val cy = (ann.y1 + ann.y2) / 2f
            val dx1 = (ann.x1 - cx) * safeZoom
            val dy1 = (ann.y1 - cy) * safeZoom
            val dx2 = (ann.x2 - cx) * safeZoom
            val dy2 = (ann.y2 - cy) * safeZoom
            // Prevent collapsing too tiny
            val nx1 = cx + dx1 + panNormX
            val ny1 = cy + dy1 + panNormY
            val nx2 = cx + dx2 + panNormX
            val ny2 = cy + dy2 + panNormY
            if (hypot(nx2 - nx1, ny2 - ny1) < 0.025f) return ann
            ann.copy(
                x1 = nx1.coerceIn(0f, 1f),
                y1 = ny1.coerceIn(0f, 1f),
                x2 = nx2.coerceIn(0f, 1f),
                y2 = ny2.coerceIn(0f, 1f)
            )
        }
    }
}

fun DrawScope.drawAnnotationPreview(
    ann: PdfAnnotation,
    textMeasurer: TextMeasurer,
    isSelectedForTransform: Boolean = false,
    stampBitmaps: Map<String, ImageBitmap> = emptyMap()
) {
    val w = size.width
    val h = size.height
    val baseColor = Color(ann.colorArgb.toInt()).copy(alpha = ann.alpha)
    when (ann.type) {
        AnnotationType.INK, AnnotationType.HIGHLIGHT -> {
            if (ann.type == AnnotationType.HIGHLIGHT &&
                (HighlightStyle.fromName(ann.highlightStyle) == HighlightStyle.STRAIGHT || ann.points.isEmpty())
            ) {
                drawLine(
                    color = baseColor,
                    start = Offset(ann.x1 * w, ann.y1 * h),
                    end = Offset(ann.x2 * w, ann.y2 * h),
                    strokeWidth = max(4f, ann.strokeWidth * w),
                    cap = StrokeCap.Butt
                )
            } else {
                if (ann.points.size < 2) return
                val path = Path().apply {
                    moveTo(ann.points.first().x * w, ann.points.first().y * h)
                    for (i in 1 until ann.points.size) {
                        lineTo(ann.points[i].x * w, ann.points[i].y * h)
                    }
                }
                drawPath(
                    path = path,
                    color = baseColor,
                    style = Stroke(
                        width = ann.strokeWidth * w,
                        cap = if (ann.type == AnnotationType.HIGHLIGHT) StrokeCap.Square else StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
        AnnotationType.UNDERLINE, AnnotationType.STRIKETHROUGH, AnnotationType.LINE -> {
            drawLine(
                color = baseColor,
                start = Offset(ann.x1 * w, ann.y1 * h),
                end = Offset(ann.x2 * w, ann.y2 * h),
                strokeWidth = max(0.8f, ann.strokeWidth * w),
                cap = StrokeCap.Round
            )
        }
        AnnotationType.ARROW -> {
            val sx = ann.x1 * w
            val sy = ann.y1 * h
            val ex = ann.x2 * w
            val ey = ann.y2 * h
            val sw = max(0.8f, ann.strokeWidth * w)
            val headLen = max(10f, sw * 4.2f).coerceAtMost(max(12f, w * 0.045f))
            val headAngle: Double
            when (ArrowStyle.fromName(ann.arrowStyle)) {
                ArrowStyle.ELBOW -> {
                    val midX = (sx + ex) / 2f
                    val path = Path().apply {
                        moveTo(sx, sy)
                        lineTo(midX, sy)
                        lineTo(midX, ey)
                        lineTo(ex, ey)
                    }
                    drawPath(
                        path = path,
                        color = baseColor,
                        style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    headAngle = if (ex >= midX) 0.0 else Math.PI
                }
                ArrowStyle.CURVED -> {
                    val dx = ex - sx
                    val dy = ey - sy
                    val len = hypot(dx, dy).coerceAtLeast(1f)
                    val curveOffset = (len * 0.28f) * if (dx >= 0f) -1f else 1f
                    val nx = -dy / len
                    val ny = dx / len
                    val ctrlX = (sx + ex) / 2f + nx * curveOffset
                    val ctrlY = (sy + ey) / 2f + ny * curveOffset
                    val path = Path().apply {
                        moveTo(sx, sy)
                        quadraticTo(ctrlX, ctrlY, ex, ey)
                    }
                    drawPath(
                        path = path,
                        color = baseColor,
                        style = Stroke(width = sw, cap = StrokeCap.Round)
                    )
                    headAngle = atan2((ey - ctrlY).toDouble(), (ex - ctrlX).toDouble())
                }
                ArrowStyle.STRAIGHT -> {
                    drawLine(
                        color = baseColor,
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = sw,
                        cap = StrokeCap.Round
                    )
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
            drawPath(tipPath, color = baseColor)
        }
        AnnotationType.RECTANGLE -> {
            val tl = Offset(min(ann.x1, ann.x2) * w, min(ann.y1, ann.y2) * h)
            val sz = Size(abs(ann.x2 - ann.x1) * w, abs(ann.y2 - ann.y1) * h)
            val rPx = (ann.cornerRadiusRatio.coerceIn(0f, 0.45f) * min(sz.width, sz.height)).coerceAtLeast(0f)
            val cr = CornerRadius(rPx, rPx)
            val strokeW = max(0.8f, ann.strokeWidth * w)
            if (ann.isFilled && ann.fillOpacity > 0f) {
                val fillColor = Color(ann.colorArgb.toInt()).copy(alpha = ann.fillOpacity.coerceIn(0f, 1f))
                if (rPx > 0f) {
                    drawRoundRect(color = fillColor, topLeft = tl, size = sz, cornerRadius = cr)
                } else {
                    drawRect(color = fillColor, topLeft = tl, size = sz)
                }
            }
            if (rPx > 0f) {
                drawRoundRect(
                    color = baseColor,
                    topLeft = tl,
                    size = sz,
                    cornerRadius = cr,
                    style = Stroke(width = strokeW)
                )
            } else {
                drawRect(
                    color = baseColor,
                    topLeft = tl,
                    size = sz,
                    style = Stroke(width = strokeW)
                )
            }
        }
        AnnotationType.CIRCLE -> {
            val tl = Offset(min(ann.x1, ann.x2) * w, min(ann.y1, ann.y2) * h)
            val sz = Size(abs(ann.x2 - ann.x1) * w, abs(ann.y2 - ann.y1) * h)
            val strokeW = max(0.8f, ann.strokeWidth * w)
            if (ann.isFilled && ann.fillOpacity > 0f) {
                drawOval(
                    color = Color(ann.colorArgb.toInt()).copy(alpha = ann.fillOpacity.coerceIn(0f, 1f)),
                    topLeft = tl,
                    size = sz
                )
            }
            drawOval(
                color = baseColor,
                topLeft = tl,
                size = sz,
                style = Stroke(width = strokeW)
            )
        }
        AnnotationType.REDACTION -> {
            drawRect(
                color = baseColor,
                topLeft = Offset(min(ann.x1, ann.x2) * w, min(ann.y1, ann.y2) * h),
                size = Size(abs(ann.x2 - ann.x1) * w, abs(ann.y2 - ann.y1) * h)
            )
        }
        AnnotationType.TEXT_BOX -> {
            val fontFamily = CustomFontManager.loadComposeFontFamily(ann.fontPath) ?: FontFamily.Default
            val textSizePx = (ann.fontSizeRatio * w).coerceAtLeast(10f)
            val measured = textMeasurer.measure(
                text = ann.text,
                style = TextStyle(
                    color = baseColor,
                    fontSize = (textSizePx / density).sp,
                    fontWeight = if (ann.fontPath.isBlank()) FontWeight.Bold else FontWeight.Normal,
                    fontFamily = fontFamily
                )
            )
            val topLeft = Offset(ann.x1 * w, ann.y1 * h - measured.size.height)
            if (ann.isFilled || ann.textBorderEnabled) {
                val padX = textSizePx * 0.34f
                val padY = textSizePx * 0.2f
                val bgTopLeft = Offset(topLeft.x - padX, topLeft.y - padY)
                val bgSize = Size(measured.size.width + padX * 2f, measured.size.height + padY * 2f)
                val radius = CornerRadius(textSizePx * 0.2f, textSizePx * 0.2f)
                if (ann.isFilled && ann.fillOpacity > 0f) {
                    drawRoundRect(
                        color = Color(ann.textFillColorArgb.toInt()).copy(alpha = ann.fillOpacity.coerceIn(0f, 1f)),
                        topLeft = bgTopLeft,
                        size = bgSize,
                        cornerRadius = radius
                    )
                }
                if (ann.textBorderEnabled) {
                    drawRoundRect(
                        color = Color(ann.textBorderColorArgb.toInt()),
                        topLeft = bgTopLeft,
                        size = bgSize,
                        cornerRadius = radius,
                        style = Stroke(width = max(1f, ann.strokeWidth * w))
                    )
                }
            }
            drawText(measured, topLeft = topLeft)
        }
        AnnotationType.STICKY_NOTE -> Unit
        AnnotationType.STAMP -> {
            val imgBmp = if (ann.stampImagePath.isNotBlank()) stampBitmaps[ann.stampImagePath] else null
            if (imgBmp != null) {
                val scaleFactor = (ann.fontSizeRatio / 0.032f).coerceIn(0.45f, 3.5f)
                val targetW = (w * 0.18f * scaleFactor).coerceIn(32f, w * 0.72f)
                val imgAspect = imgBmp.height.toFloat() / imgBmp.width.coerceAtLeast(1).toFloat()
                val targetH = targetW * imgAspect
                val sx = ann.x1 * w
                val sy = ann.y1 * h - targetH
                drawImage(
                    image = imgBmp,
                    dstOffset = IntOffset(sx.toInt(), sy.toInt()),
                    dstSize = IntSize(targetW.toInt().coerceAtLeast(1), targetH.toInt().coerceAtLeast(1)),
                    alpha = ann.alpha.coerceIn(0.1f, 1f)
                )
            } else {
                val isSymbol = ann.text == "✓" || ann.text == "✘" || ann.text == "✕"
                val scaleFactor = (ann.fontSizeRatio / 0.032f).coerceIn(0.55f, 3.5f)
                val basePx = if (isSymbol) w * 0.06f * scaleFactor else max(14f, w * 0.032f * scaleFactor)
                val measured = textMeasurer.measure(
                    text = ann.text,
                    style = TextStyle(
                        color = baseColor,
                        fontSize = (basePx / density).sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                val sx = ann.x1 * w
                val sy = ann.y1 * h - measured.size.height
                if (!isSymbol) {
                    val pad = 8f
                    drawRect(
                        color = baseColor.copy(alpha = 0.14f * ann.alpha),
                        topLeft = Offset(sx - pad, sy - pad / 2),
                        size = Size(measured.size.width + pad * 2, measured.size.height + pad)
                    )
                    drawRect(
                        color = baseColor,
                        topLeft = Offset(sx - pad, sy - pad / 2),
                        size = Size(measured.size.width + pad * 2, measured.size.height + pad),
                        style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 4f)))
                    )
                }
                drawText(measured, topLeft = Offset(sx, sy))
            }
        }
        AnnotationType.SIGNATURE -> {
            val left = min(ann.x1, ann.x2) * w
            val top = min(ann.y1, ann.y2) * h
            val boxW = (abs(ann.x2 - ann.x1).coerceAtLeast(0.18f)) * w
            val boxH = (abs(ann.y2 - ann.y1).coerceAtLeast(0.06f)) * h
            if (ann.isTypedSignature) {
                val measured = textMeasurer.measure(
                    text = ann.text,
                    style = TextStyle(
                        color = baseColor,
                        fontSize = (boxH * 0.52f / density).sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic
                    )
                )
                drawText(measured, topLeft = Offset(left + 4f, top + (boxH - measured.size.height) / 2f))
            } else {
                ann.signatureStrokes.forEach { stroke ->
                    if (stroke.size < 2) return@forEach
                    val path = Path().apply {
                        moveTo(left + stroke.first().x * boxW, top + stroke.first().y * boxH)
                        for (i in 1 until stroke.size) {
                            lineTo(left + stroke[i].x * boxW, top + stroke[i].y * boxH)
                        }
                    }
                    drawPath(
                        path = path,
                        color = baseColor,
                        style = Stroke(width = max(3f, boxH * 0.055f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
        AnnotationType.AUDIO_NOTE, AnnotationType.ATTACHMENT -> Unit
    }

    if (isSelectedForTransform) {
        drawSelectionBounds(ann, w, h, textMeasurer, stampBitmaps)
    }
}

private fun DrawScope.drawSelectionBounds(
    ann: PdfAnnotation,
    w: Float,
    h: Float,
    textMeasurer: TextMeasurer,
    stampBitmaps: Map<String, ImageBitmap> = emptyMap()
) {
    val padPx = 10f
    val minX: Float
    val maxX: Float
    val minY: Float
    val maxY: Float
    when {
        (ann.type == AnnotationType.HIGHLIGHT || ann.type == AnnotationType.INK) && ann.points.isNotEmpty() -> {
            val extra = max(8f, ann.strokeWidth * w * 0.5f)
            minX = ann.points.minOf { it.x } * w - extra
            maxX = ann.points.maxOf { it.x } * w + extra
            minY = ann.points.minOf { it.y } * h - extra
            maxY = ann.points.maxOf { it.y } * h + extra
        }
        ann.type == AnnotationType.TEXT_BOX -> {
            val fontFamily = CustomFontManager.loadComposeFontFamily(ann.fontPath) ?: FontFamily.Default
            val textSizePx = (ann.fontSizeRatio * w).coerceAtLeast(10f)
            val measured = textMeasurer.measure(
                text = ann.text,
                style = TextStyle(
                    fontSize = (textSizePx / density).sp,
                    fontWeight = if (ann.fontPath.isBlank()) FontWeight.Bold else FontWeight.Normal,
                    fontFamily = fontFamily
                )
            )
            minX = ann.x1 * w - textSizePx * 0.4f
            maxX = ann.x1 * w + measured.size.width + textSizePx * 0.4f
            minY = ann.y1 * h - measured.size.height - textSizePx * 0.25f
            maxY = ann.y1 * h + textSizePx * 0.25f
        }
        ann.type == AnnotationType.STAMP -> {
            val imgBmp = if (ann.stampImagePath.isNotBlank()) stampBitmaps[ann.stampImagePath] else null
            if (imgBmp != null) {
                val scaleFactor = (ann.fontSizeRatio / 0.032f).coerceIn(0.45f, 3.5f)
                val targetW = (w * 0.18f * scaleFactor).coerceIn(32f, w * 0.72f)
                val imgAspect = imgBmp.height.toFloat() / imgBmp.width.coerceAtLeast(1).toFloat()
                val targetH = targetW * imgAspect
                minX = ann.x1 * w - 6f
                maxX = ann.x1 * w + targetW + 6f
                minY = ann.y1 * h - targetH - 6f
                maxY = ann.y1 * h + 6f
            } else {
                val isSymbol = ann.text == "✓" || ann.text == "✘" || ann.text == "✕"
                val scaleFactor = (ann.fontSizeRatio / 0.032f).coerceIn(0.55f, 3.5f)
                val basePx = if (isSymbol) w * 0.06f * scaleFactor else max(14f, w * 0.032f * scaleFactor)
                val measured = textMeasurer.measure(
                    text = ann.text,
                    style = TextStyle(fontSize = (basePx / density).sp, fontWeight = FontWeight.Bold)
                )
                minX = ann.x1 * w - 12f
                maxX = ann.x1 * w + measured.size.width + 12f
                minY = ann.y1 * h - measured.size.height - 8f
                maxY = ann.y1 * h + 8f
            }
        }
        else -> {
            val extraY = if (ann.type == AnnotationType.HIGHLIGHT) max(padPx, ann.strokeWidth * w * 0.55f) else padPx
            val pad = if (isFreeformResizableShape(ann.type)) 0f else padPx
            minX = min(ann.x1, ann.x2) * w - pad
            maxX = max(ann.x1, ann.x2) * w + pad
            minY = min(ann.y1, ann.y2) * h - (if (isFreeformResizableShape(ann.type)) 0f else extraY)
            maxY = max(ann.y1, ann.y2) * h + (if (isFreeformResizableShape(ann.type)) 0f else extraY)
        }
    }
    val tl = Offset(minX, minY)
    val sz = Size((maxX - minX).coerceAtLeast(18f), (maxY - minY).coerceAtLeast(18f))
    val accent = Color(0xFFE05219)
    val secondaryAccent = CobaltTertiary

    drawRect(
        color = secondaryAccent.copy(alpha = 0.06f),
        topLeft = tl,
        size = sz
    )
    drawRect(
        color = accent,
        topLeft = tl,
        size = sz,
        style = Stroke(
            width = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 7f), 0f)
        )
    )
    val corners = listOf(
        Offset(tl.x, tl.y),
        Offset(tl.x + sz.width, tl.y),
        Offset(tl.x, tl.y + sz.height),
        Offset(tl.x + sz.width, tl.y + sz.height)
    )
    corners.forEach { c ->
        drawCircle(color = Color.White, radius = 11f, center = c)
        drawCircle(color = accent, radius = 7.5f, center = c)
    }

    // For Box, Oval, and Redaction draw crisp edge midpoint handles so users can freely stretch width & height!
    if (isFreeformResizableShape(ann.type)) {
        val midX = tl.x + sz.width / 2f
        val midY = tl.y + sz.height / 2f
        val pillW = 24f
        val pillH = 9f
        // Top & Bottom horizontal pill handles
        listOf(Offset(midX, tl.y), Offset(midX, tl.y + sz.height)).forEach { p ->
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(p.x - pillW / 2f - 2f, p.y - pillH / 2f - 2f),
                size = Size(pillW + 4f, pillH + 4f),
                cornerRadius = CornerRadius(99f, 99f)
            )
            drawRoundRect(
                color = secondaryAccent,
                topLeft = Offset(p.x - pillW / 2f, p.y - pillH / 2f),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(99f, 99f)
            )
        }
        // Left & Right vertical pill handles
        listOf(Offset(tl.x, midY), Offset(tl.x + sz.width, midY)).forEach { p ->
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(p.x - pillH / 2f - 2f, p.y - pillW / 2f - 2f),
                size = Size(pillH + 4f, pillW + 4f),
                cornerRadius = CornerRadius(99f, 99f)
            )
            drawRoundRect(
                color = secondaryAccent,
                topLeft = Offset(p.x - pillH / 2f, p.y - pillW / 2f),
                size = Size(pillH, pillW),
                cornerRadius = CornerRadius(99f, 99f)
            )
        }
    }
}
