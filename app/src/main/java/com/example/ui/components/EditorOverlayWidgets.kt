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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    availableFonts: List<CustomFontItem> = emptyList()
) {
    var text by remember { mutableStateOf("") }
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
                .padding(horizontal = 14.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    listOf(
                        solidAccent.copy(alpha = 0.72f),
                        accentLight.copy(alpha = 0.48f)
                    )
                )
            ),
            tonalElevation = 6.dp,
            shadowElevation = 16.dp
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
                        .height(4.dp)
                        .background(Brush.horizontalGradient(listOf(solidAccent, accentLight, solidAccent.copy(alpha = 0.7f))))
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Row 1: Live-styled input (preview fill + border + font + color) + bare ✘ button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it },
                            placeholder = {
                                Text(
                                    text = "Type text...",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            minLines = 1,
                            maxLines = 2,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = chosenColor.copy(alpha = chosenOpacity),
                                fontSize = previewFontSp,
                                fontWeight = if (chosenFontPath.isBlank()) FontWeight.SemiBold else FontWeight.Normal,
                                fontFamily = chosenFontFamily ?: FontFamily.Default
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (borderEnabled) borderColor else solidAccent,
                                unfocusedBorderColor = if (borderEnabled) borderColor.copy(alpha = 0.88f) else solidAccent.copy(alpha = 0.35f),
                                focusedContainerColor = if (fillEnabled) fillColor.copy(alpha = fillOpacity) else Color.Transparent,
                                unfocusedContainerColor = if (fillEnabled) fillColor.copy(alpha = fillOpacity) else Color.Transparent,
                                cursorColor = solidAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_text_input")
                        )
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
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) solidAccent else Color.Transparent)
                                        .clickable {
                                            if (isSel && tab == TextDialogTab.BORDER) borderEnabled = !borderEnabled
                                            else if (isSel && tab == TextDialogTab.FILL) fillEnabled = !fillEnabled
                                            else activeTab = tab
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                        .testTag("text_tab_${tab.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (tab != TextDialogTab.TEXT && isActiveFeature) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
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

                        // Always-visible compact Font Size control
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
                            Slider(
                                value = chosenFontSizeRatio,
                                onValueChange = { chosenFontSizeRatio = it },
                                valueRange = 0.018f..0.095f,
                                colors = SliderDefaults.colors(
                                    thumbColor = solidAccent,
                                    activeTrackColor = solidAccent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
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
                            Surface(
                                onClick = {
                                    if (activeTab == TextDialogTab.BORDER) borderEnabled = !borderEnabled
                                    else fillEnabled = !fillEnabled
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isOn) toggleAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, if (isOn) toggleAccent else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("text_${activeTab.name.lowercase()}_toggle")
                            ) {
                                Text(
                                    text = if (isOn) "ON" else "OFF",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isOn) toggleAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditorSwatches.forEach { swatch ->
                                val isSel = swatch == activeColor
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(23.dp)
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
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(20.dp)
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
                                    Slider(
                                        value = chosenOpacity,
                                        onValueChange = { chosenOpacity = it },
                                        valueRange = 0.15f..1f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = solidAccent,
                                            activeTrackColor = solidAccent
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(28.dp)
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
                                    Slider(
                                        value = borderWidthRatio,
                                        onValueChange = {
                                            borderWidthRatio = it
                                            borderEnabled = true
                                        },
                                        valueRange = 0.0015f..0.016f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = borderAccent,
                                            activeTrackColor = borderAccent
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(28.dp)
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
                                    Slider(
                                        value = fillOpacity,
                                        onValueChange = {
                                            fillOpacity = it
                                            fillEnabled = true
                                        },
                                        valueRange = 0.08f..1f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = fillAccent,
                                            activeTrackColor = fillAccent
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(28.dp)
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

                        TextButton(
                            onClick = onDismiss,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Cancel", color = solidAccent, style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = {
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
                            },
                            enabled = text.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = solidAccent,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("add_text_place_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextFields,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Place", style = MaterialTheme.typography.labelMedium)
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
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 2.dp)
            )
            TextButton(
                onClick = onScaleDown,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("−", style = MaterialTheme.typography.titleMedium)
            }
            if (percentText != null) {
                Text(
                    text = percentText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            TextButton(
                onClick = onScaleUp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("+", style = MaterialTheme.typography.titleMedium)
            }
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("transform_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete selected item",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Button(
                onClick = onDone,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("lock_badge_done_button")
            ) {
                Text("Done", style = MaterialTheme.typography.labelMedium)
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
