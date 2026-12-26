package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PdfDocumentEntity
import com.example.model.AppLanguage
import com.example.model.CompressionPreset
import com.example.model.NormalizedPoint
import com.example.model.PageNumberConfig
import com.example.model.PageTemplate
import com.example.model.WatermarkConfig
import com.example.model.formatFileSize
import com.example.model.localized
import com.example.model.toArgbLong
import com.example.ui.theme.EditorSwatches

@Composable
fun EmptyLibraryView(
    language: AppLanguage,
    onImportClick: () -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_docs_1798133136269)
    } else null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = R.drawable.img_empty_docs_1798133136269,
            contentDescription = localized(language, "No PDF documents yet", "কোনো PDF ডকুমেন্ট নেই"),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(20.dp))
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = localized(language, "Your workspace is empty", "আপনার ওয়ার্কস্পেস খালি"),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = localized(
                language,
                "Open a PDF from your device or create a fresh sheet to start editing.",
                "এডিট শুরু করতে ডিভাইস থেকে একটি PDF খুলুন অথবা নতুন ফাইল তৈরি করুন।"
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onImportClick,
                modifier = Modifier.testTag("empty_import_pdf_button")
            ) {
                Text(localized(language, "Open PDF", "PDF খুলুন"))
            }
            OutlinedButton(
                onClick = onCreateClick,
                modifier = Modifier.testTag("empty_create_pdf_button")
            ) {
                Text(localized(language, "Create New", "নতুন তৈরি"))
            }
        }
    }
}

