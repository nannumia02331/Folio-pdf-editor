package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixOff
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.HideSource
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.StrikethroughS
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PdfDocumentEntity
import com.example.data.local.SavedSignatureEntity
import com.example.model.AnnotationType
import com.example.model.AvailableStamps
import com.example.model.CommentIconStyle
import com.example.model.EditorTool
import com.example.model.NormalizedPoint
import com.example.model.PdfAnnotation
import com.example.model.ReadingTheme
import com.example.model.VoiceBadgeColors
import com.example.model.extractColorAlpha
import com.example.model.toArgbLong
import com.example.model.withColorAlpha
import com.example.pdf.AnnotationSerializer
import com.example.pdf.PdfEngine
import com.example.ui.components.AddCommentDialog
import com.example.ui.components.AddVoiceNoteDialog
import com.example.ui.components.AudioNoteOverlayLayer
import com.example.ui.components.CommentColorPickerRow
import com.example.ui.components.CommentIconPickerRow
import com.example.ui.components.CommentOverlayLayer
import com.example.ui.components.CommentViewerDialog
import com.example.ui.components.SignaturePadDialog
import com.example.ui.components.VoiceColorPickerRow
import com.example.ui.components.VoicePlayerDialog
import com.example.ui.components.toVector
import com.example.ui.theme.CobaltTertiary
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EditorSwatches
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SepiaPaper
import java.io.File
import java.util.UUID
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfEditorScreen(
    doc: PdfDocumentEntity,
    initialTool: EditorTool,
    defaultReadingTheme: ReadingTheme,
    defaultCommentIcon: CommentIconStyle,
    defaultCommentColorArgb: Long,
    defaultCommentSizeRatio: Float,
    signatures: List<SavedSignatureEntity>,
    onSelectDefaultCommentIcon: (CommentIconStyle) -> Unit,
    onSelectDefaultCommentColor: (Long) -> Unit,
    onSelectDefaultCommentSize: (Float) -> Unit,
    onBack: () -> Unit,
    onSaveDraftAnnotations: (Map<Int, List<PdfAnnotation>>) -> Unit,
    onSaveBookmarks: (Set<Int>) -> Unit,
    onFlattenSave: (Map<Int, List<PdfAnnotation>>, saveAsCopy: Boolean) -> Unit,
    onOpenOrganize: () -> Unit,
    onOpenWatermark: () -> Unit,
    onOpenCompress: () -> Unit,
    onOpenAi: (pageIndex: Int) -> Unit,
    onShare: () -> Unit,
    onPrint: () -> Unit,
    onSaveDrawnSignature: (String, List<List<NormalizedPoint>>, Long) -> Unit,
    onSaveTypedSignature: (String, String, Long) -> Unit,
) {
    val pdfFile = remember(doc.filePath) { File(doc.filePath) }
    var currentPage by remember(doc.id) { mutableIntStateOf(0) }
    var pageBitmap by remember(doc.id) { mutableStateOf<Bitmap?>(null) }
    var isLoadingPage by remember { mutableStateOf(true) }
    var readingTheme by remember { mutableStateOf(defaultReadingTheme) }
    var activeTool by remember(initialTool) { mutableStateOf(initialTool) }

    // Annotation State + Undo / Redo Stacks
    var annotationsMap by remember(doc.id, doc.annotationsJson) {
        mutableStateOf(AnnotationSerializer.decodeAnnotationsMap(doc.annotationsJson))
    }
    var bookmarks by remember(doc.id, doc.bookmarksJson) {
        mutableStateOf(AnnotationSerializer.decodeBookmarks(doc.bookmarksJson))
    }
    val undoStack = remember { mutableStateListOf<Map<Int, List<PdfAnnotation>>>() }
    val redoStack = remember { mutableStateListOf<Map<Int, List<PdfAnnotation>>>() }
    var hasUnsavedFlattens by remember(doc.id, doc.annotationsJson) {
        mutableStateOf(annotationsMap.values.any { it.isNotEmpty() })
    }

    // Active Tool Styling
    var selectedColor by remember { mutableStateOf(EditorSwatches[1]) } // Terracotta default
    var selectedOpacity by remember { mutableFloatStateOf(1f) }
    var highlightOpacity by remember { mutableFloatStateOf(0.36f) }
    var strokeRatio by remember { mutableFloatStateOf(0.006f) }
    var shapeFilled by remember { mutableStateOf(false) }
    var shapeFillOpacity by remember { mutableFloatStateOf(0.28f) }
    var shapeCornerRadius by remember { mutableFloatStateOf(0f) }
    var selectedStamp by remember { mutableStateOf(AvailableStamps.first()) }
    var selectedSignature by remember(signatures) { mutableStateOf(signatures.firstOrNull()) }
    var selectedVoiceColorArgb by remember { mutableLongStateOf(VoiceBadgeColors.first()) }
    var defaultVoiceSizeRatio by remember { mutableFloatStateOf(0.11f) }
    var transformingVoiceId by remember(currentPage) { mutableStateOf<String?>(null) }
    var transformingCommentId by remember(currentPage) { mutableStateOf<String?>(null) }

    BackHandler {
        if (transformingCommentId != null || transformingVoiceId != null) {
            transformingCommentId = null
            transformingVoiceId = null
        } else {
            onBack()
        }
    }

    // Zoom & Pan (active in VIEW mode)
    var scale by remember(currentPage) { mutableFloatStateOf(1f) }
    var panOffset by remember(currentPage) { mutableStateOf(Offset.Zero) }

    // In-progress drawing state
    var livePoints by remember { mutableStateOf<List<NormalizedPoint>>(emptyList()) }
    var liveStart by remember { mutableStateOf<NormalizedPoint?>(null) }
    var liveEnd by remember { mutableStateOf<NormalizedPoint?>(null) }

    // Dialogs
    var showMenu by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showTextDialogAt by remember { mutableStateOf<NormalizedPoint?>(null) }
    var showNoteDialogAt by remember { mutableStateOf<NormalizedPoint?>(null) }
    var viewingNote by remember { mutableStateOf<PdfAnnotation?>(null) }
    var showSigPad by remember { mutableStateOf(false) }
    var addVoiceDialogAt by remember { mutableStateOf<NormalizedPoint?>(null) }
    var playingVoiceNote by remember { mutableStateOf<PdfAnnotation?>(null) }

    val textMeasurer = rememberTextMeasurer()

    LaunchedEffect(doc.filePath, doc.fileSizeBytes, currentPage) {
        isLoadingPage = true
        val bmp = PdfEngine.renderPageBitmap(pdfFile, currentPage, targetWidthPx = 1280)
        pageBitmap = bmp
        isLoadingPage = false
    }

    fun commitAnnotation(newAnn: PdfAnnotation) {
        undoStack.add(annotationsMap)
        redoStack.clear()
        val updatedList = annotationsMap[currentPage].orEmpty() + newAnn
        val updatedMap = annotationsMap.toMutableMap().apply { put(currentPage, updatedList) }
        annotationsMap = updatedMap
        hasUnsavedFlattens = true
        onSaveDraftAnnotations(updatedMap)
    }

    fun deleteAnnotation(annId: String) {
        undoStack.add(annotationsMap)
        redoStack.clear()
        val updatedList = annotationsMap[currentPage].orEmpty().filterNot { it.id == annId }
        val updatedMap = annotationsMap.toMutableMap().apply {
            if (updatedList.isEmpty()) remove(currentPage) else put(currentPage, updatedList)
        }
        annotationsMap = updatedMap
        hasUnsavedFlattens = updatedMap.values.any { it.isNotEmpty() }
        onSaveDraftAnnotations(updatedMap)
    }

    fun updateAnnotation(updated: PdfAnnotation) {
        undoStack.add(annotationsMap)
        redoStack.clear()
        val updatedList = annotationsMap[currentPage].orEmpty().map { if (it.id == updated.id) updated else it }
        val updatedMap = annotationsMap.toMutableMap().apply { put(currentPage, updatedList) }
        annotationsMap = updatedMap
        hasUnsavedFlattens = true
        onSaveDraftAnnotations(updatedMap)
    }

    fun updateAnnotationSilent(updated: PdfAnnotation) {
        val updatedList = annotationsMap[currentPage].orEmpty().map { if (it.id == updated.id) updated else it }
        val updatedMap = annotationsMap.toMutableMap().apply { put(currentPage, updatedList) }
        annotationsMap = updatedMap
        hasUnsavedFlattens = true
        onSaveDraftAnnotations(updatedMap)
    }

    fun performUndo() {
        if (undoStack.isNotEmpty()) {
            redoStack.add(annotationsMap)
            annotationsMap = undoStack.removeAt(undoStack.lastIndex)
            hasUnsavedFlattens = annotationsMap.values.any { it.isNotEmpty() }
            onSaveDraftAnnotations(annotationsMap)
        }
    }

    fun performRedo() {
        if (redoStack.isNotEmpty()) {
            undoStack.add(annotationsMap)
            annotationsMap = redoStack.removeAt(redoStack.lastIndex)
            hasUnsavedFlattens = annotationsMap.values.any { it.isNotEmpty() }
            onSaveDraftAnnotations(annotationsMap)
        }
    }

    val deskBg = when (readingTheme) {
        ReadingTheme.PAPER -> Color(0xFFE7E2DA)
        ReadingTheme.SEPIA -> Color(0xFFDDD1B8)
        ReadingTheme.NIGHT -> Color(0xFF0A0D12)
    }

    val pageColorFilter = remember(readingTheme) {
        when (readingTheme) {
            ReadingTheme.PAPER -> null
            ReadingTheme.SEPIA -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.95f, 0f, 0f, 0f, 12f,
                        0f, 0.88f, 0f, 0f, 4f,
                        0f, 0f, 0.72f, 0f, -10f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ReadingTheme.NIGHT -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -0.9f, 0f, 0f, 0f, 238f,
                        0f, -0.9f, 0f, 0f, 236f,
                        0f, 0f, -0.88f, 0f, 232f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
    }

    val currentPageAnnotations = annotationsMap[currentPage].orEmpty()
    val hasRedactions = remember(annotationsMap) {
        annotationsMap.values.flatten().any { it.type == AnnotationType.REDACTION }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = doc.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Page ${currentPage + 1} / ${doc.pageCount}" +
                                if (hasUnsavedFlattens) " • Edited" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasUnsavedFlattens) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { performUndo() }, enabled = undoStack.isNotEmpty()) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                    }
                    IconButton(onClick = { performRedo() }, enabled = redoStack.isNotEmpty()) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                    }
                    IconButton(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.testTag("editor_save_button")
                    ) {
                        Icon(
                            Icons.Filled.Save,
                            contentDescription = "Save PDF",
                            tint = if (hasUnsavedFlattens) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "More tools")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            val isBookmarked = currentPage in bookmarks
                            DropdownMenuItem(
                                text = { Text(if (isBookmarked) "Remove Bookmark" else "Bookmark Page") },
                                leadingIcon = {
                                    Icon(
                                        if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        null
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    val updated = if (isBookmarked) bookmarks - currentPage else bookmarks + currentPage
                                    bookmarks = updated
                                    onSaveBookmarks(updated)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Organize Pages") },
                                leadingIcon = { Icon(Icons.Outlined.ViewCarousel, null) },
                                onClick = { showMenu = false; onOpenOrganize() }
                            )
                            DropdownMenuItem(
                                text = { Text("Watermark & Headers") },
                                leadingIcon = { Icon(Icons.Filled.WaterDrop, null) },
                                onClick = { showMenu = false; onOpenWatermark() }
                            )
                            DropdownMenuItem(
                                text = { Text("Compress PDF") },
                                leadingIcon = { Icon(Icons.Filled.Compress, null) },
                                onClick = { showMenu = false; onOpenCompress() }
                            )
                            DropdownMenuItem(
                                text = { Text("AI Analyze Page") },
                                leadingIcon = { Icon(Icons.Filled.AutoAwesome, null, tint = CobaltTertiary) },
                                onClick = { showMenu = false; onOpenAi(currentPage) }
                            )
                            HorizontalDivider()
                            ReadingTheme.entries.forEach { rt ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Reading: ${rt.labelEn}" + if (rt == readingTheme) " ✓" else ""
                                        )
                                    },
                                    onClick = { showMenu = false; readingTheme = rt }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Share PDF") },
                                leadingIcon = { Icon(Icons.Outlined.Share, null) },
                                onClick = { showMenu = false; onShare() }
                            )
                            DropdownMenuItem(
                                text = { Text("Print PDF") },
                                leadingIcon = { Icon(Icons.Outlined.Print, null) },
                                onClick = { showMenu = false; onPrint() }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    // Contextual tool options bar
                    AnimatedVisibility(visible = activeTool != EditorTool.VIEW) {
                        val activeOpacity = if (activeTool == EditorTool.HIGHLIGHT) highlightOpacity else selectedOpacity
                        ToolOptionsStrip(
                            activeTool = activeTool,
                            selectedColor = selectedColor,
                            selectedOpacity = activeOpacity,
                            strokeRatio = strokeRatio,
                            shapeFilled = shapeFilled,
                            shapeFillOpacity = shapeFillOpacity,
                            shapeCornerRadius = shapeCornerRadius,
                            selectedStamp = selectedStamp,
                            signatures = signatures,
                            selectedSignature = selectedSignature,
                            selectedVoiceColorArgb = selectedVoiceColorArgb,
                            voiceSizeRatio = defaultVoiceSizeRatio,
                            defaultCommentIcon = defaultCommentIcon,
                            defaultCommentColorArgb = defaultCommentColorArgb,
                            defaultCommentSizeRatio = defaultCommentSizeRatio,
                            onSelectColor = { selectedColor = it },
                            onOpacityChange = { alpha ->
                                if (activeTool == EditorTool.HIGHLIGHT) highlightOpacity = alpha
                                else selectedOpacity = alpha
                            },
                            onStrokeChange = { strokeRatio = it },
                            onToggleShapeFilled = { shapeFilled = !shapeFilled },
                            onShapeFillOpacityChange = { shapeFillOpacity = it },
                            onShapeCornerRadiusChange = { shapeCornerRadius = it },
                            onSelectStamp = { selectedStamp = it },
                            onSelectSignature = { selectedSignature = it },
                            onNewSignature = { showSigPad = true },
                            onSelectVoiceColor = { selectedVoiceColorArgb = it },
                            onVoiceSizeChange = { defaultVoiceSizeRatio = it },
                            onSelectDefaultCommentIcon = onSelectDefaultCommentIcon,
                            onSelectDefaultCommentColor = onSelectDefaultCommentColor,
                            onSelectDefaultCommentSize = onSelectDefaultCommentSize
                        )
                    }
                    // Main bottom tool dock
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorTool.entries.forEach { tool ->
                            val isSelected = tool == activeTool
                            val tint = when {
                                isSelected && tool == EditorTool.REDACT -> CrimsonError
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                onClick = {
                                    // Preserve zoom/pan across tool switches & toggle active tool off when tapped again
                                    activeTool = if (tool == activeTool && tool != EditorTool.VIEW) {
                                        EditorTool.VIEW
                                    } else {
                                        tool
                                    }
                                    transformingCommentId = null
                                    transformingVoiceId = null
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) tint.copy(alpha = 0.14f) else Color.Transparent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("editor_tool_${tool.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = if (tool == EditorTool.STICKY_NOTE) defaultCommentIcon.toVector() else toolIcon(tool),
                                        contentDescription = tool.labelEn,
                                        tint = tint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = tool.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tint,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        // Quick AI Pill inside Editor Dock
                        Surface(
                            onClick = { onOpenAi(currentPage) },
                            shape = RoundedCornerShape(12.dp),
                            color = CobaltTertiary.copy(alpha = 0.14f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("editor_ai_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = "AI Assistant",
                                    tint = CobaltTertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "AI",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CobaltTertiary
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(deskBg)
        ) {
            // Optional Redaction Safety Notice
            AnimatedVisibility(visible = activeTool == EditorTool.REDACT || hasRedactions) {
                Surface(
                    color = Color(0xFF1A1A1A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Redaction Mode: Drag black boxes over sensitive info, then tap Save to burn permanently.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFD8C8),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // PDF Viewport
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val availW = maxWidth
                val availH = maxHeight
                val bmp = pageBitmap
                if (isLoadingPage || bmp == null) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                } else {
                    val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1)
                    var pageSizePx by remember { mutableStateOf(IntSize(1, 1)) }

                    Box(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxSize()
                            .then(
                                if (activeTool == EditorTool.VIEW) {
                                    Modifier.pointerInput(currentPage) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                                            scale = newScale
                                            panOffset = if (newScale > 1.01f) {
                                                panOffset + pan
                                            } else Offset.Zero
                                        }
                                    }
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .aspectRatio(aspect, matchHeightConstraintsFirst = availW / availH > aspect)
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = panOffset.x,
                                    translationY = panOffset.y
                                )
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (readingTheme == ReadingTheme.SEPIA) SepiaPaper else Color.White)
                                .onSizeChanged { pageSizePx = it }
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "PDF Page ${currentPage + 1}",
                                colorFilter = pageColorFilter,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Annotation & Interactive Markup Layer
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(activeTool, currentPage, selectedColor, strokeRatio, selectedStamp, selectedSignature, currentPageAnnotations) {
                                        if (activeTool == EditorTool.VIEW) return@pointerInput
                                        when (activeTool) {
                                            EditorTool.TEXT_BOX -> detectTapGestures { offset ->
                                                showTextDialogAt = offset.toNorm(pageSizePx)
                                            }
                                            EditorTool.STICKY_NOTE -> detectTapGestures { offset ->
                                                showNoteDialogAt = offset.toNorm(pageSizePx)
                                            }
                                            EditorTool.STAMP -> detectTapGestures { offset ->
                                                val pt = offset.toNorm(pageSizePx)
                                                commitAnnotation(
                                                    PdfAnnotation(
                                                        id = UUID.randomUUID().toString(),
                                                        type = AnnotationType.STAMP,
                                                        colorArgb = selectedStamp.second,
                                                        x1 = pt.x,
                                                        y1 = pt.y,
                                                        text = selectedStamp.first
                                                    )
                                                )
                                            }
                                            EditorTool.SIGNATURE -> detectTapGestures { offset ->
                                                val sig = selectedSignature
                                                if (sig == null) {
                                                    showSigPad = true
                                                } else {
                                                    val pt = offset.toNorm(pageSizePx)
                                                    val hw = 0.14f
                                                    val hh = 0.048f
                                                    commitAnnotation(
                                                        PdfAnnotation(
                                                            id = UUID.randomUUID().toString(),
                                                            type = AnnotationType.SIGNATURE,
                                                            colorArgb = sig.colorArgb,
                                                            x1 = (pt.x - hw).coerceIn(0f, 0.72f),
                                                            y1 = (pt.y - hh).coerceIn(0f, 0.90f),
                                                            x2 = (pt.x + hw).coerceIn(0.28f, 1f),
                                                            y2 = (pt.y + hh).coerceIn(0.10f, 1f),
                                                            text = sig.typedText,
                                                            isTypedSignature = sig.isTyped,
                                                            signatureStrokes = AnnotationSerializer.decodeStrokesString(sig.strokesJson)
                                                        )
                                                    )
                                                }
                                            }
                                            EditorTool.VOICE -> detectTapGestures { offset ->
                                                addVoiceDialogAt = offset.toNorm(pageSizePx)
                                            }
                                            EditorTool.ERASER -> detectTapGestures { offset ->
                                                val pt = offset.toNorm(pageSizePx)
                                                val hit = findAnnotationNear(currentPageAnnotations, pt)
                                                if (hit != null) deleteAnnotation(hit.id)
                                            }
                                            else -> Unit
                                        }
                                    }
                                    .pointerInput(
                                        activeTool,
                                        currentPage,
                                        selectedColor,
                                        selectedOpacity,
                                        highlightOpacity,
                                        strokeRatio,
                                        shapeFilled,
                                        shapeFillOpacity,
                                        shapeCornerRadius
                                    ) {
                                        val isDragTool = activeTool in setOf(
                                            EditorTool.INK,
                                            EditorTool.HIGHLIGHT,
                                            EditorTool.UNDERLINE,
                                            EditorTool.STRIKETHROUGH,
                                            EditorTool.SHAPE_RECT,
                                            EditorTool.SHAPE_CIRCLE,
                                            EditorTool.SHAPE_ARROW,
                                            EditorTool.REDACT
                                        )
                                        if (!isDragTool) return@pointerInput
                                        detectDragGestures(
                                            onDragStart = { offset ->
                                                val pt = offset.toNorm(pageSizePx)
                                                if (activeTool == EditorTool.INK || activeTool == EditorTool.HIGHLIGHT) {
                                                    livePoints = listOf(pt)
                                                } else {
                                                    liveStart = pt
                                                    liveEnd = pt
                                                }
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val pt = change.position.toNorm(pageSizePx)
                                                if (activeTool == EditorTool.INK || activeTool == EditorTool.HIGHLIGHT) {
                                                    livePoints = livePoints + pt
                                                } else {
                                                    liveEnd = if (activeTool == EditorTool.UNDERLINE || activeTool == EditorTool.STRIKETHROUGH) {
                                                        NormalizedPoint(pt.x, liveStart?.y ?: pt.y)
                                                    } else pt
                                                }
                                            },
                                            onDragEnd = {
                                                when (activeTool) {
                                                    EditorTool.INK -> if (livePoints.size > 1) {
                                                        commitAnnotation(
                                                            PdfAnnotation(
                                                                id = UUID.randomUUID().toString(),
                                                                type = AnnotationType.INK,
                                                                colorArgb = selectedColor.toArgbLong(),
                                                                strokeWidth = strokeRatio,
                                                                alpha = selectedOpacity,
                                                                points = livePoints
                                                            )
                                                        )
                                                    }
                                                    EditorTool.HIGHLIGHT -> if (livePoints.size > 1) {
                                                        commitAnnotation(
                                                            PdfAnnotation(
                                                                id = UUID.randomUUID().toString(),
                                                                type = AnnotationType.HIGHLIGHT,
                                                                colorArgb = selectedColor.toArgbLong(),
                                                                strokeWidth = max(strokeRatio * 4f, 0.024f),
                                                                alpha = highlightOpacity,
                                                                points = livePoints
                                                            )
                                                        )
                                                    }
                                                    EditorTool.UNDERLINE, EditorTool.STRIKETHROUGH -> {
                                                        val s = liveStart
                                                        val e = liveEnd
                                                        if (s != null && e != null) {
                                                            commitAnnotation(
                                                                PdfAnnotation(
                                                                    id = UUID.randomUUID().toString(),
                                                                    type = if (activeTool == EditorTool.UNDERLINE) AnnotationType.UNDERLINE else AnnotationType.STRIKETHROUGH,
                                                                    colorArgb = selectedColor.toArgbLong(),
                                                                    strokeWidth = strokeRatio,
                                                                    alpha = selectedOpacity,
                                                                    x1 = s.x, y1 = s.y, x2 = e.x, y2 = s.y
                                                                )
                                                            )
                                                        }
                                                    }
                                                    EditorTool.SHAPE_RECT, EditorTool.SHAPE_CIRCLE, EditorTool.SHAPE_ARROW, EditorTool.REDACT -> {
                                                        val s = liveStart
                                                        val e = liveEnd
                                                        if (s != null && e != null && (abs(e.x - s.x) > 0.01f || abs(e.y - s.y) > 0.01f)) {
                                                            val t = when (activeTool) {
                                                                EditorTool.SHAPE_RECT -> AnnotationType.RECTANGLE
                                                                EditorTool.SHAPE_CIRCLE -> AnnotationType.CIRCLE
                                                                EditorTool.SHAPE_ARROW -> AnnotationType.ARROW
                                                                else -> AnnotationType.REDACTION
                                                            }
                                                            commitAnnotation(
                                                                PdfAnnotation(
                                                                    id = UUID.randomUUID().toString(),
                                                                    type = t,
                                                                    colorArgb = if (t == AnnotationType.REDACTION) 0xFF000000L else selectedColor.toArgbLong(),
                                                                    strokeWidth = strokeRatio,
                                                                    alpha = if (t == AnnotationType.REDACTION) 1f else selectedOpacity,
                                                                    x1 = s.x, y1 = s.y, x2 = e.x, y2 = e.y,
                                                                    isFilled = (t == AnnotationType.RECTANGLE || t == AnnotationType.CIRCLE) && shapeFilled,
                                                                    fillOpacity = shapeFillOpacity,
                                                                    cornerRadiusRatio = if (t == AnnotationType.RECTANGLE) shapeCornerRadius else 0f
                                                                )
                                                            )
                                                        }
                                                    }
                                                    else -> Unit
                                                }
                                                livePoints = emptyList()
                                                liveStart = null
                                                liveEnd = null
                                            }
                                        )
                                    }
                            ) {
                                currentPageAnnotations.forEach { ann ->
                                    drawAnnotationPreview(ann, textMeasurer)
                                }
                                // Render live drag gesture preview
                                if (livePoints.size > 1) {
                                    val previewType = if (activeTool == EditorTool.HIGHLIGHT) AnnotationType.HIGHLIGHT else AnnotationType.INK
                                    drawAnnotationPreview(
                                        PdfAnnotation(
                                            id = "live",
                                            type = previewType,
                                            colorArgb = selectedColor.toArgbLong(),
                                            strokeWidth = if (previewType == AnnotationType.HIGHLIGHT) max(strokeRatio * 4f, 0.024f) else strokeRatio,
                                            alpha = if (previewType == AnnotationType.HIGHLIGHT) highlightOpacity else selectedOpacity,
                                            points = livePoints
                                        ),
                                        textMeasurer
                                    )
                                }
                                val ls = liveStart
                                val le = liveEnd
                                if (ls != null && le != null) {
                                    val t = when (activeTool) {
                                        EditorTool.UNDERLINE -> AnnotationType.UNDERLINE
                                        EditorTool.STRIKETHROUGH -> AnnotationType.STRIKETHROUGH
                                        EditorTool.SHAPE_RECT -> AnnotationType.RECTANGLE
                                        EditorTool.SHAPE_CIRCLE -> AnnotationType.CIRCLE
                                        EditorTool.SHAPE_ARROW -> AnnotationType.ARROW
                                        EditorTool.REDACT -> AnnotationType.REDACTION
                                        else -> null
                                    }
                                    if (t != null) {
                                        drawAnnotationPreview(
                                            PdfAnnotation(
                                                id = "live_shape",
                                                type = t,
                                                colorArgb = if (t == AnnotationType.REDACTION) 0xFF000000L else selectedColor.toArgbLong(),
                                                strokeWidth = strokeRatio,
                                                alpha = if (t == AnnotationType.REDACTION) 1f else selectedOpacity,
                                                x1 = ls.x, y1 = ls.y, x2 = le.x, y2 = le.y,
                                                isFilled = (t == AnnotationType.RECTANGLE || t == AnnotationType.CIRCLE) && shapeFilled,
                                                fillOpacity = shapeFillOpacity,
                                                cornerRadiusRatio = if (t == AnnotationType.RECTANGLE) shapeCornerRadius else 0f
                                            ),
                                            textMeasurer
                                        )
                                    }
                                }
                            }

                            // Interactive Pure Icon-Only Comment Badges (Long-press to move/resize)
                            val currentComments = remember(currentPageAnnotations) {
                                currentPageAnnotations.filter { it.type == AnnotationType.STICKY_NOTE }
                            }
                            CommentOverlayLayer(
                                comments = currentComments,
                                pageSizePx = pageSizePx,
                                transformingCommentId = transformingCommentId,
                                onStartTransform = { id ->
                                    undoStack.add(annotationsMap)
                                    redoStack.clear()
                                    transformingVoiceId = null
                                    transformingCommentId = id
                                },
                                onOpenComment = { note ->
                                    if (transformingCommentId == null) viewingNote = note
                                },
                                onUpdateCommentTransform = { id, nx, ny, sz ->
                                    currentComments.find { it.id == id }?.let {
                                        updateAnnotationSilent(it.copy(x1 = nx, y1 = ny, commentSizeRatio = sz))
                                    }
                                }
                            )

                            // Interactive Pure Icon-Only Voice Badges (Long-press to move/resize)
                            val currentAudioNotes = remember(currentPageAnnotations) {
                                currentPageAnnotations.filter { it.type == AnnotationType.AUDIO_NOTE }
                            }
                            AudioNoteOverlayLayer(
                                audioNotes = currentAudioNotes,
                                pageSizePx = pageSizePx,
                                transformingNoteId = transformingVoiceId,
                                onStartTransform = { id ->
                                    undoStack.add(annotationsMap)
                                    redoStack.clear()
                                    transformingCommentId = null
                                    transformingVoiceId = id
                                },
                                onOpenPlayer = { note ->
                                    if (transformingVoiceId == null) playingVoiceNote = note
                                },
                                onUpdateNoteTransform = { id, nx, ny, sz ->
                                    currentAudioNotes.find { it.id == id }?.let {
                                        updateAnnotationSilent(it.copy(x1 = nx, y1 = ny, audioSizeRatio = sz))
                                    }
                                }
                            )
                        }

                        // Compact floating micro-bar shown only while moving/resizing a long-pressed icon
                        val activeTransformNote = remember(currentPageAnnotations, transformingCommentId, transformingVoiceId) {
                            when {
                                transformingCommentId != null -> currentPageAnnotations.find { it.id == transformingCommentId }
                                transformingVoiceId != null -> currentPageAnnotations.find { it.id == transformingVoiceId }
                                else -> null
                            }
                        }
                        if (activeTransformNote != null) {
                            val isComment = activeTransformNote.type == AnnotationType.STICKY_NOTE
                            val curRatio = if (isComment) activeTransformNote.commentSizeRatio else activeTransformNote.audioSizeRatio
                            val minR = if (isComment) 0.045f else 0.06f
                            val maxR = if (isComment) 0.18f else 0.28f
                            val pct = (((curRatio - minR) / (maxR - minR)) * 100f).roundToInt().coerceIn(0, 100)
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                tonalElevation = 6.dp,
                                shadowElevation = 8.dp,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Move / Resize",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                    TextButton(
                                        onClick = {
                                            val next = (curRatio - 0.015f).coerceIn(minR, maxR)
                                            updateAnnotationSilent(
                                                if (isComment) activeTransformNote.copy(commentSizeRatio = next)
                                                else activeTransformNote.copy(audioSizeRatio = next)
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) { Text("−", style = MaterialTheme.typography.titleMedium) }
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    TextButton(
                                        onClick = {
                                            val next = (curRatio + 0.015f).coerceIn(minR, maxR)
                                            updateAnnotationSilent(
                                                if (isComment) activeTransformNote.copy(commentSizeRatio = next)
                                                else activeTransformNote.copy(audioSizeRatio = next)
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) { Text("+", style = MaterialTheme.typography.titleMedium) }
                                    Button(
                                        onClick = {
                                            transformingCommentId = null
                                            transformingVoiceId = null
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.testTag("lock_badge_done_button")
                                    ) {
                                        Text("Done", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Compact Page Navigation Bar
            if (doc.pageCount > 1) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { if (currentPage > 0) currentPage-- },
                            enabled = currentPage > 0
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous page")
                        }
                        Slider(
                            value = currentPage.toFloat(),
                            onValueChange = { currentPage = it.toInt().coerceIn(0, doc.pageCount - 1) },
                            valueRange = 0f..(doc.pageCount - 1).toFloat(),
                            steps = (doc.pageCount - 2).coerceAtLeast(0),
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                        )
                        IconButton(
                            onClick = { if (currentPage < doc.pageCount - 1) currentPage++ },
                            enabled = currentPage < doc.pageCount - 1
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next page")
                        }
                    }
                }
            }
        }
    }

    // Add Text Box Dialog
    showTextDialogAt?.let { pt ->
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showTextDialogAt = null },
            title = { Text("Add Text") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Enter text overlay") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (text.isNotBlank()) {
                            commitAnnotation(
                                PdfAnnotation(
                                    id = UUID.randomUUID().toString(),
                                    type = AnnotationType.TEXT_BOX,
                                    colorArgb = selectedColor.toArgbLong(),
                                    alpha = selectedOpacity,
                                    x1 = pt.x, y1 = pt.y,
                                    text = text.trim(),
                                    fontSizeRatio = 0.032f
                                )
                            )
                        }
                        showTextDialogAt = null
                    }
                ) { Text("Place") }
            },
            dismissButton = { TextButton(onClick = { showTextDialogAt = null }) { Text("Cancel") } }
        )
    }

    // Add Stylish Comment Dialog (uses persistent default icon & color)
    showNoteDialogAt?.let { pt ->
        AddCommentDialog(
            pageNumber = currentPage + 1,
            defaultIcon = defaultCommentIcon,
            defaultColorArgb = defaultCommentColorArgb,
            defaultSizeRatio = defaultCommentSizeRatio,
            onSelectDefaultIcon = onSelectDefaultCommentIcon,
            onSelectDefaultColor = onSelectDefaultCommentColor,
            onSelectDefaultSize = onSelectDefaultCommentSize,
            onDismiss = { showNoteDialogAt = null },
            onSave = { commentText, chosenIcon, chosenColor, chosenSize ->
                val newNote = PdfAnnotation(
                    id = UUID.randomUUID().toString(),
                    type = AnnotationType.STICKY_NOTE,
                    colorArgb = chosenColor,
                    x1 = pt.x,
                    y1 = pt.y,
                    text = commentText,
                    commentIcon = chosenIcon.name,
                    commentSizeRatio = chosenSize,
                    timestamp = System.currentTimeMillis()
                )
                commitAnnotation(newNote)
                showNoteDialogAt = null
            }
        )
    }

    // Stylish Comment Viewer & Editor Dialog
    viewingNote?.let { note ->
        CommentViewerDialog(
            note = note,
            pageNumber = currentPage + 1,
            onSelectDefaultIcon = onSelectDefaultCommentIcon,
            onSelectDefaultColor = onSelectDefaultCommentColor,
            onSelectDefaultSize = onSelectDefaultCommentSize,
            onDismiss = { viewingNote = null },
            onUpdate = { updated ->
                updateAnnotation(updated)
                viewingNote = updated
            },
            onDelete = {
                if (transformingCommentId == note.id) transformingCommentId = null
                deleteAnnotation(note.id)
                viewingNote = null
            }
        )
    }

    // Save & Flatten Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save & Flatten PDF") },
            text = {
                Text(
                    if (hasRedactions) {
                        "Saving will permanently burn all annotations, signatures, stamps, and BLACK REDACTION boxes into the PDF pages. Comment & voice icons remain interactive inside FolioPDF."
                    } else {
                        "Flatten all edits, annotations, stamps, and signatures directly into the PDF file so any viewer can see them. Comment & voice icons remain interactive inside FolioPDF."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSaveDialog = false
                        onFlattenSave(annotationsMap, false)
                    },
                    modifier = Modifier.testTag("confirm_save_overwrite")
                ) { Text("Save & Flatten") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showSaveDialog = false
                        onFlattenSave(annotationsMap, true)
                    }) { Text("Save Copy") }
                    TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
                }
            }
        )
    }

    if (showSigPad) {
        SignaturePadDialog(
            onDismiss = { showSigPad = false },
            onSaveDrawn = { label, strokes, color ->
                onSaveDrawnSignature(label, strokes, color)
                showSigPad = false
            },
            onSaveTyped = { label, text, color ->
                onSaveTypedSignature(label, text, color)
                showSigPad = false
            }
        )
    }

    addVoiceDialogAt?.let { pt ->
        AddVoiceNoteDialog(
            initialColorArgb = selectedVoiceColorArgb,
            initialSizeRatio = defaultVoiceSizeRatio,
            onDismiss = { addVoiceDialogAt = null },
            onSave = { audio, colorArgb, sizeRatio, label ->
                selectedVoiceColorArgb = colorArgb
                defaultVoiceSizeRatio = sizeRatio
                val newNote = PdfAnnotation(
                    id = UUID.randomUUID().toString(),
                    type = AnnotationType.AUDIO_NOTE,
                    colorArgb = colorArgb,
                    x1 = pt.x,
                    y1 = pt.y,
                    text = label,
                    audioPath = audio.filePath,
                    audioDurationMs = audio.durationMs,
                    audioSizeRatio = sizeRatio
                )
                commitAnnotation(newNote)
                addVoiceDialogAt = null
            }
        )
    }

    playingVoiceNote?.let { note ->
        VoicePlayerDialog(
            note = note,
            onDismiss = { playingVoiceNote = null },
            onUpdate = { updated -> updateAnnotation(updated) },
            onDelete = {
                if (transformingVoiceId == note.id) transformingVoiceId = null
                deleteAnnotation(note.id)
                playingVoiceNote = null
            }
        )
    }
}

