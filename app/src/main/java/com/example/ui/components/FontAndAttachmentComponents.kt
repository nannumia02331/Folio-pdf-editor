package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.attachments.AttachmentHelper
import com.example.attachments.CopiedAttachment
import com.example.fonts.CustomFontManager
import com.example.model.AttachmentBadgeColors
import com.example.model.AttachmentKind
import com.example.model.CustomFontItem
import com.example.model.PdfAnnotation
import com.example.model.extractColorAlpha
import com.example.model.stripColorAlpha
import com.example.model.toArgbLong
import com.example.model.withColorAlpha
import com.example.ui.theme.EmeraldSuccess
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private fun lightenColor(color: Color, amount: Float = 0.22f): Color = Color(
    red = (color.red + amount).coerceAtMost(1f),
    green = (color.green + amount).coerceAtMost(1f),
    blue = (color.blue + amount).coerceAtMost(1f),
    alpha = color.alpha
)

fun AttachmentKind.toVector(): ImageVector = when (this) {
    AttachmentKind.IMAGE -> Icons.Filled.Image
    AttachmentKind.VIDEO -> Icons.Filled.Videocam
    AttachmentKind.AUDIO -> Icons.Filled.MusicNote
    AttachmentKind.LINK -> Icons.Filled.Link
}

fun AttachmentKind.defaultColorArgb(): Long = when (this) {
    AttachmentKind.IMAGE -> AttachmentBadgeColors[0]
    AttachmentKind.VIDEO -> AttachmentBadgeColors[1]
    AttachmentKind.AUDIO -> AttachmentBadgeColors[2]
    AttachmentKind.LINK -> AttachmentBadgeColors[3]
}

