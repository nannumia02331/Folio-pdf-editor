package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.WebView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.fonts.CustomFontManager
import com.example.model.CommentBadgeColors
import com.example.model.CommentIconStyle
import com.example.model.CustomFontItem
import com.example.model.PdfAnnotation
import com.example.model.extractColorAlpha
import com.example.model.stripColorAlpha
import com.example.model.withColorAlpha
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

fun CommentIconStyle.toVector(): ImageVector = when (this) {
    CommentIconStyle.CHAT_BUBBLE -> Icons.Filled.ChatBubble
    CommentIconStyle.STICKY_NOTE -> Icons.Filled.StickyNote2
    CommentIconStyle.PIN -> Icons.Filled.PushPin
    CommentIconStyle.STAR -> Icons.Filled.Star
    CommentIconStyle.FLAG -> Icons.Filled.Flag
    CommentIconStyle.BOOKMARK -> Icons.Filled.Bookmark
    CommentIconStyle.IDEA -> Icons.Filled.Lightbulb
    CommentIconStyle.INFO -> Icons.Filled.Info
    CommentIconStyle.WARNING -> Icons.Filled.Warning
    CommentIconStyle.QUESTION -> Icons.Filled.Help
    CommentIconStyle.HEART -> Icons.Filled.Favorite
    CommentIconStyle.CHECK -> Icons.Filled.CheckCircle
}

private fun lighten(color: Color, amount: Float = 0.2f): Color = Color(
    red = (color.red + amount).coerceAtMost(1f),
    green = (color.green + amount).coerceAtMost(1f),
    blue = (color.blue + amount).coerceAtMost(1f),
    alpha = color.alpha
)

private val htmlTagRegex = Regex(
    """<(html|body|div|p|h[1-6]|b|i|u|s|em|strong|span|table|tr|td|th|thead|tbody|ul|ol|li|br|hr|style|a\s|font|center|img|pre|code|blockquote|section|article|header|footer|mark|small|sub|sup)\b[^>]*>""",
    RegexOption.IGNORE_CASE
)

internal fun isHtmlNoteContent(text: String): Boolean = htmlTagRegex.containsMatchIn(text)

private fun wrapHtmlDocument(rawHtml: String, isDark: Boolean): String {
    val bg = if (isDark) "#141821" else "#FFFFFF"
    val fg = if (isDark) "#ECEFF4" else "#1D2430"
    val border = if (isDark) "#2E3545" else "#D8DEE9"
    return """
        <!DOCTYPE html>
        <html>
        <head>
        <meta charset="utf-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
        <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; img-src data:;" />
        <style>
          body {
            background: $bg;
            color: $fg;
            font-family: sans-serif;
            font-size: 15px;
            line-height: 1.5;
            margin: 10px 12px;
            word-wrap: break-word;
          }
          img { max-width: 100%; height: auto; border-radius: 8px; }
          table { border-collapse: collapse; width: 100%; margin: 6px 0; }
          th, td { border: 1px solid $border; padding: 6px 8px; text-align: left; }
          pre, code { background: ${if (isDark) "#1E2430" else "#F2F4F8"}; padding: 2px 5px; border-radius: 4px; }
          a { color: #3B82F6; }
        </style>
        </head>
        <body>$rawHtml</body>
        </html>
    """.trimIndent()
}

private suspend fun copyNoteImageToInternal(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        val maxDim = 1600
        var sample = 1
        while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: return@withContext null

        val outDir = File(context.filesDir, "note_images").apply { mkdirs() }
        val outFile = File(outDir, "note_${UUID.randomUUID()}.jpg")
        FileOutputStream(outFile).use { fos ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 85, fos)
        }
        bmp.recycle()
        outFile.absolutePath
    }.getOrNull()
}

private fun formatCommentTimestamp(timestamp: Long): String =
    runCatching {
        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestamp))
    }.getOrDefault("Just now")