@Composable
private fun ToolOptionsStrip(
    activeTool: EditorTool,
    selectedColor: Color,
    selectedOpacity: Float,
    strokeRatio: Float,
    shapeFilled: Boolean,
    shapeFillOpacity: Float,
    shapeCornerRadius: Float,
    selectedStamp: Pair<String, Long>,
    signatures: List<SavedSignatureEntity>,
    selectedSignature: SavedSignatureEntity?,
    selectedVoiceColorArgb: Long,
    voiceSizeRatio: Float,
    defaultCommentIcon: CommentIconStyle,
    defaultCommentColorArgb: Long,
    defaultCommentSizeRatio: Float,
    onSelectColor: (Color) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onStrokeChange: (Float) -> Unit,
    onToggleShapeFilled: () -> Unit,
    onShapeFillOpacityChange: (Float) -> Unit,
    onShapeCornerRadiusChange: (Float) -> Unit,
    onSelectStamp: (Pair<String, Long>) -> Unit,
    onSelectSignature: (SavedSignatureEntity) -> Unit,
    onNewSignature: () -> Unit,
    onSelectVoiceColor: (Long) -> Unit,
    onVoiceSizeChange: (Float) -> Unit,
    onSelectDefaultCommentIcon: (CommentIconStyle) -> Unit,
    onSelectDefaultCommentColor: (Long) -> Unit,
    onSelectDefaultCommentSize: (Float) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        when (activeTool) {
            EditorTool.STAMP -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvailableStamps.forEach { stamp ->
                        val isSel = stamp.first == selectedStamp.first
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectStamp(stamp) },
                            label = {
                                Text(
                                    stamp.first,
                                    color = if (isSel) Color(stamp.second.toInt()) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        )
                    }
                }
            }
            EditorTool.SIGNATURE -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onNewSignature, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                        Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Sign")
                    }
                    signatures.forEach { sig ->
                        FilterChip(
                            selected = selectedSignature?.id == sig.id,
                            onClick = { onSelectSignature(sig) },
                            label = { Text(sig.label) }
                        )
                    }
                    if (signatures.isNotEmpty()) {
                        Text(
                            "Tap page to place",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            EditorTool.VOICE -> {
                val voiceOpacity = extractColorAlpha(selectedVoiceColorArgb)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Tap PDF to add voice. Long-press icon to move or resize.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    VoiceColorPickerRow(
                        selectedColorArgb = selectedVoiceColorArgb,
                        onSelectColor = onSelectVoiceColor
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Opacity ${(voiceOpacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = voiceOpacity,
                                onValueChange = { onSelectVoiceColor(withColorAlpha(selectedVoiceColorArgb, it)) },
                                valueRange = 0.15f..1f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Size", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = voiceSizeRatio,
                                onValueChange = onVoiceSizeChange,
                                valueRange = 0.06f..0.28f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            EditorTool.STICKY_NOTE -> {
                val commentOpacity = extractColorAlpha(defaultCommentColorArgb)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tap PDF to comment • Long-press icon to move/resize",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CommentIconPickerRow(
                        selectedIcon = defaultCommentIcon,
                        accentColor = Color(defaultCommentColorArgb.toInt()).copy(alpha = 1f),
                        onSelectIcon = onSelectDefaultCommentIcon
                    )
                    CommentColorPickerRow(
                        selectedColorArgb = defaultCommentColorArgb,
                        onSelectColor = onSelectDefaultCommentColor
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Opacity ${(commentOpacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = commentOpacity,
                                onValueChange = { onSelectDefaultCommentColor(withColorAlpha(defaultCommentColorArgb, it)) },
                                valueRange = 0.15f..1f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Size", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = defaultCommentSizeRatio.coerceIn(0.045f, 0.18f),
                                onValueChange = onSelectDefaultCommentSize,
                                valueRange = 0.045f..0.18f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            EditorTool.SHAPE_RECT, EditorTool.SHAPE_CIRCLE -> {
                val isRect = activeTool == EditorTool.SHAPE_RECT
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EditorSwatches.forEach { swatch ->
                                val isSel = swatch == selectedColor
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { onSelectColor(swatch) }
                                )
                            }
                        }
                        // Live mini shape preview
                        Canvas(modifier = Modifier.size(34.dp)) {
                            val pad = 4f
                            val sz = Size(size.width - pad * 2, size.height - pad * 2)
                            val tl = Offset(pad, pad)
                            val strokeW = max(1.5f, strokeRatio * 360f)
                            val borderColor = selectedColor.copy(alpha = selectedOpacity)
                            if (isRect) {
                                val rPx = shapeCornerRadius.coerceIn(0f, 0.45f) * min(sz.width, sz.height)
                                val cr = CornerRadius(rPx, rPx)
                                if (shapeFilled && shapeFillOpacity > 0f) {
                                    drawRoundRect(selectedColor.copy(alpha = shapeFillOpacity), tl, sz, cr)
                                }
                                drawRoundRect(borderColor, tl, sz, cr, style = Stroke(width = strokeW))
                            } else {
                                if (shapeFilled && shapeFillOpacity > 0f) {
                                    drawOval(selectedColor.copy(alpha = shapeFillOpacity), tl, sz)
                                }
                                drawOval(borderColor, tl, sz, style = Stroke(width = strokeW))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = shapeFilled,
                            onClick = onToggleShapeFilled,
                            label = { Text(if (shapeFilled) "Filled" else "Fill") },
                            modifier = Modifier.testTag("shape_fill_toggle")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Line",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = strokeRatio,
                                onValueChange = onStrokeChange,
                                valueRange = 0.0015f..0.024f,
                                modifier = Modifier.width(84.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Line Opacity ${(selectedOpacity * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = selectedOpacity,
                                onValueChange = onOpacityChange,
                                valueRange = 0.1f..1f,
                                modifier = Modifier
                                    .width(88.dp)
                                    .testTag("shape_border_opacity_slider")
                            )
                        }
                        if (shapeFilled) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Fill Opacity ${(shapeFillOpacity * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Slider(
                                    value = shapeFillOpacity,
                                    onValueChange = onShapeFillOpacityChange,
                                    valueRange = 0.05f..1f,
                                    modifier = Modifier
                                        .width(92.dp)
                                        .testTag("shape_opacity_slider")
                                )
                            }
                        }
                        if (isRect) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Corner ${(shapeCornerRadius / 0.45f * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Slider(
                                    value = shapeCornerRadius,
                                    onValueChange = onShapeCornerRadiusChange,
                                    valueRange = 0f..0.45f,
                                    modifier = Modifier
                                        .width(92.dp)
                                        .testTag("shape_corner_slider")
                                )
                            }
                        }
                    }
                }
            }
            EditorTool.REDACT, EditorTool.ERASER -> {
                Text(
                    text = if (activeTool == EditorTool.REDACT) {
                        "Drag rectangles to cover sensitive content"
                    } else {
                        "Tap any markup item to remove it"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
            else -> {
                val showThickness = activeTool != EditorTool.TEXT_BOX
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EditorSwatches.forEach { swatch ->
                                val isSel = swatch == selectedColor
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { onSelectColor(swatch) }
                                )
                            }
                        }
                        // Live stroke thickness + opacity preview
                        Canvas(modifier = Modifier.size(width = 36.dp, height = 28.dp)) {
                            val cy = size.height / 2f
                            val previewStroke = if (activeTool == EditorTool.HIGHLIGHT) {
                                (strokeRatio * 1400f).coerceIn(8f, 26f)
                            } else {
                                (strokeRatio * 750f).coerceIn(1.5f, 20f)
                            }
                            drawLine(
                                color = selectedColor.copy(alpha = selectedOpacity),
                                start = Offset(4f, cy),
                                end = Offset(size.width - 4f, cy),
                                strokeWidth = previewStroke,
                                cap = if (activeTool == EditorTool.HIGHLIGHT) StrokeCap.Square else StrokeCap.Round
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (showThickness) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Width",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Slider(
                                    value = strokeRatio,
                                    onValueChange = onStrokeChange,
                                    valueRange = 0.0015f..0.024f,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("tool_thickness_slider")
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Opacity ${(selectedOpacity * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = selectedOpacity,
                                onValueChange = onOpacityChange,
                                valueRange = 0.1f..1f,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tool_opacity_slider")
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Offset.toNorm(size: IntSize): NormalizedPoint = NormalizedPoint(
    x = (x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
    y = (y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
)

private fun toolIcon(tool: EditorTool): ImageVector = when (tool) {
    EditorTool.VIEW -> Icons.Filled.PanTool
    EditorTool.INK -> Icons.Filled.Edit
    EditorTool.HIGHLIGHT -> Icons.Filled.Highlight
    EditorTool.UNDERLINE -> Icons.Filled.FormatUnderlined
    EditorTool.STRIKETHROUGH -> Icons.Filled.StrikethroughS
    EditorTool.SHAPE_RECT -> Icons.Filled.CropSquare
    EditorTool.SHAPE_CIRCLE -> Icons.Filled.Circle
    EditorTool.SHAPE_ARROW -> Icons.Filled.NorthEast
    EditorTool.TEXT_BOX -> Icons.Filled.TextFields
    EditorTool.STICKY_NOTE -> Icons.Filled.StickyNote2
    EditorTool.STAMP -> Icons.Filled.Verified
    EditorTool.SIGNATURE -> Icons.Filled.Draw
    EditorTool.VOICE -> Icons.Filled.Mic
    EditorTool.REDACT -> Icons.Filled.HideSource
    EditorTool.ERASER -> Icons.Filled.AutoFixOff
}

private fun findAnnotationNear(list: List<PdfAnnotation>, pt: NormalizedPoint): PdfAnnotation? {
    return list.findLast { ann ->
        when (ann.type) {
            AnnotationType.INK, AnnotationType.HIGHLIGHT ->
                ann.points.any { hypot(it.x - pt.x, it.y - pt.y) < 0.045f }
            AnnotationType.AUDIO_NOTE ->
                hypot(ann.x1 - pt.x, ann.y1 - pt.y) < max(0.07f, ann.audioSizeRatio * 0.6f)
            AnnotationType.TEXT_BOX, AnnotationType.STICKY_NOTE, AnnotationType.STAMP ->
                hypot(ann.x1 - pt.x, ann.y1 - pt.y) < 0.07f
            else -> {
                val minX = min(ann.x1, ann.x2) - 0.03f
                val maxX = max(ann.x1, ann.x2) + 0.03f
                val minY = min(ann.y1, ann.y2) - 0.03f
                val maxY = max(ann.y1, ann.y2) + 0.03f
                pt.x in minX..maxX && pt.y in minY..maxY
            }
        }
    }
}

private fun DrawScope.drawAnnotationPreview(ann: PdfAnnotation, textMeasurer: TextMeasurer) {
    val w = size.width
    val h = size.height
    val baseColor = Color(ann.colorArgb.toInt()).copy(alpha = ann.alpha)
    when (ann.type) {
        AnnotationType.INK, AnnotationType.HIGHLIGHT -> {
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
        AnnotationType.UNDERLINE, AnnotationType.STRIKETHROUGH, AnnotationType.LINE -> {
            drawLine(
                color = baseColor,
                start = Offset(ann.x1 * w, ann.y1 * h),
                end = Offset(ann.x2 * w, ann.y2 * h),
                strokeWidth = max(1f, ann.strokeWidth * w),
                cap = StrokeCap.Round
            )
        }
        AnnotationType.ARROW -> {
            val s = Offset(ann.x1 * w, ann.y1 * h)
            val e = Offset(ann.x2 * w, ann.y2 * h)
            val sw = max(1.2f, ann.strokeWidth * w)
            drawLine(baseColor, s, e, strokeWidth = sw, cap = StrokeCap.Round)
            val angle = atan2((e.y - s.y).toDouble(), (e.x - s.x).toDouble())
            val len = max(14f, w * 0.03f)
            drawLine(baseColor, e, Offset((e.x - len * cos(angle - 0.45)).toFloat(), (e.y - len * sin(angle - 0.45)).toFloat()), sw)
            drawLine(baseColor, e, Offset((e.x - len * cos(angle + 0.45)).toFloat(), (e.y - len * sin(angle + 0.45)).toFloat()), sw)
        }
        AnnotationType.RECTANGLE -> {
            val tl = Offset(min(ann.x1, ann.x2) * w, min(ann.y1, ann.y2) * h)
            val sz = Size(abs(ann.x2 - ann.x1) * w, abs(ann.y2 - ann.y1) * h)
            val rPx = (ann.cornerRadiusRatio.coerceIn(0f, 0.45f) * min(sz.width, sz.height)).coerceAtLeast(0f)
            val cr = CornerRadius(rPx, rPx)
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
                    style = Stroke(width = max(2.5f, ann.strokeWidth * w))
                )
            } else {
                drawRect(
                    color = baseColor,
                    topLeft = tl,
                    size = sz,
                    style = Stroke(width = max(2.5f, ann.strokeWidth * w))
                )
            }
        }
        AnnotationType.CIRCLE -> {
            val tl = Offset(min(ann.x1, ann.x2) * w, min(ann.y1, ann.y2) * h)
            val sz = Size(abs(ann.x2 - ann.x1) * w, abs(ann.y2 - ann.y1) * h)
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
                style = Stroke(width = max(2.5f, ann.strokeWidth * w))
            )
        }
        AnnotationType.REDACTION -> {
            drawRect(
                color = Color.Black,
                topLeft = Offset(min(ann.x1, ann.x2) * w, min(ann.y1, ann.y2) * h),
                size = Size(abs(ann.x2 - ann.x1) * w, abs(ann.y2 - ann.y1) * h)
            )
        }
        AnnotationType.TEXT_BOX -> {
            val measured = textMeasurer.measure(
                text = ann.text,
                style = TextStyle(
                    color = baseColor,
                    fontSize = (ann.fontSizeRatio * w / density).sp,
                    fontWeight = FontWeight.Bold
                )
            )
            drawText(measured, topLeft = Offset(ann.x1 * w, ann.y1 * h - measured.size.height))
        }
        // Interactive stylish comment badges are rendered in CommentOverlayLayer above the Canvas
        AnnotationType.STICKY_NOTE -> Unit
        AnnotationType.STAMP -> {
            val isSymbol = ann.text == "✓" || ann.text == "✕"
            val measured = textMeasurer.measure(
                text = ann.text,
                style = TextStyle(
                    color = baseColor,
                    fontSize = ((if (isSymbol) w * 0.06f else max(14f, w * 0.032f)) / density).sp,
                    fontWeight = FontWeight.Bold
                )
            )
            val sx = ann.x1 * w
            val sy = ann.y1 * h - measured.size.height
            if (!isSymbol) {
                val pad = 8f
                drawRect(
                    color = baseColor.copy(alpha = 0.14f),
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
        // Interactive colorful voice/audio icons are rendered in AudioNoteOverlayLayer above the Canvas
        AnnotationType.AUDIO_NOTE -> Unit
    }
}