@Composable
fun IconShapeStyleToggle(
    showCircle: Boolean,
    accentColor: Color,
    onChangeShowCircle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val solid = remember(accentColor) { accentColor.copy(alpha = 1f) }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf(true to "Circle", false to "Icon").forEach { (circleMode, label) ->
                val isSel = showCircle == circleMode
                Surface(
                    onClick = { onChangeShowCircle(circleMode) },
                    shape = RoundedCornerShape(999.dp),
                    color = if (isSel) solid else Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag(if (circleMode) "badge_style_circle" else "badge_style_icon_only")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FontPickerChipRow(
    availableFonts: List<CustomFontItem>,
    selectedFontPath: String,
    accentColor: Color,
    onSelectFontPath: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (availableFonts.isEmpty()) return
    val solid = remember(accentColor) { accentColor.copy(alpha = 1f) }
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.FontDownload,
            contentDescription = "Font",
            tint = solid,
            modifier = Modifier.size(16.dp)
        )
        FontPillChip(
            label = "Default",
            fontFamily = null,
            selected = selectedFontPath.isBlank(),
            accentColor = solid,
            onClick = { onSelectFontPath("") }
        )
        availableFonts.forEach { font ->
            val family = remember(font.filePath) { CustomFontManager.loadComposeFontFamily(font.filePath) }
            FontPillChip(
                label = font.name,
                fontFamily = family,
                selected = selectedFontPath == font.filePath,
                accentColor = solid,
                onClick = { onSelectFontPath(font.filePath) }
            )
        }
    }
}

@Composable
private fun FontPillChip(
    label: String,
    fontFamily: FontFamily?,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) accentColor.copy(alpha = 0.14f)
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = fontFamily ?: FontFamily.Default,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun FontManagerDialog(
    fonts: List<CustomFontItem>,
    selectedTextFontPath: String,
    selectedCommentFontPath: String,
    onFontsChanged: (List<CustomFontItem>) -> Unit,
    onSelectTextFont: (String) -> Unit,
    onSelectCommentFont: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isImporting = true
                val added = CustomFontManager.importFontFromUri(context, uri)
                isImporting = false
                if (added.isNotEmpty()) {
                    onFontsChanged(CustomFontManager.listFonts(context))
                    statusMsg = "Imported ${added.size} font(s)"
                } else {
                    statusMsg = "No valid .ttf/.otf font found."
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val fontPrimary = MaterialTheme.colorScheme.primary
        val fontAccent = remember(fontPrimary) { lightenColor(fontPrimary, 0.24f) }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.4.dp,
                brush = Brush.linearGradient(listOf(fontPrimary.copy(alpha = 0.65f), fontAccent.copy(alpha = 0.45f)))
            ),
            tonalElevation = 5.dp,
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(fontPrimary.copy(alpha = 0.1f), MaterialTheme.colorScheme.surface, fontAccent.copy(alpha = 0.04f))
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(Brush.horizontalGradient(listOf(fontPrimary, fontAccent, fontPrimary.copy(alpha = 0.7f))))
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FontDownload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Fonts (.ttf, .otf, .zip)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        CloseCrossButton(
                            onClick = onDismiss,
                            tint = MaterialTheme.colorScheme.primary,
                            contentDescription = "Close font manager",
                            modifier = Modifier.testTag("close_font_manager_button")
                        )
                    }

                    Button(
                        onClick = {
                            fontPickerLauncher.launch(
                                arrayOf(
                                    "font/ttf",
                                    "font/otf",
                                    "application/x-font-ttf",
                                    "application/x-font-opentype",
                                    "application/zip",
                                    "application/x-zip-compressed",
                                    "application/octet-stream",
                                    "*/*"
                                )
                            )
                        },
                        enabled = !isImporting,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_font_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isImporting) "Importing..." else "Upload Font or ZIP")
                    }

                    statusMsg?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (msg.startsWith("Imported")) EmeraldSuccess else MaterialTheme.colorScheme.error
                        )
                    }

                    HorizontalDivider()

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // System Default row
                        item(key = "default_system_font") {
                            FontRowCard(
                                name = "Default System Font",
                                fontFamily = null,
                                isTextSelected = selectedTextFontPath.isBlank(),
                                isCommentSelected = selectedCommentFontPath.isBlank(),
                                onSelectText = { onSelectTextFont("") },
                                onSelectComment = { onSelectCommentFont("") },
                                onDelete = null
                            )
                        }
                        items(items = fonts, key = { it.id }) { font ->
                            val family = remember(font.filePath) {
                                CustomFontManager.loadComposeFontFamily(font.filePath)
                            }
                            FontRowCard(
                                name = font.name,
                                fontFamily = family,
                                isTextSelected = selectedTextFontPath == font.filePath,
                                isCommentSelected = selectedCommentFontPath == font.filePath,
                                onSelectText = { onSelectTextFont(font.filePath) },
                                onSelectComment = { onSelectCommentFont(font.filePath) },
                                onDelete = {
                                    if (selectedTextFontPath == font.filePath) onSelectTextFont("")
                                    if (selectedCommentFontPath == font.filePath) onSelectCommentFont("")
                                    val updated = CustomFontManager.deleteFont(context, font)
                                    onFontsChanged(updated)
                                    statusMsg = "Removed ${font.name}"
                                }
                            )
                        }
                    }

                    if (fonts.isEmpty()) {
                        Text(
                            text = "Upload .ttf, .otf, or .zip font files to use custom fonts in Text and Comments.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FontRowCard(
    name: String,
    fontFamily: FontFamily?,
    isTextSelected: Boolean,
    isCommentSelected: Boolean,
    onSelectText: () -> Unit,
    onSelectComment: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (isTextSelected || isCommentSelected) 1.2.dp else 1.dp,
            color = if (isTextSelected || isCommentSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = fontFamily ?: FontFamily.Default,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "AaBbCc • নমুনা লেখা 123",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = fontFamily ?: FontFamily.Default
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete font",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = isTextSelected,
                    onClick = onSelectText,
                    label = { Text("Text", style = MaterialTheme.typography.labelSmall) }
                )
                FilterChip(
                    selected = isCommentSelected,
                    onClick = onSelectComment,
                    label = { Text("Comment", style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }
}

@Composable
fun AttachmentBadge(
    kind: AttachmentKind,
    color: Color,
    diameterDp: Dp = 36.dp,
    showCircle: Boolean = true,
    isTransforming: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lighter = remember(color) { lightenColor(color, 0.22f) }
    val scale by animateFloatAsState(
        targetValue = if (isTransforming) 1.12f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "attachment_badge_scale"
    )
    if (showCircle) {
        Box(
            modifier = modifier
                .scale(scale)
                .size(diameterDp)
                .then(
                    if (isTransforming) {
                        Modifier
                            .border(2.5.dp, color.copy(alpha = 0.9f), CircleShape)
                            .padding(3.dp)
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
                imageVector = kind.toVector(),
                contentDescription = "${kind.labelEn} attachment",
                tint = Color.White.copy(alpha = color.alpha.coerceIn(0.55f, 1f)),
                modifier = Modifier.size(diameterDp * 0.56f)
            )
        }
    } else {
        // Pure icon without circle background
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
            // Subtle white offset shadow for crisp contrast on PDF text
            Icon(
                imageVector = kind.toVector(),
                contentDescription = null,
                tint = Color.White.copy(alpha = (color.alpha * 0.75f).coerceIn(0.2f, 0.85f)),
                modifier = Modifier
                    .size(diameterDp * 0.88f)
                    .offset(x = 0.8.dp, y = 0.8.dp)
            )
            Icon(
                imageVector = kind.toVector(),
                contentDescription = "${kind.labelEn} attachment",
                tint = color,
                modifier = Modifier.size(diameterDp * 0.84f)
            )
        }
    }
}

@Composable
fun AttachmentOverlayLayer(
    attachments: List<PdfAnnotation>,
    pageSizePx: IntSize,
    transformingAttachmentId: String?,
    onStartTransform: (String) -> Unit,
    onOpenAttachment: (PdfAnnotation) -> Unit,
    onUpdateAttachmentTransform: (attId: String, newX: Float, newY: Float, newSizeRatio: Float) -> Unit,
    modifier: Modifier = Modifier,
    isTalToolActive: Boolean = false
) {
    if (pageSizePx.width <= 1 || pageSizePx.height <= 1) return
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    Box(modifier = modifier.fillMaxSize()) {
        attachments.forEach { att ->
            val isTransforming = att.id == transformingAttachmentId
            var localX by remember(att.id, att.x1) { mutableFloatStateOf(att.x1) }
            var localY by remember(att.id, att.y1) { mutableFloatStateOf(att.y1) }
            var localSize by remember(att.id, att.attachmentSizeRatio) {
                mutableFloatStateOf(att.attachmentSizeRatio.coerceIn(0.028f, 0.28f))
            }
            val currentIsTransforming by androidx.compose.runtime.rememberUpdatedState(isTransforming)
            val currentOnStartTransform by androidx.compose.runtime.rememberUpdatedState(onStartTransform)
            val kind = remember(att.attachmentKind) { AttachmentKind.fromName(att.attachmentKind) }
            val baseColor = Color(att.colorArgb.toInt())

            val diameterPx = (localSize * pageSizePx.width).coerceIn(
                with(density) { 14.dp.toPx() },
                with(density) { 88.dp.toPx() }
            )
            val badgeDp = with(density) { diameterPx.toDp() }
            val halfPx = diameterPx / 2f
            val canTransformNow = isTransforming || isTalToolActive

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (localX * pageSizePx.width - halfPx).roundToInt(),
                            y = (localY * pageSizePx.height - halfPx).roundToInt()
                        )
                    }
                    .then(
                        if (canTransformNow) {
                            Modifier.pointerInput(att.id, pageSizePx, isTalToolActive) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    if (!currentIsTransforming) {
                                        currentOnStartTransform(att.id)
                                    }
                                    val nextX = (localX + pan.x / pageSizePx.width.coerceAtLeast(1))
                                        .coerceIn(0.03f, 0.97f)
                                    val nextY = (localY + pan.y / pageSizePx.height.coerceAtLeast(1))
                                        .coerceIn(0.03f, 0.97f)
                                    val nextSize = (localSize * zoom).coerceIn(0.028f, 0.28f)
                                    localX = nextX
                                    localY = nextY
                                    localSize = nextSize
                                    onUpdateAttachmentTransform(att.id, nextX, nextY, nextSize)
                                }
                            }
                        } else Modifier
                    )
                    .pointerInput(att.id, isTransforming, isTalToolActive) {
                        detectTapGestures(
                            onTap = {
                                if (isTalToolActive) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onStartTransform(att.id)
                                } else {
                                    onOpenAttachment(att)
                                }
                            },
                            onLongPress = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartTransform(att.id)
                            }
                        )
                    }
            ) {
                AttachmentBadge(
                    kind = kind,
                    color = baseColor,
                    diameterDp = badgeDp,
                    showCircle = att.showCircleBackground,
                    isTransforming = isTransforming
                )
            }
        }
    }
}