@Composable
fun StylishCommentBadge(
    iconStyle: CommentIconStyle,
    color: Color,
    diameterDp: Dp = 36.dp,
    showCircle: Boolean = true,
    isTransforming: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lighter = remember(color) { lighten(color, 0.22f) }
    val scale by animateFloatAsState(
        targetValue = if (isTransforming) 1.12f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "comment_badge_scale"
    )
    if (showCircle) {
        Box(
            modifier = modifier
                .scale(scale)
                .size(diameterDp)
                .then(
                    if (isTransforming) {
                        Modifier.border(
                            width = 2.5.dp,
                            color = color.copy(alpha = 0.9f),
                            shape = CircleShape
                        ).padding(3.dp)
                    } else Modifier
                )
                .shadow(
                    elevation = if (isTransforming) 8.dp else if (color.alpha > 0.7f) 4.dp else 1.dp,
                    shape = CircleShape
                )
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(lighter, color)))
                .border(
                    width = 1.8.dp,
                    color = Color.White.copy(alpha = color.alpha.coerceIn(0.45f, 1f)),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconStyle.toVector(),
                contentDescription = iconStyle.labelEn,
                tint = Color.White.copy(alpha = color.alpha.coerceIn(0.55f, 1f)),
                modifier = Modifier.size(diameterDp * 0.54f)
            )
        }
    } else {
        // Bare icon without circle background
        Box(
            modifier = modifier
                .scale(scale)
                .size(diameterDp)
                .then(
                    if (isTransforming) {
                        Modifier.border(
                            width = 2.dp,
                            color = color.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconStyle.toVector(),
                contentDescription = null,
                tint = Color.White.copy(alpha = (color.alpha * 0.75f).coerceIn(0.2f, 0.85f)),
                modifier = Modifier
                    .size(diameterDp * 0.88f)
                    .offset(x = 0.8.dp, y = 0.8.dp)
            )
            Icon(
                imageVector = iconStyle.toVector(),
                contentDescription = iconStyle.labelEn,
                tint = color,
                modifier = Modifier.size(diameterDp * 0.84f)
            )
        }
    }
}

@Composable
fun CommentIconPickerRow(
    selectedIcon: CommentIconStyle,
    accentColor: Color,
    onSelectIcon: (CommentIconStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CommentIconStyle.entries.forEach { style ->
            val isSel = style == selectedIcon
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSel) Brush.linearGradient(listOf(lighten(accentColor, 0.2f), accentColor))
                        else Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        )
                    )
                    .border(
                        width = if (isSel) 2.dp else 1.dp,
                        color = if (isSel) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .clickable { onSelectIcon(style) }
                    .testTag("comment_icon_${style.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = style.toVector(),
                    contentDescription = style.labelEn,
                    tint = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CommentColorPickerRow(
    selectedColorArgb: Long,
    onSelectColor: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentRgb = stripColorAlpha(selectedColorArgb)
    val currentAlpha = extractColorAlpha(selectedColorArgb)
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CommentBadgeColors.forEach { argb ->
            val color = Color(argb.toInt())
            val isSel = stripColorAlpha(argb) == currentRgb
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSel) 2.5.dp else 1.dp,
                        color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.8f),
                        shape = CircleShape
                    )
                    .clickable { onSelectColor(withColorAlpha(argb, currentAlpha)) },
                contentAlignment = Alignment.Center
            ) {
                if (isSel) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected color",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
        ColorPickerCircleButton(
            currentColor = Color(currentRgb.toInt()),
            isCustomSelected = CommentBadgeColors.none { stripColorAlpha(it) == currentRgb },
            diameter = 28.dp,
            enforceMinTouchTarget = true,
            testTag = "comment_settings_color_picker_circle",
            onColorPicked = { picked ->
                onSelectColor(withColorAlpha(picked.toArgb().toLong() and 0xFFFFFFFFL, currentAlpha))
            }
        )
    }
}

