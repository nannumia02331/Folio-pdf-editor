package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CommentBadgeColors
import com.example.model.CommentIconStyle
import com.example.model.PdfAnnotation
import com.example.model.extractColorAlpha
import com.example.model.stripColorAlpha
import com.example.model.withColorAlpha
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

private fun formatCommentTimestamp(timestamp: Long): String =
    runCatching {
        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestamp))
    }.getOrDefault("Just now")

@Composable
fun StylishCommentBadge(
    iconStyle: CommentIconStyle,
    color: Color,
    diameterDp: Dp = 36.dp,
    isTransforming: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lighter = remember(color) { lighten(color, 0.22f) }
    val scale by animateFloatAsState(
        targetValue = if (isTransforming) 1.12f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "comment_badge_scale"
    )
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
    val clamped = opacity.coerceIn(0.15f, 1f)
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
                text = "${(clamped * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = solidAccent
            )
        }
        Slider(
            value = clamped,
            onValueChange = onOpacityChange,
            valueRange = 0.15f..1f,
            colors = SliderDefaults.colors(
                thumbColor = solidAccent,
                activeTrackColor = solidAccent
            ),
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
    modifier: Modifier = Modifier
) {
    val clamped = sizeRatio.coerceIn(0.045f, 0.18f)
    val previewDp = (22f + ((clamped - 0.045f) / (0.18f - 0.045f)) * 34f).dp
    val pct = (((clamped - 0.045f) / (0.18f - 0.045f)) * 100f).roundToInt()
    val solidAccent = remember(accentColor) { accentColor.copy(alpha = 1f) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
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
            Slider(
                value = clamped,
                onValueChange = onSizeChange,
                valueRange = 0.045f..0.18f,
                colors = SliderDefaults.colors(
                    thumbColor = solidAccent,
                    activeTrackColor = solidAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("comment_size_slider")
            )
        }
        Box(
            modifier = Modifier.size(58.dp),
            contentAlignment = Alignment.Center
        ) {
            StylishCommentBadge(
                iconStyle = iconStyle,
                color = accentColor,
                diameterDp = previewDp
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
                mutableFloatStateOf(note.commentSizeRatio.coerceIn(0.045f, 0.18f))
            }
            val iconStyle = remember(note.commentIcon) { CommentIconStyle.fromName(note.commentIcon) }
            val baseColor = Color(note.colorArgb.toInt())

            val diameterPx = (localSize * pageSizePx.width).coerceIn(
                with(density) { 24.dp.toPx() },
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
                                        .coerceIn(0.04f, 0.96f)
                                    val nextY = (localY + pan.y / pageSizePx.height.coerceAtLeast(1))
                                        .coerceIn(0.04f, 0.96f)
                                    val nextSize = (localSize * zoom).coerceIn(0.045f, 0.18f)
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
    onSave: (text: String, icon: CommentIconStyle, colorArgb: Long, sizeRatio: Float) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var chosenIcon by remember(defaultIcon) { mutableStateOf(defaultIcon) }
    var chosenColorArgb by remember(defaultColorArgb) { mutableLongStateOf(defaultColorArgb) }
    var chosenSizeRatio by remember(defaultSizeRatio) {
        mutableFloatStateOf(defaultSizeRatio.coerceIn(0.045f, 0.18f))
    }
    var showTuneOptions by remember { mutableStateOf(false) }

    val chosenOpacity = extractColorAlpha(chosenColorArgb)
    val accent = Color(chosenColorArgb.toInt())
    val solidAccent = accent.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lighten(solidAccent, 0.2f) }
    val currentRgb = stripColorAlpha(chosenColorArgb)
    val currentAlpha = extractColorAlpha(chosenColorArgb)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Main ultra-compact rounded card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, end = 10.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 14.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Row 1: Compact comment input
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = {
                            Text(
                                text = "Write comment...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                            )
                        },
                        minLines = 1,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = solidAccent,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            cursorColor = solidAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_comment_input")
                    )

                    // Row 2: Icons | Divider | Color pill all in one horizontal row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1.1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CommentIconStyle.entries.forEach { style ->
                                val isSel = style == chosenIcon
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(34.dp)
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
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(0.95f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 5.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CommentBadgeColors.forEach { argb ->
                                    val c = Color(argb.toInt())
                                    val isSel = stripColorAlpha(argb) == currentRgb
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(24.dp)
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
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Optional expandable Opacity & Size sliders (collapsed by default to stay ultra-compact)
                    AnimatedVisibility(
                        visible = showTuneOptions,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Opacity", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        "${(chosenOpacity * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = solidAccent
                                    )
                                }
                                Slider(
                                    value = chosenOpacity,
                                    onValueChange = { alpha ->
                                        val updated = withColorAlpha(chosenColorArgb, alpha)
                                        chosenColorArgb = updated
                                        onSelectDefaultColor(updated)
                                    },
                                    valueRange = 0.15f..1f,
                                    colors = SliderDefaults.colors(thumbColor = solidAccent, activeTrackColor = solidAccent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_comment_opacity_slider")
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                val pct = (((chosenSizeRatio - 0.045f) / (0.18f - 0.045f)) * 100f).roundToInt()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Size", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        "$pct%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = solidAccent
                                    )
                                }
                                Slider(
                                    value = chosenSizeRatio,
                                    onValueChange = { ratio ->
                                        chosenSizeRatio = ratio
                                        onSelectDefaultSize(ratio)
                                    },
                                    valueRange = 0.045f..0.18f,
                                    colors = SliderDefaults.colors(thumbColor = solidAccent, activeTrackColor = solidAccent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_comment_size_slider")
                                )
                            }
                            val previewDp = (20f + ((chosenSizeRatio - 0.045f) / (0.18f - 0.045f)) * 16f).dp
                            Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                                StylishCommentBadge(
                                    iconStyle = chosenIcon,
                                    color = accent,
                                    diameterDp = previewDp
                                )
                            }
                        }
                    }

                    // Row 3: Compact footer with discreet Tune toggle, Cancel, and Pin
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
                                tint = if (showTuneOptions) solidAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(
                            onClick = onDismiss,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Cancel",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Button(
                            onClick = {
                                val trimmed = text.trim()
                                if (trimmed.isNotEmpty()) {
                                    onSave(trimmed, chosenIcon, chosenColorArgb, chosenSizeRatio)
                                }
                            },
                            enabled = text.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = solidAccent),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("save_comment_button")
                        ) {
                            Icon(
                                imageVector = chosenIcon.toVector(),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Pin")
                        }
                    }
                }
            }

            // Floating circular close (X) badge overlapping top-right corner
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(accentLight, solidAccent)))
                    .border(2.dp, Color.White, CircleShape)
                    .clickable(onClick = onDismiss)
                    .testTag("close_comment_dialog_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close comment dialog",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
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
    onDelete: () -> Unit
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var isEditing by remember(note.id) { mutableStateOf(false) }
    var showStylePicker by remember(note.id) { mutableStateOf(false) }
    var editText by remember(note.id) { mutableStateOf(note.text) }
    var chosenIcon by remember(note.id) { mutableStateOf(CommentIconStyle.fromName(note.commentIcon)) }
    var chosenColorArgb by remember(note.id) { mutableLongStateOf(note.colorArgb) }
    var chosenSizeRatio by remember(note.id) {
        mutableFloatStateOf(note.commentSizeRatio.coerceIn(0.045f, 0.18f))
    }
    var copiedFeedback by remember { mutableStateOf(false) }

    val accent = Color(chosenColorArgb.toInt())
    val solidAccent = accent.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lighten(solidAccent, 0.2f) }
    val timestampLabel = remember(note.timestamp) { formatCommentTimestamp(note.timestamp) }

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1600L)
            copiedFeedback = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 20.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Stylish gradient header banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(accentLight, solidAccent)))
                        .padding(start = 20.dp, end = 8.dp, top = 18.dp, bottom = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StylishCommentBadge(
                            iconStyle = chosenIcon,
                            color = accent,
                            diameterDp = 46.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = chosenIcon.labelEn,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "Page $pageNumber",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = timestampLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close comment", tint = Color.White)
                        }
                    }
                }

                // Main content body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (isEditing) {
                        OutlinedTextField(
                            value = editText,
                            onValueChange = { editText = it },
                            label = { Text("Edit comment") },
                            minLines = 3,
                            maxLines = 7,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                focusedLabelColor = accent,
                                cursorColor = accent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        // Stylish editorial quote card with vertical accent bar
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = accent.copy(alpha = 0.08f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = accent.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(accent)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = editText.ifBlank { note.text },
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        lineHeight = 24.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Expandable icon & color customizer (persists new choice as default!)
                    AnimatedVisibility(
                        visible = showStylePicker || isEditing,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Comment Icon",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = "Updates default",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                            CommentIconPickerRow(
                                selectedIcon = chosenIcon,
                                accentColor = accent,
                                onSelectIcon = { style ->
                                    chosenIcon = style
                                    onSelectDefaultIcon(style)
                                    onUpdate(
                                        note.copy(
                                            text = editText.trim().ifBlank { note.text },
                                            commentIcon = style.name,
                                            colorArgb = chosenColorArgb,
                                            commentSizeRatio = chosenSizeRatio
                                        )
                                    )
                                }
                            )
                            Text(
                                text = "Badge Color",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                            CommentColorPickerRow(
                                selectedColorArgb = chosenColorArgb,
                                onSelectColor = { argb ->
                                    chosenColorArgb = argb
                                    onSelectDefaultColor(argb)
                                    onUpdate(
                                        note.copy(
                                            text = editText.trim().ifBlank { note.text },
                                            commentIcon = chosenIcon.name,
                                            colorArgb = argb,
                                            commentSizeRatio = chosenSizeRatio
                                        )
                                    )
                                }
                            )
                            CommentOpacitySliderRow(
                                opacity = extractColorAlpha(chosenColorArgb),
                                accentColor = accent,
                                onOpacityChange = { alpha ->
                                    val updated = withColorAlpha(chosenColorArgb, alpha)
                                    chosenColorArgb = updated
                                    onSelectDefaultColor(updated)
                                    onUpdate(
                                        note.copy(
                                            text = editText.trim().ifBlank { note.text },
                                            commentIcon = chosenIcon.name,
                                            colorArgb = updated,
                                            commentSizeRatio = chosenSizeRatio
                                        )
                                    )
                                }
                            )
                            CommentSizeSliderRow(
                                sizeRatio = chosenSizeRatio,
                                iconStyle = chosenIcon,
                                accentColor = accent,
                                onSizeChange = { ratio ->
                                    chosenSizeRatio = ratio
                                    onSelectDefaultSize(ratio)
                                    onUpdate(
                                        note.copy(
                                            text = editText.trim().ifBlank { note.text },
                                            commentIcon = chosenIcon.name,
                                            colorArgb = chosenColorArgb,
                                            commentSizeRatio = ratio
                                        )
                                    )
                                }
                            )
                        }
                    }

                    // Compact action pill strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(editText.ifBlank { note.text }))
                                copiedFeedback = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (copiedFeedback) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                contentDescription = "Copy comment",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (copiedFeedback) "Copied" else "Copy", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showStylePicker = !showStylePicker },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.Tune,
                                contentDescription = "Change icon",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Icon", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                if (isEditing) {
                                    val cleaned = editText.trim()
                                    if (cleaned.isNotEmpty()) {
                                        onUpdate(
                                            note.copy(
                                                text = cleaned,
                                                commentIcon = chosenIcon.name,
                                                colorArgb = chosenColorArgb,
                                                commentSizeRatio = chosenSizeRatio
                                            )
                                        )
                                    }
                                    isEditing = false
                                } else {
                                    isEditing = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isEditing) Icons.Filled.Check else Icons.Filled.Edit,
                                contentDescription = if (isEditing) "Save edit" else "Edit comment",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEditing) "Save" else "Edit", maxLines = 1)
                        }
                    }

                    // Bottom Delete + Close/Done row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Delete")
                        }
                        Button(
                            onClick = {
                                if (isEditing) {
                                    val cleaned = editText.trim()
                                    if (cleaned.isNotEmpty()) {
                                        onUpdate(
                                            note.copy(
                                                text = cleaned,
                                                commentIcon = chosenIcon.name,
                                                colorArgb = chosenColorArgb,
                                                commentSizeRatio = chosenSizeRatio
                                            )
                                        )
                                    }
                                }
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp)
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }
    }
}
