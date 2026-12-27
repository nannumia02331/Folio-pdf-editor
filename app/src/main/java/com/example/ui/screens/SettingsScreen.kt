package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedSignatureEntity
import com.example.data.local.UserPreferences
import com.example.model.AppLanguage
import com.example.model.AudioBarPosition
import com.example.model.CommentIconStyle
import com.example.model.CompressionPreset
import com.example.model.CustomStampItem
import com.example.model.DefaultCustomStamps
import com.example.model.DefaultNoteBoxStyles
import com.example.model.NormalizedPoint
import com.example.model.NoteBoxStyle
import com.example.model.ReadingTheme
import com.example.model.ThemeMode
import com.example.model.extractColorAlpha
import com.example.model.formatFileSize
import com.example.model.localized
import com.example.model.withColorAlpha
import com.example.pdf.AnnotationSerializer
import com.example.ui.components.AddStampDialog
import com.example.ui.components.ColorfulVoiceBadge
import com.example.ui.components.CommentColorPickerRow
import com.example.ui.components.CommentIconPickerRow
import com.example.ui.components.CommentOpacitySliderRow
import com.example.ui.components.CommentSizeSliderRow
import com.example.ui.components.IconShapeStyleToggle
import com.example.ui.components.NoteBoxStyleEditorDialog
import com.example.ui.components.NoteBoxStylePreviewCard
import com.example.ui.components.PinDialog
import com.example.ui.components.SignaturePadDialog
import com.example.ui.components.StylishCommentBadge
import com.example.ui.components.VoiceColorPickerRow
import com.example.ui.components.VoiceOpacitySliderRow
import com.example.ui.components.VoiceSizeSliderRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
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
    onSetAudioBarPosition: (AudioBarPosition) -> Unit = {},
    onSaveDrawnSignature: (String, List<List<NormalizedPoint>>, Long) -> Unit,
    onSaveTypedSignature: (String, String, Long) -> Unit,
    onDeleteSignature: (String) -> Unit,
    onSetPin: (String) -> Unit,
    onClearPin: () -> Unit,
    onClearThumbCache: () -> Unit,
    stamps: List<CustomStampItem> = DefaultCustomStamps,
    noteBoxStyles: List<NoteBoxStyle> = DefaultNoteBoxStyles,
    activeNoteBoxStyleId: String = DefaultNoteBoxStyles.first().id,
    onAddStamp: (CustomStampItem) -> Unit = {},
    onDeleteStamp: (String) -> Unit = {},
    onSaveNoteBoxStyle: (NoteBoxStyle, setActive: Boolean) -> Unit = { _, _ -> },
    onDeleteNoteBoxStyle: (String) -> Unit = {},
    onSelectNoteBoxStyle: (String) -> Unit = {},
    showHeaderTitle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val lang = preferences.language
    var showSigPad by remember { mutableStateOf(false) }
    var showAddStamp by remember { mutableStateOf(false) }
    var showSetPin by remember { mutableStateOf(false) }
    var editingNoteBoxState by remember { mutableStateOf<Pair<NoteBoxStyle, Boolean>?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showHeaderTitle) {
                item {
                    Text(
                        text = localized(lang, "Studio Settings", "সেটিংস ও স্টুডিও"),
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }

            // Saved Signatures Section (collapsed by default)
            item {
                CollapsibleSettingsCard(
                    title = localized(lang, "Saved Signatures", "সংরক্ষিত স্বাক্ষর"),
                    subtitle = localized(lang, "${signatures.size} saved", "${signatures.size} টি সংরক্ষিত"),
                    testTag = "settings_section_signatures"
                ) {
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
                        Spacer(Modifier.height(8.dp))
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

            // Saved Stamps Section (NEW — collapsed by default)
            item {
                CollapsibleSettingsCard(
                    title = localized(lang, "Saved Stamps", "সংরক্ষিত স্ট্যাম্প"),
                    subtitle = localized(lang, "${stamps.size} stamps", "${stamps.size} টি স্ট্যাম্প"),
                    testTag = "settings_section_stamps"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = localized(
                                lang,
                                "Create custom text or image stamps for PDFs.",
                                "নতুন টেক্সট বা ছবি স্ট্যাম্প তৈরি ও সংরক্ষণ করুন।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { showAddStamp = true },
                            modifier = Modifier.testTag("settings_add_stamp_button")
                        ) {
                            Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(localized(lang, "New", "নতুন"))
                        }
                    }
                    if (stamps.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            stamps.forEach { stamp ->
                                StampPreviewRow(
                                    stamp = stamp,
                                    onDelete = { onDeleteStamp(stamp.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Note Box Style Studio Section (NEW — collapsed by default)
            item {
                val activeName = noteBoxStyles.firstOrNull { it.id == activeNoteBoxStyleId }?.name
                    ?: noteBoxStyles.firstOrNull()?.name ?: ""
                CollapsibleSettingsCard(
                    title = localized(lang, "Note Box", "নোট বক্স স্টাইল"),
                    subtitle = if (activeName.isNotBlank()) activeName else localized(lang, "${noteBoxStyles.size} styles", "${noteBoxStyles.size} টি স্টাইল"),
                    testTag = "settings_section_note_box"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = localized(
                                lang,
                                "Tap a style to apply it when reading notes. Edit, copy, or design new ones.",
                                "নোট পড়ার বক্সের জন্য একটি স্টাইল বেছে নিন, এডিট বা কপি করুন অথবা নতুন ডিজাইন করুন।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val base = noteBoxStyles.firstOrNull { it.id == activeNoteBoxStyleId }
                                    ?: DefaultNoteBoxStyles.first()
                                editingNoteBoxState = base.copy(
                                    id = "note_style_${UUID.randomUUID()}",
                                    name = "Custom Note Box",
                                    isBuiltIn = false
                                ) to true
                            },
                            modifier = Modifier.testTag("settings_add_note_box_style_button")
                        ) {
                            Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(localized(lang, "New Style", "নতুন"))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        noteBoxStyles.forEach { style ->
                            val isActive = style.id == activeNoteBoxStyleId
                            NoteBoxStylePreviewCard(
                                style = style,
                                isActive = isActive,
                                onSelect = { onSelectNoteBoxStyle(style.id) },
                                onEdit = { editingNoteBoxState = style to false },
                                onCopy = {
                                    val copyStyle = style.copy(
                                        id = "note_style_${UUID.randomUUID()}",
                                        name = "${style.name} Copy",
                                        isBuiltIn = false
                                    )
                                    onSaveNoteBoxStyle(copyStyle, false)
                                },
                                onDelete = if (!style.isBuiltIn || noteBoxStyles.size > 1) {
                                    { onDeleteNoteBoxStyle(style.id) }
                                } else null
                            )
                        }
                    }
                }
            }

            // Audio Duration Bar Position Section (directly below Note Box, collapsed by default)
            item {
                CollapsibleSettingsCard(
                    title = localized(lang, "Audio Duration Bar", "অডিও ডিউরেশন লাইন"),
                    subtitle = if (lang == AppLanguage.BENGALI) preferences.audioBarPosition.labelBn
                    else preferences.audioBarPosition.labelEn,
                    testTag = "settings_section_audio_bar_position"
                ) {
                    Text(
                        text = localized(
                            lang,
                            "Choose where the audio progress line appears while playing or paused, or turn it off.",
                            "অডিও চলাকালীন বা পজ অবস্থায় ডিউরেশন লাইনটি কোথায় দেখাবে তা বেছে নিন অথবা বন্ধ রাখুন।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AudioBarPosition.entries.forEach { pos ->
                            FilterChip(
                                selected = preferences.audioBarPosition == pos,
                                onClick = { onSetAudioBarPosition(pos) },
                                label = {
                                    Text(if (lang == AppLanguage.BENGALI) pos.labelBn else pos.labelEn)
                                },
                                modifier = Modifier.testTag("audio_bar_pos_${pos.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Appearance & Language (collapsed by default)
            item {
                CollapsibleSettingsCard(
                    title = localized(lang, "Appearance & Language", "থিম ও ভাষা"),
                    subtitle = if (lang == AppLanguage.BENGALI) preferences.themeMode.labelBn else preferences.themeMode.labelEn,
                    testTag = "settings_section_appearance"
                ) {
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
                    Spacer(Modifier.height(6.dp))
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
                    Spacer(Modifier.height(6.dp))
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

            // Default Comment Icon & Color (collapsed by default)
            item {
                CollapsibleSettingsCard(
                    title = localized(lang, "Default Comment Icon", "ডিফল্ট কমেন্ট আইকন"),
                    subtitle = if (lang == AppLanguage.BENGALI) preferences.defaultCommentIcon.labelBn else preferences.defaultCommentIcon.labelEn,
                    testTag = "settings_section_comment_icon"
                ) {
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

            // Default Voice Icon & Color (collapsed by default)
            item {
                CollapsibleSettingsCard(
                    title = localized(lang, "Default Voice Icon", "ডিফল্ট ভয়েস আইকন"),
                    subtitle = localized(lang, "Voice Note Badge", "ভয়েস নোট আইকন"),
                    testTag = "settings_section_voice_icon"
                ) {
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

            // Default Compression (collapsed by default)
            item {
                CollapsibleSettingsCard(
                    title = localized(lang, "Export & Compression", "এক্সপোর্ট ও কমপ্রেশন"),
                    subtitle = if (lang == AppLanguage.BENGALI) preferences.defaultCompression.labelBn else preferences.defaultCompression.labelEn,
                    testTag = "settings_section_compression"
                ) {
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

            // Security / PIN Vault (collapsed by default)
            item {
                CollapsibleSettingsCard(
                    title = localized(lang, "Security Vault (PIN Lock)", "সুরক্ষা ভল্ট (PIN লক)"),
                    subtitle = if (preferences.hasPin) localized(lang, "Enabled", "চালু") else localized(lang, "Off", "বন্ধ"),
                    testTag = "settings_section_security"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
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

            // Storage (collapsed by default)
            item {
                CollapsibleSettingsCard(
                    title = localized(lang, "Storage & Cache", "স্টোরেজ ও ক্যাশ"),
                    subtitle = formatFileSize(storageBytes),
                    testTag = "settings_section_storage"
                ) {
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
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_talgol_fg),
                            contentDescription = "TalGol PDF icon",
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("TalGol PDF v1.2", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Full-featured local PDF reader, editor, annotator, organizer, signer, redactor, compressor, and AI assistant. Zero third-party ads or subscriptions.",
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

    if (showAddStamp) {
        AddStampDialog(
            onDismiss = { showAddStamp = false },
            onSave = { newStamp ->
                onAddStamp(newStamp)
                showAddStamp = false
            }
        )
    }

    editingNoteBoxState?.let { (initialStyle, isNew) ->
        NoteBoxStyleEditorDialog(
            initialStyle = initialStyle,
            isCreatingNew = isNew,
            onDismiss = { editingNoteBoxState = null },
            onSave = { saved ->
                onSaveNoteBoxStyle(saved, isNew)
                editingNoteBoxState = null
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
private fun CollapsibleSettingsCard(
    title: String,
    subtitle: String? = null,
    initiallyExpanded: Boolean = false,
    testTag: String = "",
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "settings_chevron_rotation"
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!subtitle.isNullOrBlank() && !expanded) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(rotation)
                    )
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    Spacer(Modifier.height(2.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun StampPreviewRow(
    stamp: CustomStampItem,
    onDelete: () -> Unit
) {
    val accent = Color(stamp.colorArgb.toInt()).copy(alpha = stamp.opacity.coerceIn(0.2f, 1f))
    var thumb by remember(stamp.imagePath) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(stamp.imagePath, stamp.isImage) {
        thumb = if (stamp.isImage && stamp.imagePath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val f = File(stamp.imagePath)
                    if (!f.exists()) return@runCatching null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(f.absolutePath, bounds)
                    var sample = 1
                    while (max(bounds.outWidth / sample, bounds.outHeight / sample) > 192) sample *= 2
                    BitmapFactory.decodeFile(f.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
                        ?.asImageBitmap()
                }.getOrNull()
            }
        } else null
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                val bmp = thumb
                if (stamp.isImage && bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = stamp.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                } else if (stamp.isImage) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = stamp.text.ifBlank { stamp.label },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stamp.label,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (stamp.isImage) "Image stamp" else "Text stamp",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete stamp",
                    tint = MaterialTheme.colorScheme.error
                )
            }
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