@Composable
fun CreatePdfDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onCreate: (title: String, template: PageTemplate, pageCount: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedTemplate by remember { mutableStateOf(PageTemplate.BLANK) }
    var pages by remember { mutableIntStateOf(1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localized(language, "Create New PDF", "নতুন PDF তৈরি করুন")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(localized(language, "Document title", "ডকুমেন্টের নাম")) },
                    placeholder = { Text("Untitled Notes") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_pdf_title_input")
                )
                Text(
                    text = localized(language, "Page template", "পৃষ্ঠার টেমপ্লেট"),
                    style = MaterialTheme.typography.labelLarge
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PageTemplate.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { tpl ->
                                val selected = tpl == selectedTemplate
                                Surface(
                                    onClick = { selectedTemplate = tpl },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer,
                                    border = if (selected) androidx.compose.foundation.BorderStroke(
                                        1.5.dp, MaterialTheme.colorScheme.primary
                                    ) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                ) {
                                    Column(Modifier.padding(10.dp)) {
                                        Text(
                                            text = if (language == AppLanguage.BENGALI) tpl.labelBn else tpl.labelEn,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = tpl.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = localized(language, "Pages: $pages", "পৃষ্ঠা সংখ্যা: $pages"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = { if (pages > 1) pages-- },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Text("−") }
                        OutlinedButton(
                            onClick = { if (pages < 30) pages++ },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Text("+") }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title.trim().ifBlank { selectedTemplate.labelEn }, selectedTemplate, pages) },
                modifier = Modifier.testTag("confirm_create_pdf_button")
            ) {
                Text(localized(language, "Create", "তৈরি করুন"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(localized(language, "Cancel", "বাতিল"))
            }
        }
    )
}

@Composable
fun DocumentPickerDialog(
    title: String,
    documents: List<PdfDocumentEntity>,
    onDismiss: () -> Unit,
    onSelect: (PdfDocumentEntity) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            if (documents.isEmpty()) {
                Text("No PDFs available yet. Import or create one first.")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(documents, key = { it.id }) { doc ->
                        Surface(
                            onClick = { onSelect(doc) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (doc.isLocked) Icons.Filled.Lock else Icons.Filled.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = doc.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${doc.pageCount} pages • ${formatFileSize(doc.fileSizeBytes)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun MergeDialog(
    documents: List<PdfDocumentEntity>,
    onDismiss: () -> Unit,
    onMerge: (docIds: List<String>, outputTitle: String) -> Unit
) {
    val selected = remember { mutableStateListOf<PdfDocumentEntity>() }
    var outTitle by remember { mutableStateOf("Merged Document") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Merge PDFs") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = outTitle,
                    onValueChange = { outTitle = it },
                    label = { Text("Output file name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Select 2 or more PDFs (order shown below):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                documents.forEach { doc ->
                    val idx = selected.indexOfFirst { it.id == doc.id }
                    val isChecked = idx >= 0
                    Surface(
                        onClick = {
                            if (isChecked) selected.removeAt(idx) else selected.add(doc)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isChecked) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = isChecked, onCheckedChange = null)
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = if (isChecked) "${idx + 1}. ${doc.title}" else doc.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${doc.pageCount} pages",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isChecked && selected.size > 1) {
                                IconButton(
                                    onClick = {
                                        if (idx > 0) {
                                            val item = selected.removeAt(idx)
                                            selected.add(idx - 1, item)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Filled.ArrowUpward, contentDescription = "Move up")
                                }
                                IconButton(
                                    onClick = {
                                        if (idx < selected.lastIndex) {
                                            val item = selected.removeAt(idx)
                                            selected.add(idx + 1, item)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Filled.ArrowDownward, contentDescription = "Move down")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onMerge(selected.map { it.id }, outTitle.trim().ifBlank { "Merged PDF" }) },
                enabled = selected.size >= 2,
                modifier = Modifier.testTag("confirm_merge_button")
            ) { Text("Merge (${selected.size})") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SplitDialog(
    doc: PdfDocumentEntity,
    onDismiss: () -> Unit,
    onSplit: (pageIndices: List<Int>, outputTitle: String) -> Unit
) {
    var rangeText by remember { mutableStateOf(if (doc.pageCount >= 2) "1-2" else "1") }
    var outTitle by remember { mutableStateOf("${doc.title} (Extract)") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Split / Extract Pages") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${doc.title} has ${doc.pageCount} page(s).",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = outTitle,
                    onValueChange = { outTitle = it },
                    label = { Text("Output file name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rangeText,
                    onValueChange = {
                        rangeText = it
                        errorMsg = null
                    },
                    label = { Text("Page range (e.g. 1-2, 4)") },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = false,
                        onClick = { rangeText = "1" },
                        label = { Text("First") }
                    )
                    FilterChip(
                        selected = false,
                        onClick = { rangeText = "${doc.pageCount}" },
                        label = { Text("Last") }
                    )
                    FilterChip(
                        selected = false,
                        onClick = {
                            rangeText = (1..doc.pageCount step 2).joinToString(", ")
                        },
                        label = { Text("Odd") }
                    )
                    if (doc.pageCount >= 2) {
                        FilterChip(
                            selected = false,
                            onClick = {
                                rangeText = (2..doc.pageCount step 2).joinToString(", ")
                            },
                            label = { Text("Even") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = parsePageRange(rangeText, doc.pageCount)
                    if (parsed.isEmpty()) {
                        errorMsg = "Enter valid pages between 1 and ${doc.pageCount}"
                    } else {
                        onSplit(parsed, outTitle.trim().ifBlank { "${doc.title} (Split)" })
                    }
                }
            ) { Text("Extract") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

fun parsePageRange(input: String, maxPage: Int): List<Int> {
    val result = linkedSetOf<Int>()
    input.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { part ->
        if (part.contains("-")) {
            val bounds = part.split("-").mapNotNull { it.trim().toIntOrNull() }
            if (bounds.size == 2) {
                val start = bounds[0].coerceIn(1, maxPage)
                val end = bounds[1].coerceIn(1, maxPage)
                val range = if (start <= end) start..end else end..start
                range.forEach { result.add(it - 1) }
            }
        } else {
            part.toIntOrNull()?.takeIf { it in 1..maxPage }?.let { result.add(it - 1) }
        }
    }
    return result.toList()
}

@Composable
fun CompressDialog(
    doc: PdfDocumentEntity,
    defaultPreset: CompressionPreset,
    onDismiss: () -> Unit,
    onCompress: (CompressionPreset) -> Unit
) {
    var selected by remember { mutableStateOf(defaultPreset) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compress PDF") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Current size: ${formatFileSize(doc.fileSizeBytes)} (${doc.pageCount} pages)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CompressionPreset.entries.forEach { preset ->
                    val isSel = preset == selected
                    Surface(
                        onClick = { selected = preset },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSel) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = if (isSel) androidx.compose.foundation.BorderStroke(
                            1.5.dp, MaterialTheme.colorScheme.primary
                        ) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(preset.labelEn, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    preset.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSel) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCompress(selected) }) { Text("Compress") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun WatermarkDialog(
    doc: PdfDocumentEntity,
    onDismiss: () -> Unit,
    onApply: (WatermarkConfig?, PageNumberConfig?, Boolean) -> Unit
) {
    var wmText by remember { mutableStateOf("CONFIDENTIAL") }
    var opacity by remember { mutableFloatStateOf(0.24f) }
    var angle by remember { mutableFloatStateOf(-35f) }
    var selectedColor by remember { mutableStateOf(EditorSwatches[1]) }
    var addPageNums by remember { mutableStateOf(true) }
    var headerText by remember { mutableStateOf("") }
    var saveAsCopy by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Watermark & Headers") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                OutlinedTextField(
                    value = wmText,
                    onValueChange = { wmText = it },
                    label = { Text("Watermark text (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Opacity ${(opacity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(74.dp)
                    )
                    SlimSlider(
                        value = opacity,
                        onValueChange = { opacity = it },
                        valueRange = 0.08f..0.75f,
                        activeColor = selectedColor,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Angle ${angle.toInt()}°",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(74.dp)
                    )
                    SlimSlider(
                        value = angle,
                        onValueChange = { angle = it },
                        valueRange = -60f..60f,
                        activeColor = selectedColor,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EditorSwatches.take(6).forEach { color ->
                        val isSel = color == selectedColor
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSel) 2.5.dp else 1.dp,
                                    color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = color }
                        )
                    }
                    ColorPickerCircleButton(
                        currentColor = selectedColor,
                        isCustomSelected = EditorSwatches.take(6).none { it.copy(alpha = 1f) == selectedColor.copy(alpha = 1f) },
                        diameter = 28.dp,
                        testTag = "watermark_color_picker_circle",
                        onColorPicked = { selectedColor = it }
                    )
                }
                OutlinedTextField(
                    value = headerText,
                    onValueChange = { headerText = it },
                    label = { Text("Header text (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Add page numbers", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = addPageNums, onCheckedChange = { addPageNums = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Save as new copy", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = saveAsCopy, onCheckedChange = { saveAsCopy = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val wm = wmText.trim().takeIf { it.isNotEmpty() }?.let {
                        WatermarkConfig(
                            text = it,
                            opacity = opacity,
                            angleDegrees = angle,
                            colorArgb = selectedColor.toArgbLong()
                        )
                    }
                    val pn = if (addPageNums || headerText.isNotBlank()) {
                        PageNumberConfig(
                            enabled = addPageNums,
                            headerText = headerText.trim()
                        )
                    } else null
                    onApply(wm, pn, saveAsCopy)
                }
            ) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SignaturePadDialog(
    onDismiss: () -> Unit,
    onSaveDrawn: (label: String, strokes: List<List<NormalizedPoint>>, colorArgb: Long) -> Unit,
    onSaveTyped: (label: String, text: String, colorArgb: Long) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var label by remember { mutableStateOf("My Signature") }
    var typedText by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(Color(0xFF161D29)) }
    val strokes = remember { mutableStateListOf<List<NormalizedPoint>>() }
    var currentStroke by remember { mutableStateOf<List<NormalizedPoint>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Create Signature")
                CloseCrossButton(
                    onClick = onDismiss,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDescription = "Close"
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Draw") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Type") })
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (tab == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val nx = (offset.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        val ny = (offset.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        currentStroke = listOf(NormalizedPoint(nx, ny))
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val nx = (change.position.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        val ny = (change.position.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        currentStroke = currentStroke + NormalizedPoint(nx, ny)
                                    },
                                    onDragEnd = {
                                        if (currentStroke.size > 1) strokes.add(currentStroke)
                                        currentStroke = emptyList()
                                    }
                                )
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val baselineY = size.height * 0.78f
                            drawLine(
                                color = Color(0xFFDAD3C8),
                                start = Offset(24f, baselineY),
                                end = Offset(size.width - 24f, baselineY),
                                strokeWidth = 2f
                            )
                            val allStrokes = if (currentStroke.isNotEmpty()) strokes + listOf(currentStroke) else strokes
                            allStrokes.forEach { pts ->
                                if (pts.size < 2) return@forEach
                                val path = Path().apply {
                                    moveTo(pts.first().x * size.width, pts.first().y * size.height)
                                    for (i in 1 until pts.size) {
                                        lineTo(pts[i].x * size.width, pts[i].y * size.height)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = selectedColor,
                                    style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                        if (strokes.isEmpty() && currentStroke.isEmpty()) {
                            Text(
                                text = "Sign here with finger or stylus",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF8C94A2),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        IconButton(
                            onClick = { strokes.clear(); currentStroke = emptyList() },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear", tint = Color(0xFF5E6673))
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = typedText,
                        onValueChange = { typedText = it },
                        label = { Text("Your full name or initials") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = typedText.ifBlank { "Signature Preview" },
                                style = MaterialTheme.typography.headlineLarge.copy(fontStyle = FontStyle.Italic),
                                color = selectedColor
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(Color(0xFF161D29), Color(0xFF2D5BD6), Color(0xFFE05219), Color(0xFF1E7E63)).forEach { c ->
                        val isSel = c == selectedColor
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    if (isSel) 3.dp else 0.dp,
                                    MaterialTheme.colorScheme.primary,
                                    CircleShape
                                )
                                .clickable { selectedColor = c }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (tab == 0) {
                        if (strokes.isNotEmpty()) {
                            onSaveDrawn(label.trim(), strokes.toList(), selectedColor.toArgbLong())
                        }
                    } else {
                        if (typedText.isNotBlank()) {
                            onSaveTyped(label.trim(), typedText.trim(), selectedColor.toArgbLong())
                        }
                    }
                },
                enabled = (tab == 0 && strokes.isNotEmpty()) || (tab == 1 && typedText.isNotBlank()),
                modifier = Modifier.testTag("save_signature_button")
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun PinDialog(
    title: String,
    subtitle: String,
    errorText: String? = null,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                    label = { Text("4-6 digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = errorText != null,
                    supportingText = errorText?.let { e -> { Text(e) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(pin) },
                enabled = pin.length >= 4
            ) { Text("Confirm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
