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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.audio.AudioAssetResult
import com.example.audio.VoiceRecorderManager
import com.example.audio.copyAudioFromUri
import com.example.audio.formatDurationMs
import com.example.model.AudioBarPosition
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

enum class VoicePlaybackState { IDLE, PLAYING, PAUSED }

class InlineVoicePlayerController {
    var activeNoteId by mutableStateOf<String?>(null)
        private set
    var activeColorArgb by mutableLongStateOf(0xFFE05219L)
        private set
    var playbackState by mutableStateOf(VoicePlaybackState.IDLE)
        private set
    var positionMs by mutableLongStateOf(0L)
        private set
    var durationMs by mutableLongStateOf(0L)
        private set

    private var mediaPlayer: MediaPlayer? = null
    private var activePath: String = ""
    private var pausedPosMs: Int = 0

    fun stateFor(noteId: String): VoicePlaybackState =
        if (activeNoteId == noteId) playbackState else VoicePlaybackState.IDLE

    fun togglePlayPause(note: PdfAnnotation) {
        if (activeNoteId == note.id) {
            val mp = mediaPlayer
            if (mp != null && activePath == note.audioPath) {
                when (playbackState) {
                    VoicePlaybackState.PLAYING -> {
                        runCatching {
                            pausedPosMs = mp.currentPosition
                            positionMs = pausedPosMs.toLong().coerceIn(0L, durationMs.coerceAtLeast(1L))
                            mp.pause()
                            playbackState = VoicePlaybackState.PAUSED
                        }.onFailure {
                            releaseInternal()
                        }
                    }
                    VoicePlaybackState.PAUSED -> {
                        runCatching {
                            if (pausedPosMs > 0) mp.seekTo(pausedPosMs)
                            mp.start()
                            playbackState = VoicePlaybackState.PLAYING
                        }.onFailure {
                            startFresh(note)
                        }
                    }
                    VoicePlaybackState.IDLE -> startFresh(note)
                }
                return
            }
        }
        startFresh(note)
    }

    fun refreshProgress() {
        val mp = mediaPlayer ?: return
        if (playbackState != VoicePlaybackState.PLAYING) return
        runCatching {
            val total = durationMs.coerceAtLeast(1L)
            positionMs = mp.currentPosition.toLong().coerceIn(0L, total)
        }
    }

    fun seekToFraction(fraction: Float) {
        val total = durationMs
        if (total <= 0L) return
        val targetMs = (fraction.coerceIn(0f, 1f) * total.toFloat()).roundToInt().toLong().coerceIn(0L, total)
        seekTo(targetMs)
    }

    fun seekTo(targetMs: Long) {
        val mp = mediaPlayer ?: return
        val total = durationMs.coerceAtLeast(1L)
        val clamped = targetMs.coerceIn(0L, total)
        pausedPosMs = clamped.toInt()
        positionMs = clamped
        runCatching {
            mp.seekTo(clamped.toInt())
        }
    }

    private fun startFresh(note: PdfAnnotation) {
        releaseInternal()
        val path = note.audioPath
        val file = File(path)
        if (path.isBlank() || !file.exists()) return
        val noteId = note.id
        val created = runCatching {
            MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    if (activeNoteId == noteId) {
                        pausedPosMs = 0
                        positionMs = 0L
                        playbackState = VoicePlaybackState.IDLE
                    }
                }
                setOnErrorListener { _, _, _ ->
                    if (activeNoteId == noteId) {
                        releaseInternal()
                    }
                    true
                }
                prepare()
                start()
            }
        }.getOrNull() ?: return

        mediaPlayer = created
        activePath = path
        activeNoteId = noteId
        activeColorArgb = note.colorArgb
        pausedPosMs = 0
        positionMs = 0L
        durationMs = runCatching { created.duration.toLong() }.getOrDefault(0L)
            .coerceAtLeast(note.audioDurationMs.coerceAtLeast(1L))
        playbackState = VoicePlaybackState.PLAYING
    }

    private fun releaseInternal() {
        val mp = mediaPlayer
        mediaPlayer = null
        activePath = ""
        activeNoteId = null
        pausedPosMs = 0
        positionMs = 0L
        durationMs = 0L
        playbackState = VoicePlaybackState.IDLE
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
    }

    fun release() {
        releaseInternal()
    }
}

@Composable
fun rememberInlineVoicePlayerController(): InlineVoicePlayerController {
    val controller = remember { InlineVoicePlayerController() }
    LaunchedEffect(controller.playbackState, controller.activeNoteId) {
        while (controller.playbackState == VoicePlaybackState.PLAYING && controller.activeNoteId != null) {
            controller.refreshProgress()
            delay(100L)
        }
    }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}

