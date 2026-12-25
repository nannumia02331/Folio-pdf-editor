package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInFull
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.AudioAssetResult
import com.example.audio.VoiceRecorderManager
import com.example.audio.copyAudioFromUri
import com.example.audio.formatDurationMs
import com.example.model.PdfAnnotation
import com.example.model.VoiceBadgeColors
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ColorfulVoiceBadge(
    color: Color,
    sizePx: Float,
    durationMs: Long = 0L,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val diameterDp = with(density) { sizePx.toDp() }.coerceIn(28.dp, 132.dp)
    val lighterColor = remember(color) {
        Color(
            red = (color.red + 0.22f).coerceAtMost(1f),
            green = (color.green + 0.22f).coerceAtMost(1f),
            blue = (color.blue + 0.22f).coerceAtMost(1f),
            alpha = 1f
        )
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(diameterDp)
                .shadow(elevation = if (isSelected) 10.dp else 6.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(lighterColor, color)))
                .border(
                    width = if (isSelected) 3.dp else 2.dp,
                    color = Color.White,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Mic,
                contentDescription = "Voice annotation",
                tint = Color.White,
                modifier = Modifier.size(diameterDp * 0.54f)
            )
        }
        if (durationMs > 0L) {
            Surface(
                color = color,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = formatDurationMs(durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun AudioNoteOverlayLayer(
    audioNotes: List<PdfAnnotation>,
    pageSizePx: IntSize,
    selectedNoteId: String?,
    allowDirectMove: Boolean,
    onSelectNote: (String?) -> Unit,
    onOpenPlayer: (PdfAnnotation) -> Unit,
    onUpdateNoteTransform: (noteId: String, newX: Float, newY: Float, newSizeRatio: Float) -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (pageSizePx.width <= 1 || pageSizePx.height <= 1) return

    Box(modifier = modifier.fillMaxSize()) {
        audioNotes.forEach { note ->
            val isSelected = note.id == selectedNoteId
            var localX by remember(note.id, note.x1) { mutableFloatStateOf(note.x1) }
            var localY by remember(note.id, note.y1) { mutableFloatStateOf(note.y1) }
            var localSize by remember(note.id, note.audioSizeRatio) { mutableFloatStateOf(note.audioSizeRatio) }

            val diameterPx = (localSize * pageSizePx.width).coerceIn(56f, pageSizePx.width * 0.32f)
            val badgeContainerSizePx = diameterPx
            val halfPx = badgeContainerSizePx / 2f
            val density = LocalDensity.current
            val handleSizePx = with(density) { 26.dp.toPx() }
            val extraBottomForLabelPx = if (note.audioDurationMs > 0L) with(density) { 20.dp.toPx() } else 0f

            val baseColor = Color(note.colorArgb.toInt())

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (localX * pageSizePx.width - halfPx).roundToInt(),
                            y = (localY * pageSizePx.height - halfPx).roundToInt()
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .then(
                            if (allowDirectMove) {
                                Modifier.pointerInput(note.id, pageSizePx) {
                                    detectDragGestures(
                                        onDragStart = {
                                            onSelectNote(note.id)
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            localX = (localX + dragAmount.x / pageSizePx.width.coerceAtLeast(1))
                                                .coerceIn(0.05f, 0.95f)
                                            localY = (localY + dragAmount.y / pageSizePx.height.coerceAtLeast(1))
                                                .coerceIn(0.04f, 0.96f)
                                        },
                                        onDragEnd = {
                                            onUpdateNoteTransform(note.id, localX, localY, localSize)
                                        }
                                    )
                                }
                            } else Modifier
                        )
                        .pointerInput(note.id, allowDirectMove) {
                            detectTapGestures(
                                onTap = {
                                    onSelectNote(note.id)
                                    onOpenPlayer(note)
                                }
                            )
                        }
                ) {
                    ColorfulVoiceBadge(
                        color = baseColor,
                        sizePx = diameterPx,
                        durationMs = note.audioDurationMs,
                        isSelected = isSelected
                    )
                }

                // Live corner resize handle when selected or directly moving
                if (isSelected && allowDirectMove) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (diameterPx - handleSizePx * 0.45f).roundToInt(),
                                    y = (diameterPx - handleSizePx * 0.45f).roundToInt()
                                )
                            }
                            .size(26.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.5.dp, baseColor, CircleShape)
                            .pointerInput(note.id, pageSizePx) {
                                detectDragGestures(
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val delta = max(dragAmount.x, dragAmount.y) / pageSizePx.width.coerceAtLeast(1)
                                        val rawDelta = (dragAmount.x + dragAmount.y) * 0.6f / pageSizePx.width.coerceAtLeast(1)
                                        val applied = if (kotlin.math.abs(rawDelta) > 0f) rawDelta else delta
                                        localSize = (localSize + applied).coerceIn(0.06f, 0.28f)
                                    },
                                    onDragEnd = {
                                        onUpdateNoteTransform(note.id, localX, localY, localSize)
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInFull,
                            contentDescription = "Resize voice icon",
                            tint = baseColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    // Quick tiny delete badge at top-right when selected
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (diameterPx - handleSizePx * 0.45f).roundToInt(),
                                    y = (-handleSizePx * 0.35f).roundToInt()
                                )
                            }
                            .size(22.dp)
                            .shadow(3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(CrimsonError)
                            .border(1.dp, Color.White, CircleShape)
                            .clickable { onDeleteNote(note.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Remove voice icon",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            // keep compiler happy if unused
            if (extraBottomForLabelPx < -1f) Spacer(Modifier.height(0.dp))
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
                errorMsg = "Could not start microphone recording."
            }
        } else {
            errorMsg = "Microphone permission is required to record voice notes."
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
                    errorMsg = "Could not import audio file."
                }
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "pulse"
    )

    val selectedColor = Color(selectedColorArgb.toInt())

    AlertDialog(
        onDismissRequest = {
            if (isRecording) recorder.cancelRecording()
            onDismiss()
        },
        title = { Text("Add Voice / Audio Icon") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TabRow(selectedTabIndex = tab) {
                    Tab(
                        selected = tab == 0,
                        onClick = { if (!isRecording) tab = 0 },
                        text = { Text("Record") },
                        icon = { Icon(Icons.Filled.Mic, null, Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = tab == 1,
                        onClick = { if (!isRecording) tab = 1 },
                        text = { Text("Phone Audio") },
                        icon = { Icon(Icons.Filled.FolderOpen, null, Modifier.size(18.dp)) }
                    )
                }

                if (tab == 0) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .scale(if (isRecording) pulseScale else 1f)
                                    .clip(CircleShape)
                                    .background(if (isRecording) CrimsonError else selectedColor)
                                    .clickable {
                                        if (isRecording) {
                                            val result = recorder.stopRecording()
                                            isRecording = false
                                            if (result != null) {
                                                pendingAudio = result
                                                errorMsg = null
                                            } else {
                                                errorMsg = "Recording was too short or failed."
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
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Text(
                                text = when {
                                    isRecording -> "Recording… ${formatDurationMs(recordElapsedMs)} (Tap to stop)"
                                    pendingAudio != null -> "Recorded ${formatDurationMs(pendingAudio!!.durationMs)}"
                                    else -> "Tap mic to record audio note"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (isRecording) CrimsonError else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Filled.AudioFile,
                                contentDescription = null,
                                tint = selectedColor,
                                modifier = Modifier.size(36.dp)
                            )
                            OutlinedButton(
                                onClick = { pickAudioLauncher.launch(arrayOf("audio/*")) }
                            ) {
                                Icon(Icons.Filled.FolderOpen, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Choose Audio from Storage")
                            }
                            pendingAudio?.let { audio ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "${audio.label} (${formatDurationMs(audio.durationMs)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                errorMsg?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Voice note label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Icon Color", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VoiceBadgeColors.forEach { argb ->
                        val c = Color(argb.toInt())
                        val isSel = argb == selectedColorArgb
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (isSel) 3.dp else 1.dp,
                                    color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorArgb = argb }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Icon Size: ${(sizeRatio * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = sizeRatio,
                            onValueChange = { sizeRatio = it },
                            valueRange = 0.06f..0.28f
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    ColorfulVoiceBadge(
                        color = selectedColor,
                        sizePx = with(LocalDensity.current) { (26 + sizeRatio * 120).dp.toPx() }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val audio = pendingAudio ?: return@Button
                    onSave(audio, selectedColorArgb, sizeRatio, label.trim().ifBlank { "Voice Note" })
                },
                enabled = pendingAudio != null && !isRecording
            ) {
                Text("Place Icon")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (isRecording) recorder.cancelRecording()
                onDismiss()
            }) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun VoicePlayerDialog(
    note: PdfAnnotation,
    onDismiss: () -> Unit,
    onUpdate: (updated: PdfAnnotation) -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (mediaPlayer == null) {
                    Text(
                        text = "Audio file not found on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = badgeColor),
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
                                        valueRange = 0f..totalMs.coerceAtLeast(1L).toFloat()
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
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VoiceBadgeColors.forEach { argb ->
                        val c = Color(argb.toInt())
                        val isSel = argb == colorArgb
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (isSel) 3.dp else 1.dp,
                                    color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { colorArgb = argb }
                        )
                    }
                }

                Column {
                    Text(
                        text = "Icon Size: ${(sizeRatio * 100).roundToInt()}% (or drag corner handle)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = sizeRatio,
                        onValueChange = { sizeRatio = it },
                        valueRange = 0.06f..0.28f
                    )
                }

                Text(
                    text = "Tip: Drag the colorful mic icon anywhere on the PDF page to move it.",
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
    // keep context import clean
    val _unused = context
}
