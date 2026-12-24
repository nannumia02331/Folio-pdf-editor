package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PdfDocumentEntity
import com.example.model.AppLanguage
import com.example.model.formatFileSize
import com.example.model.localized
import com.example.ui.components.EmptyLibraryView
import com.example.ui.theme.CobaltTertiary
import com.example.ui.theme.EmeraldSuccess
import com.example.viewmodel.LibraryFilter
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FilesScreen(
    documents: List<PdfDocumentEntity>,
    searchQuery: String,
    filter: LibraryFilter,
    isGridView: Boolean,
    language: AppLanguage,
    onSearchChange: (String) -> Unit,
    onFilterChange: (LibraryFilter) -> Unit,
    onToggleGrid: () -> Unit,
    onImportPdf: () -> Unit,
    onScanDoc: () -> Unit,
    onImagesToPdf: () -> Unit,
    onCreateNew: () -> Unit,
    onOpenDoc: (PdfDocumentEntity) -> Unit,
    onOrganizeDoc: (PdfDocumentEntity) -> Unit,
    onAiDoc: (PdfDocumentEntity) -> Unit,
    onToggleFavorite: (PdfDocumentEntity) -> Unit,
    onToggleLock: (PdfDocumentEntity) -> Unit,
    onRenameDoc: (PdfDocumentEntity, String) -> Unit,
    onDuplicateDoc: (PdfDocumentEntity) -> Unit,
    onShareDoc: (PdfDocumentEntity) -> Unit,
    onPrintDoc: (PdfDocumentEntity) -> Unit,
    onDeleteDoc: (PdfDocumentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredDocs = remember(documents, searchQuery, filter) {
        documents.filter { doc ->
            val matchesQuery = searchQuery.isBlank() || doc.title.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (filter) {
                LibraryFilter.ALL -> true
                LibraryFilter.FAVORITES -> doc.isFavorite
                LibraryFilter.RECENT -> true
                LibraryFilter.LOCKED -> doc.isLocked
            }
            matchesQuery && matchesFilter
        }.let { list ->
            if (filter == LibraryFilter.RECENT) list.sortedByDescending { it.lastOpenedAt } else list
        }
    }

    var renameTarget by remember { mutableStateOf<PdfDocumentEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<PdfDocumentEntity?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val commonHeader: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                HeroWorkspaceCard(
                    docCount = documents.size,
                    language = language,
                    onImportPdf = onImportPdf,
                    onScanDoc = onScanDoc,
                    onImagesToPdf = onImagesToPdf,
                    onCreateNew = onCreateNew
                )
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(localized(language, "Search documents…", "ডকুমেন্ট খুঁজুন…"))
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_docs_input")
                )
                // Filter chips + View Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val chips = listOf(
                            LibraryFilter.ALL to localized(language, "All", "সব"),
                            LibraryFilter.FAVORITES to localized(language, "Favorites", "প্রিয়"),
                            LibraryFilter.RECENT to localized(language, "Recent", "সাম্প্রতিক"),
                            LibraryFilter.LOCKED to localized(language, "Locked", "লক করা"),
                        )
                        chips.forEach { (item, label) ->
                            FilterChip(
                                selected = filter == item,
                                onClick = { onFilterChange(item) },
                                label = { Text(label) }
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleGrid,
                        modifier = Modifier.testTag("toggle_grid_button")
                    ) {
                        Icon(
                            imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Filled.GridView,
                            contentDescription = "Switch view layout"
                        )
                    }
                }
            }
        }

        if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    commonHeader()
                }
                if (filteredDocs.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyLibraryView(
                            language = language,
                            onImportClick = onImportPdf,
                            onCreateClick = onCreateNew
                        )
                    }
                } else {
                    items(filteredDocs, key = { it.id }) { doc ->
                        DocumentGridCard(
                            doc = doc,
                            onClick = { onOpenDoc(doc) },
                            onFavorite = { onToggleFavorite(doc) },
                            onOrganize = { onOrganizeDoc(doc) },
                            onAi = { onAiDoc(doc) },
                            onRename = { renameTarget = doc },
                            onDuplicate = { onDuplicateDoc(doc) },
                            onLock = { onToggleLock(doc) },
                            onShare = { onShareDoc(doc) },
                            onPrint = { onPrintDoc(doc) },
                            onDelete = { deleteTarget = doc }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { commonHeader() }
                if (filteredDocs.isEmpty()) {
                    item {
                        EmptyLibraryView(
                            language = language,
                            onImportClick = onImportPdf,
                            onCreateClick = onCreateNew
                        )
                    }
                } else {
                    items(filteredDocs, key = { it.id }) { doc ->
                        DocumentListCard(
                            doc = doc,
                            onClick = { onOpenDoc(doc) },
                            onFavorite = { onToggleFavorite(doc) },
                            onOrganize = { onOrganizeDoc(doc) },
                            onAi = { onAiDoc(doc) },
                            onRename = { renameTarget = doc },
                            onDuplicate = { onDuplicateDoc(doc) },
                            onLock = { onToggleLock(doc) },
                            onShare = { onShareDoc(doc) },
                            onPrint = { onPrintDoc(doc) },
                            onDelete = { deleteTarget = doc }
                        )
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    renameTarget?.let { target ->
        var newName by remember(target.id) { mutableStateOf(target.title) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text(localized(language, "Rename PDF", "নাম পরিবর্তন")) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text(localized(language, "New title", "নতুন নাম")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameDoc(target, newName)
                        renameTarget = null
                    },
                    enabled = newName.isNotBlank()
                ) { Text(localized(language, "Save", "সেভ")) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text(localized(language, "Cancel", "বাতিল"))
                }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(localized(language, "Delete document?", "ফাইল মুছবেন?")) },
            text = { Text("\"${target.title}\" will be permanently removed from FolioPDF.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDoc(target)
                        deleteTarget = null
                    }
                ) { Text(localized(language, "Delete", "মুছুন")) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(localized(language, "Cancel", "বাতিল"))
                }
            }
        )
    }
}

@Composable
private fun HeroWorkspaceCard(
    docCount: Int,
    language: AppLanguage,
    onImportPdf: () -> Unit,
    onScanDoc: () -> Unit,
    onImagesToPdf: () -> Unit,
    onCreateNew: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_workspace_1798133135849)
    } else null

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF161D29),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_hero_workspace_1798133135849,
                contentDescription = "FolioPDF editorial workspace",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xE8161D29),
                            0.62f to Color(0xBB161D29),
                            1.0f to Color(0x45161D29)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "FolioPDF Studio",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = localized(
                                language,
                                "Edit, Sign, Redact & Analyze PDFs",
                                "এডিট, সাইন, রিড্যাক্ট এবং AI বিশ্লেষণ"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD6DCE6)
                        )
                    }
                    Surface(
                        color = Color(0x33FFFFFF),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "$docCount PDF",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroQuickAction(
                        icon = Icons.Filled.FileOpen,
                        label = localized(language, "Open", "খুলুন"),
                        accent = Color(0xFFE05219),
                        onClick = onImportPdf,
                        testTag = "hero_open_pdf_button",
                        modifier = Modifier.weight(1f)
                    )
                    HeroQuickAction(
                        icon = Icons.Filled.DocumentScanner,
                        label = localized(language, "Scan", "স্ক্যান"),
                        accent = Color(0xFF2D5BD6),
                        onClick = onScanDoc,
                        testTag = "hero_scan_button",
                        modifier = Modifier.weight(1f)
                    )
                    HeroQuickAction(
                        icon = Icons.Filled.Collections,
                        label = localized(language, "Img→PDF", "ছবি→PDF"),
                        accent = Color(0xFF1E7E63),
                        onClick = onImagesToPdf,
                        testTag = "hero_images_pdf_button",
                        modifier = Modifier.weight(1f)
                    )
                    HeroQuickAction(
                        icon = Icons.Filled.Add,
                        label = localized(language, "Create", "নতুন"),
                        accent = Color(0xFF3A475C),
                        onClick = onCreateNew,
                        testTag = "hero_create_pdf_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroQuickAction(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xD91E2634),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x33FFFFFF)),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PdfThumbnail(
    doc: PdfDocumentEntity,
    modifier: Modifier = Modifier
) {
    val thumbBitmap = remember(doc.thumbnailPath, doc.fileSizeBytes) {
        doc.thumbnailPath?.let { path ->
            val f = File(path)
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
        }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (doc.isLocked) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = "Locked PDF",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    "PIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (thumbBitmap != null) {
            Image(
                bitmap = thumbBitmap.asImageBitmap(),
                contentDescription = "Thumbnail of ${doc.title}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                Icons.Filled.Description,
                contentDescription = "PDF document",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun DocumentListCard(
    doc: PdfDocumentEntity,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onOrganize: () -> Unit,
    onAi: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onLock: () -> Unit,
    onShare: () -> Unit,
    onPrint: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val dateStr = remember(doc.lastOpenedAt) {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(doc.lastOpenedAt))
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("doc_card_${doc.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PdfThumbnail(
                doc = doc,
                modifier = Modifier
                    .width(54.dp)
                    .height(70.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (doc.isSample) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "SAMPLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${doc.pageCount} pg • ${formatFileSize(doc.fileSizeBytes)} • $dateStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniBadge(
                        text = "AI",
                        tint = CobaltTertiary,
                        onClick = onAi
                    )
                    MiniBadge(
                        text = "Pages",
                        tint = EmeraldSuccess,
                        onClick = onOrganize
                    )
                    if (doc.isLocked) {
                        MiniBadge(
                            text = "Locked",
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = onLock
                        )
                    }
                }
            }
            IconButton(onClick = onFavorite) {
                Icon(
                    imageVector = if (doc.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (doc.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Document options")
                }
                DocOptionsMenu(
                    expanded = menuOpen,
                    doc = doc,
                    onDismiss = { menuOpen = false },
                    onOrganize = onOrganize,
                    onAi = onAi,
                    onRename = onRename,
                    onDuplicate = onDuplicate,
                    onLock = onLock,
                    onShare = onShare,
                    onPrint = onPrint,
                    onDelete = onDelete
                )
            }
        }
    }
}

@Composable
private fun MiniBadge(
    text: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = tint.copy(alpha = 0.12f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun DocumentGridCard(
    doc: PdfDocumentEntity,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onOrganize: () -> Unit,
    onAi: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onLock: () -> Unit,
    onShare: () -> Unit,
    onPrint: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box {
                PdfThumbnail(
                    doc = doc,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.75f)
                )
                IconButton(
                    onClick = onFavorite,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = if (doc.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (doc.isFavorite) MaterialTheme.colorScheme.primary else Color(0xFF5E6673)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${doc.pageCount} pg • ${formatFileSize(doc.fileSizeBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More")
                    }
                    DocOptionsMenu(
                        expanded = menuOpen,
                        doc = doc,
                        onDismiss = { menuOpen = false },
                        onOrganize = onOrganize,
                        onAi = onAi,
                        onRename = onRename,
                        onDuplicate = onDuplicate,
                        onLock = onLock,
                        onShare = onShare,
                        onPrint = onPrint,
                        onDelete = onDelete
                    )
                }
            }
        }
    }
}

@Composable
private fun DocOptionsMenu(
    expanded: Boolean,
    doc: PdfDocumentEntity,
    onDismiss: () -> Unit,
    onOrganize: () -> Unit,
    onAi: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onLock: () -> Unit,
    onShare: () -> Unit,
    onPrint: () -> Unit,
    onDelete: () -> Unit
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuItem(
            text = { Text("Organize Pages") },
            leadingIcon = { Icon(Icons.Outlined.ViewCarousel, null) },
            onClick = { onDismiss(); onOrganize() }
        )
        DropdownMenuItem(
            text = { Text("AI Assistant") },
            leadingIcon = { Icon(Icons.Filled.AutoAwesome, null, tint = CobaltTertiary) },
            onClick = { onDismiss(); onAi() }
        )
        DropdownMenuItem(
            text = { Text("Rename") },
            leadingIcon = { Icon(Icons.Outlined.DriveFileRenameOutline, null) },
            onClick = { onDismiss(); onRename() }
        )
        DropdownMenuItem(
            text = { Text("Duplicate") },
            leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
            onClick = { onDismiss(); onDuplicate() }
        )
        DropdownMenuItem(
            text = { Text(if (doc.isLocked) "Unlock PDF" else "Lock with PIN") },
            leadingIcon = { Icon(if (doc.isLocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock, null) },
            onClick = { onDismiss(); onLock() }
        )
        DropdownMenuItem(
            text = { Text("Share") },
            leadingIcon = { Icon(Icons.Outlined.Share, null) },
            onClick = { onDismiss(); onShare() }
        )
        DropdownMenuItem(
            text = { Text("Print") },
            leadingIcon = { Icon(Icons.Outlined.Print, null) },
            onClick = { onDismiss(); onPrint() }
        )
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
            leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
            onClick = { onDismiss(); onDelete() }
        )
    }
}