@Composable
fun ColorfulVoiceBadge(
    color: Color,
    sizePx: Float,
    showCircle: Boolean = true,
    isTransforming: Boolean = false,
    playbackState: VoicePlaybackState = VoicePlaybackState.IDLE,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val diameterDp = with(density) { sizePx.toDp() }.coerceIn(14.dp, 132.dp)
    val lighterColor = remember(color) { lightenVoice(color, 0.22f) }
    val scale by animateFloatAsState(
        targetValue = if (isTransforming) 1.12f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "voice_badge_scale"
    )
    val badgeIcon = when (playbackState) {
        VoicePlaybackState.PLAYING -> Icons.Filled.Pause
        VoicePlaybackState.PAUSED -> Icons.Filled.PlayArrow
        VoicePlaybackState.IDLE -> Icons.Filled.Mic
    }

    if (showCircle) {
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
                imageVector = badgeIcon,
                contentDescription = when (playbackState) {
                    VoicePlaybackState.PLAYING -> "Pause voice note"
                    VoicePlaybackState.PAUSED -> "Resume voice note"
                    VoicePlaybackState.IDLE -> "Play voice note"
                },
                tint = Color.White.copy(alpha = color.alpha.coerceIn(0.55f, 1f)),
                modifier = Modifier.size(diameterDp * 0.54f)
            )
        }
    } else {
        // Pure colorful mic/play/pause icon without circle background
        Box(
            modifier = modifier
                .scale(scale)
                .size(diameterDp)
                .then(
                    if (isTransforming) {
                        Modifier.border(
                            width = 2.dp,
                            color = color.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = badgeIcon,
                contentDescription = null,
                tint = Color.White.copy(alpha = (color.alpha * 0.75f).coerceIn(0.2f, 0.85f)),
                modifier = Modifier
                    .size(diameterDp * 0.88f)
                    .offset(x = 0.8.dp, y = 0.8.dp)
            )
            Icon(
                imageVector = badgeIcon,
                contentDescription = when (playbackState) {
                    VoicePlaybackState.PLAYING -> "Pause voice note"
                    VoicePlaybackState.PAUSED -> "Resume voice note"
                    VoicePlaybackState.IDLE -> "Play voice note"
                },
                tint = color,
                modifier = Modifier.size(diameterDp * 0.84f)
            )
        }
    }
}

@Composable
fun VerticalAudioDurationBar(
    voicePlayer: InlineVoicePlayerController,
    modifier: Modifier = Modifier
) {
    AudioDurationBar(
        voicePlayer = voicePlayer,
        position = AudioBarPosition.RIGHT,
        modifier = modifier
    )
}

@Composable
fun AudioDurationBar(
    voicePlayer: InlineVoicePlayerController,
    position: AudioBarPosition,
    modifier: Modifier = Modifier
) {
    if (position == AudioBarPosition.OFF) return
    val active = voicePlayer.activeNoteId != null &&
        voicePlayer.playbackState != VoicePlaybackState.IDLE &&
        voicePlayer.durationMs > 0L
    if (!active) return

    val accent = Color(voicePlayer.activeColorArgb.toInt()).copy(alpha = 1f)
    val totalMs = voicePlayer.durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val edgePadPx = with(density) { 10.dp.toPx() }

    val progressFraction = if (isDragging) {
        dragFraction
    } else {
        (voicePlayer.positionMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
    }
    val displayPosMs = (progressFraction * totalMs.toFloat()).roundToInt().toLong().coerceIn(0L, totalMs)
    val isVertical = position == AudioBarPosition.LEFT || position == AudioBarPosition.RIGHT

    if (isVertical) {
        val isLeft = position == AudioBarPosition.LEFT
        var trackHeightPx by remember { mutableFloatStateOf(1f) }

        fun yToFraction(y: Float): Float {
            val usable = (trackHeightPx - edgePadPx * 2f).coerceAtLeast(1f)
            return ((y - edgePadPx) / usable).coerceIn(0f, 1f)
        }

        val trackBox: @Composable () -> Unit = {
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .fillMaxHeight()
                    .onSizeChanged { trackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                    .pointerInput(voicePlayer.activeNoteId, totalMs, position) {
                        detectTapGestures { offset ->
                            val frac = yToFraction(offset.y)
                            dragFraction = frac
                            voicePlayer.seekToFraction(frac)
                        }
                    }
                    .pointerInput(voicePlayer.activeNoteId, totalMs, position) {
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                val frac = yToFraction(offset.y)
                                dragFraction = frac
                                voicePlayer.seekToFraction(frac)
                            },
                            onVerticalDrag = { change, _ ->
                                change.consume()
                                val frac = yToFraction(change.position.y)
                                dragFraction = frac
                                voicePlayer.seekToFraction(frac)
                            },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false }
                        )
                    }
                    .testTag("vertical_audio_duration_bar"),
                contentAlignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(24.dp)
                        .padding(start = if (isLeft) 4.dp else 0.dp, end = if (isLeft) 0.dp else 4.dp)
                ) {
                    val trackW = if (isDragging) 6.dp.toPx() else 4.5.dp.toPx()
                    val topY = edgePadPx
                    val bottomY = (size.height - edgePadPx).coerceAtLeast(topY + 1f)
                    val usableH = bottomY - topY
                    val centerX = if (isLeft) trackW / 2f + 4.dp.toPx() else size.width - trackW / 2f - 4.dp.toPx()
                    val fillBottomY = topY + usableH * progressFraction
                    val cr = CornerRadius(trackW / 2f, trackW / 2f)

                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.7f),
                        topLeft = Offset(centerX - trackW / 2f - 1.dp.toPx(), topY - 1.dp.toPx()),
                        size = Size(trackW + 2.dp.toPx(), usableH + 2.dp.toPx()),
                        cornerRadius = CornerRadius(trackW, trackW)
                    )
                    drawRoundRect(
                        color = Color(0x6622262E),
                        topLeft = Offset(centerX - trackW / 2f, topY),
                        size = Size(trackW, usableH),
                        cornerRadius = cr
                    )
                    if (fillBottomY > topY) {
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(centerX - trackW / 2f, topY),
                            size = Size(trackW, (fillBottomY - topY).coerceAtLeast(trackW)),
                            cornerRadius = cr
                        )
                    }
                    val thumbRadius = if (isDragging) 9.dp.toPx() else 6.5.dp.toPx()
                    drawCircle(
                        color = Color.White,
                        radius = thumbRadius + 1.5.dp.toPx(),
                        center = Offset(centerX, fillBottomY)
                    )
                    drawCircle(
                        color = accent,
                        radius = thumbRadius,
                        center = Offset(centerX, fillBottomY)
                    )
                }
            }
        }

        val timePill: @Composable () -> Unit = {
            if (isDragging) {
                val usableDp = with(density) { (trackHeightPx - edgePadPx * 2f).coerceAtLeast(1f).toDp() }
                val thumbOffsetDp = with(density) {
                    (edgePadPx + progressFraction * (trackHeightPx - edgePadPx * 2f).coerceAtLeast(1f) - trackHeightPx / 2f).toDp()
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .offset(y = thumbOffsetDp.coerceIn(-(usableDp / 2f), usableDp / 2f))
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = "${formatDurationMs(displayPosMs)} / ${formatDurationMs(totalMs)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = modifier
                .fillMaxHeight()
                .semantics {
                    contentDescription = "Audio playback progress ${formatDurationMs(displayPosMs)} of ${formatDurationMs(totalMs)}"
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLeft) {
                trackBox()
                timePill()
            } else {
                timePill()
                trackBox()
            }
        }
    } else {
        // Horizontal audio bar for TOP, BOTTOM, and CENTER positions
        val isTop = position == AudioBarPosition.TOP
        var trackWidthPx by remember { mutableFloatStateOf(1f) }

        fun xToFraction(x: Float): Float {
            val usable = (trackWidthPx - edgePadPx * 2f).coerceAtLeast(1f)
            return ((x - edgePadPx) / usable).coerceIn(0f, 1f)
        }

        val trackBox: @Composable () -> Unit = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(voicePlayer.activeNoteId, totalMs, position) {
                        detectTapGestures { offset ->
                            val frac = xToFraction(offset.x)
                            dragFraction = frac
                            voicePlayer.seekToFraction(frac)
                        }
                    }
                    .pointerInput(voicePlayer.activeNoteId, totalMs, position) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                val frac = xToFraction(offset.x)
                                dragFraction = frac
                                voicePlayer.seekToFraction(frac)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val frac = xToFraction(change.position.x)
                                dragFraction = frac
                                voicePlayer.seekToFraction(frac)
                            },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false }
                        )
                    }
                    .testTag("horizontal_audio_duration_bar"),
                contentAlignment = when (position) {
                    AudioBarPosition.TOP -> Alignment.TopCenter
                    AudioBarPosition.BOTTOM -> Alignment.BottomCenter
                    else -> Alignment.Center
                }
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .padding(top = if (isTop) 4.dp else 0.dp, bottom = if (position == AudioBarPosition.BOTTOM) 4.dp else 0.dp)
                ) {
                    val trackH = if (isDragging) 6.dp.toPx() else 4.5.dp.toPx()
                    val leftX = edgePadPx
                    val rightX = (size.width - edgePadPx).coerceAtLeast(leftX + 1f)
                    val usableW = rightX - leftX
                    val centerY = when (position) {
                        AudioBarPosition.TOP -> trackH / 2f + 4.dp.toPx()
                        AudioBarPosition.BOTTOM -> size.height - trackH / 2f - 4.dp.toPx()
                        else -> size.height / 2f
                    }
                    val fillRightX = leftX + usableW * progressFraction
                    val cr = CornerRadius(trackH / 2f, trackH / 2f)

                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.7f),
                        topLeft = Offset(leftX - 1.dp.toPx(), centerY - trackH / 2f - 1.dp.toPx()),
                        size = Size(usableW + 2.dp.toPx(), trackH + 2.dp.toPx()),
                        cornerRadius = CornerRadius(trackH, trackH)
                    )
                    drawRoundRect(
                        color = Color(0x6622262E),
                        topLeft = Offset(leftX, centerY - trackH / 2f),
                        size = Size(usableW, trackH),
                        cornerRadius = cr
                    )
                    if (fillRightX > leftX) {
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(leftX, centerY - trackH / 2f),
                            size = Size((fillRightX - leftX).coerceAtLeast(trackH), trackH),
                            cornerRadius = cr
                        )
                    }
                    val thumbRadius = if (isDragging) 9.dp.toPx() else 6.5.dp.toPx()
                    drawCircle(
                        color = Color.White,
                        radius = thumbRadius + 1.5.dp.toPx(),
                        center = Offset(fillRightX, centerY)
                    )
                    drawCircle(
                        color = accent,
                        radius = thumbRadius,
                        center = Offset(fillRightX, centerY)
                    )
                }
            }
        }

        val timePill: @Composable () -> Unit = {
            if (isDragging) {
                val usableDp = with(density) { (trackWidthPx - edgePadPx * 2f).coerceAtLeast(1f).toDp() }
                val thumbOffsetDp = with(density) {
                    (edgePadPx + progressFraction * (trackWidthPx - edgePadPx * 2f).coerceAtLeast(1f) - trackWidthPx / 2f).toDp()
                }
                val maxShift = (usableDp / 2f - 36.dp).coerceAtLeast(0.dp)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .offset(x = thumbOffsetDp.coerceIn(-maxShift, maxShift))
                        .padding(vertical = 2.dp)
                ) {
                    Text(
                        text = "${formatDurationMs(displayPosMs)} / ${formatDurationMs(totalMs)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Column(
            modifier = modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "Audio playback progress ${formatDurationMs(displayPosMs)} of ${formatDurationMs(totalMs)}"
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isTop) {
                trackBox()
                timePill()
            } else {
                timePill()
                trackBox()
            }
        }
    }
}

