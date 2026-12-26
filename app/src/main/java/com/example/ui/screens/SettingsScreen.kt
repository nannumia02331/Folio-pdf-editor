package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.local.SavedSignatureEntity
import com.example.data.local.UserPreferences
import com.example.model.AppLanguage
import com.example.model.CommentIconStyle
import com.example.model.CompressionPreset
import com.example.model.NormalizedPoint
import com.example.model.ReadingTheme
import com.example.model.ThemeMode
import com.example.model.extractColorAlpha
import com.example.model.formatFileSize
import com.example.model.localized
import com.example.model.withColorAlpha
import com.example.pdf.AnnotationSerializer
import com.example.ui.components.ColorfulVoiceBadge
import com.example.ui.components.CommentColorPickerRow
import com.example.ui.components.CommentIconPickerRow
import com.example.ui.components.CommentOpacitySliderRow
import com.example.ui.components.CommentSizeSliderRow
import com.example.ui.components.IconShapeStyleToggle
import com.example.ui.components.PinDialog
import com.example.ui.components.SignaturePadDialog
import com.example.ui.components.StylishCommentBadge
import com.example.ui.components.VoiceColorPickerRow
import com.example.ui.components.VoiceOpacitySliderRow
import com.example.ui.components.VoiceSizeSliderRow
import androidx.compose.ui.platform.LocalDensity

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    signatures: List<SavedSignatureEntity>,
    storageBytes: Long,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetReadingTheme: (ReadingTheme) -> Unit,
    onSetCompression: (CompressionPreset) -> Unit,
    onSetCommentIcon: (CommentIconStyle) -> Unit,
    onSetCommentColor: (Long) -> Unit,
    onSetCommentSize: (Float) -> Unit,
    onSetCommentShowCircle: (Boolean) -> Unit = {},
    onSetVoiceColor: (Long) -> Unit = {},
    onSetVoiceSize: (Float) -> Unit = {},
    onSetVoiceShowCircle: (Boolean) -> Unit = {},
    onSaveDrawnSignature: (String, List<List<NormalizedPoint>>, Long) -> Unit,
    onSaveTypedSignature: (String, String, Long) -> Unit,
    onDeleteSignature: (String) -> Unit,
    onSetPin: (String) -> Unit,
    onClearPin: () -> Unit,
    onClearThumbCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = preferences.language
    var showSigPad by remember { mutableStateOf(false) }
    var showSetPin by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = localized(lang, "Studio Settings", "সেটিংস ও স্বাক্ষর"),
                    style = MaterialTheme.typography.headlineLarge
                )
            }

            // Saved Signatures Section
            item {
                SettingsCard(title = localized(lang, "Saved Signatures", "সংরক্ষিত স্বাক্ষর")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = localized(
                                lang,
                                "${signatures.size} signature(s) ready for Fill & Sign",
                                "${signatures.size} টি স্বাক্ষর প্রস্তুত আছে"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { showSigPad = true },
                            modifier = Modifier.testTag("add_signature_button")
                        ) {
                            Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(localized(lang, "New", "নতুন"))
                        }
                    }
                    if (signatures.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            signatures.forEach { sig ->
                                SignaturePreviewRow(
                                    sig = sig,
                                    onDelete = { onDeleteSignature(sig.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Appearance & Language
            item {
                SettingsCard(title = localized(lang, "Appearance & Language", "থিম ও ভাষা")) {
                    Text(
                        localized(lang, "App Theme", "অ্যাপ থিম"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(if (lang == AppLanguage.BENGALI) mode.labelBn else mode.labelEn) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        localized(lang, "Language / ভাষা", "ভাষা / Language"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { l ->
                            FilterChip(
                                selected = preferences.language == l,
                                onClick = { onSetLanguage(l) },
                                label = { Text(l.label) },
                                modifier = Modifier.testTag("lang_chip_${l.code}")
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        localized(lang, "Default Reading Mode", "ডিফল্ট পড়ার মোড"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReadingTheme.entries.forEach { rt ->
                            FilterChip(
                                selected = preferences.defaultReadingTheme == rt,
                                onClick = { onSetReadingTheme(rt) },
                                label = { Text(if (lang == AppLanguage.BENGALI) rt.labelBn else rt.labelEn) }
                            )
                        }
                    }
                }
            }

            // Default Comment Icon & Color
            item {
                SettingsCard(title = localized(lang, "Default Comment Icon", "ডিফল্ট কমেন্ট আইকন")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StylishCommentBadge(
                            iconStyle = preferences.defaultCommentIcon,
                            color = Color(preferences.defaultCommentColorArgb.toInt()),
                            diameterDp = 42.dp,
                            showCircle = preferences.defaultCommentShowCircle
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) preferences.defaultCommentIcon.labelBn
                                else preferences.defaultCommentIcon.labelEn,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = localized(
                                    lang,
                                    "Stays active for all new comments until you change it.",
                                    "পরিবর্তন না করা পর্যন্ত সব নতুন কমেন্টে এই আইকন থাকবে।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    CommentIconPickerRow(
                        selectedIcon = preferences.defaultCommentIcon,
                        accentColor = Color(preferences.defaultCommentColorArgb.toInt()),
                        onSelectIcon = onSetCommentIcon
                    )
                    Spacer(Modifier.height(8.dp))
                    CommentColorPickerRow(
                        selectedColorArgb = preferences.defaultCommentColorArgb,
                        onSelectColor = onSetCommentColor
                    )
                    Spacer(Modifier.height(6.dp))
                    CommentOpacitySliderRow(
                        opacity = extractColorAlpha(preferences.defaultCommentColorArgb),
                        accentColor = Color(preferences.defaultCommentColorArgb.toInt()),
                        onOpacityChange = { alpha ->
                            onSetCommentColor(withColorAlpha(preferences.defaultCommentColorArgb, alpha))
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    IconShapeStyleToggle(
                        showCircle = preferences.defaultCommentShowCircle,
                        accentColor = Color(preferences.defaultCommentColorArgb.toInt()),
                        onChangeShowCircle = onSetCommentShowCircle
                    )
                    Spacer(Modifier.height(6.dp))
                    CommentSizeSliderRow(
                        sizeRatio = preferences.defaultCommentSizeRatio,
                        iconStyle = preferences.defaultCommentIcon,
                        accentColor = Color(preferences.defaultCommentColorArgb.toInt()),
                        showCircle = preferences.defaultCommentShowCircle,
                        onSizeChange = onSetCommentSize
                    )
                }
            }

            // Default Voice Icon & Color
            item {
                SettingsCard(title = localized(lang, "Default Voice Icon", "ডিফল্ট ভয়েস আইকন")) {
                    val density = LocalDensity.current
                    val previewPx = with(density) { 42.dp.toPx() }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ColorfulVoiceBadge(
                            color = Color(preferences.defaultVoiceColorArgb.toInt()),
                            sizePx = previewPx,
                            showCircle = preferences.defaultVoiceShowCircle
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localized(lang, "Voice Note Badge", "ভয়েস নোট আইকন"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = localized(
                                    lang,
                                    "Stays active for all new voice notes until you change it.",
                                    "পরিবর্তন না করা পর্যন্ত সব নতুন ভয়েস নোটে এই আইকন থাকবে।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    VoiceColorPickerRow(
                        selectedColorArgb = preferences.defaultVoiceColorArgb,
                        onSelectColor = onSetVoiceColor
                    )
                    Spacer(Modifier.height(6.dp))
                    VoiceOpacitySliderRow(
                        opacity = extractColorAlpha(preferences.defaultVoiceColorArgb),
                        accentColor = Color(preferences.defaultVoiceColorArgb.toInt()),
                        onOpacityChange = { alpha ->
                            onSetVoiceColor(withColorAlpha(preferences.defaultVoiceColorArgb, alpha))
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    IconShapeStyleToggle(
                        showCircle = preferences.defaultVoiceShowCircle,
                        accentColor = Color(preferences.defaultVoiceColorArgb.toInt()),
                        onChangeShowCircle = onSetVoiceShowCircle
                    )
                    Spacer(Modifier.height(6.dp))
                    VoiceSizeSliderRow(
                        sizeRatio = preferences.defaultVoiceSizeRatio,
                        accentColor = Color(preferences.defaultVoiceColorArgb.toInt()),
                        showCircle = preferences.defaultVoiceShowCircle,
                        onSizeChange = onSetVoiceSize
                    )
                }
            }

            // Default Compression
            item {
                SettingsCard(title = localized(lang, "Export & Compression", "এক্সপোর্ট ও কমপ্রেশন")) {
                    Text(
                        localized(lang, "Default compression preset", "ডিফল্ট কমপ্রেশন মান"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompressionPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = preferences.defaultCompression == preset,
                                onClick = { onSetCompression(preset) },
                                label = { Text(if (lang == AppLanguage.BENGALI) preset.labelBn else preset.labelEn) }
                            )
                        }
                    }
                }
            }

            // Security / PIN Vault
            item {
                SettingsCard(title = localized(lang, "Security Vault (PIN Lock)", "সুরক্ষা ভল্ট (PIN লক)")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    text = if (preferences.hasPin) localized(lang, "PIN Lock Enabled", "PIN লক চালু আছে")
                                    else localized(lang, "No PIN Set", "PIN সেট করা নেই"),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = localized(
                                        lang,
                                        "Protects locked PDFs inside TalGol PDF using salted SHA-256.",
                                        "লক করা PDF গুলো অ্যাপের ভেতরে নিরাপদ রাখে।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { showSetPin = true }) {
                            Text(if (preferences.hasPin) localized(lang, "Change PIN", "PIN বদলান") else localized(lang, "Set PIN", "PIN সেট করুন"))
                        }
                        if (preferences.hasPin) {
                            OutlinedButton(onClick = onClearPin) {
                                Text(localized(lang, "Remove PIN", "PIN মুছুন"))
                            }
                        }
                    }
                }
            }

            // Storage
            item {
                SettingsCard(title = localized(lang, "Storage & Cache", "স্টোরেজ ও ক্যাশ")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = formatFileSize(storageBytes),
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = localized(lang, "Local PDFs & exports", "লোকাল PDF এবং এক্সপোর্ট"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = onClearThumbCache) {
                            Icon(Icons.Filled.CleaningServices, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(localized(lang, "Clear Cache", "ক্যাশ মুছুন"))
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_launcher_talgol_fg),
                            contentDescription = "TalGol PDF icon",
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("TalGol PDF v1.0", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Full-featured local PDF reader, editor, annotator, organizer, signer, redactor, compressor, and Gemini AI assistant. Zero third-party ads or subscriptions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showSigPad) {
        SignaturePadDialog(
            onDismiss = { showSigPad = false },
            onSaveDrawn = { label, strokes, color ->
                onSaveDrawnSignature(label, strokes, color)
                showSigPad = false
            },
            onSaveTyped = { label, text, color ->
                onSaveTypedSignature(label, text, color)
                showSigPad = false
            }
        )
    }

    if (showSetPin) {
        PinDialog(
            title = if (preferences.hasPin) "Change Vault PIN" else "Set Vault PIN",
            subtitle = "Enter a 4–6 digit PIN used to lock and unlock protected PDFs.",
            onDismiss = { showSetPin = false },
            onSubmit = { pin ->
                onSetPin(pin)
                showSetPin = false
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
fun SignaturePreviewRow(
    sig: SavedSignatureEntity,
    onDelete: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val strokes = remember(sig.strokesJson) { AnnotationSerializer.decodeStrokesString(sig.strokesJson) }
    val inkColor = Color(sig.colorArgb.toInt())

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFAF8F5)),
                contentAlignment = Alignment.Center
            ) {
                if (sig.isTyped) {
                    Text(
                        text = sig.typedText,
                        style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                        color = inkColor,
                        maxLines = 1
                    )
                } else {
                    Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                        strokes.forEach { pts ->
                            if (pts.size < 2) return@forEach
                            val path = Path().apply {
                                moveTo(pts.first().x * size.width, pts.first().y * size.height)
                                for (i in 1 until pts.size) {
                                    lineTo(pts[i].x * size.width, pts[i].y * size.height)
                                }
                            }
                            drawPath(
                                path = path,
                                color = inkColor,
                                style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = sig.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF161D29)
                )
                Text(
                    text = if (sig.isTyped) "Typed" else "Hand-drawn",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5E6673)
                )
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete signature", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