@Composable
fun CommentOpacitySliderRow(
    opacity: Float,
    accentColor: Color,
    onOpacityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val solidAccent = remember(accentColor) { accentColor.copy(alpha = 1f) }
    var localOpacity by remember { mutableFloatStateOf(opacity.coerceIn(0.05f, 1f)) }
    LaunchedEffect(opacity) {
        localOpacity = opacity.coerceIn(0.05f, 1f)
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Opacity",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = "${(localOpacity * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = solidAccent
            )
        }
        SlimSlider(
            value = localOpacity,
            onValueChange = {
                localOpacity = it
                onOpacityChange(it)
            },
            onValueChangeFinished = { onOpacityChange(localOpacity) },
            valueRange = 0.05f..1f,
            activeColor = solidAccent,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("comment_opacity_slider")
        )
    }
}

@Composable
fun CommentSizeSliderRow(
    sizeRatio: Float,
    iconStyle: CommentIconStyle,
    accentColor: Color,
    onSizeChange: (Float) -> Unit,
    showCircle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val minR = 0.022f
    val maxR = 0.18f
    var localRatio by remember { mutableFloatStateOf(sizeRatio.coerceIn(minR, maxR)) }
    LaunchedEffect(sizeRatio) {
        localRatio = sizeRatio.coerceIn(minR, maxR)
    }
    val previewDp = (14f + ((localRatio - minR) / (maxR - minR)) * 42f).dp
    val pct = (((localRatio - minR) / (maxR - minR)) * 100f).roundToInt().coerceIn(0, 100)
    val solidAccent = remember(accentColor) { accentColor.copy(alpha = 1f) }
    val step = (maxR - minR) * 0.05f

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Icon Size",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = solidAccent
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        val next = (localRatio - step).coerceIn(minR, maxR)
                        localRatio = next
                        onSizeChange(next)
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("−", style = MaterialTheme.typography.titleMedium, color = solidAccent)
                }
                SlimSlider(
                    value = localRatio,
                    onValueChange = { localRatio = it },
                    onValueChangeFinished = { onSizeChange(localRatio) },
                    valueRange = minR..maxR,
                    activeColor = solidAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_size_slider")
                )
                TextButton(
                    onClick = {
                        val next = (localRatio + step).coerceIn(minR, maxR)
                        localRatio = next
                        onSizeChange(next)
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("+", style = MaterialTheme.typography.titleMedium, color = solidAccent)
                }
            }
        }
        Box(
            modifier = Modifier.size(58.dp),
            contentAlignment = Alignment.Center
        ) {
            StylishCommentBadge(
                iconStyle = iconStyle,
                color = accentColor,
                diameterDp = previewDp,
                showCircle = showCircle
            )
        }
    }
}