@Composable
fun AudioNoteOverlayLayer(
    audioNotes: List<PdfAnnotation>,
    pageSizePx: IntSize,
    transformingNoteId: String?,
    onStartTransform: (String) -> Unit,
    onUpdateNoteTransform: (noteId: String, newX: Float, newY: Float, newSizeRatio: Float) -> Unit,
    modifier: Modifier = Modifier,
    isTalToolActive: Boolean = false,
    voicePlayer: InlineVoicePlayerController? = null,
    onOpenPlayer: ((PdfAnnotation) -> Unit)? = null
) {
    if (pageSizePx.width <= 1 || pageSizePx.height <= 1) return
    val haptic = LocalHapticFeedback.current

    val density = LocalDensity.current
    Box(modifier = modifier.fillMaxSize()) {
        audioNotes.forEach { note ->
            val isTransforming = note.id == transformingNoteId
            var localX by remember(note.id, note.x1) { mutableFloatStateOf(note.x1) }
            var localY by remember(note.id, note.y1) { mutableFloatStateOf(note.y1) }
            var localSize by remember(note.id, note.audioSizeRatio) {
                mutableFloatStateOf(note.audioSizeRatio.coerceIn(0.028f, 0.28f))
            }
            val currentIsTransforming by androidx.compose.runtime.rememberUpdatedState(isTransforming)
            val currentOnStartTransform by androidx.compose.runtime.rememberUpdatedState(onStartTransform)
            val currentNote by androidx.compose.runtime.rememberUpdatedState(note)
            val playbackState = voicePlayer?.stateFor(note.id) ?: VoicePlaybackState.IDLE

            val diameterPx = (localSize * pageSizePx.width).coerceIn(
                with(density) { 12.dp.toPx() },
                pageSizePx.width * 0.32f
            )
            val halfPx = diameterPx / 2f
            val baseColor = Color(note.colorArgb.toInt())
            val canTransformNow = isTransforming || isTalToolActive

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (localX * pageSizePx.width - halfPx).roundToInt(),
                            y = (localY * pageSizePx.height - halfPx).roundToInt()
                        )
                    }
                    .then(
                        if (canTransformNow) {
                            Modifier.pointerInput(note.id, pageSizePx, isTalToolActive) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    if (!currentIsTransforming) {
                                        currentOnStartTransform(note.id)
                                    }
                                    val nextX = (localX + pan.x / pageSizePx.width.coerceAtLeast(1))
                                        .coerceIn(0.03f, 0.97f)
                                    val nextY = (localY + pan.y / pageSizePx.height.coerceAtLeast(1))
                                        .coerceIn(0.03f, 0.97f)
                                    val nextSize = (localSize * zoom).coerceIn(0.028f, 0.28f)
                                    localX = nextX
                                    localY = nextY
                                    localSize = nextSize
                                    onUpdateNoteTransform(note.id, nextX, nextY, nextSize)
                                }
                            }
                        } else Modifier
                    )
                    .pointerInput(note.id, isTransforming, isTalToolActive, voicePlayer) {
                        detectTapGestures(
                            onTap = {
                                if (isTalToolActive) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentOnStartTransform(note.id)
                                } else if (voicePlayer != null) {
                                    voicePlayer.togglePlayPause(currentNote)
                                } else {
                                    onOpenPlayer?.invoke(currentNote)
                                }
                            },
                            onLongPress = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                currentOnStartTransform(note.id)
                            }
                        )
                    }
            ) {
                ColorfulVoiceBadge(
                    color = baseColor,
                    sizePx = diameterPx,
                    showCircle = note.showCircleBackground,
                    isTransforming = isTransforming,
                    playbackState = playbackState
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
        ColorPickerCircleButton(
            currentColor = Color(currentRgb.toInt()),
            isCustomSelected = VoiceBadgeColors.none { stripColorAlpha(it) == currentRgb },
            diameter = 28.dp,
            enforceMinTouchTarget = true,
            testTag = "voice_settings_color_picker_circle",
            onColorPicked = { picked ->
                onSelectColor(withColorAlpha(picked.toArgb().toLong() and 0xFFFFFFFFL, currentAlpha))
            }
        )
    }
}

