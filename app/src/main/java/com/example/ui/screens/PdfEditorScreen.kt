package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixOff
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.HideSource
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.graphics.ImageBitmap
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.attachments.AttachmentHelper
import com.example.data.local.PdfDocumentEntity
import com.example.data.local.SavedSignatureEntity
import com.example.fonts.CustomFontManager
import com.example.model.AnnotationType
import com.example.model.ArrowStyle
import com.example.model.AttachmentKind
import com.example.model.AudioBarPosition
import com.example.model.CommentIconStyle
import com.example.model.CustomStampItem
import com.example.model.DefaultCustomStamps
import com.example.model.DefaultNoteBoxStyles
import com.example.model.EditorTool
import com.example.model.HighlightStyle
import com.example.model.NormalizedPoint
import com.example.model.NoteBoxStyle
import com.example.model.PdfAnnotation
import com.example.model.ReadingTheme
import com.example.model.VoiceBadgeColors
import com.example.model.toArgbLong
import com.example.pdf.AnnotationSerializer
import com.example.pdf.PdfEngine
import com.example.pdf.WordBoxDetector
import com.example.ui.components.AddAttachmentDialog
import com.example.ui.components.AddCommentDialog
import com.example.ui.components.AddStampDialog
import com.example.ui.components.AddVoiceNoteDialog
import com.example.ui.components.SlimSlider
import com.example.ui.components.TextBoxStyle
import com.example.ui.components.ArrowStylePickerRow
import com.example.ui.components.AttachmentKindPickerRow
import com.example.ui.components.AttachmentOverlayLayer
import com.example.ui.components.AudioNoteOverlayLayer
import com.example.ui.components.BadgeTransformBar
import com.example.ui.components.ColorPickerCircleButton
import com.example.ui.components.CommentOverlayLayer
import com.example.ui.components.CommentViewerDialog
import com.example.ui.components.CompactAddTextDialog
import com.example.ui.components.EditAttachmentDialog
import com.example.ui.components.EditShapeDialog
import com.example.ui.components.EditVoiceNoteDialog
import com.example.ui.components.FontManagerDialog
import com.example.ui.components.GoToPageDialog
import com.example.ui.components.HighlightStylePickerRow
import com.example.ui.components.ShapeResizeHandle
import com.example.ui.components.AudioDurationBar
import com.example.ui.components.SignaturePadDialog
import com.example.ui.components.drawAnnotationPreview
import com.example.ui.components.findAnnotationNear
import com.example.ui.components.findMovableAnnotationNear
import com.example.ui.components.hitTestShapeHandle
import com.example.ui.components.isFreeformResizableShape
import com.example.ui.components.rememberInlineVoicePlayerController
import com.example.ui.components.resizeShapeByHandle
import com.example.ui.components.toVector
import com.example.ui.components.transformAnnotationByGesture
import com.example.ui.theme.CobaltTertiary
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EditorSwatches
import com.example.ui.theme.SepiaPaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    defaultCommentShowCircle: Boolean = true,
    defaultVoiceColorArgb: Long = VoiceBadgeColors.first(),
    defaultVoiceSizeRatio: Float = 0.09f,
    defaultVoiceShowCircle: Boolean = true,
    audioBarPosition: AudioBarPosition = AudioBarPosition.RIGHT,
    defaultTextFontPath: String = "",
    defaultCommentFontPath: String = "",
    toolbarOrder: List<String> = emptyList(),
    signatures: List<SavedSignatureEntity>,
    onSelectDefaultCommentIcon: (CommentIconStyle) -> Unit,
    onSelectDefaultCommentColor: (Long) -> Unit,
    onSelectDefaultCommentSize: (Float) -> Unit,
    onSelectDefaultCommentShowCircle: (Boolean) -> Unit = {},
    onSelectDefaultVoiceColor: (Long) -> Unit = {},
    onSelectDefaultVoiceSize: (Float) -> Unit = {},
    onSelectDefaultVoiceShowCircle: (Boolean) -> Unit = {},
    onSelectDefaultTextFontPath: (String) -> Unit = {},
    onSelectDefaultCommentFontPath: (String) -> Unit = {},
    onSaveToolbarOrder: (List<String>) -> Unit = {},
    onBack: () -> Unit,
    onSaveDraftAnnotations: (Map<Int, List<PdfAnnotation>>) -> Unit,
    onSaveBookmarks: (Set<Int>) -> Unit,
    onSaveAndEmbed: (Map<Int, List<PdfAnnotation>>, Set<Int>) -> Unit = { _, _ -> },
    onFlattenSave: (Map<Int, List<PdfAnnotation>>, saveAsCopy: Boolean) -> Unit,
    onOpenOrganize: () -> Unit,
    onOpenWatermark: () -> Unit,
    onOpenCompress: () -> Unit,
    onOpenAi: (pageIndex: Int) -> Unit,
    onShare: (Map<Int, List<PdfAnnotation>>, Set<Int>) -> Unit,
    onPrint: () -> Unit,
    onSaveDrawnSignature: (String, List<List<NormalizedPoint>>, Long) -> Unit,
    onSaveTypedSignature: (String, String, Long) -> Unit,
    initialPage: Int = 0,
    onSaveLastReadPage: (Int) -> Unit = {},
    stamps: List<CustomStampItem> = DefaultCustomStamps,
    activeNoteBoxStyle: NoteBoxStyle = DefaultNoteBoxStyles.first(),
    onAddStamp: (CustomStampItem) -> Unit = {},
    onDeleteStamp: (String) -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pdfFile = remember(doc.filePath) { File(doc.filePath) }
    val haptic = LocalHapticFeedback.current
    val initialSafePage = remember(doc.id) {
        initialPage.coerceIn(0, (doc.pageCount - 1).coerceAtLeast(0))
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialSafePage)
    val pageBitmaps = remember(doc.id, doc.filePath) { mutableStateMapOf<Int, Bitmap>() }
    val pageSizesPx = remember(doc.id) { mutableStateMapOf<Int, IntSize>() }
    var defaultPageAspect by remember(doc.id) { mutableFloatStateOf(0.707f) }

    val currentPage by remember(doc.pageCount) {
        derivedStateOf {
            val maxIdx = (doc.pageCount - 1).coerceAtLeast(0)
            listState.firstVisibleItemIndex.coerceIn(0, maxIdx)
        }
    }

    // Persist last read page per PDF smoothly as the user scrolls
    LaunchedEffect(doc.id, currentPage) {
        delay(250L)
        onSaveLastReadPage(currentPage)
    }

    var readingTheme by remember { mutableStateOf(defaultReadingTheme) }
    var activeTool by remember(initialTool) { mutableStateOf(initialTool) }

    // Annotation State + 200-step Deep-Copy Undo / Redo Stacks (immune to stale Room emissions!)
    var annotationsMap by remember(doc.id) {
        mutableStateOf(AnnotationSerializer.decodeAnnotationsMap(doc.annotationsJson))
    }
    var lastFileSizeSynced by remember(doc.id) { mutableStateOf(doc.fileSizeBytes) }
    LaunchedEffect(doc.id, doc.fileSizeBytes) {
        if (doc.fileSizeBytes != lastFileSizeSynced) {
            lastFileSizeSynced = doc.fileSizeBytes
            val localEncoded = AnnotationSerializer.encodeAnnotationsMap(annotationsMap)
            // Only resync & refresh rendered pages when an in-place Flatten Save actually burned annotations
            if (doc.annotationsJson != localEncoded) {
                annotationsMap = AnnotationSerializer.decodeAnnotationsMap(doc.annotationsJson)
                pageBitmaps.clear()
            }
        }
    }
    var bookmarks by remember(doc.id, doc.bookmarksJson) {
        mutableStateOf(AnnotationSerializer.decodeBookmarks(doc.bookmarksJson))
    }
    val undoStack = remember(doc.id) { mutableStateListOf<Map<Int, List<PdfAnnotation>>>() }
    val redoStack = remember(doc.id) { mutableStateListOf<Map<Int, List<PdfAnnotation>>>() }
    val maxUndoSteps = 200
    fun snapshotMap(source: Map<Int, List<PdfAnnotation>>): Map<Int, List<PdfAnnotation>> =
        source.mapValues { (_, list) -> list.toList() }
    fun pushUndoSnapshot() {
        undoStack.add(snapshotMap(annotationsMap))
        while (undoStack.size > maxUndoSteps) undoStack.removeAt(0)
        redoStack.clear()
    }
    var hasUnsavedFlattens by remember(doc.id) {
        mutableStateOf(annotationsMap.values.any { it.isNotEmpty() })
    }
    // Debounced Room draft save so rapid strokes/drags/undos never race with database writes
    var draftSaveSeq by remember(doc.id) { mutableStateOf(0) }
    LaunchedEffect(doc.id, draftSaveSeq) {
        if (draftSaveSeq > 0) {
            delay(180L)
            onSaveDraftAnnotations(snapshotMap(annotationsMap))
        }
    }

    // Active Tool Styling
    var selectedColor by remember { mutableStateOf(EditorSwatches[1]) } // Terracotta default
    var selectedOpacity by remember { mutableFloatStateOf(1f) }
    var highlightOpacity by remember { mutableFloatStateOf(0.36f) }
    var redactColor by remember { mutableStateOf(Color.Black) }
    var redactOpacity by remember { mutableFloatStateOf(1f) }
    var selectedHighlightStyle by remember { mutableStateOf(HighlightStyle.FREEHAND) }
    var selectedAttachmentKind by remember { mutableStateOf(AttachmentKind.IMAGE) }
    var strokeRatio by remember { mutableFloatStateOf(0.005f) }
    var shapeFilled by remember { mutableStateOf(false) }
    var shapeFillOpacity by remember { mutableFloatStateOf(0.28f) }
    var shapeCornerRadius by remember { mutableFloatStateOf(0f) }
    var selectedArrowStyle by remember { mutableStateOf(ArrowStyle.STRAIGHT) }
    var selectedStamp by remember(stamps) {
        mutableStateOf(stamps.firstOrNull() ?: DefaultCustomStamps.first())
    }
    var stampColor by remember { mutableStateOf(Color(selectedStamp.colorArgb.toInt())) }
    var stampOpacity by remember { mutableFloatStateOf(selectedStamp.opacity.coerceIn(0.1f, 1f)) }
    val stampBitmaps = remember { mutableStateMapOf<String, ImageBitmap>() }
    var selectedSignature by remember(signatures) { mutableStateOf(signatures.firstOrNull()) }
    var lastTextStyle by remember {
        mutableStateOf(
            TextBoxStyle(
                color = EditorSwatches[1],
                opacity = 1f,
                fontPath = defaultTextFontPath,
                fontSizeRatio = 0.036f
            )
        )
    }
    var customFonts by remember { mutableStateOf(CustomFontManager.listFonts(context)) }

    // Active Long-Press Move/Resize Selection (page-aware across continuous scroll)
    var transformingCommentPage by remember { mutableStateOf<Int?>(null) }
    var transformingCommentId by remember { mutableStateOf<String?>(null) }
    var transformingVoicePage by remember { mutableStateOf<Int?>(null) }
    var transformingVoiceId by remember { mutableStateOf<String?>(null) }
    var transformingAttachmentPage by remember { mutableStateOf<Int?>(null) }
    var transformingAttachmentId by remember { mutableStateOf<String?>(null) }
    var transformingAnnotationPage by remember { mutableStateOf<Int?>(null) }
    var transformingAnnotationId by remember { mutableStateOf<String?>(null) }

    val isAnyTransforming = transformingCommentId != null ||
        transformingVoiceId != null ||
        transformingAttachmentId != null ||
        transformingAnnotationId != null

    fun clearTransformSelection() {
        transformingCommentPage = null
        transformingCommentId = null
        transformingVoicePage = null
        transformingVoiceId = null
        transformingAttachmentPage = null
        transformingAttachmentId = null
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
    var showGoToPageDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showFlattenConfirmDialog by remember { mutableStateOf(false) }
    var showFontManager by remember { mutableStateOf(false) }
    var showTextDialogAt by remember { mutableStateOf<Pair<Int, NormalizedPoint>?>(null) }
    var showNoteDialogAt by remember { mutableStateOf<Pair<Int, NormalizedPoint>?>(null) }
    var viewingNote by remember { mutableStateOf<Pair<Int, PdfAnnotation>?>(null) }
    var editingNote by remember { mutableStateOf<Pair<Int, PdfAnnotation>?>(null) }
    var showSigPad by remember { mutableStateOf(false) }
    var addVoiceDialogAt by remember { mutableStateOf<Pair<Int, NormalizedPoint>?>(null) }
    val voicePlayer = rememberInlineVoicePlayerController()
    var editingVoiceNote by remember { mutableStateOf<Pair<Int, PdfAnnotation>?>(null) }
    var addAttachmentDialogAt by remember { mutableStateOf<Pair<Int, NormalizedPoint>?>(null) }
    var editingAttachment by remember { mutableStateOf<Pair<Int, PdfAnnotation>?>(null) }
    var editingTextAnn by remember { mutableStateOf<Pair<Int, PdfAnnotation>?>(null) }
    var editingShapeAnn by remember { mutableStateOf<Pair<Int, PdfAnnotation>?>(null) }
    var showAddStampDialog by remember { mutableStateOf(false) }

    // Preload image stamp bitmaps for fast canvas rendering
    LaunchedEffect(annotationsMap) {
        val paths = annotationsMap.values.flatten()
            .asSequence()
            .filter { it.type == AnnotationType.STAMP && it.stampImagePath.isNotBlank() }
            .map { it.stampImagePath }
            .distinct()
            .toList()
        paths.forEach { path ->
            if (!stampBitmaps.containsKey(path)) {
                val bmp = withContext(Dispatchers.IO) {
                    runCatching {
                        val f = File(path)
                        if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
                    }.getOrNull()
                }
                if (bmp != null) {
                    stampBitmaps[path] = bmp
                }
            }
        }
    }

    val textMeasurer = rememberTextMeasurer()

    fun commitAnnotation(pageIdx: Int, newAnn: PdfAnnotation) {
        pushUndoSnapshot()
        val updatedList = annotationsMap[pageIdx].orEmpty() + newAnn
        val updatedMap = annotationsMap.toMutableMap().apply { put(pageIdx, updatedList) }
        annotationsMap = updatedMap
        hasUnsavedFlattens = true
        draftSaveSeq++
    }

    fun deleteAnnotation(pageIdx: Int, annId: String) {
        pushUndoSnapshot()
        val updatedList = annotationsMap[pageIdx].orEmpty().filterNot { it.id == annId }
        val updatedMap = annotationsMap.toMutableMap().apply {
            if (updatedList.isEmpty()) remove(pageIdx) else put(pageIdx, updatedList)
        }
        annotationsMap = updatedMap
        hasUnsavedFlattens = updatedMap.values.any { it.isNotEmpty() }
        draftSaveSeq++
    }

    fun updateAnnotation(pageIdx: Int, updated: PdfAnnotation) {
        pushUndoSnapshot()
        val updatedList = annotationsMap[pageIdx].orEmpty().map { if (it.id == updated.id) updated else it }
        val updatedMap = annotationsMap.toMutableMap().apply { put(pageIdx, updatedList) }
        annotationsMap = updatedMap
        hasUnsavedFlattens = true
        draftSaveSeq++
    }

    fun updateAnnotationSilent(pageIdx: Int, updated: PdfAnnotation) {
        val updatedList = annotationsMap[pageIdx].orEmpty().map { if (it.id == updated.id) updated else it }
        val updatedMap = annotationsMap.toMutableMap().apply { put(pageIdx, updatedList) }
        annotationsMap = updatedMap
        hasUnsavedFlattens = true
        draftSaveSeq++
    }

    fun performUndo() {
        if (undoStack.isNotEmpty()) {
            redoStack.add(snapshotMap(annotationsMap))
            while (redoStack.size > maxUndoSteps) redoStack.removeAt(0)
            annotationsMap = snapshotMap(undoStack.removeAt(undoStack.lastIndex))
            hasUnsavedFlattens = annotationsMap.values.any { it.isNotEmpty() }
            clearTransformSelection()
            draftSaveSeq++
        }
    }

    fun performRedo() {
        if (redoStack.isNotEmpty()) {
            undoStack.add(snapshotMap(annotationsMap))
            while (undoStack.size > maxUndoSteps) undoStack.removeAt(0)
            annotationsMap = snapshotMap(redoStack.removeAt(redoStack.lastIndex))
            hasUnsavedFlattens = annotationsMap.values.any { it.isNotEmpty() }
            clearTransformSelection()
            draftSaveSeq++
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

    // Show floating tool options overlay only for tools that need options (hide for VIEW, TAL, TEXT, NOTE, VOICE)
    val showToolOptionsOverlay = activeTool != EditorTool.VIEW &&
        activeTool != EditorTool.TAL &&
        activeTool != EditorTool.TEXT_BOX &&
        activeTool != EditorTool.STICKY_NOTE &&
        activeTool != EditorTool.VOICE

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onSaveDraftAnnotations(snapshotMap(annotationsMap))
                            onBack()
                        },
                        modifier = Modifier.testTag("editor_back_button")
                    ) {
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
                            DropdownMenuItem(
                                text = { Text("Go to Page") },
                                leadingIcon = { Icon(Icons.Filled.FindInPage, null) },
                                modifier = Modifier.testTag("menu_go_to_page"),
                                onClick = { showMenu = false; showGoToPageDialog = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Flatten Save") },
                                leadingIcon = { Icon(Icons.Filled.Layers, null) },
                                modifier = Modifier.testTag("menu_flatten_save"),
                                onClick = { showMenu = false; showFlattenConfirmDialog = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Settings") },
                                leadingIcon = { Icon(Icons.Filled.Settings, null) },
                                modifier = Modifier.testTag("menu_settings"),
                                onClick = { showMenu = false; onOpenSettings() }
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
                                onClick = {
                                    showMenu = false
                                    onShare(snapshotMap(annotationsMap), bookmarks)
                                }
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
            // Fixed-height single bottom tool dock (long-press & drag horizontally to reorder tools!)
            val defaultDockKeys = remember {
                EditorTool.entries
                    .filter { it != EditorTool.ATTACHMENT }
                    .map { "TOOL_${it.name}" } + listOf("FONT", "TOOL_ATTACHMENT", "AI")
            }
            fun resolveDockKeys(saved: List<String>): List<String> {
                val valid = saved.filter { it in defaultDockKeys }.distinct().toMutableList()
                // Always place the Tal tool immediately after View when newly introduced
                if ("TOOL_TAL" !in valid) {
                    val viewIdx = valid.indexOf("TOOL_VIEW")
                    if (viewIdx >= 0) {
                        valid.add(viewIdx + 1, "TOOL_TAL")
                    } else if (valid.isNotEmpty()) {
                        valid.add(1, "TOOL_TAL")
                    }
                }
                return valid + defaultDockKeys.filterNot { it in valid }
            }
            var dockOrder by remember { mutableStateOf(resolveDockKeys(toolbarOrder)) }
            var draggingKey by remember { mutableStateOf<String?>(null) }
            var dragOffsetPx by remember { mutableFloatStateOf(0f) }
            val itemWidthsPx = remember { mutableStateMapOf<String, Float>() }
            val latestOrder by rememberUpdatedState(dockOrder)
            val spacingPx = with(LocalDensity.current) { 4.dp.toPx() }

            LaunchedEffect(toolbarOrder) {
                if (draggingKey == null) {
                    dockOrder = resolveDockKeys(toolbarOrder)
                }
            }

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
                        .horizontalScroll(rememberScrollState(), enabled = draggingKey == null)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockOrder.forEach { key ->
                        androidx.compose.runtime.key(key) {
                        val isDragging = draggingKey == key
                        val dragModifier = Modifier
                            .zIndex(if (isDragging) 2f else 0f)
                            .onSizeChanged { itemWidthsPx[key] = it.width.toFloat() }
                            .graphicsLayer {
                                if (isDragging) {
                                    translationX = dragOffsetPx
                                    scaleX = 1.07f
                                    scaleY = 1.07f
                                    shadowElevation = 14f
                                }
                            }
                            .pointerInput(key) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        draggingKey = key
                                        dragOffsetPx = 0f
                                    },
                                    onDragEnd = {
                                        draggingKey = null
                                        dragOffsetPx = 0f
                                        onSaveToolbarOrder(latestOrder)
                                    },
                                    onDragCancel = {
                                        draggingKey = null
                                        dragOffsetPx = 0f
                                        onSaveToolbarOrder(latestOrder)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetPx += dragAmount.x
                                        var order = latestOrder
                                        var idx = order.indexOf(key)
                                        while (idx >= 0 && idx < order.lastIndex) {
                                            val nextKey = order[idx + 1]
                                            val threshold = ((itemWidthsPx[nextKey] ?: 140f) + spacingPx) * 0.55f
                                            if (dragOffsetPx > threshold) {
                                                val mutable = order.toMutableList()
                                                mutable[idx] = nextKey
                                                mutable[idx + 1] = key
                                                order = mutable
                                                dockOrder = mutable
                                                dragOffsetPx -= (itemWidthsPx[nextKey] ?: 140f) + spacingPx
                                                idx++
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            } else break
                                        }
                                        while (idx > 0) {
                                            val prevKey = order[idx - 1]
                                            val threshold = ((itemWidthsPx[prevKey] ?: 140f) + spacingPx) * 0.55f
                                            if (dragOffsetPx < -threshold) {
                                                val mutable = order.toMutableList()
                                                mutable[idx] = prevKey
                                                mutable[idx - 1] = key
                                                order = mutable
                                                dockOrder = mutable
                                                dragOffsetPx += (itemWidthsPx[prevKey] ?: 140f) + spacingPx
                                                idx--
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            } else break
                                        }
                                    }
                                )
                            }

                        when {
                            key == "FONT" -> {
                                Surface(
                                    onClick = {
                                        if (draggingKey == null) {
                                            clearTransformSelection()
                                            showFontManager = true
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isDragging) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    border = if (isDragging) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = dragModifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("editor_font_button")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FontDownload,
                                            contentDescription = "Fonts",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Font",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            key == "AI" -> {
                                Surface(
                                    onClick = { if (draggingKey == null) onOpenAi(currentPage) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isDragging) CobaltTertiary.copy(alpha = 0.28f) else CobaltTertiary.copy(alpha = 0.14f),
                                    border = if (isDragging) BorderStroke(1.5.dp, CobaltTertiary) else null,
                                    modifier = dragModifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("editor_ai_button")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = "AI Assistant",
                                            tint = CobaltTertiary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "AI",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CobaltTertiary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            key.startsWith("TOOL_") -> {
                                val tool = remember(key) {
                                    runCatching { EditorTool.valueOf(key.removePrefix("TOOL_")) }.getOrNull()
                                }
                                if (tool != null) {
                                    val isSelected = tool == activeTool
                                    val tint = when {
                                        isSelected && tool == EditorTool.REDACT -> CrimsonError
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    val label = if (tool == EditorTool.ATTACHMENT) "Attach" else tool.labelEn
                                    val iconVec = when (tool) {
                                        EditorTool.STICKY_NOTE -> defaultCommentIcon.toVector()
                                        EditorTool.ATTACHMENT -> Icons.Filled.AttachFile
                                        else -> toolIcon(tool)
                                    }
                                    Surface(
                                        onClick = {
                                            if (draggingKey == null) {
                                                activeTool = if (tool == activeTool && tool != EditorTool.VIEW) {
                                                    EditorTool.VIEW
                                                } else {
                                                    tool
                                                }
                                                clearTransformSelection()
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isDragging -> tint.copy(alpha = 0.24f)
                                            isSelected -> tint.copy(alpha = 0.14f)
                                            else -> Color.Transparent
                                        },
                                        border = if (isDragging) BorderStroke(1.5.dp, tint) else null,
                                        modifier = dragModifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("editor_tool_${tool.name.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            if (tool == EditorTool.TAL) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_tal_leaf),
                                                    contentDescription = label,
                                                    tint = tint,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = iconVec,
                                                    contentDescription = label,
                                                    tint = tint,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = tint,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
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
                        text = "Redaction Mode: Drag boxes over sensitive info, then use Menu → Flatten Save to burn permanently.",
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
                            if ((activeTool == EditorTool.VIEW || activeTool == EditorTool.TAL) && !isAnyTransforming) {
                                Modifier.pointerInput(doc.id, viewportWPx, viewportHPx) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        do {
                                            val event = awaitPointerEvent()
                                            val pressedCount = event.changes.count { it.pressed }
                                            if (pressedCount >= 2) {
                                                val zoomChange = event.calculateZoom()
                                                val panChange = event.calculatePan()
                                                val nextScale = (scale * zoomChange).coerceIn(1f, 12f)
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
                        userScrollEnabled = (activeTool == EditorTool.VIEW || activeTool == EditorTool.TAL) &&
                            scale <= 1.01f &&
                            !isAnyTransforming,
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
                            // Boost visible page resolution when zoomed in far for razor-sharp text
                            LaunchedEffect(doc.filePath, doc.fileSizeBytes, pageIdx, currentPage, scale >= 2.2f) {
                                if (scale >= 2.2f && pageIdx == currentPage) {
                                    val existing = pageBitmaps[pageIdx]
                                    if (existing != null && existing.width < 2000) {
                                        val hiRes = PdfEngine.renderPageBitmap(pdfFile, pageIdx, targetWidthPx = 2200)
                                        if (hiRes != null) {
                                            pageBitmaps[pageIdx] = hiRes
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
                                            selectedOpacity,
                                            highlightOpacity,
                                            strokeRatio,
                                            selectedStamp,
                                            stampColor,
                                            stampOpacity,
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
                                                            pushUndoSnapshot()
                                                            clearTransformSelection()
                                                            transformingAnnotationPage = pageIdx
                                                            transformingAnnotationId = hit.id
                                                        }
                                                    }
                                                )
                                                EditorTool.TAL -> detectTapGestures(
                                                    onTap = { offset ->
                                                        val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                        val pt = offset.toNorm(sz)
                                                        val hit = findMovableAnnotationNear(pageAnnotations, pt)
                                                        if (hit != null) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            pushUndoSnapshot()
                                                            clearTransformSelection()
                                                            transformingAnnotationPage = pageIdx
                                                            transformingAnnotationId = hit.id
                                                        } else if (isAnyTransforming) {
                                                            clearTransformSelection()
                                                        }
                                                    },
                                                    onLongPress = { offset ->
                                                        val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                        val pt = offset.toNorm(sz)
                                                        val hit = findMovableAnnotationNear(pageAnnotations, pt)
                                                        if (hit != null) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            pushUndoSnapshot()
                                                            clearTransformSelection()
                                                            transformingAnnotationPage = pageIdx
                                                            transformingAnnotationId = hit.id
                                                        }
                                                    }
                                                )
                                                EditorTool.HIGHLIGHT, EditorTool.UNDERLINE, EditorTool.STRIKETHROUGH -> detectTapGestures(
                                                    onLongPress = { offset ->
                                                        val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                        val pt = offset.toNorm(sz)
                                                        val toolSnapshot = activeTool
                                                        val colorSnapshot = selectedColor.toArgbLong()
                                                        val hlAlphaSnapshot = highlightOpacity
                                                        val alphaSnapshot = selectedOpacity
                                                        val strokeSnapshot = strokeRatio
                                                        val docKey = "${doc.filePath}_${doc.fileSizeBytes}"
                                                        scope.launch {
                                                            val bmpForOcr = pageBitmaps[pageIdx]
                                                                ?: PdfEngine.renderPageBitmap(pdfFile, pageIdx, targetWidthPx = 1280)
                                                                    ?.also { pageBitmaps[pageIdx] = it }
                                                            if (bmpForOcr == null) {
                                                                Toast.makeText(context, "Page is still loading.", Toast.LENGTH_SHORT).show()
                                                                return@launch
                                                            }
                                                            val word = WordBoxDetector.findWordAt(bmpForOcr, docKey, pageIdx, pt)
                                                            if (word == null) {
                                                                Toast.makeText(context, "No word detected here.", Toast.LENGTH_SHORT).show()
                                                                return@launch
                                                            }
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            val midY = (word.top + word.bottom) / 2f
                                                            val ann = when (toolSnapshot) {
                                                                EditorTool.HIGHLIGHT -> PdfAnnotation(
                                                                    id = UUID.randomUUID().toString(),
                                                                    type = AnnotationType.HIGHLIGHT,
                                                                    colorArgb = colorSnapshot,
                                                                    alpha = hlAlphaSnapshot,
                                                                    strokeWidth = (word.bottom - word.top).coerceIn(0.014f, 0.065f),
                                                                    x1 = word.left,
                                                                    y1 = midY,
                                                                    x2 = word.right,
                                                                    y2 = midY,
                                                                    highlightStyle = HighlightStyle.STRAIGHT.name
                                                                )
                                                                EditorTool.UNDERLINE -> PdfAnnotation(
                                                                    id = UUID.randomUUID().toString(),
                                                                    type = AnnotationType.UNDERLINE,
                                                                    colorArgb = colorSnapshot,
                                                                    alpha = alphaSnapshot,
                                                                    strokeWidth = strokeSnapshot,
                                                                    x1 = word.left,
                                                                    y1 = word.bottom,
                                                                    x2 = word.right,
                                                                    y2 = word.bottom
                                                                )
                                                                else -> PdfAnnotation(
                                                                    id = UUID.randomUUID().toString(),
                                                                    type = AnnotationType.STRIKETHROUGH,
                                                                    colorArgb = colorSnapshot,
                                                                    alpha = alphaSnapshot,
                                                                    strokeWidth = strokeSnapshot,
                                                                    x1 = word.left,
                                                                    y1 = midY,
                                                                    x2 = word.right,
                                                                    y2 = midY
                                                                )
                                                            }
                                                            commitAnnotation(pageIdx, ann)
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
                                                EditorTool.ATTACHMENT -> detectTapGestures { offset ->
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    addAttachmentDialogAt = pageIdx to offset.toNorm(sz)
                                                }
                                                EditorTool.STAMP -> detectTapGestures { offset ->
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    val pt = offset.toNorm(sz)
                                                    commitAnnotation(
                                                        pageIdx,
                                                        PdfAnnotation(
                                                            id = UUID.randomUUID().toString(),
                                                            type = AnnotationType.STAMP,
                                                            colorArgb = stampColor.toArgbLong(),
                                                            alpha = stampOpacity,
                                                            x1 = pt.x,
                                                            y1 = pt.y,
                                                            text = if (selectedStamp.isImage) selectedStamp.label else selectedStamp.text.ifBlank { selectedStamp.label },
                                                            stampImagePath = if (selectedStamp.isImage) selectedStamp.imagePath else ""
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
                                            selectedHighlightStyle,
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
                                            val isFreehandHl = activeTool == EditorTool.HIGHLIGHT &&
                                                selectedHighlightStyle == HighlightStyle.FREEHAND
                                            val isStraightHl = activeTool == EditorTool.HIGHLIGHT &&
                                                selectedHighlightStyle == HighlightStyle.STRAIGHT
                                            detectDragGestures(
                                                onDragStart = { offset ->
                                                    val sz = pageSizesPx[pageIdx] ?: IntSize(1, 1)
                                                    val pt = offset.toNorm(sz)
                                                    drawingPageIndex = pageIdx
                                                    if (activeTool == EditorTool.INK || isFreehandHl) {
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
                                                    if (activeTool == EditorTool.INK || isFreehandHl) {
                                                        livePoints = livePoints + pt
                                                    } else {
                                                        liveEnd = if (activeTool == EditorTool.UNDERLINE ||
                                                            activeTool == EditorTool.STRIKETHROUGH ||
                                                            isStraightHl
                                                        ) {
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
                                                        EditorTool.HIGHLIGHT -> {
                                                            if (isStraightHl) {
                                                                val s = liveStart
                                                                val e = liveEnd
                                                                if (s != null && e != null && abs(e.x - s.x) > 0.004f) {
                                                                    commitAnnotation(
                                                                        pageIdx,
                                                                        PdfAnnotation(
                                                                            id = UUID.randomUUID().toString(),
                                                                            type = AnnotationType.HIGHLIGHT,
                                                                            colorArgb = selectedColor.toArgbLong(),
                                                                            strokeWidth = max(strokeRatio * 4f, 0.024f),
                                                                            alpha = highlightOpacity,
                                                                            x1 = s.x,
                                                                            y1 = s.y,
                                                                            x2 = e.x,
                                                                            y2 = s.y,
                                                                            highlightStyle = HighlightStyle.STRAIGHT.name
                                                                        )
                                                                    )
                                                                }
                                                            } else if (livePoints.size > 1) {
                                                                commitAnnotation(
                                                                    pageIdx,
                                                                    PdfAnnotation(
                                                                        id = UUID.randomUUID().toString(),
                                                                        type = AnnotationType.HIGHLIGHT,
                                                                        colorArgb = selectedColor.toArgbLong(),
                                                                        strokeWidth = max(strokeRatio * 4f, 0.024f),
                                                                        alpha = highlightOpacity,
                                                                        points = livePoints,
                                                                        highlightStyle = HighlightStyle.FREEHAND.name
                                                                    )
                                                                )
                                                            }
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
                                                                        colorArgb = if (t == AnnotationType.REDACTION) redactColor.toArgbLong() else selectedColor.toArgbLong(),
                                                                        strokeWidth = strokeRatio,
                                                                        alpha = if (t == AnnotationType.REDACTION) redactOpacity else selectedOpacity,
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
                                            isSelectedForTransform = (ann.id == activeTransformAnnIdForPage),
                                            stampBitmaps = stampBitmaps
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
                                                    points = livePoints,
                                                    highlightStyle = HighlightStyle.FREEHAND.name
                                                ),
                                                textMeasurer
                                            )
                                        }
                                        val ls = liveStart
                                        val le = liveEnd
                                        if (ls != null && le != null) {
                                            val t = when (activeTool) {
                                                EditorTool.HIGHLIGHT -> if (selectedHighlightStyle == HighlightStyle.STRAIGHT) AnnotationType.HIGHLIGHT else null
                                                EditorTool.UNDERLINE -> AnnotationType.UNDERLINE
                                                EditorTool.STRIKETHROUGH -> AnnotationType.STRIKETHROUGH
                                                EditorTool.SHAPE_RECT -> AnnotationType.RECTANGLE
                                                EditorTool.SHAPE_CIRCLE -> AnnotationType.CIRCLE
                                                EditorTool.SHAPE_ARROW -> AnnotationType.ARROW
                                                EditorTool.REDACT -> AnnotationType.REDACTION
                                                else -> null
                                            }
                                            if (t != null) {
                                                val isHl = t == AnnotationType.HIGHLIGHT
                                                drawAnnotationPreview(
                                                    PdfAnnotation(
                                                        id = "live_shape",
                                                        type = t,
                                                        colorArgb = if (t == AnnotationType.REDACTION) redactColor.toArgbLong() else selectedColor.toArgbLong(),
                                                        strokeWidth = if (isHl) max(strokeRatio * 4f, 0.024f) else strokeRatio,
                                                        alpha = when {
                                                            t == AnnotationType.REDACTION -> redactOpacity
                                                            isHl -> highlightOpacity
                                                            else -> selectedOpacity
                                                        },
                                                        x1 = ls.x, y1 = ls.y, x2 = le.x, y2 = le.y,
                                                        highlightStyle = if (isHl) HighlightStyle.STRAIGHT.name else HighlightStyle.FREEHAND.name,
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

                                // Freeform 8-Handle Move / Reshape Overlay for Box, Oval, Redaction & Selected Annotations
                                if (activeTransformAnnIdForPage != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .pointerInput(activeTransformAnnIdForPage, pageIdx, pageSizePx) {
                                                val w = pageSizePx.width.coerceAtLeast(1).toFloat()
                                                val h = pageSizePx.height.coerceAtLeast(1).toFloat()
                                                awaitEachGesture {
                                                    val down = awaitFirstDown(requireUnconsumed = false)
                                                    val startAnn = annotationsMap[pageIdx]
                                                        ?.find { it.id == activeTransformAnnIdForPage }
                                                        ?: return@awaitEachGesture
                                                    val downNorm = NormalizedPoint(
                                                        (down.position.x / w).coerceIn(0f, 1f),
                                                        (down.position.y / h).coerceIn(0f, 1f)
                                                    )
                                                    val isFreeform = isFreeformResizableShape(startAnn.type)
                                                    val handleHit = if (isFreeform) {
                                                        hitTestShapeHandle(startAnn, downNorm)
                                                    } else null
                                                    var didDrag = false
                                                    var prevPos = down.position
                                                    do {
                                                        val event = awaitPointerEvent()
                                                        val pressedCount = event.changes.count { it.pressed }
                                                        val currentAnn = annotationsMap[pageIdx]
                                                            ?.find { it.id == activeTransformAnnIdForPage }
                                                            ?: break
                                                        if (pressedCount >= 2) {
                                                            didDrag = true
                                                            val zoomChange = event.calculateZoom()
                                                            val panChange = event.calculatePan()
                                                            val updated = transformAnnotationByGesture(
                                                                currentAnn,
                                                                panChange.x / w,
                                                                panChange.y / h,
                                                                zoomChange
                                                            )
                                                            updateAnnotationSilent(pageIdx, updated)
                                                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                                                        } else if (pressedCount == 1) {
                                                            val change = event.changes.firstOrNull { it.pressed } ?: break
                                                            val delta = change.position - prevPos
                                                            if (delta != Offset.Zero) {
                                                                prevPos = change.position
                                                                if (kotlin.math.hypot(
                                                                        change.position.x - down.position.x,
                                                                        change.position.y - down.position.y
                                                                    ) > 6f
                                                                ) {
                                                                    didDrag = true
                                                                }
                                                                val dxNorm = delta.x / w
                                                                val dyNorm = delta.y / h
                                                                val updated = if (isFreeform && handleHit != null) {
                                                                    resizeShapeByHandle(currentAnn, handleHit, dxNorm, dyNorm)
                                                                } else {
                                                                    transformAnnotationByGesture(currentAnn, dxNorm, dyNorm, 1f)
                                                                }
                                                                updateAnnotationSilent(pageIdx, updated)
                                                                change.consume()
                                                            }
                                                        }
                                                    } while (event.changes.any { !it.changedToUp() && it.pressed })

                                                    if (!didDrag) {
                                                        val tappedInsideFreeform = isFreeform && handleHit != null
                                                        if (!tappedInsideFreeform) {
                                                            clearTransformSelection()
                                                        }
                                                    }
                                                }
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
                                    isTalToolActive = (activeTool == EditorTool.TAL),
                                    onStartTransform = { id ->
                                        pushUndoSnapshot()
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

                                // Interactive Pure Icon-Only Voice Badges (Long-press or Tal touch to move/resize)
                                val pageAudioNotes = remember(pageAnnotations) {
                                    pageAnnotations.filter { it.type == AnnotationType.AUDIO_NOTE }
                                }
                                AudioNoteOverlayLayer(
                                    audioNotes = pageAudioNotes,
                                    pageSizePx = pageSizePx,
                                    transformingNoteId = if (transformingVoicePage == pageIdx) transformingVoiceId else null,
                                    isTalToolActive = (activeTool == EditorTool.TAL),
                                    voicePlayer = voicePlayer,
                                    onStartTransform = { id ->
                                        pushUndoSnapshot()
                                        clearTransformSelection()
                                        transformingVoicePage = pageIdx
                                        transformingVoiceId = id
                                    },
                                    onUpdateNoteTransform = { id, nx, ny, sz ->
                                        pageAudioNotes.find { it.id == id }?.let {
                                            updateAnnotationSilent(pageIdx, it.copy(x1 = nx, y1 = ny, audioSizeRatio = sz))
                                        }
                                    }
                                )

                                // Interactive Attachment Badges (Image, Video, Audio, Link — opens in external app!)
                                val pageAttachments = remember(pageAnnotations) {
                                    pageAnnotations.filter { it.type == AnnotationType.ATTACHMENT }
                                }
                                AttachmentOverlayLayer(
                                    attachments = pageAttachments,
                                    pageSizePx = pageSizePx,
                                    transformingAttachmentId = if (transformingAttachmentPage == pageIdx) transformingAttachmentId else null,
                                    isTalToolActive = (activeTool == EditorTool.TAL),
                                    onStartTransform = { id ->
                                        pushUndoSnapshot()
                                        clearTransformSelection()
                                        transformingAttachmentPage = pageIdx
                                        transformingAttachmentId = id
                                    },
                                    onOpenAttachment = { att ->
                                        if (transformingAttachmentId == null) {
                                            val err = AttachmentHelper.openAttachmentExternally(context, att)
                                            if (err != null) {
                                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onUpdateAttachmentTransform = { id, nx, ny, sz ->
                                        pageAttachments.find { it.id == id }?.let {
                                            updateAnnotationSilent(pageIdx, it.copy(x1 = nx, y1 = ny, attachmentSizeRatio = sz))
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Compact Floating Top Micro-Bar while moving/resizing ANY long-pressed comment, voice, attachment, or shape/markup!
                    val activeTransformTarget = remember(
                        annotationsMap,
                        transformingCommentPage,
                        transformingCommentId,
                        transformingVoicePage,
                        transformingVoiceId,
                        transformingAttachmentPage,
                        transformingAttachmentId,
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
                            transformingAttachmentPage != null && transformingAttachmentId != null ->
                                annotationsMap[transformingAttachmentPage]?.find { it.id == transformingAttachmentId }
                                    ?.let { transformingAttachmentPage!! to it }
                            transformingAnnotationPage != null && transformingAnnotationId != null ->
                                annotationsMap[transformingAnnotationPage]?.find { it.id == transformingAnnotationId }
                                    ?.let { transformingAnnotationPage!! to it }
                            else -> null
                        }
                    }

                    if (activeTransformTarget != null) {
                        val (targetPage, targetAnn) = activeTransformTarget
                        val itemAccent = Color(targetAnn.colorArgb.toInt()).copy(alpha = 1f)
                        when (targetAnn.type) {
                            AnnotationType.STICKY_NOTE, AnnotationType.AUDIO_NOTE, AnnotationType.ATTACHMENT -> {
                                val curRatio = when (targetAnn.type) {
                                    AnnotationType.STICKY_NOTE -> targetAnn.commentSizeRatio
                                    AnnotationType.AUDIO_NOTE -> targetAnn.audioSizeRatio
                                    else -> targetAnn.attachmentSizeRatio
                                }
                                val minR = if (targetAnn.type == AnnotationType.STICKY_NOTE) 0.022f else 0.028f
                                val maxR = if (targetAnn.type == AnnotationType.STICKY_NOTE) 0.18f else 0.28f
                                val pct = (((curRatio - minR) / (maxR - minR)) * 100f).roundToInt().coerceIn(0, 100)
                                val label = when (targetAnn.type) {
                                    AnnotationType.STICKY_NOTE -> "Note"
                                    AnnotationType.AUDIO_NOTE -> "Audio"
                                    else -> AttachmentKind.fromName(targetAnn.attachmentKind).labelEn
                                }
                                val badgeIcon = when (targetAnn.type) {
                                    AnnotationType.STICKY_NOTE -> CommentIconStyle.fromName(targetAnn.commentIcon).toVector()
                                    AnnotationType.AUDIO_NOTE -> Icons.Filled.Mic
                                    else -> AttachmentKind.fromName(targetAnn.attachmentKind).toVector()
                                }
                                BadgeTransformBar(
                                    label = label,
                                    percentText = "$pct%",
                                    accentColor = itemAccent,
                                    itemIcon = badgeIcon,
                                    onScaleDown = {
                                        val next = (curRatio - 0.012f).coerceIn(minR, maxR)
                                        val updated = when (targetAnn.type) {
                                            AnnotationType.STICKY_NOTE -> targetAnn.copy(commentSizeRatio = next)
                                            AnnotationType.AUDIO_NOTE -> targetAnn.copy(audioSizeRatio = next)
                                            else -> targetAnn.copy(attachmentSizeRatio = next)
                                        }
                                        updateAnnotationSilent(targetPage, updated)
                                    },
                                    onScaleUp = {
                                        val next = (curRatio + 0.012f).coerceIn(minR, maxR)
                                        val updated = when (targetAnn.type) {
                                            AnnotationType.STICKY_NOTE -> targetAnn.copy(commentSizeRatio = next)
                                            AnnotationType.AUDIO_NOTE -> targetAnn.copy(audioSizeRatio = next)
                                            else -> targetAnn.copy(attachmentSizeRatio = next)
                                        }
                                        updateAnnotationSilent(targetPage, updated)
                                    },
                                    onEdit = {
                                        when (targetAnn.type) {
                                            AnnotationType.STICKY_NOTE -> editingNote = targetPage to targetAnn
                                            AnnotationType.AUDIO_NOTE -> editingVoiceNote = targetPage to targetAnn
                                            else -> editingAttachment = targetPage to targetAnn
                                        }
                                        clearTransformSelection()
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
                            else -> {
                                val annLabel = when (targetAnn.type) {
                                    AnnotationType.RECTANGLE -> "Box"
                                    AnnotationType.CIRCLE -> "Oval"
                                    AnnotationType.REDACTION -> "Redact"
                                    AnnotationType.TEXT_BOX -> "Text"
                                    AnnotationType.STAMP -> "Stamp"
                                    AnnotationType.SIGNATURE -> "Sign"
                                    AnnotationType.ARROW -> "Arrow"
                                    AnnotationType.LINE -> "Line"
                                    AnnotationType.INK -> "Pen"
                                    AnnotationType.HIGHLIGHT -> "Highlight"
                                    AnnotationType.UNDERLINE -> "Underline"
                                    AnnotationType.STRIKETHROUGH -> "Strike"
                                    else -> "Shape"
                                }
                                val annIcon = when (targetAnn.type) {
                                    AnnotationType.RECTANGLE -> Icons.Filled.CropSquare
                                    AnnotationType.CIRCLE -> Icons.Filled.Circle
                                    AnnotationType.REDACTION -> Icons.Filled.HideSource
                                    AnnotationType.TEXT_BOX -> Icons.Filled.TextFields
                                    AnnotationType.STAMP -> Icons.Filled.Verified
                                    AnnotationType.SIGNATURE -> Icons.Filled.Draw
                                    AnnotationType.ARROW -> Icons.Filled.NorthEast
                                    AnnotationType.INK -> Icons.Filled.Edit
                                    AnnotationType.HIGHLIGHT -> Icons.Filled.Highlight
                                    AnnotationType.UNDERLINE -> Icons.Filled.FormatUnderlined
                                    AnnotationType.STRIKETHROUGH -> Icons.Filled.StrikethroughS
                                    else -> Icons.Filled.Edit
                                }
                                val isFreeform = isFreeformResizableShape(targetAnn.type)
                                val editAction: (() -> Unit)? = when (targetAnn.type) {
                                    AnnotationType.TEXT_BOX -> {
                                        {
                                            editingTextAnn = targetPage to targetAnn
                                            clearTransformSelection()
                                        }
                                    }
                                    AnnotationType.RECTANGLE,
                                    AnnotationType.CIRCLE,
                                    AnnotationType.REDACTION,
                                    AnnotationType.INK,
                                    AnnotationType.HIGHLIGHT,
                                    AnnotationType.UNDERLINE,
                                    AnnotationType.STRIKETHROUGH,
                                    AnnotationType.ARROW,
                                    AnnotationType.LINE -> {
                                        {
                                            editingShapeAnn = targetPage to targetAnn
                                            clearTransformSelection()
                                        }
                                    }
                                    else -> null
                                }
                                BadgeTransformBar(
                                    label = annLabel,
                                    percentText = null,
                                    shapeHint = if (isFreeform) "Drag edges" else "Move / Size",
                                    accentColor = itemAccent,
                                    itemIcon = annIcon,
                                    onScaleDown = {
                                        val next = transformAnnotationByGesture(targetAnn, 0f, 0f, 0.88f)
                                        updateAnnotationSilent(targetPage, next)
                                    },
                                    onScaleUp = {
                                        val next = transformAnnotationByGesture(targetAnn, 0f, 0f, 1.12f)
                                        updateAnnotationSilent(targetPage, next)
                                    },
                                    onEdit = editAction,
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
                        val activeOpacity = when (activeTool) {
                            EditorTool.HIGHLIGHT -> highlightOpacity
                            EditorTool.REDACT -> redactOpacity
                            else -> selectedOpacity
                        }
                        val activeColorForStrip = if (activeTool == EditorTool.REDACT) redactColor else selectedColor
                        ToolOptionsStrip(
                            activeTool = activeTool,
                            selectedColor = activeColorForStrip,
                            selectedOpacity = activeOpacity,
                            strokeRatio = strokeRatio,
                            shapeFilled = shapeFilled,
                            shapeFillOpacity = shapeFillOpacity,
                            shapeCornerRadius = shapeCornerRadius,
                            selectedArrowStyle = selectedArrowStyle,
                            selectedHighlightStyle = selectedHighlightStyle,
                            selectedAttachmentKind = selectedAttachmentKind,
                            stamps = stamps,
                            selectedStamp = selectedStamp,
                            stampColor = stampColor,
                            stampOpacity = stampOpacity,
                            signatures = signatures,
                            selectedSignature = selectedSignature,
                            onSelectColor = { c ->
                                if (activeTool == EditorTool.REDACT) redactColor = c
                                else selectedColor = c
                            },
                            onOpacityChange = { alpha ->
                                when (activeTool) {
                                    EditorTool.HIGHLIGHT -> highlightOpacity = alpha
                                    EditorTool.REDACT -> redactOpacity = alpha
                                    else -> selectedOpacity = alpha
                                }
                            },
                            onStrokeChange = { strokeRatio = it },
                            onToggleShapeFilled = { shapeFilled = !shapeFilled },
                            onShapeFillOpacityChange = { shapeFillOpacity = it },
                            onShapeCornerRadiusChange = { shapeCornerRadius = it },
                            onSelectArrowStyle = { selectedArrowStyle = it },
                            onSelectHighlightStyle = { selectedHighlightStyle = it },
                            onSelectAttachmentKind = { selectedAttachmentKind = it },
                            onSelectStamp = { item ->
                                selectedStamp = item
                                stampColor = Color(item.colorArgb.toInt())
                                stampOpacity = item.opacity.coerceIn(0.1f, 1f)
                            },
                            onStampColorChange = { stampColor = it },
                            onStampOpacityChange = { stampOpacity = it },
                            onAddStampClick = { showAddStampDialog = true },
                            onDeleteStamp = { stampId ->
                                onDeleteStamp(stampId)
                                if (selectedStamp.id == stampId) {
                                    val fallback = stamps.firstOrNull { it.id != stampId } ?: DefaultCustomStamps.first()
                                    selectedStamp = fallback
                                    stampColor = Color(fallback.colorArgb.toInt())
                                    stampOpacity = fallback.opacity.coerceIn(0.1f, 1f)
                                }
                            },
                            onSelectSignature = { selectedSignature = it },
                            onNewSignature = { showSigPad = true }
                        )
                    }

                    // Audio duration scrubber at user-configured position (Left / Right / Top / Bottom / Center / Off)
                    val audioBarModifier = when (audioBarPosition) {
                        AudioBarPosition.LEFT -> Modifier
                            .align(Alignment.CenterStart)
                            .padding(top = 64.dp, bottom = if (showToolOptionsOverlay) 112.dp else 44.dp)
                        AudioBarPosition.RIGHT -> Modifier
                            .align(Alignment.CenterEnd)
                            .padding(top = 64.dp, bottom = if (showToolOptionsOverlay) 112.dp else 44.dp)
                        AudioBarPosition.TOP -> Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 24.dp, vertical = 6.dp)
                        AudioBarPosition.BOTTOM -> Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = 24.dp, end = 24.dp, bottom = if (showToolOptionsOverlay) 104.dp else 10.dp)
                        AudioBarPosition.CENTER -> Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 28.dp)
                        AudioBarPosition.OFF -> Modifier
                    }
                    AudioDurationBar(
                        voicePlayer = voicePlayer,
                        position = audioBarPosition,
                        modifier = audioBarModifier
                    )
                }
            }
        }
    }

    // Compact Stylish Colorful Text Dialog (Border, Fill, Font Size, Color, Opacity & Custom Font)
    showTextDialogAt?.let { (pageIdx, pt) ->
        CompactAddTextDialog(
            initialStyle = lastTextStyle.copy(
                color = selectedColor,
                opacity = selectedOpacity,
                fontPath = defaultTextFontPath
            ),
            availableFonts = customFonts,
            onDismiss = { showTextDialogAt = null },
            onPlace = { textValue, style ->
                selectedColor = style.color
                selectedOpacity = style.opacity
                lastTextStyle = style
                onSelectDefaultTextFontPath(style.fontPath)
                commitAnnotation(
                    pageIdx,
                    PdfAnnotation(
                        id = UUID.randomUUID().toString(),
                        type = AnnotationType.TEXT_BOX,
                        colorArgb = style.color.toArgbLong(),
                        strokeWidth = style.borderWidthRatio,
                        alpha = style.opacity,
                        x1 = pt.x, y1 = pt.y,
                        text = textValue,
                        fontSizeRatio = style.fontSizeRatio,
                        fontPath = style.fontPath,
                        isFilled = style.fillEnabled,
                        fillOpacity = style.fillOpacity,
                        textBorderEnabled = style.borderEnabled,
                        textBorderColorArgb = style.borderColor.toArgbLong(),
                        textFillColorArgb = style.fillColor.toArgbLong()
                    )
                )
                showTextDialogAt = null
            }
        )
    }

    // Add Stylish Comment Dialog (uses persistent default icon, color, size, shape & font)
    showNoteDialogAt?.let { (pageIdx, pt) ->
        AddCommentDialog(
            pageNumber = pageIdx + 1,
            defaultIcon = defaultCommentIcon,
            defaultColorArgb = defaultCommentColorArgb,
            defaultSizeRatio = defaultCommentSizeRatio,
            defaultShowCircle = defaultCommentShowCircle,
            availableFonts = customFonts,
            defaultFontPath = defaultCommentFontPath,
            onSelectDefaultIcon = onSelectDefaultCommentIcon,
            onSelectDefaultColor = onSelectDefaultCommentColor,
            onSelectDefaultSize = onSelectDefaultCommentSize,
            onSelectDefaultShowCircle = onSelectDefaultCommentShowCircle,
            onSelectDefaultFontPath = onSelectDefaultCommentFontPath,
            onDismiss = { showNoteDialogAt = null },
            onSave = { commentText, chosenIcon, chosenColor, chosenSize, chosenShowCircle, chosenFontPath, noteImgPath ->
                val newNote = PdfAnnotation(
                    id = UUID.randomUUID().toString(),
                    type = AnnotationType.STICKY_NOTE,
                    colorArgb = chosenColor,
                    x1 = pt.x,
                    y1 = pt.y,
                    text = commentText,
                    noteImagePath = noteImgPath,
                    commentIcon = chosenIcon.name,
                    commentSizeRatio = chosenSize,
                    showCircleBackground = chosenShowCircle,
                    fontPath = chosenFontPath,
                    timestamp = System.currentTimeMillis()
                )
                commitAnnotation(pageIdx, newNote)
                showNoteDialogAt = null
            }
        )
    }

    // Pure Note Viewer styled with active Note Box Style (tap outside to close; Edit & Delete live in the long-press / Tal overlay)
    viewingNote?.let { (_, note) ->
        CommentViewerDialog(
            note = note,
            noteBoxStyle = activeNoteBoxStyle,
            onDismiss = { viewingNote = null }
        )
    }

    // Edit Note Dialog (opened from the long-press / Tal overlay)
    editingNote?.let { (pageIdx, note) ->
        AddCommentDialog(
            pageNumber = pageIdx + 1,
            defaultIcon = CommentIconStyle.fromName(note.commentIcon),
            defaultColorArgb = note.colorArgb,
            defaultSizeRatio = note.commentSizeRatio.coerceIn(0.022f, 0.18f),
            defaultShowCircle = note.showCircleBackground,
            defaultFontPath = note.fontPath,
            availableFonts = customFonts,
            initialText = note.text,
            initialNoteImagePath = note.noteImagePath,
            confirmLabel = "Save",
            onSelectDefaultIcon = onSelectDefaultCommentIcon,
            onSelectDefaultColor = onSelectDefaultCommentColor,
            onSelectDefaultSize = onSelectDefaultCommentSize,
            onSelectDefaultShowCircle = onSelectDefaultCommentShowCircle,
            onSelectDefaultFontPath = onSelectDefaultCommentFontPath,
            onDismiss = { editingNote = null },
            onSave = { updatedText, icon, colorArgb, sizeRatio, showCircle, fontPath, updatedImgPath ->
                updateAnnotation(
                    pageIdx,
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
                editingNote = null
            }
        )
    }

    // Edit Text Box Dialog (opened from the long-press / Tal overlay)
    editingTextAnn?.let { (pageIdx, textAnn) ->
        CompactAddTextDialog(
            initialStyle = TextBoxStyle(
                color = Color(textAnn.colorArgb.toInt()),
                opacity = textAnn.alpha,
                fontPath = textAnn.fontPath,
                fontSizeRatio = textAnn.fontSizeRatio,
                borderEnabled = textAnn.textBorderEnabled,
                borderColor = Color(textAnn.textBorderColorArgb.toInt()),
                borderWidthRatio = textAnn.strokeWidth,
                fillEnabled = textAnn.isFilled,
                fillColor = Color(textAnn.textFillColorArgb.toInt()),
                fillOpacity = textAnn.fillOpacity
            ),
            availableFonts = customFonts,
            initialText = textAnn.text,
            confirmLabel = "Save",
            onDismiss = { editingTextAnn = null },
            onPlace = { updatedText, style ->
                updateAnnotation(
                    pageIdx,
                    textAnn.copy(
                        text = updatedText,
                        colorArgb = style.color.toArgbLong(),
                        strokeWidth = style.borderWidthRatio,
                        alpha = style.opacity,
                        fontSizeRatio = style.fontSizeRatio,
                        fontPath = style.fontPath,
                        isFilled = style.fillEnabled,
                        fillOpacity = style.fillOpacity,
                        textBorderEnabled = style.borderEnabled,
                        textBorderColorArgb = style.borderColor.toArgbLong(),
                        textFillColorArgb = style.fillColor.toArgbLong()
                    )
                )
                editingTextAnn = null
            }
        )
    }

    // Edit Shape / Ink / Highlight / Underline / Strike / Arrow / Line Dialog with live preview
    editingShapeAnn?.let { (pageIdx, shapeAnn) ->
        val isRect = shapeAnn.type == AnnotationType.RECTANGLE
        val isOval = shapeAnn.type == AnnotationType.CIRCLE
        val supportsFill = isRect || isOval
        val parsedArrowStyle = runCatching { ArrowStyle.valueOf(shapeAnn.arrowStyle) }.getOrDefault(ArrowStyle.STRAIGHT)
        EditShapeDialog(
            title = when (shapeAnn.type) {
                AnnotationType.RECTANGLE -> "Edit Box"
                AnnotationType.CIRCLE -> "Edit Oval"
                AnnotationType.REDACTION -> "Edit Redaction"
                AnnotationType.INK -> "Edit Pen Stroke"
                AnnotationType.HIGHLIGHT -> "Edit Highlight"
                AnnotationType.UNDERLINE -> "Edit Underline"
                AnnotationType.STRIKETHROUGH -> "Edit Strikethrough"
                AnnotationType.ARROW -> "Edit Arrow"
                AnnotationType.LINE -> "Edit Line"
                else -> "Edit Shape"
            },
            initialColor = Color(shapeAnn.colorArgb.toInt()),
            initialOpacity = shapeAnn.alpha,
            initialStrokeRatio = shapeAnn.strokeWidth,
            initialFilled = shapeAnn.isFilled,
            initialFillOpacity = shapeAnn.fillOpacity,
            initialCornerRadius = shapeAnn.cornerRadiusRatio,
            supportsFill = supportsFill,
            supportsCornerRadius = isRect,
            previewType = shapeAnn.type,
            previewArrowStyle = parsedArrowStyle,
            onDismiss = { editingShapeAnn = null },
            onSave = { col, alpha, stroke, filled, fillAlpha, radius ->
                updateAnnotation(
                    pageIdx,
                    shapeAnn.copy(
                        colorArgb = col.toArgbLong(),
                        alpha = alpha,
                        strokeWidth = stroke,
                        isFilled = if (supportsFill) filled else false,
                        fillOpacity = fillAlpha,
                        cornerRadiusRatio = if (isRect) radius else 0f
                    )
                )
                editingShapeAnn = null
            }
        )
    }

    // Fast Non-Destructive Save Dialog (all edits stay editable, movable, and erasable!)
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save PDF") },
            text = {
                Text(
                    "Save your edits quickly without flattening or losing quality. You can edit, move, or erase any item anytime."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSaveDialog = false
                        onSaveAndEmbed(snapshotMap(annotationsMap), bookmarks)
                        hasUnsavedFlattens = false
                    },
                    modifier = Modifier.testTag("confirm_save_button")
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Permanent Flatten Save Confirmation Dialog (accessed from 3-dot menu below Go to Page)
    if (showFlattenConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showFlattenConfirmDialog = false },
            title = { Text("Flatten Save PDF?") },
            text = {
                Text(
                    if (hasRedactions) {
                        "Are you sure? This will permanently burn all edits, signatures, stamps, and redaction boxes into the PDF pages so they cannot be edited, moved, or erased later. Original page quality is preserved. Comment, voice & attachment icons stay interactive inside TalGol PDF."
                    } else {
                        "Are you sure? This will permanently burn all edits, annotations, stamps, and signatures into the PDF pages so they cannot be edited, moved, or erased later. Original page quality is preserved. Comment, voice & attachment icons stay interactive inside TalGol PDF."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFlattenConfirmDialog = false
                        onFlattenSave(snapshotMap(annotationsMap), false)
                    },
                    modifier = Modifier.testTag("confirm_flatten_save")
                ) { Text("Flatten Save") }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            showFlattenConfirmDialog = false
                            onFlattenSave(snapshotMap(annotationsMap), true)
                        },
                        modifier = Modifier.testTag("confirm_flatten_save_copy")
                    ) { Text("Save Copy") }
                    TextButton(onClick = { showFlattenConfirmDialog = false }) { Text("Cancel") }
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
            initialColorArgb = defaultVoiceColorArgb,
            initialSizeRatio = defaultVoiceSizeRatio,
            initialShowCircle = defaultVoiceShowCircle,
            onDismiss = { addVoiceDialogAt = null },
            onSave = { audio, colorArgb, sizeRatio, showCircle, label ->
                onSelectDefaultVoiceColor(colorArgb)
                onSelectDefaultVoiceSize(sizeRatio)
                onSelectDefaultVoiceShowCircle(showCircle)
                val newNote = PdfAnnotation(
                    id = UUID.randomUUID().toString(),
                    type = AnnotationType.AUDIO_NOTE,
                    colorArgb = colorArgb,
                    x1 = pt.x,
                    y1 = pt.y,
                    text = label,
                    audioPath = audio.filePath,
                    audioDurationMs = audio.durationMs,
                    audioSizeRatio = sizeRatio,
                    showCircleBackground = showCircle
                )
                commitAnnotation(pageIdx, newNote)
                addVoiceDialogAt = null
            }
        )
    }

    if (showAddStampDialog) {
        AddStampDialog(
            initialColor = stampColor,
            initialOpacity = stampOpacity,
            onDismiss = { showAddStampDialog = false },
            onSave = { newStamp ->
                onAddStamp(newStamp)
                selectedStamp = newStamp
                stampColor = Color(newStamp.colorArgb.toInt())
                stampOpacity = newStamp.opacity.coerceIn(0.1f, 1f)
                showAddStampDialog = false
            }
        )
    }

    editingVoiceNote?.let { (pageIdx, note) ->
        EditVoiceNoteDialog(
            note = note,
            onDismiss = { editingVoiceNote = null },
            onSave = { updated ->
                updateAnnotation(pageIdx, updated)
                editingVoiceNote = null
            }
        )
    }

    editingAttachment?.let { (pageIdx, att) ->
        EditAttachmentDialog(
            attachment = att,
            onDismiss = { editingAttachment = null },
            onSave = { updated ->
                updateAnnotation(pageIdx, updated)
                editingAttachment = null
            }
        )
    }

    if (showFontManager) {
        FontManagerDialog(
            fonts = customFonts,
            selectedTextFontPath = defaultTextFontPath,
            selectedCommentFontPath = defaultCommentFontPath,
            onFontsChanged = { customFonts = it },
            onSelectTextFont = onSelectDefaultTextFontPath,
            onSelectCommentFont = onSelectDefaultCommentFontPath,
            onDismiss = { showFontManager = false }
        )
    }

    addAttachmentDialogAt?.let { (pageIdx, pt) ->
        AddAttachmentDialog(
            initialKind = selectedAttachmentKind,
            onDismiss = { addAttachmentDialogAt = null },
            onPlace = { kind, uriOrPath, mimeType, colorArgb, sizeRatio, showCircle ->
                selectedAttachmentKind = kind
                val newAtt = PdfAnnotation(
                    id = UUID.randomUUID().toString(),
                    type = AnnotationType.ATTACHMENT,
                    colorArgb = colorArgb,
                    x1 = pt.x,
                    y1 = pt.y,
                    attachmentKind = kind.name,
                    attachmentUriOrPath = uriOrPath,
                    attachmentMimeType = mimeType,
                    attachmentSizeRatio = sizeRatio,
                    showCircleBackground = showCircle,
                    timestamp = System.currentTimeMillis()
                )
                commitAnnotation(pageIdx, newAtt)
                addAttachmentDialogAt = null
            }
        )
    }

    if (showGoToPageDialog) {
        GoToPageDialog(
            currentPageOneBased = currentPage + 1,
            pageCount = doc.pageCount,
            onDismiss = { showGoToPageDialog = false },
            onGoToPage = { targetIdx ->
                showGoToPageDialog = false
                scope.launch {
                    val clamped = targetIdx.coerceIn(0, (doc.pageCount - 1).coerceAtLeast(0))
                    listState.scrollToItem(clamped)
                    onSaveLastReadPage(clamped)
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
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
    selectedHighlightStyle: HighlightStyle,
    selectedAttachmentKind: AttachmentKind,
    stamps: List<CustomStampItem>,
    selectedStamp: CustomStampItem,
    stampColor: Color,
    stampOpacity: Float,
    signatures: List<SavedSignatureEntity>,
    selectedSignature: SavedSignatureEntity?,
    onSelectColor: (Color) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onStrokeChange: (Float) -> Unit,
    onToggleShapeFilled: () -> Unit,
    onShapeFillOpacityChange: (Float) -> Unit,
    onShapeCornerRadiusChange: (Float) -> Unit,
    onSelectArrowStyle: (ArrowStyle) -> Unit,
    onSelectHighlightStyle: (HighlightStyle) -> Unit,
    onSelectAttachmentKind: (AttachmentKind) -> Unit,
    onSelectStamp: (CustomStampItem) -> Unit,
    onStampColorChange: (Color) -> Unit,
    onStampOpacityChange: (Float) -> Unit,
    onAddStampClick: () -> Unit,
    onDeleteStamp: (String) -> Unit,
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
            EditorTool.ATTACHMENT -> {
                AttachmentKindPickerRow(
                    selectedKind = selectedAttachmentKind,
                    onSelectKind = onSelectAttachmentKind,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            EditorTool.STAMP -> {
                var deleteTargetId by remember { mutableStateOf<String?>(null) }
                val haptic = LocalHapticFeedback.current
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Row 1: Color swatches + Color Picker Circle + Opacity slider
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
                            EditorSwatches.forEach { swatch ->
                                val isSel = swatch == stampColor
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { onStampColorChange(swatch) }
                                )
                            }
                            ColorPickerCircleButton(
                                currentColor = stampColor,
                                isCustomSelected = EditorSwatches.none { it.copy(alpha = 1f) == stampColor.copy(alpha = 1f) },
                                diameter = 24.dp,
                                enforceMinTouchTarget = true,
                                testTag = "stamp_color_picker_circle",
                                onColorPicked = onStampColorChange
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${(stampOpacity * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = stampColor.copy(alpha = 1f)
                            )
                            SlimSlider(
                                value = stampOpacity,
                                onValueChange = onStampOpacityChange,
                                valueRange = 0.1f..1f,
                                activeColor = stampColor.copy(alpha = 1f),
                                modifier = Modifier
                                    .width(78.dp)
                                    .testTag("stamp_opacity_slider")
                            )
                        }
                    }

                    // Row 2: Stamp Chips (long-press reveals × delete) + "+" button after last stamp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        stamps.forEach { stamp ->
                            val isSel = stamp.id == selectedStamp.id
                            val showDelete = deleteTargetId == stamp.id
                            val chipAccent = if (isSel) stampColor.copy(alpha = 1f) else Color(stamp.colorArgb.toInt())
                            Box(contentAlignment = Alignment.TopEnd) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) chipAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(
                                        width = if (isSel) 1.5.dp else 1.dp,
                                        color = if (isSel) chipAccent else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .padding(top = 4.dp, end = 4.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .combinedClickable(
                                            onClick = {
                                                if (showDelete) {
                                                    deleteTargetId = null
                                                } else {
                                                    onSelectStamp(stamp)
                                                }
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                deleteTargetId = if (showDelete) null else stamp.id
                                            }
                                        )
                                        .testTag("stamp_chip_${stamp.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (stamp.isImage && stamp.imagePath.isNotBlank()) {
                                            StampChipThumbnail(
                                                imagePath = stamp.imagePath,
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )
                                        }
                                        Text(
                                            text = if (stamp.isImage) stamp.label else stamp.text.ifBlank { stamp.label },
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSel) chipAccent else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (showDelete) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(CrimsonError)
                                            .border(1.5.dp, Color.White, CircleShape)
                                            .clickable {
                                                onDeleteStamp(stamp.id)
                                                deleteTargetId = null
                                            }
                                            .testTag("stamp_delete_${stamp.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Delete stamp",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // "+" button after last stamp to add custom Text or Image stamp
                        Surface(
                            onClick = {
                                deleteTargetId = null
                                onAddStampClick()
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .testTag("add_custom_stamp_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Add custom stamp",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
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
                            ColorPickerCircleButton(
                                currentColor = selectedColor,
                                isCustomSelected = EditorSwatches.none { it.copy(alpha = 1f) == selectedColor.copy(alpha = 1f) },
                                diameter = 28.dp,
                                enforceMinTouchTarget = true,
                                testTag = "shape_color_picker_circle",
                                onColorPicked = onSelectColor
                            )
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
                            SlimSlider(
                                value = strokeRatio,
                                onValueChange = onStrokeChange,
                                valueRange = 0.0005f..0.024f,
                                activeColor = selectedColor,
                                modifier = Modifier
                                    .width(84.dp)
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
                            SlimSlider(
                                value = selectedOpacity,
                                onValueChange = onOpacityChange,
                                valueRange = 0.1f..1f,
                                activeColor = selectedColor,
                                modifier = Modifier
                                    .width(80.dp)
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
                                SlimSlider(
                                    value = shapeFillOpacity,
                                    onValueChange = onShapeFillOpacityChange,
                                    valueRange = 0.05f..1f,
                                    activeColor = selectedColor,
                                    modifier = Modifier
                                        .width(82.dp)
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
                                SlimSlider(
                                    value = shapeCornerRadius,
                                    onValueChange = onShapeCornerRadiusChange,
                                    valueRange = 0f..0.45f,
                                    activeColor = selectedColor,
                                    modifier = Modifier
                                        .width(82.dp)
                                        .testTag("shape_corner_slider")
                                )
                            }
                        }
                    }
                }
            }
            EditorTool.REDACT -> {
                val redactPresets = remember {
                    listOf(Color.Black, Color.White) + EditorSwatches.filter { it != Color.Black }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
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
                            redactPresets.forEach { swatch ->
                                val isSel = swatch.copy(alpha = 1f) == selectedColor.copy(alpha = 1f)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant,
                                            shape = CircleShape
                                        )
                                        .clickable { onSelectColor(swatch) }
                                )
                            }
                            ColorPickerCircleButton(
                                currentColor = selectedColor,
                                isCustomSelected = redactPresets.none { it.copy(alpha = 1f) == selectedColor.copy(alpha = 1f) },
                                diameter = 28.dp,
                                enforceMinTouchTarget = true,
                                testTag = "redact_color_picker_circle",
                                onColorPicked = onSelectColor
                            )
                        }
                        // Live redaction swatch preview box
                        Box(
                            modifier = Modifier
                                .size(width = 34.dp, height = 22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(4.dp))
                                .background(selectedColor.copy(alpha = selectedOpacity))
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Opacity ${(selectedOpacity * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SlimSlider(
                            value = selectedOpacity,
                            onValueChange = onOpacityChange,
                            valueRange = 0.1f..1f,
                            activeColor = selectedColor.copy(alpha = 1f).let {
                                if (it == Color.White) MaterialTheme.colorScheme.primary else it
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("redact_opacity_slider")
                        )
                    }
                }
            }
            EditorTool.ERASER -> {
                Text(
                    text = "Tap any markup item to remove it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
            else -> {
                val showThickness = activeTool != EditorTool.TEXT_BOX
                val showArrowPicker = activeTool == EditorTool.SHAPE_ARROW
                val showHighlightPicker = activeTool == EditorTool.HIGHLIGHT
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (showArrowPicker) {
                        ArrowStylePickerRow(
                            selectedStyle = selectedArrowStyle,
                            accentColor = selectedColor.copy(alpha = 1f),
                            onSelectStyle = onSelectArrowStyle
                        )
                    }
                    if (showHighlightPicker) {
                        HighlightStylePickerRow(
                            selectedStyle = selectedHighlightStyle,
                            accentColor = selectedColor.copy(alpha = 1f),
                            onSelectStyle = onSelectHighlightStyle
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
                            ColorPickerCircleButton(
                                currentColor = selectedColor,
                                isCustomSelected = EditorSwatches.none { it.copy(alpha = 1f) == selectedColor.copy(alpha = 1f) },
                                diameter = 28.dp,
                                enforceMinTouchTarget = true,
                                testTag = "tool_color_picker_circle",
                                onColorPicked = onSelectColor
                            )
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
                                SlimSlider(
                                    value = strokeRatio,
                                    onValueChange = onStrokeChange,
                                    valueRange = 0.0005f..0.024f,
                                    activeColor = selectedColor,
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
                            SlimSlider(
                                value = selectedOpacity,
                                onValueChange = onOpacityChange,
                                valueRange = 0.1f..1f,
                                activeColor = selectedColor,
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
    EditorTool.TAL -> Icons.Filled.PanTool // Dock renders custom R.drawable.ic_tal_leaf palm leaf vector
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
    EditorTool.ATTACHMENT -> Icons.Filled.AttachFile
    EditorTool.REDACT -> Icons.Filled.HideSource
    EditorTool.ERASER -> Icons.Filled.AutoFixOff
}

@Composable
private fun StampChipThumbnail(
    imagePath: String,
    modifier: Modifier = Modifier
) {
    var bmp by remember(imagePath) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(imagePath) {
        bmp = withContext(Dispatchers.IO) {
            runCatching {
                val f = File(imagePath)
                if (!f.exists()) return@runCatching null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(f.absolutePath, bounds)
                var sample = 1
                while (max(bounds.outWidth / sample, bounds.outHeight / sample) > 128) sample *= 2
                BitmapFactory.decodeFile(f.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
                    ?.asImageBitmap()
            }.getOrNull()
        }
    }
    val ready = bmp
    if (ready != null) {
        Image(
            bitmap = ready,
            contentDescription = "Stamp thumbnail",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