@Composable
fun CommentOverlayLayer(
    comments: List<PdfAnnotation>,
    pageSizePx: IntSize,
    transformingCommentId: String?,
    onStartTransform: (String) -> Unit,
    onOpenComment: (PdfAnnotation) -> Unit,
    onUpdateCommentTransform: (commentId: String, newX: Float, newY: Float, newSizeRatio: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    if (pageSizePx.width <= 1 || pageSizePx.height <= 1) return
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    Box(modifier = modifier.fillMaxSize()) {
        comments.forEach { note ->
            val isTransforming = note.id == transformingCommentId
            var localX by remember(note.id, note.x1) { mutableFloatStateOf(note.x1) }
            var localY by remember(note.id, note.y1) { mutableFloatStateOf(note.y1) }
            var localSize by remember(note.id, note.commentSizeRatio) {
                mutableFloatStateOf(note.commentSizeRatio.coerceIn(0.022f, 0.18f))
            }
            val iconStyle = remember(note.commentIcon) { CommentIconStyle.fromName(note.commentIcon) }
            val baseColor = Color(note.colorArgb.toInt())

            val diameterPx = (localSize * pageSizePx.width).coerceIn(
                with(density) { 10.dp.toPx() },
                with(density) { 80.dp.toPx() }
            )
            val badgeDiameterDp = with(density) { diameterPx.toDp() }
            val badgeHalfPx = diameterPx / 2f

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (localX * pageSizePx.width - badgeHalfPx).roundToInt(),
                            y = (localY * pageSizePx.height - badgeHalfPx).roundToInt()
                        )
                    }
                    .then(
                        if (isTransforming) {
                            Modifier.pointerInput(note.id, pageSizePx) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val nextX = (localX + pan.x / pageSizePx.width.coerceAtLeast(1))
                                        .coerceIn(0.03f, 0.97f)
                                    val nextY = (localY + pan.y / pageSizePx.height.coerceAtLeast(1))
                                        .coerceIn(0.03f, 0.97f)
                                    val nextSize = (localSize * zoom).coerceIn(0.022f, 0.18f)
                                    localX = nextX
                                    localY = nextY
                                    localSize = nextSize
                                    onUpdateCommentTransform(note.id, nextX, nextY, nextSize)
                                }
                            }
                        } else Modifier
                    )
                    .pointerInput(note.id, isTransforming) {
                        detectTapGestures(
                            onTap = { onOpenComment(note) },
                            onLongPress = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartTransform(note.id)
                            }
                        )
                    }
            ) {
                StylishCommentBadge(
                    iconStyle = iconStyle,
                    color = baseColor,
                    diameterDp = badgeDiameterDp,
                    showCircle = note.showCircleBackground,
                    isTransforming = isTransforming
                )
            }
        }
    }
}

