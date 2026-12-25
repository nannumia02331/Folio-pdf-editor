package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.audio.AudioAssetResult
import com.example.audio.VoiceRecorderManager
import com.example.audio.copyAudioFromUri
import com.example.audio.formatDurationMs
import com.example.model.PdfAnnotation
import com.example.model.VoiceBadgeColors
import com.example.model.extractColorAlpha
import com.example.model.stripColorAlpha
import com.example.model.withColorAlpha
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

private fun lightenVoice(color: Color, amount: Float = 0.22f): Color = Color(
    red = (color.red + amount).coerceAtMost(1f),
    green = (color.green + amount).coerceAtMost(1f),
    blue = (color.blue + amount).coerceAtMost(1f),
    alpha = color.alpha
)

@Composable
fun ColorfulVoiceBadge(
    color: Color,
    sizePx: Float,
    isTransforming: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val diameterDp = with(density) { sizePx.toDp() }.coerceIn(24.dp, 132.dp)
    val lighterColor = remember(color) { lightenVoice(color, 0.22f) }
    val scale by animateFloatAsState(
        targetValue = if (isTransforming) 1.12f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "voice_badge_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(diameterDp)
            .then(
                if (isTransforming) {
                    Modifier
                        .border(
                            width = 2.5.dp,
                            color = color.copy(alpha = 0.9f),
                            shape = CircleShape
                        )
                        .padding(3.dp)
                } else Modifier
            )
            .shadow(
                elevation = if (isTransforming) 8.dp else if (color.alpha > 0.7f) 5.dp else 1.dp,
                shape = CircleShape
            )
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(lighterColor, color)))
            .border(
                width = 1.8.dp,
                color = Color.White.copy(alpha = color.alpha.coerceIn(0.45f, 1f)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Mic,
            contentDescription = "Voice annotation",
            tint = Color.White.copy(alpha = color.alpha.coerceIn(0.55f, 1f)),
            modifier = Modifier.size(diameterDp * 0.54f)
        )
    }
}

@Composable
fun AudioNoteOverlayLayer(
    audioNotes: List<PdfAnnotation>,
    pageSizePx: IntSize,
    transformingNoteId: String?,
    onStartTransform: (String) -> Unit,
    onOpenPlayer: (PdfAnnotation) -> Unit,
    onUpdateNoteTransform: (noteId: String, newX: Float, newY: Float, newSizeRatio: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    if (pageSizePx.width <= 1 || pageSizePx.height <= 1) return
    val haptic = LocalHapticFeedback.current

    Box(modifier = modifier.fillMaxSize()) {
        audioNotes.forEach { note ->
            val isTransforming = note.id == transformingNoteId
            var localX by remember(note.id, note.x1) { mutableFloatStateOf(note.x1) }
            var localY by remember(note.id, note.y1) { mutableFloatStateOf(note.y1) }
            var localSize by remember(note.id, note.audioSizeRatio) {
                mutableFloatStateOf(note.audioSizeRatio.coerceIn(0.06f, 0.28f))
            }

            val diameterPx = (localSize * pageSizePx.width).coerceIn(48f, pageSizePx.width * 0.32f)
            val halfPx = diameterPx / 2f
            val baseColor = Color(note.colorArgb.toInt())

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (localX * pageSizePx.width - halfPx).roundToInt(),
                            y = (localY * pageSizePx.height - halfPx).roundToInt()
                        )
                    }
                    .then(
                        if (isTransforming) {
                            Modifier.pointerInput(note.id, pageSizePx) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val nextX = (localX + pan.x / pageSizePx.width.coerceAtLeast(1))
                                        .coerceIn(0.04f, 0.96f)
                                    val nextY = (localY + pan.y / pageSizePx.height.coerceAtLeast(1))
                                        .coerceIn(0.04f, 0.96f)
                                    val nextSize = (localSize * zoom).coerceIn(0.06f, 0.28f)
                                    localX = nextX
                                    localY = nextY
                                    localSize = nextSize
                                    onUpdateNoteTransform(note.id, nextX, nextY, nextSize)
                                }
                            }
                        } else Modifier
                    )
                    .pointerInput(note.id, isTransforming) {
                        detectTapGestures(
                            onTap = { onOpenPlayer(note) },
                            onLongPress = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartTransform(note.id)
                            }
                        )
                    }
            ) {
                ColorfulVoiceBadge(
                    color = baseColor,
                    sizePx = diameterPx,
                    isTransforming = isTransforming
                )
            }
        }
    }
}

