package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.AiAssistantViewModel
import com.example.ai.configureAppCheck
import com.example.data.local.PdfDocumentEntity
import com.example.model.AppLanguage
import com.example.model.DefaultNoteBoxStyles
import com.example.model.EditorTool
import com.example.model.ThemeMode
import com.example.model.localized
import com.example.pdf.PdfShareAndPrint
import com.example.ui.components.CompressDialog
import com.example.ui.components.CreatePdfDialog
import com.example.ui.components.DocumentPickerDialog
import com.example.ui.components.MergeDialog
import com.example.ui.components.PinDialog
import com.example.ui.components.SplitDialog
import com.example.ui.components.WatermarkDialog
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.OrganizePagesScreen
import com.example.ui.screens.PdfEditorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolAction
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.FolioPDFTheme
import com.example.viewmodel.FolioViewModel
import java.io.File

class MainActivity : ComponentActivity() {
    private var pendingIncomingPdfUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        pendingIncomingPdfUri = extractPdfUriFromIntent(intent)

        setContent {
            FolioAppRoot(
                incomingPdfUri = pendingIncomingPdfUri,
                onConsumeIncomingPdf = { pendingIncomingPdfUri = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractPdfUriFromIntent(intent)?.let { pendingIncomingPdfUri = it }
    }

    @Suppress("DEPRECATION")
    private fun extractPdfUriFromIntent(intent: Intent?): Uri? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_VIEW -> intent.data ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
            Intent.ACTION_SEND -> {
                val extraUri = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                extraUri ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
            }
            else -> null
        }
    }
}

