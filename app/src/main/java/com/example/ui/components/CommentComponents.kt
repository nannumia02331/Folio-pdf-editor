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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.OpenInFull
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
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
    alpha = 1f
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
    isSelected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lighter = remember(color) { lighten(color, 0.22f) }
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.14f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "comment_badge_scale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .size(diameterDp)
            .shadow(elevation = if (isSelected) 10.dp else 5.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(lighter, color)))
            .border(
                width = if (isSelected) 2.5.dp else 2.dp,
                color = Color.White,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = iconStyle.toVector(),
            contentDescription = iconStyle.labelEn,
            tint = Color.White,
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
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CommentBadgeColors.forEach { argb ->
            val color = Color(argb.toInt())
            val isSel = argb == selectedColorArgb
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSel) 2.5.dp else 1.dp,
                        color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.8f),
                        shape = CircleShape
                    )
                    .clickable { onSelectColor(argb) },
                contentAlignment = Alignment.Center
            ) {
                if (isSel) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected color",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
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
                    color = accentColor
                )
            }
            Slider(
                value = clamped,
                onValueChange = onSizeChange,
                valueRange = 0.045f..0.18f,
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor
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
    selectedCommentId: String?,
    allowDirectMove: Boolean,
    onSelectComment: (String?) -> Unit,
    onOpenComment: (PdfAnnotation) -> Unit,
    onUpdateCommentTransform: (commentId: String, newX: Float, newY: Float, newSizeRatio: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    if (pageSizePx.width <= 1 || pageSizePx.height <= 1) return
    val density = LocalDensity.current
    val handleSizePx = with(density) { 24.dp.toPx() }

    Box(modifier = modifier.fillMaxSize()) {
        comments.forEach { note ->
            val isSelected = note.id == selectedCommentId
            var localX by remember(note.id, note.x1) { mutableFloatStateOf(note.x1) }
            var localY by remember(note.id, note.y1) { mutableFloatStateOf(note.y1) }
            var localSize by remember(note.id, note.commentSizeRatio) {
                mutableFloatStateOf(note.commentSizeRatio.coerceIn(0.045f, 0.18f))
            }
            val iconStyle = remember(note.commentIcon) { CommentIconStyle.fromName(note.commentIcon) }
            val baseColor = Color(note.colorArgb.toInt())

            val diameterPx = (localSize * pageSizePx.width).coerceIn(
                with(density) { 24.dp.toPx() },
                with(density) { 78.dp.toPx() }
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
            ) {
                Box(
                    modifier = Modifier
                        .then(
                            if (allowDirectMove) {
                                Modifier.pointerInput(note.id, pageSizePx) {
                                    detectDragGestures(
                                        onDragStart = { onSelectComment(note.id) },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            localX = (localX + dragAmount.x / pageSizePx.width.coerceAtLeast(1))
                                                .coerceIn(0.05f, 0.95f)
                                            localY = (localY + dragAmount.y / pageSizePx.height.coerceAtLeast(1))
                                                .coerceIn(0.04f, 0.96f)
                                        },
                                        onDragEnd = {
                                            onUpdateCommentTransform(note.id, localX, localY, localSize)
                                        }
                                    )
                                }
                            } else Modifier
                        )
                        .pointerInput(note.id, allowDirectMove) {
                            detectTapGestures(
                                onTap = {
                                    onSelectComment(note.id)
                                    onOpenComment(note)
                                }
                            )
                        }
                ) {
                    StylishCommentBadge(
                        iconStyle = iconStyle,
                        color = baseColor,
                        diameterDp = badgeDiameterDp,
                        isSelected = isSelected
                    )
                }

                // Live corner resize handle when selected
                if (isSelected && allowDirectMove) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (diameterPx - handleSizePx * 0.45f).roundToInt(),
                                    y = (diameterPx - handleSizePx * 0.45f).roundToInt()
                                )
                            }
                            .size(24.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.5.dp, baseColor, CircleShape)
                            .pointerInput(note.id, pageSizePx) {
                                detectDragGestures(
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val delta = max(dragAmount.x, dragAmount.y) / pageSizePx.width.coerceAtLeast(1)
                                        val rawDelta = (dragAmount.x + dragAmount.y) * 0.6f / pageSizePx.width.coerceAtLeast(1)
                                        val applied = if (abs(rawDelta) > 0f) rawDelta else delta
                                        localSize = (localSize + applied).coerceIn(0.045f, 0.18f)
                                    },
                                    onDragEnd = {
                                        onUpdateCommentTransform(note.id, localX, localY, localSize)
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInFull,
                            contentDescription = "Resize comment icon",
                            tint = baseColor,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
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
    val accent = Color(chosenColorArgb.toInt())
    val accentLight = remember(accent) { lighten(accent, 0.18f) }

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
            shadowElevation = 18.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Gradient editorial header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(accentLight, accent)))
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            StylishCommentBadge(
                                iconStyle = chosenIcon,
                                color = accent,
                                diameterDp = 44.dp
                            )
                            Column {
                                Text(
                                    text = "Add Comment",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Page $pageNumber • ${chosenIcon.labelEn} icon",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("Write your comment") },
                        placeholder = { Text("Add a note, reminder, or feedback…") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            focusedLabelColor = accent,
                            cursorColor = accent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_comment_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Choose Icon",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = accent.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Saved as default",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        CommentIconPickerRow(
                            selectedIcon = chosenIcon,
                            accentColor = accent,
                            onSelectIcon = { style ->
                                chosenIcon = style
                                onSelectDefaultIcon(style)
                            }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Badge Color",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                        CommentColorPickerRow(
                            selectedColorArgb = chosenColorArgb,
                            onSelectColor = { argb ->
                                chosenColorArgb = argb
                                onSelectDefaultColor(argb)
                            }
                        )
                    }

                    CommentSizeSliderRow(
                        sizeRatio = chosenSizeRatio,
                        iconStyle = chosenIcon,
                        accentColor = accent,
                        onSizeChange = { ratio ->
                            chosenSizeRatio = ratio
                            onSelectDefaultSize(ratio)
                        }
                    )

                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel")
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val trimmed = text.trim()
                                if (trimmed.isNotEmpty()) {
                                    onSave(trimmed, chosenIcon, chosenColorArgb, chosenSizeRatio)
                                }
                            },
                            enabled = text.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("save_comment_button")
                        ) {
                            Icon(chosenIcon.toVector(), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pin Comment")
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
    val accentLight = remember(accent) { lighten(accent, 0.2f) }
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
                        .background(Brush.linearGradient(listOf(accentLight, accent)))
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