@Composable
fun VoiceColorPickerRow(
    selectedColorArgb: Long,
    onSelectColor: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentRgb = stripColorAlpha(selectedColorArgb)
    val currentAlpha = extractColorAlpha(selectedColorArgb)
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VoiceBadgeColors.forEach { argb ->
            val c = Color(argb.toInt())
            val isSel = stripColorAlpha(argb) == currentRgb
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(c)
                    .border(
                        width = if (isSel) 2.5.dp else 1.dp,
                        color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.8f),
                        shape = CircleShape
                    )
                    .clickable { onSelectColor(withColorAlpha(argb, currentAlpha)) },
                contentAlignment = Alignment.Center
            ) {
                if (isSel) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected voice color",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddVoiceNoteDialog(
    initialColorArgb: Long,
    initialSizeRatio: Float,
    onDismiss: () -> Unit,
    onSave: (audio: AudioAssetResult, colorArgb: Long, sizeRatio: Float, label: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { VoiceRecorderManager(context) }

    var tab by remember { mutableIntStateOf(0) } // 0 = Record, 1 = Storage
    var isRecording by remember { mutableStateOf(false) }
    var recordElapsedMs by remember { mutableLongStateOf(0L) }
    var pendingAudio by remember { mutableStateOf<AudioAssetResult?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var label by remember { mutableStateOf("Voice Note") }
    var selectedColorArgb by remember { mutableLongStateOf(initialColorArgb) }
    var sizeRatio by remember { mutableFloatStateOf(initialSizeRatio.coerceIn(0.06f, 0.28f)) }

    DisposableEffect(Unit) {
        onDispose { recorder.release() }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordElapsedMs = 0L
            while (isRecording) {
                delay(250L)
                recordElapsedMs += 250L
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val started = recorder.startRecording()
            if (started != null) {
                isRecording = true
                errorMsg = null
            } else {
                errorMsg = "Could not start recording."
            }
        } else {
            errorMsg = "Microphone permission required."
        }
    }

    val pickAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val imported = copyAudioFromUri(context, uri)
                if (imported != null) {
                    pendingAudio = imported
                    label = imported.label
                    errorMsg = null
                } else {
                    errorMsg = "Could not import audio."
                }
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "pulse"
    )

    val selectedOpacity = extractColorAlpha(selectedColorArgb)
    val selectedColor = Color(selectedColorArgb.toInt())
    val solidAccent = selectedColor.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lightenVoice(solidAccent, 0.18f) }

    Dialog(
        onDismissRequest = {
            if (isRecording) recorder.cancelRecording()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 14.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Compact gradient header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(accentLight, solidAccent)))
                        .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ColorfulVoiceBadge(
                        color = selectedColor,
                        sizePx = with(LocalDensity.current) { 32.dp.toPx() }
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Add Voice",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (isRecording) recorder.cancelRecording()
                        onDismiss()
                    }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Compact segmented mode toggle
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                Triple(0, "Record", Icons.Filled.Mic),
                                Triple(1, "Storage", Icons.Filled.FolderOpen)
                            ).forEach { (idx, title, icon) ->
                                val isSel = tab == idx
                                Surface(
                                    onClick = { if (!isRecording) tab = idx },
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (isSel) MaterialTheme.colorScheme.surface else Color.Transparent,
                                    tonalElevation = if (isSel) 2.dp else 0.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    ) {
                                        Icon(
                                            icon,
                                            contentDescription = null,
                                            tint = if (isSel) solidAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSel) solidAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Compact horizontal recorder / file picker strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (tab == 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .scale(if (isRecording) pulseScale else 1f)
                                        .clip(CircleShape)
                                        .background(if (isRecording) CrimsonError else solidAccent)
                                        .clickable {
                                            if (isRecording) {
                                                val result = recorder.stopRecording()
                                                isRecording = false
                                                if (result != null) {
                                                    pendingAudio = result
                                                    errorMsg = null
                                                } else {
                                                    errorMsg = "Recording too short or failed."
                                                }
                                            } else {
                                                val hasPerm = ContextCompat.checkSelfPermission(
                                                    context, Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (hasPerm) {
                                                    val started = recorder.startRecording()
                                                    if (started != null) {
                                                        pendingAudio = null
                                                        isRecording = true
                                                        errorMsg = null
                                                    } else {
                                                        errorMsg = "Could not start recording."
                                                    }
                                                } else {
                                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                                        contentDescription = if (isRecording) "Stop recording" else "Start recording",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            isRecording -> "Recording… ${formatDurationMs(recordElapsedMs)}"
                                            pendingAudio != null -> "Recorded ${formatDurationMs(pendingAudio!!.durationMs)}"
                                            else -> "Tap mic to record"
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isRecording) CrimsonError else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isRecording) "Tap button to stop" else if (pendingAudio != null) "Ready to place" else "Live voice note",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (pendingAudio != null && !isRecording) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { pickAudioLauncher.launch(arrayOf("audio/*")) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.AudioFile, null, Modifier.size(16.dp), tint = solidAccent)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Browse", color = solidAccent)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    val audio = pendingAudio
                                    Text(
                                        text = audio?.label ?: "No file chosen",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (audio != null) formatDurationMs(audio.durationMs) else "Pick audio from phone",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    errorMsg?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }

                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        placeholder = { Text("Label") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = solidAccent,
                            cursorColor = solidAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    VoiceColorPickerRow(
                        selectedColorArgb = selectedColorArgb,
                        onSelectColor = { selectedColorArgb = it }
                    )

                    // Compact side-by-side Opacity & Size sliders with tiny live badge preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Opacity", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    "${(selectedOpacity * 100f).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = solidAccent
                                )
                            }
                            Slider(
                                value = selectedOpacity,
                                onValueChange = { alpha ->
                                    selectedColorArgb = withColorAlpha(selectedColorArgb, alpha)
                                },
                                valueRange = 0.15f..1f,
                                colors = SliderDefaults.colors(thumbColor = solidAccent, activeTrackColor = solidAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_voice_opacity_slider")
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            val pct = (((sizeRatio - 0.06f) / (0.28f - 0.06f)) * 100f).roundToInt()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Size", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    "$pct%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = solidAccent
                                )
                            }
                            Slider(
                                value = sizeRatio,
                                onValueChange = { sizeRatio = it },
                                valueRange = 0.06f..0.28f,
                                colors = SliderDefaults.colors(thumbColor = solidAccent, activeTrackColor = solidAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_voice_size_slider")
                            )
                        }
                        val previewDp = (22f + ((sizeRatio - 0.06f) / (0.28f - 0.06f)) * 18f).dp
                        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                            ColorfulVoiceBadge(
                                color = selectedColor,
                                sizePx = with(LocalDensity.current) { previewDp.toPx() }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = {
                            if (isRecording) recorder.cancelRecording()
                            onDismiss()
                        }) {
                            Text("Cancel")
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = {
                                val audio = pendingAudio ?: return@Button
                                onSave(audio, selectedColorArgb, sizeRatio, label.trim().ifBlank { "Voice Note" })
                            },
                            enabled = pendingAudio != null && !isRecording,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = solidAccent),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("save_voice_button")
                        ) {
                            Text("Place")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VoicePlayerDialog(
    note: PdfAnnotation,
    onDismiss: () -> Unit,
    onUpdate: (updated: PdfAnnotation) -> Unit,
    onDelete: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var progressMs by remember { mutableLongStateOf(0L) }
    var totalMs by remember { mutableLongStateOf(note.audioDurationMs.coerceAtLeast(0L)) }
    var playerError by remember { mutableStateOf<String?>(null) }

    var label by remember(note.id) { mutableStateOf(note.text.ifBlank { "Voice Note" }) }
    var colorArgb by remember(note.id) { mutableLongStateOf(note.colorArgb) }
    var sizeRatio by remember(note.id) { mutableFloatStateOf(note.audioSizeRatio.coerceIn(0.06f, 0.28f)) }

    val mediaPlayer = remember(note.audioPath) {
        val file = File(note.audioPath)
        if (note.audioPath.isBlank() || !file.exists()) {
            null
        } else {
            runCatching {
                MediaPlayer().apply {
                    setDataSource(file.absolutePath)
                    prepare()
                    totalMs = duration.toLong().coerceAtLeast(totalMs)
                }
            }.getOrNull()
        }
    }

    DisposableEffect(mediaPlayer) {
        mediaPlayer?.setOnCompletionListener {
            isPlaying = false
            progressMs = 0L
        }
        onDispose {
            runCatching { mediaPlayer?.stop() }
            runCatching { mediaPlayer?.release() }
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {
        while (isPlaying && mediaPlayer != null) {
            progressMs = runCatching { mediaPlayer.currentPosition.toLong() }.getOrDefault(progressMs)
            delay(200L)
        }
    }

    val badgeColor = Color(colorArgb.toInt())
    val solidAccent = badgeColor.copy(alpha = 1f)
    val opacity = extractColorAlpha(colorArgb)

    AlertDialog(
        onDismissRequest = {
            onUpdate(note.copy(text = label.trim().ifBlank { "Voice Note" }, colorArgb = colorArgb, audioSizeRatio = sizeRatio))
            onDismiss()
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = label.ifBlank { "Voice Note" },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (mediaPlayer == null) {
                    Text(
                        text = "Audio file not found on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledIconButton(
                                    onClick = {
                                        runCatching {
                                            if (isPlaying) {
                                                mediaPlayer.pause()
                                                isPlaying = false
                                            } else {
                                                mediaPlayer.start()
                                                isPlaying = true
                                            }
                                            playerError = null
                                        }.onFailure {
                                            playerError = it.localizedMessage ?: "Playback failed"
                                            isPlaying = false
                                        }
                                    },
                                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = solidAccent),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        tint = Color.White
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Slider(
                                        value = progressMs.toFloat().coerceIn(0f, totalMs.coerceAtLeast(1L).toFloat()),
                                        onValueChange = { pos ->
                                            progressMs = pos.toLong()
                                            runCatching { mediaPlayer.seekTo(pos.toInt()) }
                                        },
                                        valueRange = 0f..totalMs.coerceAtLeast(1L).toFloat(),
                                        colors = SliderDefaults.colors(thumbColor = solidAccent, activeTrackColor = solidAccent)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(formatDurationMs(progressMs), style = MaterialTheme.typography.labelSmall)
                                        Text(formatDurationMs(totalMs), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            playerError?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Badge Color", style = MaterialTheme.typography.labelLarge)
                VoiceColorPickerRow(
                    selectedColorArgb = colorArgb,
                    onSelectColor = { colorArgb = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Opacity ${(opacity * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = opacity,
                            onValueChange = { alpha ->
                                colorArgb = withColorAlpha(colorArgb, alpha)
                            },
                            valueRange = 0.15f..1f,
                            colors = SliderDefaults.colors(thumbColor = solidAccent, activeTrackColor = solidAccent)
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Size ${(sizeRatio * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = sizeRatio,
                            onValueChange = { sizeRatio = it },
                            valueRange = 0.06f..0.28f,
                            colors = SliderDefaults.colors(thumbColor = solidAccent, activeTrackColor = solidAccent)
                        )
                    }
                }

                Text(
                    text = "Long-press the icon on the PDF to move or resize it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onUpdate(note.copy(text = label.trim().ifBlank { "Voice Note" }, colorArgb = colorArgb, audioSizeRatio = sizeRatio))
                    onDismiss()
                }
            ) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDelete,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.DeleteOutline, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Delete")
            }
        }
    )
}
