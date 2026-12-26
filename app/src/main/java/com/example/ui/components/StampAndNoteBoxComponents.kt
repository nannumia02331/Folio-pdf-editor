package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CustomStampItem
import com.example.model.NoteBoxStyle
import com.example.model.toArgbLong
import com.example.ui.theme.EditorSwatches
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

object StampHelper {
    suspend fun copyStampImageToInternal(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val maxDim = 512
            var sample = 1
            while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val raw = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return@withContext null

            val dir = File(context.filesDir, "custom_stamps").apply { mkdirs() }
            val outFile = File(dir, "stamp_${UUID.randomUUID()}.png")
            FileOutputStream(outFile).use { fos ->
                raw.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            raw.recycle()
            outFile.absolutePath
        }.getOrNull()
    }
}

@Composable
fun AddStampDialog(
    initialColor: Color = Color(0xFF1E7E63),
    initialOpacity: Float = 1f,
    onDismiss: () -> Unit,
    onSave: (CustomStampItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isImageMode by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var chosenColor by remember { mutableStateOf(initialColor.copy(alpha = 1f)) }
    var chosenOpacity by remember { mutableFloatStateOf(initialOpacity.coerceIn(0.15f, 1f)) }
    var imagePath by remember { mutableStateOf("") }
    var isLoadingImg by remember { mutableStateOf(false) }
    var previewBmp by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(imagePath) {
        previewBmp = if (imagePath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching { BitmapFactory.decodeFile(imagePath) }.getOrNull()
            }
        } else null
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isLoadingImg = true
                val saved = StampHelper.copyStampImageToInternal(context, uri)
                isLoadingImg = false
                if (!saved.isNullOrBlank()) {
                    imagePath = saved
                    isImageMode = true
                    if (label.isBlank()) label = "Image Stamp"
                }
            }
        }
    }

    val solidAccent = chosenColor.copy(alpha = 1f)
    val canSave = if (isImageMode) imagePath.isNotBlank() && !isLoadingImg else text.isNotBlank()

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
            border = BorderStroke(1.4.dp, solidAccent.copy(alpha = 0.65f)),
            tonalElevation = 6.dp,
            shadowElevation = 14.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFFE05219), Color(0xFFFFA000), solidAccent)))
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = solidAccent, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Add Custom Stamp",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        CloseCrossButton(onClick = onDismiss, tint = solidAccent, contentDescription = "Close add stamp dialog")
                    }

                    // Text | Image segmented switch
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(3.dp)) {
                            Surface(
                                onClick = { isImageMode = false },
                                shape = RoundedCornerShape(999.dp),
                                color = if (!isImageMode) solidAccent else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .testTag("stamp_mode_text")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Filled.TextFields,
                                        null,
                                        tint = if (!isImageMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Text",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (!isImageMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    isImageMode = true
                                    if (imagePath.isBlank()) {
                                        pickImageLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isImageMode) solidAccent else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .testTag("stamp_mode_image")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Image,
                                        null,
                                        tint = if (isImageMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Image",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isImageMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (!isImageMode) {
                        // Text input + live stamp preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .border(1.dp, solidAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (text.isEmpty()) {
                                Text(
                                    "Stamp text (e.g. PAID, VERIFIED)...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                            BasicTextField(
                                value = text,
                                onValueChange = { text = it.take(28) },
                                singleLine = true,
                                cursorBrush = SolidColor(solidAccent),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("new_stamp_text_input")
                            )
                        }
                        // Live badge preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFAF7F2))
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val display = text.ifBlank { "PREVIEW" }
                            Box(
                                modifier = Modifier
                                    .background(solidAccent.copy(alpha = 0.14f * chosenOpacity), RoundedCornerShape(6.dp))
                                    .border(1.6.dp, solidAccent.copy(alpha = chosenOpacity), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 14.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = display,
                                    color = solidAccent.copy(alpha = chosenOpacity),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    } else {
                        // Image stamp picker + label
                        Surface(
                            onClick = {
                                pickImageLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = solidAccent.copy(alpha = 0.08f),
                            border = BorderStroke(1.2.dp, solidAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .testTag("pick_stamp_image_button")
                        ) {
                            val bmp = previewBmp
                            if (bmp != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Stamp preview",
                                        contentScale = ContentScale.Fit,
                                        alpha = chosenOpacity,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White)
                                            .border(1.dp, solidAccent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                            .padding(4.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Image ready",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = solidAccent
                                        )
                                        Text(
                                            "Tap to choose another image",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Filled.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = solidAccent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (isLoadingImg) "Loading image..." else "Pick stamp image from storage",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = solidAccent
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (label.isEmpty()) {
                                Text(
                                    "Label (e.g. Company Seal)...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                            BasicTextField(
                                value = label,
                                onValueChange = { label = it.take(24) },
                                singleLine = true,
                                cursorBrush = SolidColor(solidAccent),
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Color swatches (for Text stamps) + Opacity slider
                    if (!isImageMode) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditorSwatches.forEach { swatch ->
                                val isSel = swatch.copy(alpha = 1f) == solidAccent
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (isSel) 2.2.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.7f),
                                            shape = CircleShape
                                        )
                                        .clickable { chosenColor = swatch.copy(alpha = 1f) }
                                )
                            }
                            ColorPickerCircleButton(
                                currentColor = solidAccent,
                                isCustomSelected = EditorSwatches.none { it.copy(alpha = 1f) == solidAccent },
                                diameter = 26.dp,
                                enforceMinTouchTarget = true,
                                testTag = "add_stamp_color_picker",
                                onColorPicked = { chosenColor = it.copy(alpha = 1f) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Opacity ${(chosenOpacity * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(74.dp)
                        )
                        SlimSlider(
                            value = chosenOpacity,
                            onValueChange = { chosenOpacity = it },
                            valueRange = 0.15f..1f,
                            activeColor = solidAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onDismiss)
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (canSave) solidAccent else solidAccent.copy(alpha = 0.35f))
                                .clickable(enabled = canSave) {
                                    val stamp = if (isImageMode) {
                                        CustomStampItem(
                                            id = "custom_img_${UUID.randomUUID()}",
                                            label = label.trim().ifBlank { "Image Stamp" },
                                            text = label.trim().ifBlank { "Image Stamp" },
                                            colorArgb = solidAccent.toArgbLong(),
                                            isImage = true,
                                            imagePath = imagePath,
                                            opacity = chosenOpacity
                                        )
                                    } else {
                                        val clean = text.trim()
                                        CustomStampItem(
                                            id = "custom_txt_${UUID.randomUUID()}",
                                            label = clean,
                                            text = clean,
                                            colorArgb = solidAccent.toArgbLong(),
                                            isImage = false,
                                            imagePath = "",
                                            opacity = chosenOpacity
                                        )
                                    }
                                    onSave(stamp)
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("save_custom_stamp_button")
                        ) {
                            Text(
                                "Save Stamp",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteBoxStylePreviewCard(
    style: NoteBoxStyle,
    isActive: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val bgStart = Color(style.bgColorArgb.toInt()).copy(alpha = style.opacity.coerceIn(0.25f, 1f))
    val bgEnd = Color(style.bgEndColorArgb.toInt()).copy(alpha = style.opacity.coerceIn(0.25f, 1f))
    val borderCol = Color(style.borderColorArgb.toInt())
    val textCol = Color(style.textColorArgb.toInt())
    val shape = RoundedCornerShape(style.cornerRadiusDp.coerceIn(0f, 32f).dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (style.showShadow) Modifier.shadow(if (isActive) 8.dp else 3.dp, shape) else Modifier)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
            .border(
                width = style.borderWidthDp.coerceIn(0f, 5f).dp,
                color = borderCol,
                shape = shape
            )
            .clickable(onClick = onSelect)
    ) {
        if (style.showAccentBar) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Brush.horizontalGradient(listOf(borderCol, borderCol.copy(alpha = 0.55f))))
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = style.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = textCol,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isActive) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = borderCol
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(11.dp))
                                Text(
                                    "Active",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit style", tint = textCol.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy style", tint = textCol.copy(alpha = 0.85f), modifier = Modifier.size(17.dp))
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete style", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Text(
                text = "Sample note preview — beautiful reading experience.",
                style = MaterialTheme.typography.bodySmall,
                color = textCol.copy(alpha = 0.82f),
                maxLines = 2
            )
        }
    }
}

private enum class NoteBoxColorTarget(val label: String) {
    BG_TOP("Bg Top"),
    BG_END("Bg End"),
    BORDER("Border"),
    TEXT("Text")
}

@Composable
fun NoteBoxStyleEditorDialog(
    initialStyle: NoteBoxStyle,
    isCreatingNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (NoteBoxStyle) -> Unit
) {
    var name by remember(initialStyle.id) { mutableStateOf(initialStyle.name) }
    var bgColorArgb by remember(initialStyle.id) { mutableLongStateOf(initialStyle.bgColorArgb) }
    var bgEndColorArgb by remember(initialStyle.id) { mutableLongStateOf(initialStyle.bgEndColorArgb) }
    var borderColorArgb by remember(initialStyle.id) { mutableLongStateOf(initialStyle.borderColorArgb) }
    var textColorArgb by remember(initialStyle.id) { mutableLongStateOf(initialStyle.textColorArgb) }
    var borderWidthDp by remember(initialStyle.id) { mutableFloatStateOf(initialStyle.borderWidthDp.coerceIn(0f, 5f)) }
    var cornerRadiusDp by remember(initialStyle.id) { mutableFloatStateOf(initialStyle.cornerRadiusDp.coerceIn(0f, 32f)) }
    var opacity by remember(initialStyle.id) { mutableFloatStateOf(initialStyle.opacity.coerceIn(0.25f, 1f)) }
    var showAccentBar by remember(initialStyle.id) { mutableStateOf(initialStyle.showAccentBar) }
    var showShadow by remember(initialStyle.id) { mutableStateOf(initialStyle.showShadow) }
    var activeTarget by remember { mutableStateOf(NoteBoxColorTarget.BG_TOP) }

    val quickNoteSwatches = remember {
        listOf(
            Color(0xFFFFFAF0), Color(0xFFFFF1EC), Color(0xFFECFBF5), Color(0xFFEEF6FF),
            Color(0xFFFFF0F5), Color(0xFFFFFFFF), Color(0xFF1A202C), Color(0xFF111620),
            Color(0xFFE05219), Color(0xFFFFB300), Color(0xFF1E7E63), Color(0xFF2D5BD6),
            Color(0xFFD81B60), Color(0xFF161D29), Color(0xFFF7F1E3)
        )
    }

    val currentTargetColor = when (activeTarget) {
        NoteBoxColorTarget.BG_TOP -> Color(bgColorArgb.toInt())
        NoteBoxColorTarget.BG_END -> Color(bgEndColorArgb.toInt())
        NoteBoxColorTarget.BORDER -> Color(borderColorArgb.toInt())
        NoteBoxColorTarget.TEXT -> Color(textColorArgb.toInt())
    }

    fun applyPickedColor(c: Color) {
        val argb = c.copy(alpha = 1f).toArgbLong()
        when (activeTarget) {
            NoteBoxColorTarget.BG_TOP -> bgColorArgb = argb
            NoteBoxColorTarget.BG_END -> bgEndColorArgb = argb
            NoteBoxColorTarget.BORDER -> borderColorArgb = argb
            NoteBoxColorTarget.TEXT -> textColorArgb = argb
        }
    }

    val previewShape = RoundedCornerShape(cornerRadiusDp.dp)
    val pBg1 = Color(bgColorArgb.toInt()).copy(alpha = opacity)
    val pBg2 = Color(bgEndColorArgb.toInt()).copy(alpha = opacity)
    val pBorder = Color(borderColorArgb.toInt())
    val pText = Color(textColorArgb.toInt())

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.4.dp, pBorder.copy(alpha = 0.65f)),
            tonalElevation = 6.dp,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isCreatingNew) "Create Note Box Style" else "Edit Note Box Style",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    CloseCrossButton(onClick = onDismiss, tint = pBorder, contentDescription = "Close note style editor")
                }

                // Live Interactive Note Box Preview
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (showShadow) Modifier.shadow(6.dp, previewShape) else Modifier)
                        .clip(previewShape)
                        .background(Brush.verticalGradient(listOf(pBg1, pBg2)))
                        .border(borderWidthDp.dp, pBorder, previewShape)
                ) {
                    if (showAccentBar) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(Brush.horizontalGradient(listOf(pBorder, pBorder.copy(alpha = 0.55f))))
                        )
                    }
                    Text(
                        text = "This is how your saved notes will look inside TalGol PDF.",
                        color = pText,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                    )
                }

                // Style name input
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    if (name.isEmpty()) {
                        Text("Style name...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    BasicTextField(
                        value = name,
                        onValueChange = { name = it.take(30) },
                        singleLine = true,
                        cursorBrush = SolidColor(pBorder),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Color target selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NoteBoxColorTarget.entries.forEach { target ->
                        val isSel = activeTarget == target
                        Surface(
                            onClick = { activeTarget = target },
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSel) pBorder.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(if (isSel) 1.4.dp else 1.dp, if (isSel) pBorder else Color.Transparent),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = target.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSel) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Color swatches + rainbow picker for selected target
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickNoteSwatches.forEach { swatch ->
                        val isSel = swatch.copy(alpha = 1f) == currentTargetColor.copy(alpha = 1f)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    width = if (isSel) 2.2.dp else 1.dp,
                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape
                                )
                                .clickable { applyPickedColor(swatch) }
                        )
                    }
                    ColorPickerCircleButton(
                        currentColor = currentTargetColor,
                        diameter = 26.dp,
                        enforceMinTouchTarget = true,
                        testTag = "note_box_color_picker",
                        onColorPicked = ::applyPickedColor
                    )
                }

                // Sliders: Border width, Corner radius, Opacity
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Border", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(50.dp))
                    SlimSlider(
                        value = borderWidthDp,
                        onValueChange = { borderWidthDp = it },
                        valueRange = 0f..5f,
                        activeColor = pBorder,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${String.format("%.1f", borderWidthDp)}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(28.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Radius", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(50.dp))
                    SlimSlider(
                        value = cornerRadiusDp,
                        onValueChange = { cornerRadiusDp = it },
                        valueRange = 0f..32f,
                        activeColor = pBorder,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${cornerRadiusDp.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(28.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Opacity", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(50.dp))
                    SlimSlider(
                        value = opacity,
                        onValueChange = { opacity = it },
                        valueRange = 0.25f..1f,
                        activeColor = pBorder,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${(opacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
                }

                // Toggles + Save
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showAccentBar = !showAccentBar },
                        shape = RoundedCornerShape(999.dp),
                        color = if (showAccentBar) pBorder.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (showAccentBar) pBorder else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            if (showAccentBar) "Top Bar: On" else "Top Bar: Off",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        onClick = { showShadow = !showShadow },
                        shape = RoundedCornerShape(999.dp),
                        color = if (showShadow) pBorder.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (showShadow) pBorder else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            if (showShadow) "Shadow: On" else "Shadow: Off",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable {
                                onSave(
                                    initialStyle.copy(
                                        name = name.trim().ifBlank { "Custom Style" },
                                        bgColorArgb = bgColorArgb,
                                        bgEndColorArgb = bgEndColorArgb,
                                        borderColorArgb = borderColorArgb,
                                        textColorArgb = textColorArgb,
                                        borderWidthDp = borderWidthDp,
                                        cornerRadiusDp = cornerRadiusDp,
                                        opacity = opacity,
                                        showAccentBar = showAccentBar,
                                        showShadow = showShadow,
                                        isBuiltIn = if (isCreatingNew) false else initialStyle.isBuiltIn
                                    )
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("save_note_box_style_button")
                    ) {
                        Text("Save", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}