private enum class HomeTab(
    val labelEn: String,
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    FILES("Files", "ফাইল", Icons.Filled.Folder, Icons.Outlined.Folder),
    TOOLS("Tools", "টুলস", Icons.Filled.Build, Icons.Outlined.Build),
    AI("AI Studio", "AI স্টুডিও", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    SETTINGS("Settings", "সেটিংস", Icons.Filled.Settings, Icons.Outlined.Settings)
}

private sealed interface AppScreen {
    data object Home : AppScreen
    data class Editor(val docId: String, val initialTool: EditorTool = EditorTool.VIEW) : AppScreen
    data class Organize(val docId: String) : AppScreen
    data class Settings(val returnToDocId: String? = null) : AppScreen
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FolioAppRoot(
    incomingPdfUri: Uri?,
    onConsumeIncomingPdf: () -> Unit = {}
) {
    val folioVm: FolioViewModel = viewModel()
    val aiVm: AiAssistantViewModel = viewModel()
    val context = LocalContext.current

    val documents by folioVm.documents.collectAsStateWithLifecycle()
    val signatures by folioVm.signatures.collectAsStateWithLifecycle()
    val prefs by folioVm.preferences.collectAsStateWithLifecycle()
    val searchQuery by folioVm.searchQuery.collectAsStateWithLifecycle()
    val filter by folioVm.filter.collectAsStateWithLifecycle()
    val isGridView by folioVm.isGridView.collectAsStateWithLifecycle()
    val isBusy by folioVm.isBusy.collectAsStateWithLifecycle()
    val storageBytes by folioVm.storageBytes.collectAsStateWithLifecycle()

    val aiState by aiVm.uiState.collectAsStateWithLifecycle()
    val chatMessages by aiVm.chatMessages.collectAsStateWithLifecycle()
    val isChatBusy by aiVm.isChatBusy.collectAsStateWithLifecycle()

    val darkTheme = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    var currentTab by remember { mutableStateOf(HomeTab.FILES) }
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    var aiTargetDocId by remember { mutableStateOf<String?>(null) }
    var aiTargetPage by remember { mutableIntStateOf(0) }

    // Modal Dialog State
    var showCreateDialog by remember { mutableStateOf(false) }
    var showMergeDialog by remember { mutableStateOf(false) }
    var pickDocForTool by remember { mutableStateOf<ToolAction?>(null) }
    var splitTargetDoc by remember { mutableStateOf<PdfDocumentEntity?>(null) }
    var compressTargetDoc by remember { mutableStateOf<PdfDocumentEntity?>(null) }
    var watermarkTargetDoc by remember { mutableStateOf<PdfDocumentEntity?>(null) }
    var pinUnlockTarget by remember { mutableStateOf<Pair<PdfDocumentEntity, () -> Unit>?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }
    var showSetupPinBeforeLock by remember { mutableStateOf<PdfDocumentEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        folioVm.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Handle external PDF open / share-to-app intent
    LaunchedEffect(incomingPdfUri) {
        if (incomingPdfUri != null) {
            onConsumeIncomingPdf()
            folioVm.importPdf(incomingPdfUri) { doc ->
                currentScreen = AppScreen.Editor(doc.id)
            }
        }
    }

    fun guardOpenDoc(doc: PdfDocumentEntity, onUnlocked: () -> Unit) {
        if (doc.isLocked && prefs.hasPin) {
            pinError = null
            pinUnlockTarget = doc to onUnlocked
        } else {
            onUnlocked()
        }
    }

    fun openEditor(doc: PdfDocumentEntity, tool: EditorTool = EditorTool.VIEW) {
        guardOpenDoc(doc) {
            folioVm.touchOpened(doc.id)
            currentScreen = AppScreen.Editor(doc.id, tool)
        }
    }

    fun requestLockToggle(doc: PdfDocumentEntity) {
        if (!doc.isLocked && !prefs.hasPin) {
            showSetupPinBeforeLock = doc
        } else if (doc.isLocked && prefs.hasPin) {
            pinError = null
            pinUnlockTarget = doc to { folioVm.toggleLock(doc) }
        } else {
            folioVm.toggleLock(doc)
        }
    }

    // Activity Result Launchers (Zero-permission SAF & Photo Picker + runtime Camera)
    val openPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            folioVm.importPdf(uri) { doc ->
                currentScreen = AppScreen.Editor(doc.id)
            }
        }
    }

    val pickImagesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            folioVm.createFromImages(uris, "Photo Bundle") { doc ->
                currentScreen = AppScreen.Editor(doc.id)
            }
        }
    }

    val scanCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            folioVm.createFromScan(bitmap, "Scan ${System.currentTimeMillis() % 10000}") { doc ->
                currentScreen = AppScreen.Editor(doc.id)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scanCameraLauncher.launch(null)
        } else {
            folioVm.emitMessage("Camera permission denied. Use Img → PDF to import photos instead.")
        }
    }

    fun launchCameraScan() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            scanCameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun dispatchToolAction(action: ToolAction) {
        when (action) {
            ToolAction.SCAN_DOC -> launchCameraScan()
            ToolAction.IMAGES_TO_PDF -> pickImagesLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
            ToolAction.CREATE_TEMPLATE -> showCreateDialog = true
            ToolAction.MERGE -> {
                if (documents.size < 2) {
                    folioVm.emitMessage("Add at least 2 PDFs to merge.")
                } else {
                    showMergeDialog = true
                }
            }
            ToolAction.OPEN_AI_STUDIO -> currentTab = HomeTab.AI
            ToolAction.PDF_TO_IMAGES,
            ToolAction.SPLIT,
            ToolAction.COMPRESS,
            ToolAction.ORGANIZE,
            ToolAction.WATERMARK,
            ToolAction.REDACT,
            ToolAction.SIGN,
            ToolAction.LOCK_PDF -> {
                if (documents.isEmpty()) {
                    folioVm.emitMessage("Open or create a PDF first.")
                } else {
                    pickDocForTool = action
                }
            }
        }
    }

    FolioPDFTheme(darkTheme = darkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(targetState = currentScreen, label = "app_screen") { screen ->
                when (screen) {
                    is AppScreen.Editor -> {
                        val doc = documents.firstOrNull { it.id == screen.docId }
                        if (doc == null) {
                            LaunchedEffect(Unit) { currentScreen = AppScreen.Home }
                        } else {
                            key(doc.id) {
                            PdfEditorScreen(
                                doc = doc,
                                initialTool = screen.initialTool,
                                defaultReadingTheme = prefs.defaultReadingTheme,
                                defaultCommentIcon = prefs.defaultCommentIcon,
                                defaultCommentColorArgb = prefs.defaultCommentColorArgb,
                                defaultCommentSizeRatio = prefs.defaultCommentSizeRatio,
                                defaultCommentShowCircle = prefs.defaultCommentShowCircle,
                                defaultVoiceColorArgb = prefs.defaultVoiceColorArgb,
                                defaultVoiceSizeRatio = prefs.defaultVoiceSizeRatio,
                                defaultVoiceShowCircle = prefs.defaultVoiceShowCircle,
                                audioBarPosition = prefs.audioBarPosition,
                                defaultTextFontPath = prefs.defaultTextFontPath,
                                defaultCommentFontPath = prefs.defaultCommentFontPath,
                                toolbarOrder = prefs.toolbarOrder,
                                signatures = signatures,
                                onSelectDefaultCommentIcon = folioVm::setDefaultCommentIcon,
                                onSelectDefaultCommentColor = folioVm::setDefaultCommentColor,
                                onSelectDefaultCommentSize = folioVm::setDefaultCommentSizeRatio,
                                onSelectDefaultCommentShowCircle = folioVm::setDefaultCommentShowCircle,
                                onSelectDefaultVoiceColor = folioVm::setDefaultVoiceColor,
                                onSelectDefaultVoiceSize = folioVm::setDefaultVoiceSizeRatio,
                                onSelectDefaultVoiceShowCircle = folioVm::setDefaultVoiceShowCircle,
                                onSelectDefaultTextFontPath = folioVm::setDefaultTextFontPath,
                                onSelectDefaultCommentFontPath = folioVm::setDefaultCommentFontPath,
                                onSaveToolbarOrder = folioVm::setToolbarOrder,
                                onBack = { currentScreen = AppScreen.Home },
                                onSaveDraftAnnotations = { folioVm.saveDraftAnnotations(doc.id, it) },
                                onSaveBookmarks = { folioVm.saveBookmarks(doc.id, it) },
                                onSaveAndEmbed = { anns, bms ->
                                    folioVm.saveAndEmbedDocument(doc.id, anns, bms)
                                },
                                onFlattenSave = { anns, copy ->
                                    folioVm.flattenEditorDocument(doc.id, anns, copy) { saved ->
                                        if (copy) currentScreen = AppScreen.Editor(saved.id)
                                    }
                                },
                                onOpenOrganize = { currentScreen = AppScreen.Organize(doc.id) },
                                onOpenWatermark = { watermarkTargetDoc = doc },
                                onOpenCompress = { compressTargetDoc = doc },
                                onOpenAi = { pageIdx ->
                                    aiTargetDocId = doc.id
                                    aiTargetPage = pageIdx
                                    currentTab = HomeTab.AI
                                    currentScreen = AppScreen.Home
                                },
                                onShare = { anns, bms ->
                                    folioVm.saveAndShareDocument(doc.id, anns, bms) { updated ->
                                        PdfShareAndPrint.shareFile(context, File(updated.filePath), chooserTitle = "Share ${updated.title}")
                                    }
                                },
                                onPrint = {
                                    PdfShareAndPrint.printPdf(context, File(doc.filePath), doc.title)
                                },
                                onSaveDrawnSignature = { l, s, c -> folioVm.saveDrawnSignature(l, s, c) },
                                onSaveTypedSignature = { l, t, c -> folioVm.saveTypedSignature(l, t, c) },
                                initialPage = prefs.lastReadPages[doc.id] ?: 0,
                                onSaveLastReadPage = { pageIdx -> folioVm.setLastReadPage(doc.id, pageIdx) },
                                stamps = prefs.stamps,
                                activeNoteBoxStyle = prefs.noteBoxStyles.firstOrNull { it.id == prefs.activeNoteBoxStyleId }
                                    ?: prefs.noteBoxStyles.firstOrNull()
                                    ?: DefaultNoteBoxStyles.first(),
                                onAddStamp = folioVm::addCustomStamp,
                                onDeleteStamp = folioVm::deleteCustomStamp,
                                onOpenSettings = { currentScreen = AppScreen.Settings(returnToDocId = doc.id) }
                            )
                            }
                        }
                    }

                    is AppScreen.Settings -> {
                        val navigateBackFromSettings = {
                            val targetId = screen.returnToDocId
                            currentScreen = if (targetId != null && documents.any { it.id == targetId }) {
                                AppScreen.Editor(targetId)
                            } else {
                                AppScreen.Home
                            }
                        }
                        BackHandler(onBack = navigateBackFromSettings)
                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                TopAppBar(
                                    title = {
                                        Text(localized(prefs.language, "Settings", "সেটিংস"))
                                    },
                                    navigationIcon = {
                                        IconButton(
                                            onClick = navigateBackFromSettings,
                                            modifier = Modifier.testTag("settings_back_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Back"
                                            )
                                        }
                                    }
                                )
                            }
                        ) { innerPadding ->
                            SettingsScreen(
                                preferences = prefs,
                                signatures = signatures,
                                storageBytes = storageBytes,
                                onSetThemeMode = folioVm::setThemeMode,
                                onSetLanguage = folioVm::setLanguage,
                                onSetReadingTheme = folioVm::setDefaultReadingTheme,
                                onSetCompression = folioVm::setDefaultCompression,
                                onSetCommentIcon = folioVm::setDefaultCommentIcon,
                                onSetCommentColor = folioVm::setDefaultCommentColor,
                                onSetCommentSize = folioVm::setDefaultCommentSizeRatio,
                                onSetCommentShowCircle = folioVm::setDefaultCommentShowCircle,
                                onSetVoiceColor = folioVm::setDefaultVoiceColor,
                                onSetVoiceSize = folioVm::setDefaultVoiceSizeRatio,
                                onSetVoiceShowCircle = folioVm::setDefaultVoiceShowCircle,
                                onSetAudioBarPosition = folioVm::setAudioBarPosition,
                                onSaveDrawnSignature = folioVm::saveDrawnSignature,
                                onSaveTypedSignature = folioVm::saveTypedSignature,
                                onDeleteSignature = folioVm::deleteSignature,
                                onSetPin = folioVm::setPin,
                                onClearPin = folioVm::clearPin,
                                onClearThumbCache = folioVm::clearThumbCache,
                                stamps = prefs.stamps,
                                noteBoxStyles = prefs.noteBoxStyles,
                                activeNoteBoxStyleId = prefs.activeNoteBoxStyleId,
                                onAddStamp = folioVm::addCustomStamp,
                                onDeleteStamp = folioVm::deleteCustomStamp,
                                onSaveNoteBoxStyle = folioVm::saveNoteBoxStyle,
                                onDeleteNoteBoxStyle = folioVm::deleteNoteBoxStyle,
                                onSelectNoteBoxStyle = folioVm::setActiveNoteBoxStyle,
                                showHeaderTitle = false,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }

                    is AppScreen.Organize -> {
                        val doc = documents.firstOrNull { it.id == screen.docId }
                        if (doc == null) {
                            LaunchedEffect(Unit) { currentScreen = AppScreen.Home }
                        } else {
                            OrganizePagesScreen(
                                doc = doc,
                                onBack = { currentScreen = AppScreen.Editor(doc.id) },
                                onApply = { ops ->
                                    folioVm.applyOrganization(doc.id, ops) { updated ->
                                        currentScreen = AppScreen.Editor(updated.id)
                                    }
                                },
                                onExtractSelected = { indices, title ->
                                    folioVm.splitDocument(doc.id, indices, title) { created ->
                                        currentScreen = AppScreen.Editor(created.id)
                                    }
                                }
                            )
                        }
                    }

                    is AppScreen.Home -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useRail = maxWidth >= 600.dp
                            val lang = prefs.language

                            Scaffold(
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                bottomBar = {
                                    if (!useRail) {
                                        NavigationBar {
                                            HomeTab.entries.forEach { tab ->
                                                val sel = tab == currentTab
                                                val label = if (lang == AppLanguage.BENGALI) tab.labelBn else tab.labelEn
                                                NavigationBarItem(
                                                    selected = sel,
                                                    onClick = { currentTab = tab },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (sel) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = label
                                                        )
                                                    },
                                                    label = { Text(label, maxLines = 1) },
                                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    if (useRail) {
                                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                            Spacer(Modifier.height(12.dp))
                                            HomeTab.entries.forEach { tab ->
                                                val sel = tab == currentTab
                                                val label = if (lang == AppLanguage.BENGALI) tab.labelBn else tab.labelEn
                                                NavigationRailItem(
                                                    selected = sel,
                                                    onClick = { currentTab = tab },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (sel) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = label
                                                        )
                                                    },
                                                    label = { Text(label, maxLines = 1) }
                                                )
                                            }
                                        }
                                    }
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                        when (currentTab) {
                                            HomeTab.FILES -> FilesScreen(
                                                documents = documents,
                                                searchQuery = searchQuery,
                                                filter = filter,
                                                isGridView = isGridView,
                                                language = lang,
                                                onSearchChange = folioVm::setSearchQuery,
                                                onFilterChange = folioVm::setFilter,
                                                onToggleGrid = folioVm::toggleGridView,
                                                onImportPdf = { openPdfLauncher.launch(arrayOf("application/pdf")) },
                                                onScanDoc = ::launchCameraScan,
                                                onImagesToPdf = {
                                                    pickImagesLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                onCreateNew = { showCreateDialog = true },
                                                onOpenDoc = { openEditor(it) },
                                                onOrganizeDoc = { doc ->
                                                    guardOpenDoc(doc) { currentScreen = AppScreen.Organize(doc.id) }
                                                },
                                                onAiDoc = { doc ->
                                                    aiTargetDocId = doc.id
                                                    aiTargetPage = 0
                                                    currentTab = HomeTab.AI
                                                },
                                                onToggleFavorite = folioVm::toggleFavorite,
                                                onToggleLock = ::requestLockToggle,
                                                onRenameDoc = { doc, name -> folioVm.renameDocument(doc.id, name) },
                                                onDuplicateDoc = { folioVm.duplicateDocument(it.id) },
                                                onShareDoc = { doc ->
                                                    folioVm.prepareAndShareDocument(doc.id) { updated ->
                                                        PdfShareAndPrint.shareFile(context, File(updated.filePath), chooserTitle = "Share ${updated.title}")
                                                    }
                                                },
                                                onPrintDoc = { doc ->
                                                    PdfShareAndPrint.printPdf(context, File(doc.filePath), doc.title)
                                                },
                                                onDeleteDoc = { folioVm.deleteDocument(it.id) }
                                            )

                                            HomeTab.TOOLS -> ToolsScreen(
                                                language = lang,
                                                onToolSelected = ::dispatchToolAction
                                            )

                                            HomeTab.AI -> AiStudioScreen(
                                                documents = documents,
                                                initialDocId = aiTargetDocId,
                                                initialPageIndex = aiTargetPage,
                                                aiState = aiState,
                                                chatMessages = chatMessages,
                                                isChatBusy = isChatBusy,
                                                language = lang,
                                                onRunAction = { file, page, action ->
                                                    aiVm.runActionOnPdfPage(file, page, action)
                                                },
                                                onSendChat = { file, page, text ->
                                                    aiVm.sendChatMessage(file, page, text)
                                                },
                                                onClearChat = aiVm::clearChat,
                                                onSaveTextAsPdf = { title, text ->
                                                    folioVm.createFromText(title, text) { created ->
                                                        currentScreen = AppScreen.Editor(created.id)
                                                    }
                                                },
                                                onShowMessage = folioVm::emitMessage
                                            )

                                            HomeTab.SETTINGS -> SettingsScreen(
                                                preferences = prefs,
                                                signatures = signatures,
                                                storageBytes = storageBytes,
                                                onSetThemeMode = folioVm::setThemeMode,
                                                onSetLanguage = folioVm::setLanguage,
                                                onSetReadingTheme = folioVm::setDefaultReadingTheme,
                                                onSetCompression = folioVm::setDefaultCompression,
                                                onSetCommentIcon = folioVm::setDefaultCommentIcon,
                                                onSetCommentColor = folioVm::setDefaultCommentColor,
                                                onSetCommentSize = folioVm::setDefaultCommentSizeRatio,
                                                onSetCommentShowCircle = folioVm::setDefaultCommentShowCircle,
                                                onSetVoiceColor = folioVm::setDefaultVoiceColor,
                                                onSetVoiceSize = folioVm::setDefaultVoiceSizeRatio,
                                                onSetVoiceShowCircle = folioVm::setDefaultVoiceShowCircle,
                                                onSetAudioBarPosition = folioVm::setAudioBarPosition,
                                                onSaveDrawnSignature = folioVm::saveDrawnSignature,
                                                onSaveTypedSignature = folioVm::saveTypedSignature,
                                                onDeleteSignature = folioVm::deleteSignature,
                                                onSetPin = folioVm::setPin,
                                                onClearPin = folioVm::clearPin,
                                                onClearThumbCache = folioVm::clearThumbCache,
                                                stamps = prefs.stamps,
                                                noteBoxStyles = prefs.noteBoxStyles,
                                                activeNoteBoxStyleId = prefs.activeNoteBoxStyleId,
                                                onAddStamp = folioVm::addCustomStamp,
                                                onDeleteStamp = folioVm::deleteCustomStamp,
                                                onSaveNoteBoxStyle = folioVm::saveNoteBoxStyle,
                                                onDeleteNoteBoxStyle = folioVm::deleteNoteBoxStyle,
                                                onSelectNoteBoxStyle = folioVm::setActiveNoteBoxStyle
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Busy Loading Overlay
            if (isBusy) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x66000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Text("Processing PDF…", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }

        // Global Dialogs
        if (showCreateDialog) {
            CreatePdfDialog(
                language = prefs.language,
                onDismiss = { showCreateDialog = false },
                onCreate = { title, template, pages ->
                    showCreateDialog = false
                    folioVm.createTemplatePdf(title, template, pages) { doc ->
                        currentScreen = AppScreen.Editor(doc.id)
                    }
                }
            )
        }

        if (showMergeDialog) {
            MergeDialog(
                documents = documents,
                onDismiss = { showMergeDialog = false },
                onMerge = { ids, title ->
                    showMergeDialog = false
                    folioVm.mergeDocuments(ids, title) { doc ->
                        currentScreen = AppScreen.Editor(doc.id)
                    }
                }
            )
        }

        pickDocForTool?.let { toolAction ->
            DocumentPickerDialog(
                title = "Choose PDF",
                documents = documents,
                onDismiss = { pickDocForTool = null },
                onSelect = { doc ->
                    pickDocForTool = null
                    when (toolAction) {
                        ToolAction.SPLIT -> splitTargetDoc = doc
                        ToolAction.COMPRESS -> compressTargetDoc = doc
                        ToolAction.WATERMARK -> watermarkTargetDoc = doc
                        ToolAction.ORGANIZE -> guardOpenDoc(doc) { currentScreen = AppScreen.Organize(doc.id) }
                        ToolAction.REDACT -> openEditor(doc, EditorTool.REDACT)
                        ToolAction.SIGN -> openEditor(doc, EditorTool.SIGNATURE)
                        ToolAction.LOCK_PDF -> requestLockToggle(doc)
                        ToolAction.PDF_TO_IMAGES -> {
                            folioVm.exportToPng(doc.id, (0 until doc.pageCount).toList()) { files ->
                                files.firstOrNull()?.let { firstPng ->
                                    PdfShareAndPrint.shareFile(context, firstPng, "image/png", "Share exported PNG")
                                }
                            }
                        }
                        else -> Unit
                    }
                }
            )
        }

        splitTargetDoc?.let { doc ->
            SplitDialog(
                doc = doc,
                onDismiss = { splitTargetDoc = null },
                onSplit = { indices, title ->
                    splitTargetDoc = null
                    folioVm.splitDocument(doc.id, indices, title) { created ->
                        currentScreen = AppScreen.Editor(created.id)
                    }
                }
            )
        }

        compressTargetDoc?.let { doc ->
            CompressDialog(
                doc = doc,
                defaultPreset = prefs.defaultCompression,
                onDismiss = { compressTargetDoc = null },
                onCompress = { preset ->
                    compressTargetDoc = null
                    folioVm.compressDocument(doc.id, preset) { newDoc, _ ->
                        currentScreen = AppScreen.Editor(newDoc.id)
                    }
                }
            )
        }

        watermarkTargetDoc?.let { doc ->
            WatermarkDialog(
                doc = doc,
                onDismiss = { watermarkTargetDoc = null },
                onApply = { wm, pn, saveCopy ->
                    watermarkTargetDoc = null
                    folioVm.applyWatermarkAndNumbers(doc.id, wm, pn, saveCopy) { updated ->
                        currentScreen = AppScreen.Editor(updated.id)
                    }
                }
            )
        }

        pinUnlockTarget?.let { (doc, onUnlocked) ->
            PinDialog(
                title = "Unlock \"${doc.title}\"",
                subtitle = "Enter your TalGol PDF Vault PIN to open this document.",
                errorText = pinError,
                onDismiss = { pinUnlockTarget = null; pinError = null },
                onSubmit = { pin ->
                    if (folioVm.verifyPin(pin)) {
                        pinUnlockTarget = null
                        pinError = null
                        onUnlocked()
                    } else {
                        pinError = "Incorrect PIN. Please try again."
                    }
                }
            )
        }

        showSetupPinBeforeLock?.let { doc ->
            PinDialog(
                title = "Create Vault PIN",
                subtitle = "Set a 4–6 digit PIN to lock \"${doc.title}\" and protect future PDFs.",
                onDismiss = { showSetupPinBeforeLock = null },
                onSubmit = { pin ->
                    folioVm.setPin(pin)
                    folioVm.toggleLock(doc)
                    showSetupPinBeforeLock = null
                }
            )
        }
    }
}