@Composable
fun VoiceOpacitySliderRow(
    opacity: Float,
    accentColor: Color,
    onOpacityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val solidAccent = remember(accentColor) { accentColor.copy(alpha = 1f) }
    var localOpacity by remember { mutableFloatStateOf(opacity.coerceIn(0.05f, 1f)) }
    LaunchedEffect(opacity) {
        localOpacity = opacity.coerceIn(0.05f, 1f)
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Opacity",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = "${(localOpacity * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = solidAccent
            )
        }
        SlimSlider(
            value = localOpacity,
            onValueChange = {
                localOpacity = it
                onOpacityChange(it)
            },
            onValueChangeFinished = { onOpacityChange(localOpacity) },
            valueRange = 0.05f..1f,
            activeColor = solidAccent,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("voice_opacity_slider")
        )
    }
}

@Composable
fun VoiceSizeSliderRow(
    sizeRatio: Float,
    accentColor: Color,
    onSizeChange: (Float) -> Unit,
    showCircle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val minR = 0.028f
    val maxR = 0.28f
    var localRatio by remember { mutableFloatStateOf(sizeRatio.coerceIn(minR, maxR)) }
    LaunchedEffect(sizeRatio) {
        localRatio = sizeRatio.coerceIn(minR, maxR)
    }
    val density = LocalDensity.current
    val previewPx = with(density) { (16f + ((localRatio - minR) / (maxR - minR)) * 40f).dp.toPx() }
    val pct = (((localRatio - minR) / (maxR - minR)) * 100f).roundToInt().coerceIn(0, 100)
    val solidAccent = remember(accentColor) { accentColor.copy(alpha = 1f) }
    val step = (maxR - minR) * 0.05f

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Icon Size",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = solidAccent
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        val next = (localRatio - step).coerceIn(minR, maxR)
                        localRatio = next
                        onSizeChange(next)
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("−", style = MaterialTheme.typography.titleMedium, color = solidAccent)
                }
                SlimSlider(
                    value = localRatio,
                    onValueChange = { localRatio = it },
                    onValueChangeFinished = { onSizeChange(localRatio) },
                    valueRange = minR..maxR,
                    activeColor = solidAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("voice_size_slider")
                )
                TextButton(
                    onClick = {
                        val next = (localRatio + step).coerceIn(minR, maxR)
                        localRatio = next
                        onSizeChange(next)
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("+", style = MaterialTheme.typography.titleMedium, color = solidAccent)
                }
            }
        }
        Box(
            modifier = Modifier.size(58.dp),
            contentAlignment = Alignment.Center
        ) {
            ColorfulVoiceBadge(
                color = accentColor,
                sizePx = previewPx,
                showCircle = showCircle
            )
        }
    }
}

