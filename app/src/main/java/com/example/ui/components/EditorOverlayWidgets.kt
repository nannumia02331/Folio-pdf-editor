package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.fonts.CustomFontManager
import com.example.model.ArrowStyle
import com.example.model.AttachmentKind
import com.example.model.CustomFontItem
import com.example.model.HighlightStyle
import com.example.ui.theme.EditorSwatches
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CloseCrossButton(
    onClick: () -> Unit,
    tint: Color,
    contentDescription: String = "Close",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 20.dp),
                onClick = onClick
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "✘",
            color = tint,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )
        )
    }
}

private fun lightenAccent(color: Color, amount: Float = 0.2f): Color = Color(
    red = (color.red + amount).coerceAtMost(1f),
    green = (color.green + amount).coerceAtMost(1f),
    blue = (color.blue + amount).coerceAtMost(1f),
    alpha = color.alpha
)

/**
 * Vertically ultra-compact slider (~20.dp tall instead of Material 3's 48.dp)
 * with a sleek gradient track, crisp ringed thumb, tap-to-seek, and smooth dragging.
 */
@Composable
fun SlimSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = activeColor.copy(alpha = 0.18f),
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    trackHeight: Dp = 4.dp,
    thumbDiameter: Dp = 12.dp,
    height: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val solidActive = activeColor.copy(alpha = if (enabled) 1f else 0.38f)
    val lightActive = remember(solidActive) { lightenAccent(solidActive, 0.22f) }
    var isDragging by remember { mutableStateOf(false) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    val latestOnChange by rememberUpdatedState(onValueChange)
    val latestOnFinish by rememberUpdatedState(onValueChangeFinished)
    val latestRange by rememberUpdatedState(valueRange)

    fun dispatchX(x: Float) {
        val currentSpan = (latestRange.endInclusive - latestRange.start).coerceAtLeast(1e-6f)
        val f = (x / widthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        latestOnChange(latestRange.start + f * currentSpan)
    }

    Box(
        modifier = modifier
            .height(height)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.coerceIn(valueRange.start, valueRange.endInclusive),
                    range = valueRange
                )
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    dispatchX(offset.x)
                    latestOnFinish?.invoke()
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        dispatchX(offset.x)
                    },
                    onDragEnd = {
                        isDragging = false
                        latestOnFinish?.invoke()
                    },
                    onDragCancel = {
                        isDragging = false
                        latestOnFinish?.invoke()
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dispatchX(change.position.x)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            val thPx = trackHeight.toPx()
            val baseThumbR = thumbDiameter.toPx() / 2f
            val padX = baseThumbR + 1.dp.toPx()
            val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
            val cy = size.height / 2f
            val thumbX = padX + fraction * usableW

            // Inactive track capsule
            drawRoundRect(
                color = if (enabled) inactiveTrackColor else inactiveTrackColor.copy(alpha = 0.45f),
                topLeft = Offset(padX, cy - thPx / 2f),
                size = Size(usableW, thPx),
                cornerRadius = CornerRadius(thPx / 2f, thPx / 2f)
            )
            // Active gradient track capsule
            if (fraction > 0.002f) {
                val activeW = (thumbX - padX).coerceAtLeast(thPx)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(lightActive, solidActive),
                        startX = padX,
                        endX = padX + activeW
                    ),
                    topLeft = Offset(padX, cy - thPx / 2f),
                    size = Size(activeW, thPx),
                    cornerRadius = CornerRadius(thPx / 2f, thPx / 2f)
                )
            }
            // Subtle halo while dragging
            if (isDragging && enabled) {
                drawCircle(
                    color = solidActive.copy(alpha = 0.22f),
                    radius = baseThumbR * 1.55f,
                    center = Offset(thumbX, cy)
                )
            }
            // Crisp ringed thumb
            drawCircle(
                color = Color.White,
                radius = baseThumbR,
                center = Offset(thumbX, cy)
            )
            drawCircle(
                color = solidActive,
                radius = baseThumbR,
                center = Offset(thumbX, cy),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

data class TextBoxStyle(
    val color: Color,
    val opacity: Float = 1f,
    val fontPath: String = "",
    val fontSizeRatio: Float = 0.036f,
    val borderEnabled: Boolean = false,
    val borderColor: Color = Color(0xFF161D29),
    val borderWidthRatio: Float = 0.004f,
    val fillEnabled: Boolean = false,
    val fillColor: Color = Color(0xFFFFEB3B),
    val fillOpacity: Float = 0.35f
)

private enum class TextDialogTab(val label: String) {
    TEXT("Text"),
    BORDER("Border"),
    FILL("Fill")
}

@Composable
fun CompactAddTextDialog(
    initialStyle: TextBoxStyle,
    onDismiss: () -> Unit,
    onPlace: (text: String, style: TextBoxStyle) -> Unit,
    availableFonts: List<CustomFontItem> = emptyList(),
    initialText: String = "",
    confirmLabel: String = "Place"
) {
    var text by remember(initialText) { mutableStateOf(initialText) }
    var activeTab by remember { mutableStateOf(TextDialogTab.TEXT) }
    var chosenColor by remember(initialStyle.color) { mutableStateOf(initialStyle.color) }
    var chosenOpacity by remember(initialStyle.opacity) { mutableFloatStateOf(initialStyle.opacity.coerceIn(0.15f, 1f)) }
    var chosenFontPath by remember(initialStyle.fontPath) { mutableStateOf(initialStyle.fontPath) }
    var chosenFontSizeRatio by remember(initialStyle.fontSizeRatio) { mutableFloatStateOf(initialStyle.fontSizeRatio.coerceIn(0.018f, 0.095f)) }
    var borderEnabled by remember(initialStyle.borderEnabled) { mutableStateOf(initialStyle.borderEnabled) }
    var borderColor by remember(initialStyle.borderColor) { mutableStateOf(initialStyle.borderColor) }
    var borderWidthRatio by remember(initialStyle.borderWidthRatio) { mutableFloatStateOf(initialStyle.borderWidthRatio.coerceIn(0.0015f, 0.016f)) }
    var fillEnabled by remember(initialStyle.fillEnabled) { mutableStateOf(initialStyle.fillEnabled) }
    var fillColor by remember(initialStyle.fillColor) { mutableStateOf(initialStyle.fillColor) }
    var fillOpacity by remember(initialStyle.fillOpacity) { mutableFloatStateOf(initialStyle.fillOpacity.coerceIn(0.08f, 1f)) }

    val solidAccent = chosenColor.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lightenAccent(solidAccent, 0.24f) }
    val chosenFontFamily = remember(chosenFontPath) { CustomFontManager.loadComposeFontFamily(chosenFontPath) }
    val previewFontSp = (13f + ((chosenFontSizeRatio - 0.018f) / (0.095f - 0.018f)) * 12f).sp
    val sizeDisplayVal = (10 + (((chosenFontSizeRatio - 0.018f) / (0.095f - 0.018f)) * 46f).roundToInt())

    Dialog(
        onDismissRequest = onDismiss,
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
                brush = Brush.linearGradient(
                    listOf(
                        solidAccent.copy(alpha = 0.72f),
                        accentLight.copy(alpha = 0.48f)
                    )
                )
            ),
            tonalElevation = 5.dp,
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                solidAccent.copy(alpha = 0.11f),
                                MaterialTheme.colorScheme.surface,
                                accentLight.copy(alpha = 0.05f)
                            )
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
                        .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 3.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Row 1: Ultra-compact live-styled input (fill + border + font + color) + bare ✘ button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (fillEnabled) fillColor.copy(alpha = fillOpacity) else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                                .border(
                                    width = if (borderEnabled) 1.5.dp else 1.dp,
                                    color = if (borderEnabled) borderColor else solidAccent.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (text.isEmpty()) {
                                Text(
                                    text = "Type text...",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            BasicTextField(
                                value = text,
                                onValueChange = { text = it },
                                maxLines = 2,
                                cursorBrush = SolidColor(solidAccent),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = chosenColor.copy(alpha = chosenOpacity),
                                    fontSize = previewFontSp,
                                    fontWeight = if (chosenFontPath.isBlank()) FontWeight.SemiBold else FontWeight.Normal,
                                    fontFamily = chosenFontFamily ?: FontFamily.Default
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_text_input")
                            )
                        }
                        CloseCrossButton(
                            onClick = onDismiss,
                            tint = solidAccent,
                            contentDescription = "Close text dialog",
                            modifier = Modifier.testTag("close_text_dialog_button")
                        )
                    }

                    // Row 2: Compact Text | Border | Fill switcher + Font Size slider
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextDialogTab.entries.forEach { tab ->
                                val isSel = activeTab == tab
                                val isActiveFeature = when (tab) {
                                    TextDialogTab.TEXT -> true
                                    TextDialogTab.BORDER -> borderEnabled
                                    TextDialogTab.FILL -> fillEnabled
                                }
                                val dotColor = when (tab) {
                                    TextDialogTab.TEXT -> chosenColor.copy(alpha = 1f)
                                    TextDialogTab.BORDER -> borderColor.copy(alpha = 1f)
                                    TextDialogTab.FILL -> fillColor.copy(alpha = 1f)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) solidAccent else Color.Transparent)
                                        .clickable {
                                            if (isSel && tab == TextDialogTab.BORDER) borderEnabled = !borderEnabled
                                            else if (isSel && tab == TextDialogTab.FILL) fillEnabled = !fillEnabled
                                            else activeTab = tab
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("text_tab_${tab.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        if (tab != TextDialogTab.TEXT && isActiveFeature) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSel) Color.White else dotColor)
                                            )
                                        }
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Always-visible ultra-slim Font Size slider
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Aa $sizeDisplayVal",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = solidAccent,
                                maxLines = 1
                            )
                            SlimSlider(
                                value = chosenFontSizeRatio,
                                onValueChange = { chosenFontSizeRatio = it },
                                valueRange = 0.018f..0.095f,
                                activeColor = solidAccent,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_text_font_size_slider")
                            )
                        }
                    }

                    // Row 3: Contextual controls for active tab (swatches + On/Off + Opacity/Width slider)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (activeTab == TextDialogTab.BORDER || activeTab == TextDialogTab.FILL) {
                            val isOn = if (activeTab == TextDialogTab.BORDER) borderEnabled else fillEnabled
                            val toggleAccent = if (activeTab == TextDialogTab.BORDER) borderColor.copy(alpha = 1f) else fillColor.copy(alpha = 1f)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isOn) toggleAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                    .border(1.dp, if (isOn) toggleAccent else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (activeTab == TextDialogTab.BORDER) borderEnabled = !borderEnabled
                                        else fillEnabled = !fillEnabled
                                    }
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                                    .testTag("text_${activeTab.name.lowercase()}_toggle"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isOn) "ON" else "OFF",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isOn) toggleAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }

                        val activeColor = when (activeTab) {
                            TextDialogTab.TEXT -> chosenColor
                            TextDialogTab.BORDER -> borderColor
                            TextDialogTab.FILL -> fillColor
                        }
                        Row(
                            modifier = Modifier
                                .weight(1.1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditorSwatches.forEach { swatch ->
                                val isSel = swatch == activeColor
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (isSel) 2.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface
                                            else Color.White.copy(alpha = 0.78f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            when (activeTab) {
                                                TextDialogTab.TEXT -> chosenColor = swatch
                                                TextDialogTab.BORDER -> {
                                                    borderColor = swatch
                                                    borderEnabled = true
                                                }
                                                TextDialogTab.FILL -> {
                                                    fillColor = swatch
                                                    fillEnabled = true
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSel) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected color",
                                            tint = if (swatch == Color.White || swatch == Color(0xFFFFEB3B)) Color.Black else Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            ColorPickerCircleButton(
                                currentColor = activeColor,
                                isCustomSelected = EditorSwatches.none { it.copy(alpha = 1f) == activeColor.copy(alpha = 1f) },
                                diameter = 22.dp,
                                testTag = "text_color_picker_circle",
                                onColorPicked = { picked ->
                                    when (activeTab) {
                                        TextDialogTab.TEXT -> chosenColor = picked
                                        TextDialogTab.BORDER -> {
                                            borderColor = picked
                                            borderEnabled = true
                                        }
                                        TextDialogTab.FILL -> {
                                            fillColor = picked
                                            fillEnabled = true
                                        }
                                    }
                                }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(solidAccent.copy(alpha = 0.3f))
                        )

                        when (activeTab) {
                            TextDialogTab.TEXT -> {
                                Row(
                                    modifier = Modifier.weight(0.75f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${(chosenOpacity * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = solidAccent,
                                        maxLines = 1
                                    )
                                    SlimSlider(
                                        value = chosenOpacity,
                                        onValueChange = { chosenOpacity = it },
                                        valueRange = 0.15f..1f,
                                        activeColor = solidAccent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("add_text_opacity_slider")
                                    )
                                }
                            }
                            TextDialogTab.BORDER -> {
                                val borderAccent = borderColor.copy(alpha = 1f)
                                Row(
                                    modifier = Modifier.weight(0.75f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${((borderWidthRatio / 0.002f)).roundToInt()}px",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = borderAccent,
                                        maxLines = 1
                                    )
                                    SlimSlider(
                                        value = borderWidthRatio,
                                        onValueChange = {
                                            borderWidthRatio = it
                                            borderEnabled = true
                                        },
                                        valueRange = 0.0015f..0.016f,
                                        activeColor = borderAccent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("add_text_border_width_slider")
                                    )
                                }
                            }
                            TextDialogTab.FILL -> {
                                val fillAccent = fillColor.copy(alpha = 1f)
                                Row(
                                    modifier = Modifier.weight(0.75f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${(fillOpacity * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = fillAccent,
                                        maxLines = 1
                                    )
                                    SlimSlider(
                                        value = fillOpacity,
                                        onValueChange = {
                                            fillOpacity = it
                                            fillEnabled = true
                                        },
                                        valueRange = 0.08f..1f,
                                        activeColor = fillAccent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("add_text_fill_opacity_slider")
                                    )
                                }
                            }
                        }
                    }

                    // Row 4: Custom fonts (if any) + tight Cancel | Place footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (availableFonts.isNotEmpty()) {
                            Box(modifier = Modifier.weight(1f)) {
                                FontPickerChipRow(
                                    availableFonts = availableFonts,
                                    selectedFontPath = chosenFontPath,
                                    accentColor = solidAccent,
                                    onSelectFontPath = { chosenFontPath = it },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onDismiss)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cancel", color = solidAccent, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                        }
                        val canPlaceText = text.isNotBlank()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (canPlaceText) solidAccent else solidAccent.copy(alpha = 0.35f))
                                .clickable(enabled = canPlaceText) {
                                    val trimmed = text.trim()
                                    if (trimmed.isNotEmpty()) {
                                        onPlace(
                                            trimmed,
                                            TextBoxStyle(
                                                color = chosenColor,
                                                opacity = chosenOpacity,
                                                fontPath = chosenFontPath,
                                                fontSizeRatio = chosenFontSizeRatio,
                                                borderEnabled = borderEnabled,
                                                borderColor = borderColor,
                                                borderWidthRatio = borderWidthRatio,
                                                fillEnabled = fillEnabled,
                                                fillColor = fillColor,
                                                fillOpacity = fillOpacity
                                            )
                                        )
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("add_text_place_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TextFields,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(confirmLabel, color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArrowStylePickerRow(
    selectedStyle: ArrowStyle,
    accentColor: Color,
    onSelectStyle: (ArrowStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArrowStyle.entries.forEach { style ->
            val isSel = style == selectedStyle
            val strokeColor = if (isSel) accentColor else MaterialTheme.colorScheme.onSurface
            Surface(
                onClick = { onSelectStyle(style) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSel) accentColor.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSel) 1.8.dp else 1.dp,
                    color = if (isSel) accentColor else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("arrow_style_${style.name.lowercase()}")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .padding(horizontal = 6.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val sw = 2.6.dp.toPx()
                        val headLen = 8.5.dp.toPx()

                        fun drawFilledHead(tip: Offset, angleRad: Double) {
                            val wing = 0.52
                            val p1 = Offset(
                                (tip.x - headLen * cos(angleRad - wing)).toFloat(),
                                (tip.y - headLen * sin(angleRad - wing)).toFloat()
                            )
                            val p2 = Offset(
                                (tip.x - headLen * cos(angleRad + wing)).toFloat(),
                                (tip.y - headLen * sin(angleRad + wing)).toFloat()
                            )
                            val headPath = Path().apply {
                                moveTo(tip.x, tip.y)
                                lineTo(p1.x, p1.y)
                                lineTo(p2.x, p2.y)
                                close()
                            }
                            drawPath(headPath, color = strokeColor)
                        }

                        when (style) {
                            ArrowStyle.ELBOW -> {
                                val sx = 2f
                                val sy = h * 0.24f
                                val ex = w - headLen * 0.7f
                                val ey = h * 0.76f
                                val midX = w * 0.5f
                                val path = Path().apply {
                                    moveTo(sx, sy)
                                    lineTo(midX, sy)
                                    lineTo(midX, ey)
                                    lineTo(ex, ey)
                                }
                                drawPath(
                                    path = path,
                                    color = strokeColor,
                                    style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawFilledHead(Offset(w - 1f, ey), 0.0)
                            }
                            ArrowStyle.CURVED -> {
                                val sx = 2f
                                val sy = h * 0.80f
                                val ex = w - 2f
                                val ey = h * 0.72f
                                val cx = w * 0.48f
                                val cy = h * 0.04f
                                val tipAngle = atan2((ey - cy).toDouble(), (ex - cx).toDouble())
                                val endLine = Offset(
                                    (ex - headLen * 0.65f * cos(tipAngle)).toFloat(),
                                    (ey - headLen * 0.65f * sin(tipAngle)).toFloat()
                                )
                                val path = Path().apply {
                                    moveTo(sx, sy)
                                    quadraticTo(cx, cy, endLine.x, endLine.y)
                                }
                                drawPath(
                                    path = path,
                                    color = strokeColor,
                                    style = Stroke(width = sw, cap = StrokeCap.Round)
                                )
                                drawFilledHead(Offset(ex, ey), tipAngle)
                            }
                            ArrowStyle.STRAIGHT -> {
                                val cy = h * 0.5f
                                drawLine(
                                    color = strokeColor,
                                    start = Offset(2f, cy),
                                    end = Offset(w - headLen * 0.7f, cy),
                                    strokeWidth = sw,
                                    cap = StrokeCap.Round
                                )
                                drawFilledHead(Offset(w - 1f, cy), 0.0)
                            }
                        }
                    }
                    Text(
                        text = style.labelEn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSel) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun BadgeTransformBar(
    label: String,
    percentText: String?,
    onScaleDown: () -> Unit,
    onScaleUp: () -> Unit,
    onDelete: (() -> Unit)?,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFFE05219),
    itemIcon: ImageVector? = null,
    onEdit: (() -> Unit)? = null,
    shapeHint: String? = null
) {
    val talCoral = Color(0xFFE05219)
    val talGold = Color(0xFFFFA000)
    val talEmerald = Color(0xFF1E7E63)
    val solidAccent = accentColor.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lightenAccent(solidAccent, 0.28f) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 8.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    talCoral.copy(alpha = 0.85f),
                    solidAccent.copy(alpha = 0.9f),
                    talGold.copy(alpha = 0.85f),
                    talEmerald.copy(alpha = 0.78f)
                )
            )
        ),
        modifier = modifier.padding(horizontal = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            solidAccent.copy(alpha = 0.14f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            talGold.copy(alpha = 0.06f)
                        )
                    )
                )
        ) {
            // Signature TalGol PDF warm gradient top accent strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(talCoral, talGold, solidAccent, talEmerald)
                        )
                    )
            )
            Row(
                modifier = Modifier.padding(start = 8.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                // Tinted item badge + concise label
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(solidAccent, accentLight)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (itemIcon != null) {
                        Icon(
                            imageVector = itemIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    val subText = shapeHint ?: percentText
                    if (subText != null) {
                        Text(
                            text = subText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = solidAccent,
                            maxLines = 1
                        )
                    }
                }

                // Compact divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(solidAccent.copy(alpha = 0.22f))
                )

                // − / + Resize pair
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 20.dp),
                            onClick = onScaleDown
                        )
                        .testTag("transform_scale_down"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(solidAccent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "−",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = solidAccent
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 20.dp),
                            onClick = onScaleUp
                        )
                        .testTag("transform_scale_up"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(solidAccent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = solidAccent
                        )
                    }
                }

                // Thematic Edit Action
                if (onEdit != null) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("transform_edit_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(talEmerald.copy(alpha = 0.18f), solidAccent.copy(alpha = 0.14f))
                                    )
                                )
                                .border(1.dp, talEmerald.copy(alpha = 0.38f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit selected item",
                                tint = talEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Thematic Delete Action
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("transform_delete_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
                                .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.32f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete selected item",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                // Vibrant Done Check pill
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 22.dp),
                            onClick = onDone
                        )
                        .testTag("lock_badge_done_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(talCoral, talGold)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Done",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditShapeDialog(
    title: String,
    initialColor: Color,
    initialOpacity: Float,
    initialStrokeRatio: Float,
    initialFilled: Boolean,
    initialFillOpacity: Float,
    initialCornerRadius: Float,
    supportsFill: Boolean,
    supportsCornerRadius: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        color: Color,
        opacity: Float,
        strokeRatio: Float,
        isFilled: Boolean,
        fillOpacity: Float,
        cornerRadius: Float
    ) -> Unit,
    previewType: com.example.model.AnnotationType = com.example.model.AnnotationType.RECTANGLE,
    previewArrowStyle: ArrowStyle = ArrowStyle.STRAIGHT
) {
    var chosenColor by remember { mutableStateOf(initialColor) }
    var opacity by remember { mutableFloatStateOf(initialOpacity.coerceIn(0.1f, 1f)) }
    var strokeRatio by remember { mutableFloatStateOf(initialStrokeRatio.coerceIn(0.001f, 0.04f)) }
    var isFilled by remember { mutableStateOf(initialFilled) }
    var fillOpacity by remember { mutableFloatStateOf(initialFillOpacity.coerceIn(0.05f, 1f)) }
    var cornerRadius by remember { mutableFloatStateOf(initialCornerRadius.coerceIn(0f, 0.45f)) }

    val solidAccent = chosenColor.copy(alpha = 1f)
    val accentLight = remember(solidAccent) { lightenAccent(solidAccent, 0.24f) }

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
                            listOf(solidAccent.copy(alpha = 0.1f), MaterialTheme.colorScheme.surface, accentLight.copy(alpha = 0.04f))
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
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
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        CloseCrossButton(onClick = onDismiss, tint = solidAccent, contentDescription = "Close shape editor")
                    }

                    // Live Preview Canvas
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFBF9F5),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .testTag("edit_shape_live_preview")
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(78.dp)
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val strokeW = (strokeRatio * 680f).coerceIn(1.5f, 22f)
                            val strokeColor = solidAccent.copy(alpha = opacity)
                            val fillColor = solidAccent.copy(alpha = fillOpacity)

                            when (previewType) {
                                com.example.model.AnnotationType.RECTANGLE -> {
                                    val rw = w * 0.64f
                                    val rh = h * 0.86f
                                    val tl = Offset((w - rw) / 2f, (h - rh) / 2f)
                                    val rPx = cornerRadius.coerceIn(0f, 0.45f) * kotlin.math.min(rw, rh)
                                    val cr = CornerRadius(rPx, rPx)
                                    if (isFilled) {
                                        drawRoundRect(color = fillColor, topLeft = tl, size = Size(rw, rh), cornerRadius = cr)
                                    }
                                    drawRoundRect(
                                        color = strokeColor,
                                        topLeft = tl,
                                        size = Size(rw, rh),
                                        cornerRadius = cr,
                                        style = Stroke(width = strokeW)
                                    )
                                }
                                com.example.model.AnnotationType.CIRCLE -> {
                                    val rw = w * 0.62f
                                    val rh = h * 0.88f
                                    val tl = Offset((w - rw) / 2f, (h - rh) / 2f)
                                    if (isFilled) {
                                        drawOval(color = fillColor, topLeft = tl, size = Size(rw, rh))
                                    }
                                    drawOval(
                                        color = strokeColor,
                                        topLeft = tl,
                                        size = Size(rw, rh),
                                        style = Stroke(width = strokeW)
                                    )
                                }
                                com.example.model.AnnotationType.REDACTION -> {
                                    val rw = w * 0.72f
                                    val rh = h * 0.68f
                                    val tl = Offset((w - rw) / 2f, (h - rh) / 2f)
                                    drawRect(color = strokeColor, topLeft = tl, size = Size(rw, rh))
                                }
                                com.example.model.AnnotationType.INK -> {
                                    val p = Path().apply {
                                        moveTo(w * 0.08f, h * 0.65f)
                                        cubicTo(w * 0.28f, h * 0.08f, w * 0.48f, h * 0.96f, w * 0.68f, h * 0.35f)
                                        quadraticTo(w * 0.82f, h * 0.05f, w * 0.92f, h * 0.52f)
                                    }
                                    drawPath(
                                        path = p,
                                        color = strokeColor,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                                com.example.model.AnnotationType.HIGHLIGHT -> {
                                    drawLine(
                                        color = strokeColor,
                                        start = Offset(w * 0.1f, h * 0.5f),
                                        end = Offset(w * 0.9f, h * 0.5f),
                                        strokeWidth = strokeW.coerceAtLeast(14f),
                                        cap = StrokeCap.Butt
                                    )
                                }
                                com.example.model.AnnotationType.UNDERLINE,
                                com.example.model.AnnotationType.STRIKETHROUGH,
                                com.example.model.AnnotationType.LINE -> {
                                    val cy = if (previewType == com.example.model.AnnotationType.UNDERLINE) h * 0.68f else h * 0.5f
                                    drawLine(
                                        color = strokeColor,
                                        start = Offset(w * 0.1f, cy),
                                        end = Offset(w * 0.9f, cy),
                                        strokeWidth = strokeW,
                                        cap = StrokeCap.Round
                                    )
                                }
                                com.example.model.AnnotationType.ARROW -> {
                                    val sx = w * 0.1f
                                    val sy = h * 0.62f
                                    val ex = w * 0.88f
                                    val ey = h * 0.38f
                                    val headLen = (strokeW * 3.2f).coerceIn(14f, 26f)
                                    val angle = when (previewArrowStyle) {
                                        ArrowStyle.ELBOW -> {
                                            val midX = (sx + ex) / 2f
                                            val path = Path().apply {
                                                moveTo(sx, sy); lineTo(midX, sy); lineTo(midX, ey); lineTo(ex, ey)
                                            }
                                            drawPath(path, strokeColor, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                            0.0
                                        }
                                        ArrowStyle.CURVED -> {
                                            val cx = (sx + ex) / 2f
                                            val cy = h * 0.06f
                                            val path = Path().apply { moveTo(sx, sy); quadraticTo(cx, cy, ex, ey) }
                                            drawPath(path, strokeColor, style = Stroke(strokeW, cap = StrokeCap.Round))
                                            atan2((ey - cy).toDouble(), (ex - cx).toDouble())
                                        }
                                        ArrowStyle.STRAIGHT -> {
                                            drawLine(strokeColor, Offset(sx, sy), Offset(ex, ey), strokeW, StrokeCap.Round)
                                            atan2((ey - sy).toDouble(), (ex - sx).toDouble())
                                        }
                                    }
                                    val tip = Path().apply {
                                        moveTo(ex, ey)
                                        lineTo((ex - headLen * cos(angle - 0.5)).toFloat(), (ey - headLen * sin(angle - 0.5)).toFloat())
                                        lineTo((ex - headLen * cos(angle + 0.5)).toFloat(), (ey - headLen * sin(angle + 0.5)).toFloat())
                                        close()
                                    }
                                    drawPath(tip, strokeColor)
                                }
                                else -> {
                                    drawLine(strokeColor, Offset(w * 0.1f, h * 0.5f), Offset(w * 0.9f, h * 0.5f), strokeW, StrokeCap.Round)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorSwatches.forEach { swatch ->
                            val isSel = swatch.toArgb() == solidAccent.toArgb()
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (isSel) 2.5.dp else 1.dp,
                                        color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.7f),
                                        shape = CircleShape
                                    )
                                    .clickable { chosenColor = swatch }
                            )
                        }
                        ColorPickerCircleButton(
                            currentColor = solidAccent,
                            onColorPicked = { chosenColor = it },
                            diameter = 28.dp,
                            enforceMinTouchTarget = true,
                            testTag = "edit_shape_color_picker"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Stroke", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(46.dp))
                        SlimSlider(
                            value = strokeRatio,
                            onValueChange = { strokeRatio = it },
                            valueRange = 0.001f..0.024f,
                            activeColor = solidAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Alpha ${(opacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(64.dp))
                        SlimSlider(
                            value = opacity,
                            onValueChange = { opacity = it },
                            valueRange = 0.1f..1f,
                            activeColor = solidAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (supportsFill) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { isFilled = !isFilled },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isFilled) solidAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isFilled) solidAccent else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = if (isFilled) "Fill: On" else "Fill: Off",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isFilled) solidAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            if (isFilled) {
                                SlimSlider(
                                    value = fillOpacity,
                                    onValueChange = { fillOpacity = it },
                                    valueRange = 0.05f..1f,
                                    activeColor = solidAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("${(fillOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = solidAccent)
                            }
                        }
                    }

                    if (supportsCornerRadius) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Radius", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(46.dp))
                            SlimSlider(
                                value = cornerRadius,
                                onValueChange = { cornerRadius = it },
                                valueRange = 0f..0.45f,
                                activeColor = solidAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tip: Drag corners or edges to reshape freely.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(solidAccent)
                                .clickable { onSave(chosenColor, opacity, strokeRatio, isFilled, fillOpacity, cornerRadius) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Apply", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HighlightStylePickerRow(
    selectedStyle: HighlightStyle,
    accentColor: Color,
    onSelectStyle: (HighlightStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HighlightStyle.entries.forEach { style ->
            val isSel = style == selectedStyle
            val strokeColor = if (isSel) accentColor else MaterialTheme.colorScheme.onSurface
            Surface(
                onClick = { onSelectStyle(style) },
                shape = RoundedCornerShape(10.dp),
                color = if (isSel) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSel) 1.6.dp else 1.dp,
                    color = if (isSel) accentColor else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("highlight_style_${style.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(width = 28.dp, height = 14.dp)) {
                        val cy = size.height / 2f
                        if (style == HighlightStyle.STRAIGHT) {
                            drawLine(
                                color = strokeColor.copy(alpha = 0.72f),
                                start = Offset(1f, cy),
                                end = Offset(size.width - 1f, cy),
                                strokeWidth = 6.dp.toPx(),
                                cap = StrokeCap.Butt
                            )
                        } else {
                            val p = Path().apply {
                                moveTo(1f, cy + 2f)
                                quadraticTo(size.width * 0.25f, cy - 5f, size.width * 0.5f, cy + 1f)
                                quadraticTo(size.width * 0.75f, cy + 6f, size.width - 1f, cy - 2f)
                            }
                            drawPath(
                                path = p,
                                color = strokeColor.copy(alpha = 0.72f),
                                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = style.labelEn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSel) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AttachmentKindPickerRow(
    selectedKind: AttachmentKind,
    onSelectKind: (AttachmentKind) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AttachmentKind.entries.forEach { kind ->
            val isSel = kind == selectedKind
            val tint = Color(kind.defaultColorArgb().toInt())
            Surface(
                onClick = { onSelectKind(kind) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSel) tint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSel) 1.6.dp else 1.dp,
                    color = if (isSel) tint else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("attach_strip_${kind.name.lowercase()}")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = kind.toVector(),
                        contentDescription = kind.labelEn,
                        tint = if (isSel) tint else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = kind.labelEn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSel) tint else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private val RainbowSpectrum = listOf(
    Color(0xFFFF1744),
    Color(0xFFFF9100),
    Color(0xFFFFEA00),
    Color(0xFF00E676),
    Color(0xFF00B0FF),
    Color(0xFF651FFF),
    Color(0xFFFF4081),
    Color(0xFFFF1744)
)

/**
 * Rainbow spectrum circle placed immediately after the last preset swatch.
 * Opens [CompactColorPickerDialog] so users can pick any custom color.
 */
@Composable
fun ColorPickerCircleButton(
    currentColor: Color,
    isCustomSelected: Boolean = false,
    diameter: Dp = 26.dp,
    enforceMinTouchTarget: Boolean = false,
    testTag: String = "color_picker_circle",
    onColorPicked: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }
    val ringBorderColor = if (isCustomSelected) {
        MaterialTheme.colorScheme.onSurface
    } else {
        Color.White.copy(alpha = 0.85f)
    }

    Box(
        modifier = modifier
            .then(if (enforceMinTouchTarget) Modifier.minimumInteractiveComponentSize() else Modifier)
            .size(diameter)
            .clip(CircleShape)
            .border(
                width = if (isCustomSelected) 2.2.dp else 1.2.dp,
                color = ringBorderColor,
                shape = CircleShape
            )
            .clickable { showPicker = true }
            .testTag(testTag)
            .semantics { contentDescription = "Pick custom color" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(diameter)) {
            drawCircle(brush = Brush.sweepGradient(RainbowSpectrum))
            val innerR = size.minDimension * if (isCustomSelected) 0.28f else 0.18f
            drawCircle(
                color = if (isCustomSelected) currentColor.copy(alpha = 1f) else Color.White,
                radius = innerR
            )
            if (isCustomSelected) {
                drawCircle(
                    color = Color.White,
                    radius = innerR,
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
        }
    }

    if (showPicker) {
        CompactColorPickerDialog(
            initialColor = currentColor.copy(alpha = 1f),
            onDismiss = { showPicker = false },
            onColorSelected = { picked ->
                onColorPicked(picked)
                showPicker = false
            }
        )
    }
}

@Composable
fun CompactColorPickerDialog(
    initialColor: Color,
    onDismiss: () -> Unit,
    onColorSelected: (Color) -> Unit
) {
    val initHsv = remember(initialColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor.toArgb(), it) }
    }
    var hue by remember { mutableFloatStateOf(initHsv[0].coerceIn(0f, 360f)) }
    var saturation by remember { mutableFloatStateOf(initHsv[1].coerceIn(0f, 1f)) }
    var value by remember { mutableFloatStateOf(initHsv[2].coerceIn(0f, 1f)) }

    val previewColor = remember(hue, saturation, value) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value)))
    }
    val hexText = remember(previewColor) {
        String.format("#%06X", 0xFFFFFF and previewColor.toArgb())
    }
    val pureHueColor = remember(hue) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }
    val lightAccent = remember(previewColor) { lightenAccent(previewColor, 0.22f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.4.dp,
                brush = Brush.linearGradient(listOf(previewColor.copy(alpha = 0.78f), lightAccent.copy(alpha = 0.55f)))
            ),
            tonalElevation = 6.dp,
            shadowElevation = 14.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(Brush.horizontalGradient(RainbowSpectrum))
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Header: live preview dot + Hex + Title + bare ✘
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(previewColor)
                                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        )
                        Text(
                            text = "Custom Color",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = hexText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        CloseCrossButton(
                            onClick = onDismiss,
                            tint = previewColor,
                            contentDescription = "Close color picker",
                            modifier = Modifier.testTag("close_color_picker_button")
                        )
                    }

                    // Hue rainbow bar
                    Column(
                        modifier = Modifier.padding(end = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HueSpectrumBar(
                            hue = hue,
                            onHueChange = { hue = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("color_picker_hue_bar")
                        )
                        // Saturation slider
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Sat",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(30.dp)
                            )
                            SlimSlider(
                                value = saturation,
                                onValueChange = { saturation = it },
                                valueRange = 0f..1f,
                                activeColor = pureHueColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("color_picker_sat_slider")
                            )
                            Text(
                                text = "${(saturation * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(32.dp)
                            )
                        }
                        // Brightness slider
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Val",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(30.dp)
                            )
                            SlimSlider(
                                value = value,
                                onValueChange = { value = it },
                                valueRange = 0f..1f,
                                activeColor = previewColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("color_picker_val_slider")
                            )
                            Text(
                                text = "${(value * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(32.dp)
                            )
                        }
                    }

                    // Compact quick presets (black, white, grays, vivid accents)
                    val quickTones = remember {
                        listOf(
                            Color(0xFF000000), Color(0xFF424242), Color(0xFF9E9E9E), Color(0xFFFFFFFF),
                            Color(0xFFE53935), Color(0xFFFF6D00), Color(0xFFFFD600), Color(0xFF00C853),
                            Color(0xFF00B8D4), Color(0xFF2962FF), Color(0xFFAA00FF), Color(0xFFFF4081)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 6.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        quickTones.forEach { qc ->
                            val isSame = (qc.toArgb() and 0xFFFFFF) == (previewColor.toArgb() and 0xFFFFFF)
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(qc)
                                    .border(
                                        width = if (isSame) 2.dp else 0.9.dp,
                                        color = if (isSame) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        val hsv = FloatArray(3)
                                        android.graphics.Color.colorToHSV(qc.toArgb(), hsv)
                                        hue = hsv[0]
                                        saturation = hsv[1]
                                        value = hsv[2]
                                    }
                            )
                        }
                    }

                    // Footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 6.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onDismiss)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                "Cancel",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(previewColor)
                                .border(
                                    0.8.dp,
                                    if (previewColor == Color.White) MaterialTheme.colorScheme.outlineVariant else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onColorSelected(previewColor) }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("color_picker_apply_button")
                        ) {
                            val lum = 0.299f * previewColor.red + 0.587f * previewColor.green + 0.114f * previewColor.blue
                            Text(
                                "Use Color",
                                color = if (lum > 0.6f) Color.Black else Color.White,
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
private fun HueSpectrumBar(
    hue: Float,
    onHueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    val latestOnHue by rememberUpdatedState(onHueChange)
    val fraction = (hue / 360f).coerceIn(0f, 1f)

    fun dispatchX(x: Float) {
        val f = (x / widthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        latestOnHue(f * 360f)
    }

    Box(
        modifier = modifier
            .height(22.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) { detectTapGestures { dispatchX(it.x) } }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dispatchX(it.x) },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dispatchX(change.position.x)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        ) {
            val th = 10.dp.toPx()
            val r = 8.dp.toPx()
            val padX = r + 1.dp.toPx()
            val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
            val cy = size.height / 2f
            val tx = padX + fraction * usableW

            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = RainbowSpectrum,
                    startX = padX,
                    endX = padX + usableW
                ),
                topLeft = Offset(padX, cy - th / 2f),
                size = Size(usableW, th),
                cornerRadius = CornerRadius(th / 2f, th / 2f)
            )
            val thumbColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
            drawCircle(color = thumbColor, radius = r, center = Offset(tx, cy))
            drawCircle(
                color = Color.White,
                radius = r,
                center = Offset(tx, cy),
                style = Stroke(width = 2.4.dp.toPx())
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.25f),
                radius = r + 1.2.dp.toPx(),
                center = Offset(tx, cy),
                style = Stroke(width = 0.8.dp.toPx())
            )
        }
    }
}

@Composable
fun GoToPageDialog(
    currentPageOneBased: Int,
    pageCount: Int,
    onDismiss: () -> Unit,
    onGoToPage: (pageIndexZeroBased: Int) -> Unit
) {
    val safeCount = pageCount.coerceAtLeast(1)
    var input by remember { mutableStateOf(currentPageOneBased.coerceIn(1, safeCount).toString()) }
    var isError by remember { mutableStateOf(false) }
    val accent = MaterialTheme.colorScheme.primary
    val accentLight = remember(accent) { lightenAccent(accent, 0.22f) }

    fun submit() {
        val parsed = input.trim().toIntOrNull()
        if (parsed == null || parsed !in 1..safeCount) {
            isError = true
        } else {
            onGoToPage(parsed - 1)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.4.dp,
                brush = Brush.linearGradient(listOf(accent.copy(alpha = 0.72f), accentLight.copy(alpha = 0.45f)))
            ),
            tonalElevation = 6.dp,
            shadowElevation = 14.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(Brush.horizontalGradient(listOf(accent, accentLight)))
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Go to Page",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "(1–$safeCount)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.weight(1f))
                        CloseCrossButton(
                            onClick = onDismiss,
                            tint = accent,
                            contentDescription = "Close go to page dialog",
                            modifier = Modifier.testTag("close_go_to_page_button")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .border(
                                    width = if (isError) 1.5.dp else 1.dp,
                                    color = if (isError) MaterialTheme.colorScheme.error else accent.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (input.isEmpty()) {
                                Text(
                                    text = "Enter 1–$safeCount",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            BasicTextField(
                                value = input,
                                onValueChange = { raw ->
                                    input = raw.filter { it.isDigit() }.take(5)
                                    isError = false
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Go
                                ),
                                keyboardActions = KeyboardActions(onGo = { submit() }),
                                cursorBrush = SolidColor(accent),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("go_to_page_input")
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent)
                                .clickable { submit() }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("go_to_page_submit_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Go",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    if (isError) {
                        Text(
                            text = "Enter a number between 1 and $safeCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