@Composable
fun AddAttachmentDialog(
    initialKind: AttachmentKind,
    onDismiss: () -> Unit,
    onPlace: (
        kind: AttachmentKind,
        uriOrPath: String,
        mimeType: String,
        colorArgb: Long,
        sizeRatio: Float,
        showCircle: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var kind by remember(initialKind) { mutableStateOf(initialKind) }
    var selectedColorArgb by remember(initialKind) { mutableLongStateOf(initialKind.defaultColorArgb()) }
    var sizeRatio by remember { mutableFloatStateOf(0.075f) }
    var showCircle by remember { mutableStateOf(true) }

    var pendingFile by remember { mutableStateOf<CopiedAttachment?>(null) }
    var linkUrl by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isCopying by remember { mutableStateOf(false) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isCopying = true
                val copied = AttachmentHelper.copyAttachmentFromUri(context, uri, AttachmentKind.IMAGE)
                isCopying = false
                if (copied != null) {
                    pendingFile = copied
                    errorMsg = null
                } else {
                    errorMsg = "Could not import image."
                }
            }
        }
    }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isCopying = true
                val copied = AttachmentHelper.copyAttachmentFromUri(context, uri, AttachmentKind.VIDEO)
                isCopying = false
                if (copied != null) {
                    pendingFile = copied
                    errorMsg = null
                } else {
                    errorMsg = "Could not import video."
                }
            }
        }
    }

    val pickAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isCopying = true
                val copied = AttachmentHelper.copyAttachmentFromUri(context, uri, AttachmentKind.AUDIO)
                isCopying = false
                if (copied != null) {
                    pendingFile = copied
                    errorMsg = null
                } else {
                    errorMsg = "Could not import audio."
                }
            }
        }
    }

    val selectedOpacity = extractColorAlpha(selectedColorArgb)
    val selectedColor = Color(selectedColorArgb.toInt())
    val solidAccent = selectedColor.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lightenColor(solidAccent, 0.2f) }
    val currentRgb = stripColorAlpha(selectedColorArgb)
    val sizePct = (((sizeRatio - 0.028f) / (0.28f - 0.028f)) * 100f).roundToInt().coerceIn(0, 100)

    val canPlace = when (kind) {
        AttachmentKind.LINK -> AttachmentHelper.normalizeWebUrl(linkUrl) != null
        else -> pendingFile != null && !isCopying
    }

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
                    // Row 1: Kind switcher pills (Image | Video | Audio | Link) + bare ✘ close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AttachmentKind.entries.forEach { k ->
                            val isSel = k == kind
                            Surface(
                                onClick = {
                                    if (kind != k) {
                                        kind = k
                                        pendingFile = null
                                        errorMsg = null
                                        selectedColorArgb = withColorAlpha(k.defaultColorArgb(), selectedOpacity)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) Color(k.defaultColorArgb().toInt()).copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = if (isSel) BorderStroke(1.4.dp, Color(k.defaultColorArgb().toInt())) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("attach_kind_${k.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Icon(
                                        imageVector = k.toVector(),
                                        contentDescription = k.labelEn,
                                        tint = if (isSel) Color(k.defaultColorArgb().toInt())
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = k.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSel) Color(k.defaultColorArgb().toInt())
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        CloseCrossButton(
                            onClick = onDismiss,
                            tint = solidAccent,
                            contentDescription = "Close attachment dialog",
                            modifier = Modifier.testTag("close_attach_dialog_button")
                        )
                    }

                    // Row 2: Picker button OR Link input (link text never appears on PDF!)
                    if (kind == AttachmentKind.LINK) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                                .border(1.dp, solidAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Link, contentDescription = null, tint = solidAccent, modifier = Modifier.size(16.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (linkUrl.isEmpty()) {
                                    Text(
                                        text = "https://example.com",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                                    )
                                }
                                BasicTextField(
                                    value = linkUrl,
                                    onValueChange = { linkUrl = it; errorMsg = null },
                                    singleLine = true,
                                    cursorBrush = SolidColor(solidAccent),
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("attach_link_input")
                                )
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                when (kind) {
                                    AttachmentKind.IMAGE -> pickImageLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                    AttachmentKind.VIDEO -> pickVideoLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                    AttachmentKind.AUDIO -> pickAudioLauncher.launch(arrayOf("audio/*"))
                                    AttachmentKind.LINK -> Unit
                                }
                            },
                            enabled = !isCopying,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, solidAccent.copy(alpha = 0.65f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .testTag("attach_pick_file_button")
                        ) {
                            Icon(
                                imageVector = if (pendingFile != null) Icons.Filled.CheckCircle else Icons.Filled.FolderOpen,
                                contentDescription = null,
                                tint = if (pendingFile != null) EmeraldSuccess else solidAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isCopying -> "Loading..."
                                    pendingFile != null -> pendingFile!!.displayName
                                    else -> "Choose ${kind.labelEn}"
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (pendingFile != null) MaterialTheme.colorScheme.onSurface else solidAccent
                            )
                        }
                    }

                    // Row 3: Color swatches | Circle vs Icon-only toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AttachmentBadgeColors.forEach { argb ->
                                val c = Color(argb.toInt())
                                val isSel = stripColorAlpha(argb) == currentRgb
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(
                                            width = if (isSel) 2.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.7f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            selectedColorArgb = withColorAlpha(argb, selectedOpacity)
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
                            ColorPickerCircleButton(
                                currentColor = Color(currentRgb.toInt()),
                                isCustomSelected = AttachmentBadgeColors.none { stripColorAlpha(it) == currentRgb },
                                diameter = 22.dp,
                                testTag = "attachment_color_picker_circle",
                                onColorPicked = { picked ->
                                    selectedColorArgb = withColorAlpha(picked.toArgb().toLong() and 0xFFFFFFFFL, selectedOpacity)
                                }
                            )
                        }
                        IconShapeStyleToggle(
                            showCircle = showCircle,
                            accentColor = solidAccent,
                            onChangeShowCircle = { showCircle = it }
                        )
                    }

                    // Row 4: Opacity & Size + Live preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Opacity", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    "${(selectedOpacity * 100f).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = solidAccent
                                )
                            }
                            SlimSlider(
                                value = selectedOpacity,
                                onValueChange = { selectedColorArgb = withColorAlpha(selectedColorArgb, it) },
                                valueRange = 0.2f..1f,
                                activeColor = solidAccent,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Size", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    "$sizePct%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = solidAccent
                                )
                            }
                            SlimSlider(
                                value = sizeRatio,
                                onValueChange = { sizeRatio = it },
                                valueRange = 0.028f..0.28f,
                                activeColor = solidAccent,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        val previewDp = (16f + ((sizeRatio - 0.028f) / (0.28f - 0.028f)) * 22f).dp
                        Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                            AttachmentBadge(
                                kind = kind,
                                color = selectedColor,
                                diameterDp = previewDp,
                                showCircle = showCircle
                            )
                        }
                    }

                    // Row 5: Tight Footer Cancel / Attach
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        errorMsg?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } ?: Spacer(Modifier.weight(1f))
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
                                .background(if (canPlace) solidAccent else solidAccent.copy(alpha = 0.35f))
                                .clickable(enabled = canPlace) {
                                    if (kind == AttachmentKind.LINK) {
                                        val url = AttachmentHelper.normalizeWebUrl(linkUrl)
                                        if (url == null) {
                                            errorMsg = "Enter a valid link URL."
                                        } else {
                                            onPlace(kind, url, kind.mimeType, selectedColorArgb, sizeRatio, showCircle)
                                        }
                                    } else {
                                        val file = pendingFile ?: return@clickable
                                        onPlace(kind, file.filePath, file.mimeType, selectedColorArgb, sizeRatio, showCircle)
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("attach_place_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.AttachFile, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Text("Attach", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditAttachmentDialog(
    attachment: PdfAnnotation,
    onDismiss: () -> Unit,
    onSave: (updated: PdfAnnotation) -> Unit
) {
    val kind = remember(attachment.attachmentKind) { AttachmentKind.fromName(attachment.attachmentKind) }
    var selectedColorArgb by remember(attachment.id) { mutableLongStateOf(attachment.colorArgb) }
    var sizeRatio by remember(attachment.id) { mutableFloatStateOf(attachment.attachmentSizeRatio.coerceIn(0.028f, 0.28f)) }
    var showCircle by remember(attachment.id) { mutableStateOf(attachment.showCircleBackground) }

    val selectedOpacity = extractColorAlpha(selectedColorArgb)
    val selectedColor = Color(selectedColorArgb.toInt())
    val solidAccent = selectedColor.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lightenColor(solidAccent, 0.2f) }
    val currentRgb = stripColorAlpha(selectedColorArgb)
    val sizePct = (((sizeRatio - 0.028f) / (0.28f - 0.028f)) * 100f).roundToInt().coerceIn(0, 100)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(solidAccent.copy(alpha = 0.72f), accentLight.copy(alpha = 0.48f)))
            ),
            tonalElevation = 6.dp,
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Brush.horizontalGradient(listOf(solidAccent, accentLight, solidAccent.copy(alpha = 0.7f))))
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AttachmentBadge(
                                kind = kind,
                                color = selectedColor,
                                diameterDp = 30.dp,
                                showCircle = showCircle
                            )
                            Text(
                                text = "Edit ${kind.labelEn} Icon",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        CloseCrossButton(
                            onClick = onDismiss,
                            tint = solidAccent,
                            contentDescription = "Close edit attachment dialog"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AttachmentBadgeColors.forEach { argb ->
                            val isSel = stripColorAlpha(argb) == currentRgb
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb.toInt()))
                                    .border(
                                        width = if (isSel) 2.5.dp else 1.dp,
                                        color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.6f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorArgb = withColorAlpha(argb, selectedOpacity) }
                            )
                        }
                        ColorPickerCircleButton(
                            currentColor = solidAccent,
                            onColorPicked = { picked ->
                                selectedColorArgb = withColorAlpha(
                                    picked.toArgbLong(),
                                    selectedOpacity
                                )
                            },
                            diameter = 28.dp,
                            enforceMinTouchTarget = true,
                            testTag = "edit_attachment_color_picker"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Size $sizePct%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = solidAccent)
                        SlimSlider(
                            value = sizeRatio,
                            onValueChange = { sizeRatio = it },
                            valueRange = 0.028f..0.28f,
                            activeColor = solidAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Opacity ${(selectedOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        SlimSlider(
                            value = selectedOpacity,
                            onValueChange = { selectedColorArgb = withColorAlpha(currentRgb, it) },
                            valueRange = 0.15f..1f,
                            activeColor = solidAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = { showCircle = !showCircle },
                            shape = RoundedCornerShape(999.dp),
                            color = if (showCircle) solidAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (showCircle) solidAccent else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (showCircle) "Circle: On" else "Circle: Off",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (showCircle) solidAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(solidAccent)
                                .clickable {
                                    onSave(
                                        attachment.copy(
                                            colorArgb = selectedColorArgb,
                                            attachmentSizeRatio = sizeRatio,
                                            showCircleBackground = showCircle
                                        )
                                    )
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Save", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}