@Composable
fun AddVoiceNoteDialog(
    initialColorArgb: Long,
    initialSizeRatio: Float,
    onDismiss: () -> Unit,
    onSave: (audio: AudioAssetResult, colorArgb: Long, sizeRatio: Float, showCircle: Boolean, label: String) -> Unit,
    initialShowCircle: Boolean = true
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
    var sizeRatio by remember { mutableFloatStateOf(initialSizeRatio.coerceIn(0.028f, 0.28f)) }
    var showCircle by remember(initialShowCircle) { mutableStateOf(initialShowCircle) }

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
                pendingAudio = null
                isRecording = true
                errorMsg = null
            } else {
                errorMsg = "Could not start recording."
            }
        } else {
            errorMsg = "Mic permission required."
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

    fun toggleRecording() {
        if (isRecording) {
            val result = recorder.stopRecording()
            isRecording = false
            if (result != null) {
                pendingAudio = result
                label = "Voice Note"
                errorMsg = null
            } else {
                errorMsg = "Recording too short."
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
    }

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "pulse"
    )

    val selectedOpacity = extractColorAlpha(selectedColorArgb)
    val selectedColor = Color(selectedColorArgb.toInt())
    val solidAccent = selectedColor.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lightenVoice(solidAccent, 0.2f) }
    val sizePct = (((sizeRatio - 0.028f) / (0.28f - 0.028f)) * 100f).roundToInt().coerceIn(0, 100)
    val currentRgb = stripColorAlpha(selectedColorArgb)
    val currentAlpha = extractColorAlpha(selectedColorArgb)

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
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.4.dp,
                brush = Brush.linearGradient(listOf(solidAccent.copy(alpha = 0.72f), accentLight.copy(alpha = 0.48f)))
            ),
            tonalElevation = 5.dp,
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(solidAccent.copy(alpha = 0.11f), MaterialTheme.colorScheme.surface, accentLight.copy(alpha = 0.05f))
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(Brush.horizontalGradient(listOf(solidAccent, accentLight, solidAccent.copy(alpha = 0.7f))))
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 3.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Row 1: Segmented Pill Switch + bare ✘ close (Record starts/stops directly when in Record mode!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f)
                        ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isRecordTab = tab == 0
                            val recordActiveColor = if (isRecording) CrimsonError else solidAccent
                            Surface(
                                onClick = {
                                    if (tab != 0) {
                                        tab = 0
                                    } else {
                                        toggleRecording()
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = when {
                                    isRecording -> CrimsonError.copy(alpha = 0.14f)
                                    isRecordTab -> MaterialTheme.colorScheme.surface
                                    else -> Color.Transparent
                                },
                                border = if (isRecordTab) {
                                    androidx.compose.foundation.BorderStroke(1.5.dp, recordActiveColor.copy(alpha = 0.75f))
                                } else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .testTag("voice_record_switch")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                                        contentDescription = if (isRecording) "Stop recording" else "Record audio",
                                        tint = if (isRecordTab || isRecording) recordActiveColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(17.dp)
                                            .scale(if (isRecording) pulseScale else 1f)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = when {
                                            isRecording -> formatDurationMs(recordElapsedMs)
                                            isRecordTab && pendingAudio != null -> "Record"
                                            else -> "Record"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (isRecordTab) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isRecordTab || isRecording) recordActiveColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }

                            val isStorageTab = tab == 1
                            Surface(
                                onClick = {
                                    if (!isRecording) {
                                        tab = 1
                                        pickAudioLauncher.launch(arrayOf("audio/*"))
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isStorageTab) MaterialTheme.colorScheme.surface else Color.Transparent,
                                border = if (isStorageTab) {
                                    androidx.compose.foundation.BorderStroke(1.5.dp, solidAccent.copy(alpha = 0.75f))
                                } else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .testTag("voice_storage_switch")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FolderOpen,
                                        contentDescription = "Choose audio from storage",
                                        tint = if (isStorageTab) solidAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Storage",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (isStorageTab) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isStorageTab) solidAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        }
                        CloseCrossButton(
                            onClick = {
                                if (isRecording) recorder.cancelRecording()
                                onDismiss()
                            },
                            tint = solidAccent,
                            contentDescription = "Close voice dialog",
                            modifier = Modifier.testTag("close_voice_dialog_button")
                        )
                    }

                    // Row 2: Color swatches + Circle/Icon-only toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VoiceBadgeColors.forEach { argb ->
                                val c = Color(argb.toInt())
                                val isSel = stripColorAlpha(argb) == currentRgb
                                Box(
                                    modifier = Modifier
                                        .size(23.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(
                                            width = if (isSel) 2.2.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.7f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            selectedColorArgb = withColorAlpha(argb, currentAlpha)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSel) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected voice color",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                            ColorPickerCircleButton(
                                currentColor = Color(currentRgb.toInt()),
                                isCustomSelected = VoiceBadgeColors.none { stripColorAlpha(it) == currentRgb },
                                diameter = 23.dp,
                                testTag = "voice_dialog_color_picker_circle",
                                onColorPicked = { picked ->
                                    selectedColorArgb = withColorAlpha(picked.toArgb().toLong() and 0xFFFFFFFFL, currentAlpha)
                                }
                            )
                        }
                        IconShapeStyleToggle(
                            showCircle = showCircle,
                            accentColor = solidAccent,
                            onChangeShowCircle = { showCircle = it }
                        )
                    }

                    // Row 3: Slim Opacity | Divider | Slim Size + Live colorful mic badge preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Opacity",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = "${(selectedOpacity * 100f).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = solidAccent
                                )
                            }
                            SlimSlider(
                                value = selectedOpacity,
                                onValueChange = { alpha ->
                                    selectedColorArgb = withColorAlpha(selectedColorArgb, alpha)
                                },
                                valueRange = 0.05f..1f,
                                activeColor = solidAccent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_voice_opacity_slider")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(solidAccent.copy(alpha = 0.5f))
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Size",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = "$sizePct%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = solidAccent
                                )
                            }
                            SlimSlider(
                                value = sizeRatio,
                                onValueChange = { sizeRatio = it },
                                valueRange = 0.028f..0.28f,
                                activeColor = solidAccent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_voice_size_slider")
                            )
                        }

                        val previewDp = (16f + ((sizeRatio - 0.028f) / (0.28f - 0.028f)) * 24f).dp
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .scale(if (isRecording) pulseScale else 1f)
                                .clickable { if (tab == 0) toggleRecording() },
                            contentAlignment = Alignment.Center
                        ) {
                            ColorfulVoiceBadge(
                                color = if (isRecording) CrimsonError else selectedColor,
                                sizePx = with(LocalDensity.current) { previewDp.toPx() },
                                showCircle = showCircle,
                                isTransforming = isRecording
                            )
                        }
                    }

                    // Row 4: Discreet audio/error status on left + Cancel & Place buttons on right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            val err = errorMsg
                            val ready = pendingAudio
                            when {
                                err != null -> Text(
                                    text = err,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                ready != null && !isRecording -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (tab == 1) ready.label else formatDurationMs(ready.durationMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    if (isRecording) recorder.cancelRecording()
                                    onDismiss()
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cancel", color = solidAccent, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                        }
                        val canPlaceVoice = pendingAudio != null && !isRecording
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (canPlaceVoice) solidAccent else solidAccent.copy(alpha = 0.35f))
                                .clickable(enabled = canPlaceVoice) {
                                    val audio = pendingAudio ?: return@clickable
                                    onSave(audio, selectedColorArgb, sizeRatio, showCircle, label.trim().ifBlank { "Voice Note" })
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("save_voice_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("Place", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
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
    onDismiss: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var progressMs by remember { mutableLongStateOf(0L) }
    var totalMs by remember { mutableLongStateOf(note.audioDurationMs.coerceAtLeast(0L)) }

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
            delay(180L)
        }
    }

    val solidAccent = Color(note.colorArgb.toInt()).copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lightenVoice(solidAccent, 0.2f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.6.dp,
                brush = Brush.linearGradient(listOf(solidAccent.copy(alpha = 0.72f), accentLight.copy(alpha = 0.45f)))
            ),
            tonalElevation = 6.dp,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(solidAccent.copy(alpha = 0.11f), MaterialTheme.colorScheme.surface, accentLight.copy(alpha = 0.05f))
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Brush.horizontalGradient(listOf(solidAccent, accentLight, solidAccent.copy(alpha = 0.7f))))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SlimSlider(
                        value = progressMs.toFloat().coerceIn(0f, totalMs.coerceAtLeast(1L).toFloat()),
                        onValueChange = { pos ->
                            progressMs = pos.toLong()
                            runCatching { mediaPlayer?.seekTo(pos.toInt()) }
                        },
                        enabled = mediaPlayer != null,
                        valueRange = 0f..totalMs.coerceAtLeast(1L).toFloat(),
                        activeColor = solidAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("voice_duration_slider")
                    )

                    FilledIconButton(
                        onClick = {
                            val mp = mediaPlayer ?: return@FilledIconButton
                            runCatching {
                                if (isPlaying) {
                                    mp.pause()
                                    isPlaying = false
                                } else {
                                    mp.start()
                                    isPlaying = true
                                }
                            }.onFailure { isPlaying = false }
                        },
                        enabled = mediaPlayer != null,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = solidAccent),
                        modifier = Modifier.testTag("voice_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditVoiceNoteDialog(
    note: PdfAnnotation,
    onDismiss: () -> Unit,
    onSave: (updated: PdfAnnotation) -> Unit
) {
    var selectedColorArgb by remember(note.id) { mutableLongStateOf(note.colorArgb) }
    var sizeRatio by remember(note.id) { mutableFloatStateOf(note.audioSizeRatio.coerceIn(0.028f, 0.28f)) }
    var showCircle by remember(note.id) { mutableStateOf(note.showCircleBackground) }
    var label by remember(note.id) { mutableStateOf(note.text) }

    val selectedOpacity = extractColorAlpha(selectedColorArgb)
    val selectedColor = Color(selectedColorArgb.toInt())
    val solidAccent = selectedColor.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lightenVoice(solidAccent, 0.2f) }
    val sizePct = (((sizeRatio - 0.028f) / (0.28f - 0.028f)) * 100f).roundToInt().coerceIn(0, 100)
    val currentRgb = stripColorAlpha(selectedColorArgb)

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
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(solidAccent.copy(alpha = 0.72f), accentLight.copy(alpha = 0.48f)))
            ),
            tonalElevation = 6.dp,
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(solidAccent.copy(alpha = 0.11f), MaterialTheme.colorScheme.surface, accentLight.copy(alpha = 0.05f))
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Brush.horizontalGradient(listOf(solidAccent, accentLight, solidAccent.copy(alpha = 0.7f))))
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ColorfulVoiceBadge(
                                color = selectedColor,
                                sizePx = with(LocalDensity.current) { 30.dp.toPx() },
                                showCircle = showCircle
                            )
                            Text(
                                text = "Edit Voice Icon",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        CloseCrossButton(
                            onClick = onDismiss,
                            tint = solidAccent,
                            contentDescription = "Close edit voice dialog"
                        )
                    }

                    VoiceColorPickerRow(
                        selectedColorArgb = selectedColorArgb,
                        onSelectColor = { selectedColorArgb = it },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Size $sizePct%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = solidAccent)
                        SlimSlider(
                            value = sizeRatio,
                            onValueChange = { sizeRatio = it },
                            valueRange = 0.028f..0.28f,
                            activeColor = solidAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Opacity ${(selectedOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        SlimSlider(
                            value = selectedOpacity,
                            onValueChange = { selectedColorArgb = withColorAlpha(currentRgb, it) },
                            valueRange = 0.15f..1f,
                            activeColor = solidAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = { showCircle = !showCircle },
                            shape = RoundedCornerShape(999.dp),
                            color = if (showCircle) solidAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (showCircle) solidAccent else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (showCircle) "Circle: On" else "Circle: Off",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (showCircle) solidAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(solidAccent)
                                .clickable {
                                    onSave(
                                        note.copy(
                                            colorArgb = selectedColorArgb,
                                            audioSizeRatio = sizeRatio,
                                            showCircleBackground = showCircle,
                                            text = label.trim().ifBlank { "Voice Note" }
                                        )
                                    )
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Save", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}
