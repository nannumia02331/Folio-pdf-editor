package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PdfRepository
import com.example.data.local.AppDatabase
import com.example.data.local.PdfDocumentEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.SavedSignatureEntity
import com.example.data.local.UserPreferences
import com.example.model.AppLanguage
import com.example.model.CommentIconStyle
import com.example.model.CompressionPreset
import com.example.model.CustomStampItem
import com.example.model.NoteBoxStyle
import com.example.model.NormalizedPoint
import com.example.model.PageNumberConfig
import com.example.model.PageOperation
import com.example.model.PageTemplate
import com.example.model.PdfAnnotation
import com.example.model.ReadingTheme
import com.example.model.ThemeMode
import com.example.model.WatermarkConfig
import com.example.model.formatFileSize
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class LibraryFilter { ALL, FAVORITES, RECENT, LOCKED }

class FolioViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val repository = PdfRepository(application, db.pdfDocumentDao(), db.signatureDao())
    val prefsRepo = PreferencesRepository(application)

    val documents: StateFlow<List<PdfDocumentEntity>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val signatures: StateFlow<List<SavedSignatureEntity>> = repository.allSignatures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filter = MutableStateFlow(LibraryFilter.ALL)
    val filter: StateFlow<LibraryFilter> = _filter.asStateFlow()

    private val _isGridView = MutableStateFlow(false)
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _storageBytes = MutableStateFlow(0L)
    val storageBytes: StateFlow<Long> = _storageBytes.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureStarterSampleIfEmpty()
            refreshStorageStats()
        }
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setFilter(filter: LibraryFilter) {
        _filter.value = filter
    }

    fun toggleGridView() {
        _isGridView.value = !_isGridView.value
    }

    fun refreshStorageStats() {
        _storageBytes.value = repository.calculateTotalStorageBytes()
    }

    fun importPdf(uri: Uri, onOpened: (PdfDocumentEntity) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val doc = repository.importPdfFromUri(uri)
            _isBusy.value = false
            refreshStorageStats()
            if (doc != null) {
                val hasRestoredEdits = doc.annotationsJson.isNotBlank() && doc.annotationsJson != "{}"
                val msg = if (hasRestoredEdits) {
                    "Opened \"${doc.title}\" with all edits & media"
                } else {
                    "Imported \"${doc.title}\" (${doc.pageCount} pages)"
                }
                _events.emit(msg)
                onOpened(doc)
            } else {
                _events.emit("Could not read PDF file. Ensure it is a valid, unencrypted PDF.")
            }
        }
    }

    fun createTemplatePdf(title: String, template: PageTemplate, pageCount: Int, onCreated: (PdfDocumentEntity) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val doc = repository.createTemplateDocument(title, template, pageCount)
            _isBusy.value = false
            refreshStorageStats()
            if (doc != null) {
                _events.emit("Created \"${doc.title}\"")
                onCreated(doc)
            } else {
                _events.emit("Failed to create PDF.")
            }
        }
    }

    fun createFromImages(uris: List<Uri>, title: String, onCreated: (PdfDocumentEntity) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val doc = repository.createFromImages(uris, title)
            _isBusy.value = false
            refreshStorageStats()
            if (doc != null) {
                _events.emit("Converted ${doc.pageCount} image(s) to PDF")
                onCreated(doc)
            } else {
                _events.emit("Failed to convert images to PDF.")
            }
        }
    }

    fun createFromScan(bitmap: Bitmap, title: String, onCreated: (PdfDocumentEntity) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val doc = repository.createFromScanBitmap(bitmap, title)
            _isBusy.value = false
            refreshStorageStats()
            if (doc != null) {
                _events.emit("Scan saved as PDF")
                onCreated(doc)
            } else {
                _events.emit("Failed to save scanned page.")
            }
        }
    }

    fun createFromText(title: String, bodyText: String, onCreated: (PdfDocumentEntity) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val doc = repository.createFromText(title, bodyText)
            _isBusy.value = false
            refreshStorageStats()
            if (doc != null) {
                _events.emit("Saved extracted text as \"${doc.title}\"")
                onCreated(doc)
            } else {
                _events.emit("Could not create PDF from text.")
            }
        }
    }

    fun mergeDocuments(docIds: List<String>, outputTitle: String, onCreated: (PdfDocumentEntity) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val doc = repository.mergeDocuments(docIds, outputTitle)
            _isBusy.value = false
            refreshStorageStats()
            if (doc != null) {
                _events.emit("Merged into \"${doc.title}\" (${doc.pageCount} pages)")
                onCreated(doc)
            } else {
                _events.emit("Select at least 2 valid PDFs to merge.")
            }
        }
    }

    fun splitDocument(docId: String, pageIndices: List<Int>, title: String, onCreated: (PdfDocumentEntity) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val doc = repository.extractPagesAsNewDoc(docId, pageIndices, title)
            _isBusy.value = false
            refreshStorageStats()
            if (doc != null) {
                _events.emit("Extracted ${doc.pageCount} page(s) to \"${doc.title}\"")
                onCreated(doc)
            } else {
                _events.emit("Failed to extract pages.")
            }
        }
    }

    fun compressDocument(docId: String, preset: CompressionPreset, onResult: (PdfDocumentEntity, Long) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.compressDocument(docId, preset)
            _isBusy.value = false
            refreshStorageStats()
            if (result != null) {
                val (newDoc, oldSize) = result
                val savedPct = if (oldSize > 0) ((oldSize - newDoc.fileSizeBytes) * 100 / oldSize) else 0
                _events.emit(
                    "Compressed: ${formatFileSize(oldSize)} → ${formatFileSize(newDoc.fileSizeBytes)} (${savedPct}% saved)"
                )
                onResult(newDoc, oldSize)
            } else {
                _events.emit("Compression failed.")
            }
        }
    }

    fun applyWatermarkAndNumbers(
        docId: String,
        watermark: WatermarkConfig?,
        pageNumbers: PageNumberConfig?,
        saveAsCopy: Boolean,
        onDone: (PdfDocumentEntity) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.flattenDocument(
                docId = docId,
                annotations = emptyMap(),
                watermark = watermark,
                pageNumbers = pageNumbers,
                saveAsCopy = saveAsCopy
            )
            _isBusy.value = false
            refreshStorageStats()
            if (result != null) {
                _events.emit("Watermark & headers applied to \"${result.title}\"")
                onDone(result)
            } else {
                _events.emit("Failed to apply watermark.")
            }
        }
    }

    fun exportToPng(docId: String, pageIndices: List<Int>, onExported: (List<File>) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val files = repository.exportPagesToPng(docId, pageIndices)
            _isBusy.value = false
            refreshStorageStats()
            if (files.isNotEmpty()) {
                _events.emit("Exported ${files.size} page image(s)")
                onExported(files)
            } else {
                _events.emit("Failed to export images.")
            }
        }
    }

    fun flattenEditorDocument(
        docId: String,
        annotations: Map<Int, List<PdfAnnotation>>,
        saveAsCopy: Boolean,
        onDone: (PdfDocumentEntity) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.flattenDocument(
                docId = docId,
                annotations = annotations,
                saveAsCopy = saveAsCopy
            )
            _isBusy.value = false
            refreshStorageStats()
            if (result != null) {
                _events.emit(if (saveAsCopy) "Saved copy \"${result.title}\"" else "Saved & flattened PDF")
                onDone(result)
            } else {
                _events.emit("Failed to save PDF.")
            }
        }
    }

    fun saveDraftAnnotations(docId: String, annotations: Map<Int, List<PdfAnnotation>>) {
        viewModelScope.launch { repository.saveDraftAnnotations(docId, annotations) }
    }

    fun saveBookmarks(docId: String, bookmarks: Set<Int>) {
        viewModelScope.launch { repository.saveBookmarks(docId, bookmarks) }
    }

    fun saveAndEmbedDocument(
        docId: String,
        annotations: Map<Int, List<PdfAnnotation>>,
        bookmarks: Set<Int>,
        onDone: (PdfDocumentEntity?) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val updated = repository.saveAndEmbedDocument(docId, annotations, bookmarks)
            _isBusy.value = false
            refreshStorageStats()
            if (updated != null) {
                _events.emit("Saved with all edits & media")
            } else {
                _events.emit("Could not embed edits into PDF.")
            }
            onDone(updated)
        }
    }

    fun saveAndShareDocument(
        docId: String,
        annotations: Map<Int, List<PdfAnnotation>>,
        bookmarks: Set<Int>,
        onReadyToShare: (PdfDocumentEntity) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val updated = repository.saveAndEmbedDocument(docId, annotations, bookmarks)
            _isBusy.value = false
            refreshStorageStats()
            if (updated != null) {
                onReadyToShare(updated)
            } else {
                _events.emit("Failed to prepare PDF for sharing.")
            }
        }
    }

    fun prepareAndShareDocument(
        docId: String,
        onReadyToShare: (PdfDocumentEntity) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val updated = repository.prepareBundleForShare(docId)
            _isBusy.value = false
            if (updated != null) {
                onReadyToShare(updated)
            } else {
                _events.emit("Failed to prepare PDF for sharing.")
            }
        }
    }

    fun applyOrganization(docId: String, ops: List<PageOperation>, onDone: (PdfDocumentEntity) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val updated = repository.applyPageOrganization(docId, ops)
            _isBusy.value = false
            refreshStorageStats()
            if (updated != null) {
                _events.emit("Updated page order (${updated.pageCount} pages)")
                onDone(updated)
            } else {
                _events.emit("Failed to reorganize pages.")
            }
        }
    }

    fun toggleFavorite(doc: PdfDocumentEntity) {
        viewModelScope.launch { repository.setFavorite(doc.id, !doc.isFavorite) }
    }

    fun toggleLock(doc: PdfDocumentEntity) {
        viewModelScope.launch {
            repository.setLocked(doc.id, !doc.isLocked)
            _events.emit(if (!doc.isLocked) "Document locked with PIN" else "Document unlocked")
        }
    }

    fun renameDocument(docId: String, newTitle: String) {
        viewModelScope.launch {
            repository.renameDocument(docId, newTitle)
            _events.emit("Renamed to \"$newTitle\"")
        }
    }

    fun duplicateDocument(docId: String) {
        viewModelScope.launch {
            val copy = repository.duplicateDocument(docId)
            refreshStorageStats()
            if (copy != null) _events.emit("Duplicated \"${copy.title}\"")
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            repository.deleteDocument(docId)
            refreshStorageStats()
            _events.emit("Document deleted")
        }
    }

    fun touchOpened(docId: String) {
        viewModelScope.launch { repository.touchOpened(docId) }
    }

    fun saveDrawnSignature(label: String, strokes: List<List<NormalizedPoint>>, colorArgb: Long) {
        viewModelScope.launch {
            repository.saveDrawnSignature(label, strokes, colorArgb)
            _events.emit("Signature saved")
        }
    }

    fun saveTypedSignature(label: String, text: String, colorArgb: Long) {
        viewModelScope.launch {
            repository.saveTypedSignature(label, text, colorArgb)
            _events.emit("Typed signature saved")
        }
    }

    fun deleteSignature(id: String) {
        viewModelScope.launch {
            repository.deleteSignature(id)
            _events.emit("Signature removed")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(lang) }
    }

    fun setDefaultReadingTheme(theme: ReadingTheme) {
        viewModelScope.launch { prefsRepo.setDefaultReadingTheme(theme) }
    }

    fun setDefaultCompression(preset: CompressionPreset) {
        viewModelScope.launch { prefsRepo.setDefaultCompression(preset) }
    }

    fun setDefaultCommentIcon(icon: CommentIconStyle) {
        viewModelScope.launch { prefsRepo.setDefaultCommentIcon(icon) }
    }

    fun setDefaultCommentColor(colorArgb: Long) {
        viewModelScope.launch { prefsRepo.setDefaultCommentColor(colorArgb) }
    }

    fun setDefaultCommentSizeRatio(ratio: Float) {
        viewModelScope.launch { prefsRepo.setDefaultCommentSizeRatio(ratio) }
    }

    fun setDefaultCommentShowCircle(showCircle: Boolean) {
        viewModelScope.launch { prefsRepo.setDefaultCommentShowCircle(showCircle) }
    }

    fun setDefaultVoiceColor(colorArgb: Long) {
        viewModelScope.launch { prefsRepo.setDefaultVoiceColor(colorArgb) }
    }

    fun setDefaultVoiceSizeRatio(ratio: Float) {
        viewModelScope.launch { prefsRepo.setDefaultVoiceSizeRatio(ratio) }
    }

    fun setDefaultVoiceShowCircle(showCircle: Boolean) {
        viewModelScope.launch { prefsRepo.setDefaultVoiceShowCircle(showCircle) }
    }

    fun setAudioBarPosition(position: com.example.model.AudioBarPosition) {
        viewModelScope.launch { prefsRepo.setAudioBarPosition(position) }
    }

    fun setDefaultTextFontPath(path: String) {
        viewModelScope.launch { prefsRepo.setDefaultTextFontPath(path) }
    }

    fun setDefaultCommentFontPath(path: String) {
        viewModelScope.launch { prefsRepo.setDefaultCommentFontPath(path) }
    }

    fun setToolbarOrder(order: List<String>) {
        viewModelScope.launch { prefsRepo.setToolbarOrder(order) }
    }

    fun setLastReadPage(docId: String, pageIndex: Int) {
        viewModelScope.launch { prefsRepo.setLastReadPage(docId, pageIndex) }
    }

    fun addCustomStamp(stamp: CustomStampItem) {
        viewModelScope.launch {
            val next = preferences.value.stamps + stamp
            prefsRepo.saveStamps(next)
            _events.emit("Stamp \"${stamp.label}\" saved")
        }
    }

    fun deleteCustomStamp(stampId: String) {
        viewModelScope.launch {
            val target = preferences.value.stamps.find { it.id == stampId }
            val next = preferences.value.stamps.filterNot { it.id == stampId }
            prefsRepo.saveStamps(next)
            if (target?.isImage == true && target.imagePath.isNotBlank()) {
                runCatching { File(target.imagePath).delete() }
            }
            _events.emit("Stamp removed")
        }
    }

    fun saveNoteBoxStyle(style: NoteBoxStyle, setActive: Boolean = false) {
        viewModelScope.launch {
            val current = preferences.value.noteBoxStyles.toMutableList()
            val idx = current.indexOfFirst { it.id == style.id }
            if (idx >= 0) current[idx] = style else current.add(style)
            prefsRepo.saveNoteBoxStyles(current)
            if (setActive) prefsRepo.setActiveNoteBoxStyleId(style.id)
            _events.emit("Note box style \"${style.name}\" saved")
        }
    }

    fun deleteNoteBoxStyle(styleId: String) {
        viewModelScope.launch {
            val current = preferences.value.noteBoxStyles
            if (current.size <= 1) {
                _events.emit("At least one note box style must remain.")
                return@launch
            }
            val next = current.filterNot { it.id == styleId }
            prefsRepo.saveNoteBoxStyles(next)
            if (preferences.value.activeNoteBoxStyleId == styleId) {
                prefsRepo.setActiveNoteBoxStyleId(next.first().id)
            }
            _events.emit("Note box style removed")
        }
    }

    fun setActiveNoteBoxStyle(styleId: String) {
        viewModelScope.launch {
            prefsRepo.setActiveNoteBoxStyleId(styleId)
        }
    }

    fun setPin(pin: String) {
        viewModelScope.launch {
            prefsRepo.setPin(pin)
            _events.emit("Vault PIN updated")
        }
    }

    fun clearPin() {
        viewModelScope.launch {
            prefsRepo.clearPin()
            _events.emit("Vault PIN removed")
        }
    }

    fun verifyPin(pin: String): Boolean = prefsRepo.verifyPin(pin, preferences.value)

    fun clearThumbCache() {
        viewModelScope.launch {
            val cleared = repository.clearThumbnailCache()
            refreshStorageStats()
            _events.emit("Cleared ${formatFileSize(cleared)} thumbnail cache")
        }
    }

    fun emitMessage(msg: String) {
        viewModelScope.launch { _events.emit(msg) }
    }
}
