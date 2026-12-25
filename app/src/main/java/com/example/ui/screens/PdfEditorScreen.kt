package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixOff
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.local.PdfDocumentEntity
import com.example.data.local.SavedSignatureEntity
import com.example.model.AnnotationType
import com.example.model.ArrowStyle
import com.example.model.AvailableStamps
import com.example.model.CommentIconStyle
import com.example.model.EditorTool
import com.example.model.NormalizedPoint
import com.example.model.PdfAnnotation
import com.example.model.ReadingTheme
import com.example.model.VoiceBadgeColors
import com.example.model.toArgbLong
import com.example.pdf.AnnotationSerializer
import com.example.pdf.PdfEngine
import com.example.ui.components.AddCommentDialog
import com.example.ui.components.AddVoiceNoteDialog
import com.example.ui.components.ArrowStylePickerRow
import com.example.ui.components.AudioNoteOverlayLayer
import com.example.ui.components.BadgeTransformBar
import com.example.ui.components.CommentOverlayLayer
import com.example.ui.components.CommentViewerDialog
import com.example.ui.components.CompactAddTextDialog
import com.example.ui.components.SignaturePadDialog
import com.example.ui.components.VoicePlayerDialog
import com.example.ui.components.drawAnnotationPreview
import com.example.ui.components.findAnnotationNear
import com.example.ui.components.findMovableAnnotationNear
import com.example.ui.components.toVector
import com.example.ui.components.transformAnnotationByGesture
import com.example.ui.theme.CobaltTertiary
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EditorSwatches
import com.example.ui.theme.SepiaPaper
import java.io.File
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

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
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val pageBitmaps = remember(doc.filePath, doc.fileSizeBytes) { mutableStateMapOf<Int, Bitmap>() }
    val pageSizesPx = remember(doc.id) { mutableStateMapOf<Int, IntSize>() }
    var defaultPageAspect by remember(doc.id) { mutableFloatStateOf(0.707f) }

    val currentPage by remember(doc.pageCount) {
        derivedStateOf {
            val maxIdx = (doc.pageCount - 1).coerceAtLeast(0)
            listState.firstVisibleItemIndex.coerceIn(0, maxIdx)
        }
    }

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
    var strokeRatio by remember { mutableFloatStateOf(0.005f) }
    var shapeFilled by remember { mutableStateOf(false) }
    var shapeFillOpacity by remember { mutableFloatStateOf(0.28f) }
    var shapeCornerRadius by remember { mutableFloatStateOf(0f) }
    var selectedArrowStyle by remember { mutableStateOf(ArrowStyle.STRAIGHT) }
    var selectedStamp by remember { mutableStateOf(AvailableStamps.first()) }
    var selectedSignature by remember(signatures) { mutableStateOf(signatures.firstOrNull()) }
    var selectedVoiceColorArgb by remember { mutableStateOf(VoiceBadgeColors.first()) }
    var defaultVoiceSizeRatio by remember { mutableFloatStateOf(0.09f) }

    // Active Long-Press Move/Resize Selection (page-aware across continuous scroll)
    var transformingCommentPage by remember { mutableStateOf<Int?>(null) }
    var transformingCommentId by remember { mutableStateOf<String?>(null) }
    var transformingVoicePage by remember { mutableStateOf<Int?>(null) }
    var transformingVoiceId by remember { mutableStateOf<String?>(null) }
    var transformingAnnotationPage by remember { mutableStateOf<Int?>(null) }
    var transformingAnnotationId by remember { mutableStateOf<String?>(null) }

    val isAnyTransforming = transformingCommentId != null ||
        transformingVoiceId != null ||
        transformingAnnotationId != null

    fun clearTransformSelection() {
        transformingCommentPage = null
        transformingCommentId = null
        transformingVoicePage = null
        transformingVoiceId = null
        transformingAnnotationPage = null
        transformingAnnotationId = null
    }

    BackHandler {
        if (isAnyTransforming) {
            clearTransformSelection()
        } else {
            onBack()
        }
    }

    // Persistent Zoom & Pan (survives tool switches & continuous scrolling!)
    var scale by remember(doc.id) { mutableFloatStateOf(1f) }
    var panOffset by remember(doc.id) { mutableStateOf(Offset.Zero) }

    // In-progress drawing state (page-indexed for continuous scroll)
    var drawingPageIndex by remember { mutableStateOf<Int?>(null) }
    var livePoints by remember { mutableStateOf<List<NormalizedPoint>>(emptyList()) }
    var liveStart by remember { mutableStateOf<NormalizedPoint?>(null) }
    var liveEnd by remember { mutableStateOf<NormalizedPoint?>(null) }

    // Dialogs (page-indexed so continuous scroll always edits the exact tapped page)
    var showMenu by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showTextDialogAt by remember { mutableStateOf<Pair<Int, NormalizedPoint>?>(null) }
    var showNoteDialogAt by remember { mutableStateOf<Pair<Int, NormalizedPoint>?>(null) }
    var viewingNote by remember { mutableStateOf<Pair<Int, PdfAnnotation>?>(null) }
    var showSigPad by remember { mutableStateOf(false) }
    var addVoiceDialogAt by remember { mutableStateOf<Pair<Int, NormalizedPoint>?>(null) }
    var playingVoiceNote by remember { mutableStateOf<Pair<Int, PdfAnnotation>?>(null) }

    val textMeasurer = rememberTextMeasurer()

    fun commitAnnotation(pageIdx: Int, newAnn: PdfAnnotation) {
        undoStack.add(annotationsMap)
        redoStack.clear()
        val updatedList = annotationsMap[pageIdx].orEmpty() + newAnn
        val updatedMap = annotationsMap.toMutableMap().apply { put(pageIdx, updatedList) }
        annotationsMap = updatedMap
        hasUnsavedFlattens = true
        onSaveDraftAnnotations(updatedMap)
    }

    fun deleteAnnotation(pageIdx: Int, annId: String) {
        undoStack.add(annotationsMap)
        redoStack.clear()
        val updatedList = annotationsMap[pageIdx].orEmpty().filterNot { it.id == annId }
        val updatedMap = annotationsMap.toMutableMap().apply {
            if (updatedList.isEmpty()) remove(pageIdx) else put(pageIdx, updatedList)
        }
        annotationsMap = updatedMap
        hasUnsavedFlattens = updatedMap.values.any { it.isNotEmpty() }
        onSaveDraftAnnotations(updatedMap)
    }

    fun updateAnnotation(pageIdx: Int, updated: PdfAnnotation) {
        undoStack.add(annotationsMap)
        redoStack.clear()
        val updatedList = annotationsMap[pageIdx].orEmpty().map { if (it.id == updated.id) updated else it }
        val updatedMap = annotationsMap.toMutableMap().apply { put(pageIdx, updatedList) }
        annotationsMap = updatedMap
        hasUnsavedFlattens = true
        onSaveDraftAnnotations(updatedMap)
    }

    fun updateAnnotationSilent(pageIdx: Int, updated: PdfAnnotation) {
        val updatedList = annotationsMap[pageIdx].orEmpty().map { if (it.id == updated.id) updated else it }
        val updatedMap = annotationsMap.toMutableMap().apply { put(pageIdx, updatedList) }
        annotationsMap = updatedMap
        hasUnsavedFlattens = true
        onSaveDraftAnnotations(updatedMap)
    }

    fun performUndo() {
        if (undoStack.isNotEmpty()) {
            redoStack.add(annotationsMap)
            annotationsMap = undoStack.removeAt(undoStack.lastIndex)
            hasUnsavedFlattens = annotationsMap.values.any { it.isNotEmpty() }
            clearTransformSelection()
            onSaveDraftAnnotations(annotationsMap)
        }
    }

    fun performRedo() {
        if (redoStack.isNotEmpty()) {
            undoStack.add(annotationsMap)
            annotationsMap = redoStack.removeAt(redoStack.lastIndex)
            hasUnsavedFlattens = annotationsMap.values.any { it.isNotEmpty() }
            clearTransformSelection()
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

    val hasRedactions = remember(annotationsMap) {
        annotationsMap.values.flatten().any { it.type == AnnotationType.REDACTION }
    }

    // Show floating tool options overlay only for tools that need options (hide for VIEW, NOTE, VOICE)
    val showToolOptionsOverlay = activeTool != EditorTool.VIEW &&
        activeTool != EditorTool.STICKY_NOTE &&
        activeTool != EditorTool.VOICE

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
            // Fixed-height single bottom tool dock so PDF viewport NEVER shifts when opening options!
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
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
                                clearTransformSelection()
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

            // Continuous Vertical Scroll PDF Viewport + Floating Overlays
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val density = LocalDensity.current
                val viewportWPx = with(density) { maxWidth.toPx() }
                val viewportHPx = with(density) { maxHeight.toPx() }

                // Outer gesture layer: pinch-to-zoom anywhere in VIEW mode without blocking 1-finger vertical scroll at 1x!
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (activeTool == EditorTool.VIEW && !isAnyTransforming) {
                                Modifier.pointerInput(doc.id, viewportWPx, viewportHPx) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        do {
                                            val event = awaitPointerEvent()
                                            val pressedCount = event.changes.count { it.pressed }
                                            if (pressedCount >= 2) {
                                                val zoomChange = event.calculateZoom()
                                                val panChange = event.calculatePan()
                                                val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
                                                scale = nextScale
                                                if (nextScale > 1.01f) {
                                                    val maxPanX = (viewportWPx * (nextScale - 1f)) / 2f
                                                    val maxPanY = (viewportHPx * (nextScale - 1f)) / 2f
                                                    val raw = panOffset + panChange
                                                    val clampedY = raw.y.coerceIn(-maxPanY, maxPanY)
                                                    val overflowY = raw.y - clampedY
                                                    panOffset = Offset(
                                                        x = raw.x.coerceIn(-maxPanX, maxPanX),
                                                        y = clampedY
                                                    )
                                                    if (abs(overflowY) > 0.5f) {
                                                        listState.dispatchRawDelta(-overflowY)
                                                    }
                                                } else {
                                                    panOffset = Offset.Zero
                                                }
                                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                                            } else if (pressedCount == 1 && scale > 1.01f) {
                                                val panChange = event.calculatePan()
                                                if (panChange != Offset.Zero) {
                                                    val maxPanX = (viewportWPx * (scale - 1f)) / 2f
                                                    val maxPanY = (viewportHPx * (scale - 1f)) / 2f
                                                    val raw = panOffset + panChange
                                                    val clampedY = raw.y.coerceIn(-maxPanY, maxPanY)
                                                    val overflowY = raw.y - clampedY
                                                    panOffset = Offset(
                                                        x = raw.x.coerceIn(-maxPanX, maxPanX),
                                                        y = clampedY
                                                    )
                                                    if (abs(overflowY) > 0.5f) {
                                                        listState.dispatchRawDelta(-overflowY)
                                                    }
                                                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                                                }
                                            }
                                        } while (event.changes.any { it.pressed })
                                    }
                                }
                            } else Modifier
                        )
                ) {
                    LazyColumn(
                        state = listState,
                        userScrollEnabled = activeTool == EditorTool.VIEW && scale <= 1.01f && !isAnyTransforming,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = 12.dp,
                            top = 12.dp,
                            bottom = 112.dp
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = panOffset.x,
                                translationY = panOffset.y
                            )
                            .testTag("pdf_continuous_list")
                    ) {
                        items(
                            count = doc.pageCount.coerceAtLeast(0),
                            key = { pageIdx -> "${doc.id}_page_$pageIdx" }
                        ) { pageIdx ->
                            val bmp = pageBitmaps[pageIdx]
                            LaunchedEffect(doc.filePath, doc.fileSizeBytes, pageIdx) {
                                if (!pageBitmaps.containsKey(pageIdx)) {
                                    val rendered = PdfEngine.renderPageBitmap(pdfFile, pageIdx, targetWidthPx = 1280)
                                    if (rendered != null) {
                                        pageBitmaps[pageIdx] = rendered
                                        if (pageIdx == 0) {
                                            defaultPageAspect = rendered.width.toFloat() / rendered.height.coerceAtLeast(1)
                                        }
                                    }
                                }
                            }

                            val aspect = bmp?.let {
                                it.width.toFloat() / it.height.coerceAtLeast(1)
                            } ?: defaultPageAspect
                            val pageAnnotations = annotationsMap[pageIdx].orEmpty()
                            val pageSizePx = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                            val activeTransformAnnIdForPage =
                                if (transformingAnnotationPage == pageIdx) transformingAnnotationId else null

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(aspect)
                                    .shadow(4.dp, RoundedCornerShape(4.dp))
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (readingTheme == ReadingTheme.SEPIA) SepiaPaper else Color.White)
                                    .onSizeChanged { pageSizesPx[pageIdx] = it }
                            ) {
                                if (bmp == null) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                } else {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "PDF Page ${pageIdx + 1}",
                                        colorFilter = pageColorFilter,
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // Annotation Rendering & Interactive Input Canvas
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(
                                            activeTool,
                                            pageIdx,
                                            selectedColor,
                                            strokeRatio,
                                            selectedStamp,
                                            selectedSignature,
                                            pageAnnotations,
                                            isAnyTransforming
                                        ) {
                                            when (activeTool) {
                                                EditorTool.VIEW -> detectTapGestures(
                                                    onTap = {
                                                        if (isAnyTransforming) {
                                                            clearTransformSelection()
                                                        }
                                                    },
                                                    onLongPress = { offset ->
                                                        val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                        val pt = offset.toNorm(sz)
                                                        val hit = findMovableAnnotationNear(pageAnnotations, pt)
                                                        if (hit != null) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            undoStack.add(annotationsMap)
                                                            redoStack.clear()
                                                            clearTransformSelection()
                                                            transformingAnnotationPage = pageIdx
                                                            transformingAnnotationId = hit.id
                                                        }
                                                    }
                                                )
                                                EditorTool.TEXT_BOX -> detectTapGestures { offset ->
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    showTextDialogAt = pageIdx to offset.toNorm(sz)
                                                }
                                                EditorTool.STICKY_NOTE -> detectTapGestures { offset ->
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    showNoteDialogAt = pageIdx to offset.toNorm(sz)
                                                }
                                                EditorTool.STAMP -> detectTapGestures { offset ->
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    val pt = offset.toNorm(sz)
                                                    commitAnnotation(
                                                        pageIdx,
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
                                                        val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                        val pt = offset.toNorm(sz)
                                                        val hw = 0.14f
                                                        val hh = 0.048f
                                                        commitAnnotation(
                                                            pageIdx,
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
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    addVoiceDialogAt = pageIdx to offset.toNorm(sz)
                                                }
                                                EditorTool.ERASER -> detectTapGestures { offset ->
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    val pt = offset.toNorm(sz)
                                                    val hit = findAnnotationNear(pageAnnotations, pt)
                                                    if (hit != null) deleteAnnotation(pageIdx, hit.id)
                                                }
                                                else -> Unit
                                            }
                                        }
                                        .pointerInput(
                                            activeTool,
                                            pageIdx,
                                            selectedColor,
                                            selectedOpacity,
                                            highlightOpacity,
                                            strokeRatio,
                                            shapeFilled,
                                            shapeFillOpacity,
                                            shapeCornerRadius,
                                            selectedArrowStyle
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
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    val pt = offset.toNorm(sz)
                                                    drawingPageIndex = pageIdx
                                                    if (activeTool == EditorTool.INK || activeTool == EditorTool.HIGHLIGHT) {
                                                        livePoints = listOf(pt)
                                                    } else {
                                                        liveStart = pt
                                                        liveEnd = pt
                                                    }
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    val pt = change.position.toNorm(sz)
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
                                                                pageIdx,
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
                                                                pageIdx,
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
                                                                    pageIdx,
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
                                                                    pageIdx,
                                                                    PdfAnnotation(
                                                                        id = UUID.randomUUID().toString(),
                                                                        type = t,
                                                                        colorArgb = if (t == AnnotationType.REDACTION) 0xFF000000L else selectedColor.toArgbLong(),
                                                                        strokeWidth = strokeRatio,
                                                                        alpha = if (t == AnnotationType.REDACTION) 1f else selectedOpacity,
                                                                        x1 = s.x, y1 = s.y, x2 = e.x, y2 = e.y,
                                                                        isFilled = (t == AnnotationType.RECTANGLE || t == AnnotationType.CIRCLE) && shapeFilled,
                                                                        fillOpacity = shapeFillOpacity,
                                                                        cornerRadiusRatio = if (t == AnnotationType.RECTANGLE) shapeCornerRadius else 0f,
                                                                        arrowStyle = if (t == AnnotationType.ARROW) selectedArrowStyle.name else ArrowStyle.STRAIGHT.name
                                                                    )
                                                                )
                                                            }
                                                        }
                                                        else -> Unit
                                                    }
                                                    drawingPageIndex = null
                                                    livePoints = emptyList()
                                                    liveStart = null
                                                    liveEnd = null
                                                },
                                                onDragCancel = {
                                                    drawingPageIndex = null
                                                    livePoints = emptyList()
                                                    liveStart = null
                                                    liveEnd = null
                                                }
                                            )
                                        }
                                ) {
                                    pageAnnotations.forEach { ann ->
                                        drawAnnotationPreview(
                                            ann = ann,
                                            textMeasurer = textMeasurer,
                                            isSelectedForTransform = (ann.id == activeTransformAnnIdForPage)
                                        )
                                    }
                                    if (drawingPageIndex == pageIdx) {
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
                                                        cornerRadiusRatio = if (t == AnnotationType.RECTANGLE) shapeCornerRadius else 0f,
                                                        arrowStyle = if (t == AnnotationType.ARROW) selectedArrowStyle.name else ArrowStyle.STRAIGHT.name
                                                    ),
                                                    textMeasurer
                                                )
                                            }
                                        }
                                    }
                                }

                                // Move / Resize Gesture Overlay for Long-Pressed Shapes & Markups
                                if (activeTransformAnnIdForPage != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .pointerInput(activeTransformAnnIdForPage, pageIdx, pageSizePx) {
                                                detectTransformGestures { _, pan, zoom, _ ->
                                                    val currentAnn = annotationsMap[pageIdx]
                                                        ?.find { it.id == activeTransformAnnIdForPage }
                                                        ?: return@detectTransformGestures
                                                    val panX = pan.x / pageSizePx.width.coerceAtLeast(1)
                                                    val panY = pan.y / pageSizePx.height.coerceAtLeast(1)
                                                    val updated = transformAnnotationByGesture(currentAnn, panX, panY, zoom)
                                                    updateAnnotationSilent(pageIdx, updated)
                                                }
                                            }
                                            .pointerInput(activeTransformAnnIdForPage, pageIdx) {
                                                detectTapGestures { clearTransformSelection() }
                                            }
                                    )
                                }

                                // Interactive Pure Icon-Only Comment Badges (Long-press to move/resize)
                                val pageComments = remember(pageAnnotations) {
                                    pageAnnotations.filter { it.type == AnnotationType.STICKY_NOTE }
                                }
                                CommentOverlayLayer(
                                    comments = pageComments,
                                    pageSizePx = pageSizePx,
                                    transformingCommentId = if (transformingCommentPage == pageIdx) transformingCommentId else null,
                                    onStartTransform = { id ->
                                        undoStack.add(annotationsMap)
                                        redoStack.clear()
                                        clearTransformSelection()
                                        transformingCommentPage = pageIdx
                                        transformingCommentId = id
                                    },
                                    onOpenComment = { note ->
                                        if (transformingCommentId == null) viewingNote = pageIdx to note
                                    },
                                    onUpdateCommentTransform = { id, nx, ny, sz ->
                                        pageComments.find { it.id == id }?.let {
                                            updateAnnotationSilent(pageIdx, it.copy(x1 = nx, y1 = ny, commentSizeRatio = sz))
                                        }
                                    }
                                )

                                // Interactive Pure Icon-Only Voice Badges (Long-press to move/resize)
                                val pageAudioNotes = remember(pageAnnotations) {
                                    pageAnnotations.filter { it.type == AnnotationType.AUDIO_NOTE }
                                }
                                AudioNoteOverlayLayer(
                                    audioNotes = pageAudioNotes,
                                    pageSizePx = pageSizePx,
                                    transformingNoteId = if (transformingVoicePage == pageIdx) transformingVoiceId else null,
                                    onStartTransform = { id ->
                                        undoStack.add(annotationsMap)
                                        redoStack.clear()
                                        clearTransformSelection()
                                        transformingVoicePage = pageIdx
                                        transformingVoiceId = id
                                    },
                                    onOpenPlayer = { note ->
                                        if (transformingVoiceId == null) playingVoiceNote = pageIdx to note
                                    },
                                    onUpdateNoteTransform = { id, nx, ny, sz ->
                                        pageAudioNotes.find { it.id == id }?.let {
                                            updateAnnotationSilent(pageIdx, it.copy(x1 = nx, y1 = ny, audioSizeRatio = sz))
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Compact Floating Top Micro-Bar while moving/resizing ANY long-pressed comment, voice, or shape/markup!
                    val activeTransformTarget = remember(
                        annotationsMap,
                        transformingCommentPage,
                        transformingCommentId,
                        transformingVoicePage,
                        transformingVoiceId,
                        transformingAnnotationPage,
                        transformingAnnotationId
                    ) {
                        when {
                            transformingCommentPage != null && transformingCommentId != null ->
                                annotationsMap[transformingCommentPage]?.find { it.id == transformingCommentId }
                                    ?.let { transformingCommentPage!! to it }
                            transformingVoicePage != null && transformingVoiceId != null ->
                                annotationsMap[transformingVoicePage]?.find { it.id == transformingVoiceId }
                                    ?.let { transformingVoicePage!! to it }
                            transformingAnnotationPage != null && transformingAnnotationId != null ->
                                annotationsMap[transformingAnnotationPage]?.find { it.id == transformingAnnotationId }
                                    ?.let { transformingAnnotationPage!! to it }
                            else -> null
                        }
                    }

                    if (activeTransformTarget != null) {
                        val (targetPage, targetAnn) = activeTransformTarget
                        when (targetAnn.type) {
                            AnnotationType.STICKY_NOTE, AnnotationType.AUDIO_NOTE -> {
                                val isComment = targetAnn.type == AnnotationType.STICKY_NOTE
                                val curRatio = if (isComment) targetAnn.commentSizeRatio else targetAnn.audioSizeRatio
                                val minR = if (isComment) 0.022f else 0.028f
                                val maxR = if (isComment) 0.18f else 0.28f
                                val pct = (((curRatio - minR) / (maxR - minR)) * 100f).roundToInt().coerceIn(0, 100)
                                BadgeTransformBar(
                                    label = "Move / Resize",
                                    percentText = "$pct%",
                                    onScaleDown = {
                                        val next = (curRatio - 0.012f).coerceIn(minR, maxR)
                                        updateAnnotationSilent(
                                            targetPage,
                                            if (isComment) targetAnn.copy(commentSizeRatio = next)
                                            else targetAnn.copy(audioSizeRatio = next)
                                        )
                                    },
                                    onScaleUp = {
                                        val next = (curRatio + 0.012f).coerceIn(minR, maxR)
                                        updateAnnotationSilent(
                                            targetPage,
                                            if (isComment) targetAnn.copy(commentSizeRatio = next)
                                            else targetAnn.copy(audioSizeRatio = next)
                                        )
                                    },
                                    onDelete = null,
                                    onDone = { clearTransformSelection() },
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 8.dp)
                                )
                            }
                            else -> {
                                BadgeTransformBar(
                                    label = "Drag / Resize",
                                    percentText = null,
                                    onScaleDown = {
                                        val next = transformAnnotationByGesture(targetAnn, 0f, 0f, 0.88f)
                                        updateAnnotationSilent(targetPage, next)
                                    },
                                    onScaleUp = {
                                        val next = transformAnnotationByGesture(targetAnn, 0f, 0f, 1.12f)
                                        updateAnnotationSilent(targetPage, next)
                                    },
                                    onDelete = {
                                        deleteAnnotation(targetPage, targetAnn.id)
                                        clearTransformSelection()
                                    },
                                    onDone = { clearTransformSelection() },
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 8.dp)
                                )
                            }
                        }
                    }

                    // Floating OVERLAY Tool Options Strip — never shifts or resizes the PDF viewport!
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showToolOptionsOverlay,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        val activeOpacity = if (activeTool == EditorTool.HIGHLIGHT) highlightOpacity else selectedOpacity
                        ToolOptionsStrip(
                            activeTool = activeTool,
                            selectedColor = selectedColor,
                            selectedOpacity = activeOpacity,
                            strokeRatio = strokeRatio,
                            shapeFilled = shapeFilled,
                            shapeFillOpacity = shapeFillOpacity,
                            shapeCornerRadius = shapeCornerRadius,
                            selectedArrowStyle = selectedArrowStyle,
                            selectedStamp = selectedStamp,
                            signatures = signatures,
                            selectedSignature = selectedSignature,
                            onSelectColor = { selectedColor = it },
                            onOpacityChange = { alpha ->
                                if (activeTool == EditorTool.HIGHLIGHT) highlightOpacity = alpha
                                else selectedOpacity = alpha
                            },
                            onStrokeChange = { strokeRatio = it },
                            onToggleShapeFilled = { shapeFilled = !shapeFilled },
                            onShapeFillOpacityChange = { shapeFillOpacity = it },
                            onShapeCornerRadiusChange = { shapeCornerRadius = it },
                            onSelectArrowStyle = { selectedArrowStyle = it },
                            onSelectStamp = { selectedStamp = it },
                            onSelectSignature = { selectedSignature = it },
                            onNewSignature = { showSigPad = true }
                        )
                    }
                }
            }
        }
    }

    // Compact Stylish Colorful Text Dialog (No "Add Text" title)
    showTextDialogAt?.let { (pageIdx, pt) ->
        CompactAddTextDialog(
            initialColor = selectedColor,
            initialOpacity = selectedOpacity,
            onDismiss = { showTextDialogAt = null },
            onPlace = { textValue, chosenColor, chosenOpacity ->
                selectedColor = chosenColor
                selectedOpacity = chosenOpacity
                commitAnnotation(
                    pageIdx,
                    PdfAnnotation(
                        id = UUID.randomUUID().toString(),
                        type = AnnotationType.TEXT_BOX,
                        colorArgb = chosenColor.toArgbLong(),
                        alpha = chosenOpacity,
                        x1 = pt.x, y1 = pt.y,
                        text = textValue,
                        fontSizeRatio = 0.032f
                    )
                )
                showTextDialogAt = null
            }
        )
    }

    // Add Stylish Comment Dialog (uses persistent default icon, color & size)
    showNoteDialogAt?.let { (pageIdx, pt) ->
        AddCommentDialog(
            pageNumber = pageIdx + 1,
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
                commitAnnotation(pageIdx, newNote)
                showNoteDialogAt = null
            }
        )
    }

    // Minimal Comment Viewer (text only + Edit | Delete | Close icons)
    viewingNote?.let { (pageIdx, note) ->
        CommentViewerDialog(
            note = note,
            pageNumber = pageIdx + 1,
            onSelectDefaultIcon = onSelectDefaultCommentIcon,
            onSelectDefaultColor = onSelectDefaultCommentColor,
            onSelectDefaultSize = onSelectDefaultCommentSize,
            onDismiss = { viewingNote = null },
            onUpdate = { updated ->
                updateAnnotation(pageIdx, updated)
                viewingNote = pageIdx to updated
            },
            onDelete = {
                if (transformingCommentId == note.id) clearTransformSelection()
                deleteAnnotation(pageIdx, note.id)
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

    addVoiceDialogAt?.let { (pageIdx, pt) ->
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
                commitAnnotation(pageIdx, newNote)
                addVoiceDialogAt = null
            }
        )
    }

    playingVoiceNote?.let { (pageIdx, note) ->
        VoicePlayerDialog(
            note = note,
            onDismiss = { playingVoiceNote = null },
            onUpdate = { updated -> updateAnnotation(pageIdx, updated) },
            onDelete = {
                if (transformingVoiceId == note.id) clearTransformSelection()
                deleteAnnotation(pageIdx, note.id)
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
    selectedArrowStyle: ArrowStyle,
    selectedStamp: Pair<String, Long>,
    signatures: List<SavedSignatureEntity>,
    selectedSignature: SavedSignatureEntity?,
    onSelectColor: (Color) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onStrokeChange: (Float) -> Unit,
    onToggleShapeFilled: () -> Unit,
    onShapeFillOpacityChange: (Float) -> Unit,
    onShapeCornerRadiusChange: (Float) -> Unit,
    onSelectArrowStyle: (ArrowStyle) -> Unit,
    onSelectStamp: (Pair<String, Long>) -> Unit,
    onSelectSignature: (SavedSignatureEntity) -> Unit,
    onNewSignature: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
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
            EditorTool.SHAPE_RECT, EditorTool.SHAPE_CIRCLE -> {
                val isRect = activeTool == EditorTool.SHAPE_RECT
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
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
                            val strokeW = max(0.75f, strokeRatio * 360f)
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
                                valueRange = 0.0005f..0.024f,
                                modifier = Modifier
                                    .width(88.dp)
                                    .testTag("tool_thickness_slider")
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Line ${(selectedOpacity * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = selectedOpacity,
                                onValueChange = onOpacityChange,
                                valueRange = 0.1f..1f,
                                modifier = Modifier
                                    .width(84.dp)
                                    .testTag("shape_border_opacity_slider")
                            )
                        }
                        if (shapeFilled) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Fill ${(shapeFillOpacity * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Slider(
                                    value = shapeFillOpacity,
                                    onValueChange = onShapeFillOpacityChange,
                                    valueRange = 0.05f..1f,
                                    modifier = Modifier
                                        .width(88.dp)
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
                                        .width(88.dp)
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
                val showArrowPicker = activeTool == EditorTool.SHAPE_ARROW
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (showArrowPicker) {
                        ArrowStylePickerRow(
                            selectedStyle = selectedArrowStyle,
                            accentColor = selectedColor.copy(alpha = 1f),
                            onSelectStyle = onSelectArrowStyle
                        )
                    }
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
                                (strokeRatio * 750f).coerceIn(0.9f, 20f)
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
                                    valueRange = 0.0005f..0.024f,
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
