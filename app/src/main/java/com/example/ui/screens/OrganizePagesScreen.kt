package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.PdfDocumentEntity
import com.example.model.PageOperation
import com.example.pdf.PdfEngine
import java.io.File
import java.util.UUID

private data class OrganizeItem(
    val uid: String = UUID.randomUUID().toString(),
    val op: PageOperation
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizePagesScreen(
    doc: PdfDocumentEntity,
    onBack: () -> Unit,
    onApply: (List<PageOperation>) -> Unit,
    onExtractSelected: (List<Int>, String) -> Unit
) {
    BackHandler(onBack = onBack)

    val pdfFile = remember(doc.filePath) { File(doc.filePath) }
    val items = remember(doc.id, doc.pageCount) {
        mutableStateListOf<OrganizeItem>().apply {
            for (i in 0 until doc.pageCount) {
                add(OrganizeItem(op = PageOperation.Existing(i, 0)))
            }
        }
    }
    var selectedUid by remember { mutableStateOf<String?>(null) }
    val thumbCache = remember(doc.id, doc.fileSizeBytes) { mutableStateMapOf<Int, Bitmap>() }

    LaunchedEffect(doc.filePath, doc.pageCount) {
        for (i in 0 until doc.pageCount) {
            if (!thumbCache.containsKey(i)) {
                PdfEngine.renderPageBitmap(pdfFile, i, targetWidthPx = 320)?.let {
                    thumbCache[i] = it
                }
            }
        }
    }

    val selectedIdx = items.indexOfFirst { it.uid == selectedUid }
    val selectedItem = items.getOrNull(selectedIdx)

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("Organize Pages", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${items.size} page(s) • Tap a page to edit",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { onApply(items.map { it.op }) },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("organize_apply_button")
                    ) {
                        Icon(Icons.Filled.Save, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Apply")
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (selectedIdx > 0) {
                                val moved = items.removeAt(selectedIdx)
                                items.add(selectedIdx - 1, moved)
                            }
                        },
                        enabled = selectedIdx > 0
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Move earlier")
                    }
                    IconButton(
                        onClick = {
                            if (selectedIdx in 0 until items.lastIndex) {
                                val moved = items.removeAt(selectedIdx)
                                items.add(selectedIdx + 1, moved)
                            }
                        },
                        enabled = selectedIdx in 0 until items.lastIndex
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Move later")
                    }
                    IconButton(
                        onClick = {
                            val item = selectedItem ?: return@IconButton
                            if (item.op is PageOperation.Existing) {
                                items[selectedIdx] = item.copy(
                                    op = item.op.copy(rotationDegrees = item.op.rotationDegrees - 90)
                                )
                            }
                        },
                        enabled = selectedItem?.op is PageOperation.Existing
                    ) {
                        Icon(Icons.AutoMirrored.Filled.RotateLeft, contentDescription = "Rotate left")
                    }
                    IconButton(
                        onClick = {
                            val item = selectedItem ?: return@IconButton
                            if (item.op is PageOperation.Existing) {
                                items[selectedIdx] = item.copy(
                                    op = item.op.copy(rotationDegrees = item.op.rotationDegrees + 90)
                                )
                            }
                        },
                        enabled = selectedItem?.op is PageOperation.Existing
                    ) {
                        Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = "Rotate right")
                    }
                    IconButton(
                        onClick = {
                            val item = selectedItem ?: return@IconButton
                            items.add(selectedIdx + 1, OrganizeItem(op = item.op))
                        },
                        enabled = selectedIdx >= 0
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicate page")
                    }
                    IconButton(
                        onClick = {
                            val insertAt = if (selectedIdx >= 0) selectedIdx + 1 else items.size
                            items.add(insertAt, OrganizeItem(op = PageOperation.Blank))
                        }
                    ) {
                        Icon(Icons.Filled.AddBox, contentDescription = "Insert blank page")
                    }
                    IconButton(
                        onClick = {
                            val op = selectedItem?.op
                            if (op is PageOperation.Existing) {
                                onExtractSelected(listOf(op.originalIndex), "${doc.title} Page ${selectedIdx + 1}")
                            }
                        },
                        enabled = selectedItem?.op is PageOperation.Existing
                    ) {
                        Icon(Icons.Filled.CallSplit, contentDescription = "Extract page")
                    }
                    IconButton(
                        onClick = {
                            if (selectedIdx >= 0 && items.size > 1) {
                                items.removeAt(selectedIdx)
                                selectedUid = null
                            }
                        },
                        enabled = selectedIdx >= 0 && items.size > 1
                    ) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "Delete page",
                            tint = if (selectedIdx >= 0 && items.size > 1) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 112.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            itemsIndexed(items, key = { _, item -> item.uid }) { idx, item ->
                val isSel = item.uid == selectedUid
                Surface(
                    onClick = { selectedUid = if (isSel) null else item.uid },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSel) 2.5.dp else 1.dp,
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.72f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(0.5.dp, Color(0xFFE0DAD0), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            when (val op = item.op) {
                                is PageOperation.Blank -> Text(
                                    "Blank",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF8C94A2)
                                )
                                is PageOperation.Existing -> {
                                    val bmp = thumbCache[op.originalIndex]
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Page ${idx + 1}",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer(rotationZ = op.rotationDegrees.toFloat())
                                        )
                                    } else {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    }
                                }
                            }
                            if (isSel) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Page ${idx + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