@Composable
fun AddCommentDialog(
    pageNumber: Int,
    defaultIcon: CommentIconStyle,
    defaultColorArgb: Long,
    defaultSizeRatio: Float,
    onSelectDefaultIcon: (CommentIconStyle) -> Unit,
    onSelectDefaultColor: (Long) -> Unit,
    onSelectDefaultSize: (Float) -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        text: String,
        icon: CommentIconStyle,
        colorArgb: Long,
        sizeRatio: Float,
        showCircle: Boolean,
        fontPath: String,
        noteImagePath: String
    ) -> Unit,
    initialText: String = "",
    initialNoteImagePath: String = "",
    confirmLabel: String = "Pin",
    defaultShowCircle: Boolean = true,
    onSelectDefaultShowCircle: (Boolean) -> Unit = {},
    availableFonts: List<CustomFontItem> = emptyList(),
    defaultFontPath: String = "",
    onSelectDefaultFontPath: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isImageMode by remember(initialNoteImagePath) { mutableStateOf(initialNoteImagePath.isNotBlank()) }
    var text by remember(initialText) { mutableStateOf(initialText) }
    var noteImagePath by remember(initialNoteImagePath) { mutableStateOf(initialNoteImagePath) }
    var isPickingImage by remember { mutableStateOf(false) }

    var chosenIcon by remember(defaultIcon) { mutableStateOf(defaultIcon) }
    var chosenColorArgb by remember(defaultColorArgb) { mutableLongStateOf(defaultColorArgb) }
    var chosenSizeRatio by remember(defaultSizeRatio) {
        mutableFloatStateOf(defaultSizeRatio.coerceIn(0.022f, 0.18f))
    }
    var chosenShowCircle by remember(defaultShowCircle) { mutableStateOf(defaultShowCircle) }
    var chosenFontPath by remember(defaultFontPath) { mutableStateOf(defaultFontPath) }
    var showTuneOptions by remember { mutableStateOf(false) }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(noteImagePath) {
        previewBitmap = if (noteImagePath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(noteImagePath)
                    if (!file.exists()) return@withContext null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.absolutePath, bounds)
                    var sample = 1
                    while (max(bounds.outWidth / sample, bounds.outHeight / sample) > 480) sample *= 2
                    BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
                }.getOrNull()
            }
        } else null
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isPickingImage = true
                val savedPath = copyNoteImageToInternal(context, uri)
                isPickingImage = false
                if (!savedPath.isNullOrBlank()) {
                    noteImagePath = savedPath
                    isImageMode = true
                }
            }
        }
    }

    val chosenOpacity = extractColorAlpha(chosenColorArgb)
    val chosenFontFamily = remember(chosenFontPath) { CustomFontManager.loadComposeFontFamily(chosenFontPath) }
    val accent = Color(chosenColorArgb.toInt())
    val solidAccent = accent.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lighten(solidAccent, 0.24f) }
    val currentRgb = stripColorAlpha(chosenColorArgb)
    val currentAlpha = extractColorAlpha(chosenColorArgb)
    val canSave = if (isImageMode) noteImagePath.isNotBlank() && !isPickingImage else text.isNotBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.4.dp,
                brush = Brush.linearGradient(listOf(solidAccent.copy(alpha = 0.72f), accentLight.copy(alpha = 0.48f)))
            ),
            tonalElevation = 5.dp,
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(solidAccent.copy(alpha = 0.11f), MaterialTheme.colorScheme.surface, accentLight.copy(alpha = 0.05f))
                        )
                    )
            ) {
                // Colorful gradient top accent bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(Brush.horizontalGradient(listOf(solidAccent, accentLight, solidAccent.copy(alpha = 0.7f))))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 3.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Row 1: Ultra-compact Text | Image segmented switch + bare ✘ close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { isImageMode = false },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (!isImageMode) solidAccent else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(28.dp)
                                        .testTag("note_mode_text_switch")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Notes,
                                            contentDescription = null,
                                            tint = if (!isImageMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Text",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (!isImageMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        isImageMode = true
                                        if (noteImagePath.isBlank()) {
                                            imagePickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isImageMode) solidAccent else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(28.dp)
                                        .testTag("note_mode_image_switch")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Image,
                                            contentDescription = null,
                                            tint = if (isImageMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Image",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isImageMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        CloseCrossButton(
                            onClick = onDismiss,
                            tint = solidAccent,
                            contentDescription = "Close note dialog",
                            modifier = Modifier.testTag("close_comment_dialog_button")
                        )
                    }

                    // Row 2: Compact Text/HTML input OR Image picker preview
                    if (!isImageMode) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                                .border(1.dp, solidAccent.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (text.isEmpty()) {
                                Text(
                                    text = "Write note...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                            BasicTextField(
                                value = text,
                                onValueChange = { text = it },
                                maxLines = 3,
                                cursorBrush = SolidColor(solidAccent),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontFamily = chosenFontFamily ?: FontFamily.Default
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_comment_input")
                            )
                        }
                    } else {
                        Surface(
                            onClick = {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = solidAccent.copy(alpha = 0.08f),
                            border = BorderStroke(1.2.dp, solidAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("pick_note_image_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val bmp = previewBitmap
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Selected note image",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, solidAccent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Image attached",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = solidAccent,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "Tap to change",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    TextButton(
                                        onClick = { noteImagePath = "" },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) {
                                        Text("Remove", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(solidAccent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PhotoLibrary,
                                            contentDescription = null,
                                            tint = solidAccent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isPickingImage) "Loading image..." else "Choose image from storage",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = solidAccent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Tap icon on PDF later to zoom",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Row 3: Icons | Divider | Color pill all in one compact horizontal row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1.1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CommentIconStyle.entries.forEach { style ->
                                val isSel = style == chosenIcon
                                Box(
                                    modifier = Modifier
                                        .size(27.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSel) Brush.linearGradient(listOf(accentLight, solidAccent))
                                            else Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                                )
                                            )
                                        )
                                        .clickable {
                                            chosenIcon = style
                                            onSelectDefaultIcon(style)
                                        }
                                        .testTag("add_comment_icon_${style.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = style.toVector(),
                                        contentDescription = style.labelEn,
                                        tint = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(20.dp)
                                .background(solidAccent.copy(alpha = 0.35f))
                        )

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(0.95f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CommentBadgeColors.forEach { argb ->
                                    val c = Color(argb.toInt())
                                    val isSel = stripColorAlpha(argb) == currentRgb
                                    Box(
                                        modifier = Modifier
                                            .size(21.dp)
                                            .clip(CircleShape)
                                            .background(c)
                                            .border(
                                                width = if (isSel) 2.dp else 1.dp,
                                                color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.7f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                val updated = withColorAlpha(argb, currentAlpha)
                                                chosenColorArgb = updated
                                                onSelectDefaultColor(updated)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSel) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Selected color",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                                ColorPickerCircleButton(
                                    currentColor = Color(currentRgb.toInt()),
                                    isCustomSelected = CommentBadgeColors.none { stripColorAlpha(it) == currentRgb },
                                    diameter = 21.dp,
                                    testTag = "comment_dialog_color_picker_circle",
                                    onColorPicked = { picked ->
                                        val updated = withColorAlpha(picked.toArgb().toLong() and 0xFFFFFFFFL, currentAlpha)
                                        chosenColorArgb = updated
                                        onSelectDefaultColor(updated)
                                    }
                                )
                            }
                        }
                    }

                    // Expandable Opacity, Size, Shape & Font options
                    AnimatedVisibility(
                        visible = showTuneOptions,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(solidAccent.copy(alpha = 0.06f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Opacity", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            "${(chosenOpacity * 100f).roundToInt()}%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = solidAccent
                                        )
                                    }
                                    SlimSlider(
                                        value = chosenOpacity,
                                        onValueChange = { alpha ->
                                            val updated = withColorAlpha(chosenColorArgb, alpha)
                                            chosenColorArgb = updated
                                            onSelectDefaultColor(updated)
                                        },
                                        valueRange = 0.05f..1f,
                                        activeColor = solidAccent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("add_comment_opacity_slider")
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    val pct = (((chosenSizeRatio - 0.022f) / (0.18f - 0.022f)) * 100f).roundToInt()
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Size", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            "$pct%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = solidAccent
                                        )
                                    }
                                    SlimSlider(
                                        value = chosenSizeRatio,
                                        onValueChange = { ratio ->
                                            chosenSizeRatio = ratio
                                            onSelectDefaultSize(ratio)
                                        },
                                        valueRange = 0.022f..0.18f,
                                        activeColor = solidAccent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("add_comment_size_slider")
                                    )
                                }
                                val previewDp = (14f + ((chosenSizeRatio - 0.022f) / (0.18f - 0.022f)) * 18f).dp
                                Box(modifier = Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                                    StylishCommentBadge(
                                        iconStyle = chosenIcon,
                                        color = accent,
                                        diameterDp = previewDp,
                                        showCircle = chosenShowCircle
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconShapeStyleToggle(
                                    showCircle = chosenShowCircle,
                                    accentColor = solidAccent,
                                    onChangeShowCircle = { circle ->
                                        chosenShowCircle = circle
                                        onSelectDefaultShowCircle(circle)
                                    }
                                )
                                if (availableFonts.isNotEmpty()) {
                                    Spacer(Modifier.width(6.dp))
                                    FontPickerChipRow(
                                        availableFonts = availableFonts,
                                        selectedFontPath = chosenFontPath,
                                        accentColor = solidAccent,
                                        onSelectFontPath = { path ->
                                            chosenFontPath = path
                                            onSelectDefaultFontPath(path)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Row 4: Tight footer (Tune icon | Cancel | Pin)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { showTuneOptions = !showTuneOptions },
                            modifier = Modifier.testTag("add_comment_tune_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "Size and opacity",
                                tint = if (showTuneOptions) solidAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (!isImageMode && isHtmlNoteContent(text)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = solidAccent.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Filled.Language, contentDescription = null, tint = solidAccent, modifier = Modifier.size(12.dp))
                                    Text("HTML", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = solidAccent)
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onDismiss)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cancel", color = solidAccent, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                        }
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (canSave) solidAccent else solidAccent.copy(alpha = 0.35f))
                                .clickable(enabled = canSave) {
                                    val finalText = if (isImageMode) "" else text.trim()
                                    val finalImg = if (isImageMode) noteImagePath else ""
                                    if (finalImg.isNotBlank() || finalText.isNotEmpty()) {
                                        onSave(finalText, chosenIcon, chosenColorArgb, chosenSizeRatio, chosenShowCircle, chosenFontPath, finalImg)
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("save_comment_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = chosenIcon.toVector(),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = confirmLabel,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommentViewerDialog(
    note: PdfAnnotation,
    pageNumber: Int,
    onSelectDefaultIcon: (CommentIconStyle) -> Unit,
    onSelectDefaultColor: (Long) -> Unit,
    onSelectDefaultSize: (Float) -> Unit,
    onDismiss: () -> Unit,
    onUpdate: (updated: PdfAnnotation) -> Unit,
    onDelete: () -> Unit,
    onSelectDefaultShowCircle: (Boolean) -> Unit = {},
    availableFonts: List<CustomFontItem> = emptyList(),
    onSelectDefaultFontPath: (String) -> Unit = {}
) {
    var isEditing by remember(note.id) { mutableStateOf(false) }

    if (isEditing) {
        AddCommentDialog(
            pageNumber = pageNumber,
            defaultIcon = CommentIconStyle.fromName(note.commentIcon),
            defaultColorArgb = note.colorArgb,
            defaultSizeRatio = note.commentSizeRatio.coerceIn(0.022f, 0.18f),
            defaultShowCircle = note.showCircleBackground,
            defaultFontPath = note.fontPath,
            availableFonts = availableFonts,
            initialText = note.text,
            initialNoteImagePath = note.noteImagePath,
            confirmLabel = "Save",
            onSelectDefaultIcon = onSelectDefaultIcon,
            onSelectDefaultColor = onSelectDefaultColor,
            onSelectDefaultSize = onSelectDefaultSize,
            onSelectDefaultShowCircle = onSelectDefaultShowCircle,
            onSelectDefaultFontPath = onSelectDefaultFontPath,
            onDismiss = { isEditing = false },
            onSave = { updatedText, icon, colorArgb, sizeRatio, showCircle, fontPath, updatedImgPath ->
                onUpdate(
                    note.copy(
                        text = updatedText,
                        noteImagePath = updatedImgPath,
                        commentIcon = icon.name,
                        colorArgb = colorArgb,
                        commentSizeRatio = sizeRatio,
                        showCircleBackground = showCircle,
                        fontPath = fontPath
                    )
                )
                isEditing = false
            }
        )
        return
    }

    val solidAccent = Color(note.colorArgb.toInt()).copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lighten(solidAccent, 0.25f) }
    val commentFontFamily = remember(note.fontPath) { CustomFontManager.loadComposeFontFamily(note.fontPath) }
    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val hasImage = remember(note.noteImagePath) {
        note.noteImagePath.isNotBlank() && File(note.noteImagePath).exists()
    }
    val isHtml = remember(note.text, hasImage) { !hasImage && isHtmlNoteContent(note.text) }

    var loadedImage by remember(note.noteImagePath) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(note.noteImagePath, hasImage) {
        loadedImage = if (hasImage) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(note.noteImagePath)
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.absolutePath, bounds)
                    var sample = 1
                    while (max(bounds.outWidth / sample, bounds.outHeight / sample) > 1600) sample *= 2
                    BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
                }.getOrNull()
            }
        } else null
    }

    var imgScale by remember(note.id) { mutableFloatStateOf(1f) }
    var imgOffset by remember(note.id) { mutableStateOf(Offset.Zero) }
    var imgBoxSize by remember { mutableStateOf(IntSize.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (hasImage || isHtml) 12.dp else 18.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    listOf(solidAccent.copy(alpha = 0.72f), accentLight.copy(alpha = 0.45f))
                )
            ),
            tonalElevation = 6.dp,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                solidAccent.copy(alpha = 0.12f),
                                MaterialTheme.colorScheme.surface,
                                accentLight.copy(alpha = 0.06f)
                            )
                        )
                    )
            ) {
                // Colorful gradient top accent bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(Brush.horizontalGradient(listOf(solidAccent, accentLight, solidAccent.copy(alpha = 0.75f))))
                )

                when {
                    hasImage -> {
                        // Zoomable Image Note Overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 200.dp, max = 460.dp)
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF0E1117))
                                .onSizeChanged { imgBoxSize = it }
                                .pointerInput(note.id) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            if (imgScale > 1.2f) {
                                                imgScale = 1f
                                                imgOffset = Offset.Zero
                                            } else {
                                                imgScale = 2.5f
                                            }
                                        }
                                    )
                                }
                                .pointerInput(note.id) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val nextScale = (imgScale * zoom).coerceIn(1f, 5f)
                                        imgScale = nextScale
                                        if (nextScale <= 1.01f) {
                                            imgOffset = Offset.Zero
                                        } else {
                                            val maxX = (imgBoxSize.width * (nextScale - 1f)) / 2f
                                            val maxY = (imgBoxSize.height * (nextScale - 1f)) / 2f
                                            imgOffset = Offset(
                                                x = (imgOffset.x + pan.x).coerceIn(-maxX, maxX),
                                                y = (imgOffset.y + pan.y).coerceIn(-maxY, maxY)
                                            )
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = loadedImage
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Note image",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            scaleX = imgScale
                                            scaleY = imgScale
                                            translationX = imgOffset.x
                                            translationY = imgOffset.y
                                        }
                                )
                            } else {
                                Text(
                                    text = "Loading image...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(32.dp)
                                )
                            }
                            if (imgScale > 1.05f) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Black.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "${(imgScale * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    isHtml -> {
                        // Sandboxed HTML WebView Overlay (JS & file access disabled + strict CSP)
                        val htmlDoc = remember(note.text, isDarkTheme) { wrapHtmlDocument(note.text, isDarkTheme) }
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = false
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    settings.builtInZoomControls = true
                                    settings.displayZoomControls = false
                                    settings.loadWithOverviewMode = true
                                    settings.useWideViewPort = false
                                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                }
                            },
                            update = { wv ->
                                wv.loadDataWithBaseURL(null, htmlDoc, "text/html", "UTF-8", null)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 380.dp)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("html_note_webview")
                        )
                    }

                    else -> {
                        // Plain styled comment text
                        Text(
                            text = note.text,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                lineHeight = 22.sp,
                                fontFamily = commentFontFamily ?: FontFamily.Default
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 36.dp, max = 240.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 6.dp)
                        )
                    }
                }

                HorizontalDivider(
                    color = solidAccent.copy(alpha = 0.2f),
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                // Bottom-right action icons: Edit | Delete | ✘
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 4.dp, top = 0.dp, bottom = 0.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { isEditing = true },
                        modifier = Modifier.testTag("comment_viewer_edit_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(solidAccent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit comment",
                                tint = solidAccent,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("comment_viewer_delete_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete comment",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    CloseCrossButton(
                        onClick = onDismiss,
                        tint = solidAccent.copy(alpha = 0.9f),
                        contentDescription = "Close comment",
                        modifier = Modifier.testTag("comment_viewer_close_button")
                    )
                }
            }
        }
    }
}
