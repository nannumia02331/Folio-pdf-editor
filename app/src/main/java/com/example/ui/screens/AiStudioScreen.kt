package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ai.AiAction
import com.example.ai.AiChatMessage
import com.example.ai.AiUiState
import com.example.data.local.PdfDocumentEntity
import com.example.model.AppLanguage
import com.example.model.localized
import com.example.ui.components.DocumentPickerDialog
import com.example.ui.theme.CobaltTertiary
import com.example.ui.theme.EmeraldSuccess
import java.io.File

@Composable
fun AiStudioScreen(
    documents: List<PdfDocumentEntity>,
    initialDocId: String?,
    initialPageIndex: Int,
    aiState: AiUiState,
    chatMessages: List<AiChatMessage>,
    isChatBusy: Boolean,
    language: AppLanguage,
    onRunAction: (File, Int, AiAction) -> Unit,
    onSendChat: (File?, Int, String) -> Unit,
    onClearChat: () -> Unit,
    onSaveTextAsPdf: (title: String, text: String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDocId by remember(initialDocId, documents) {
        mutableStateOf(initialDocId ?: documents.firstOrNull()?.id)
    }
    val selectedDoc = remember(selectedDocId, documents) {
        documents.firstOrNull { it.id == selectedDocId } ?: documents.firstOrNull()
    }
    var pageIndex by remember(selectedDoc?.id, initialPageIndex) {
        mutableIntStateOf(initialPageIndex.coerceIn(0, ((selectedDoc?.pageCount ?: 1) - 1).coerceAtLeast(0)))
    }
    var showDocPicker by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }
    var lastAction by remember { mutableStateOf<AiAction?>(null) }

    val clipboard = LocalClipboardManager.current
    val aiPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ai_banner_1798133136475)
    } else null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF12161E),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = R.drawable.img_ai_banner_1798133136475,
                                contentDescription = "AI document intelligence",
                                placeholder = aiPreview,
                                error = aiPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            0f to Color(0xE812161E),
                                            0.75f to Color(0x9912161E),
                                            1f to Color(0x4412161E)
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(CobaltTertiary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = localized(language, "TalGol PDF AI Studio", "TalGol PDF AI স্টুডিও"),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = localized(
                                        language,
                                        "Summarize, extract OCR text, translate to বাংলা, and chat directly with any PDF page.",
                                        "যেকোনো PDF পৃষ্ঠার সারসংক্ষেপ, OCR টেক্সট, বাংলা অনুবাদ এবং প্রশ্নোত্তর।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD6DCE6)
                                )
                            }
                        }
                    }
                }

                // Active Document & Page Selector
                item {
                    Surface(
                        onClick = { showDocPicker = true },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = selectedDoc?.title ?: localized(language, "Select a PDF", "একটি PDF বেছে নিন"),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (selectedDoc != null) {
                                        "Page ${pageIndex + 1} of ${selectedDoc.pageCount} • Tap to change"
                                    } else "Import or create a PDF first",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selectedDoc != null && selectedDoc.pageCount > 1) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    OutlinedButton(
                                        onClick = { if (pageIndex > 0) pageIndex-- },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text("‹") }
                                    OutlinedButton(
                                        onClick = { if (pageIndex < selectedDoc.pageCount - 1) pageIndex++ },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text("›") }
                                }
                            }
                        }
                    }
                }

                // Quick Actions Row
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = localized(language, "Quick AI Actions", "দ্রুত AI অ্যাকশন"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AiAction.entries.forEach { action ->
                                AssistChip(
                                    onClick = {
                                        val doc = selectedDoc
                                        if (doc == null) {
                                            onShowMessage("Please select a PDF first.")
                                        } else {
                                            lastAction = action
                                            onRunAction(File(doc.filePath), pageIndex, action)
                                        }
                                    },
                                    label = {
                                        Text(if (language == AppLanguage.BENGALI) action.labelBn else action.labelEn)
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = CobaltTertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("ai_action_${action.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // AI Action Result Area
                item {
                    when (aiState) {
                        is AiUiState.Idle -> Unit
                        is AiUiState.Loading -> {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, CobaltTertiary.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = CobaltTertiary
                                        )
                                        Text(
                                            text = "Analyzing PDF page with Gemini…",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = CobaltTertiary
                                    )
                                }
                            }
                        }
                        is AiUiState.Streaming -> {
                            AiResultCard(
                                title = "${aiState.action.labelEn} (Streaming…)",
                                body = aiState.text,
                                isStreaming = true,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(aiState.text))
                                    onShowMessage("Copied to clipboard")
                                },
                                onSavePdf = {
                                    onSaveTextAsPdf("${selectedDoc?.title ?: "AI"} - ${aiState.action.labelEn}", aiState.text)
                                }
                            )
                        }
                        is AiUiState.Success -> {
                            AiResultCard(
                                title = aiState.action.labelEn,
                                body = aiState.text,
                                isStreaming = false,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(aiState.text))
                                    onShowMessage("Copied to clipboard")
                                },
                                onSavePdf = {
                                    onSaveTextAsPdf("${selectedDoc?.title ?: "AI"} - ${aiState.action.labelEn}", aiState.text)
                                }
                            )
                        }
                        is AiUiState.StructuredSuccess -> {
                            val data = aiState.data
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, CobaltTertiary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = data.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (data.summary.isNotBlank()) {
                                        Text(
                                            text = data.summary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (data.keyPoints.isNotEmpty()) {
                                        Text(
                                            text = "KEY POINTS",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CobaltTertiary
                                        )
                                        data.keyPoints.forEach { pt ->
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text("•", color = CobaltTertiary, fontWeight = FontWeight.Bold)
                                                Text(pt, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                    if (data.actionItems.isNotEmpty()) {
                                        Text(
                                            text = "ACTION ITEMS",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldSuccess
                                        )
                                        data.actionItems.forEach { item ->
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Icon(
                                                    Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = EmeraldSuccess,
                                                    modifier = Modifier
                                                        .padding(top = 2.dp)
                                                        .size(16.dp)
                                                )
                                                Text(item, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                    val flatText = buildString {
                                        appendLine(data.title)
                                        appendLine()
                                        appendLine(data.summary)
                                        appendLine()
                                        appendLine("Key Points:")
                                        data.keyPoints.forEach { appendLine("- $it") }
                                        if (data.actionItems.isNotEmpty()) {
                                            appendLine()
                                            appendLine("Action Items:")
                                            data.actionItems.forEach { appendLine("[ ] $it") }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            clipboard.setText(AnnotatedString(flatText))
                                            onShowMessage("Copied takeaways")
                                        }) {
                                            Icon(Icons.Filled.ContentCopy, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Copy")
                                        }
                                        Button(onClick = {
                                            onSaveTextAsPdf("${data.title} - Takeaways", flatText)
                                        }) {
                                            Icon(Icons.Filled.PictureAsPdf, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Save PDF")
                                        }
                                    }
                                }
                            }
                        }
                        is AiUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                        Text(
                                            text = "AI Analysis Failed",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                    Text(
                                        text = aiState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    if (selectedDoc != null && lastAction != null) {
                                        OutlinedButton(
                                            onClick = { onRunAction(File(selectedDoc.filePath), pageIndex, lastAction!!) }
                                        ) {
                                            Icon(Icons.Filled.Refresh, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Retry")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Chat Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = localized(language, "Chat with this PDF", "PDF-এর সাথে চ্যাট করুন"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (chatMessages.isNotEmpty()) {
                            IconButton(onClick = onClearChat) {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear chat")
                            }
                        }
                    }
                }

                if (chatMessages.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = localized(
                                    language,
                                    "Ask anything about the selected page—e.g. \"Explain this in simple Bengali\", \"What are the key numbers?\", or \"Draft a reply email\".",
                                    "নির্বাচিত পৃষ্ঠা সম্পর্কে যেকোনো প্রশ্ন করুন—যেমন: \"সহজ বাংলায় বুঝিয়ে দিন\" বা \"মূল সংখ্যাগুলো কী কী?\""
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(chatMessages, key = { it.id }) { msg ->
                        ChatBubble(msg = msg)
                    }
                }
            }

            // Composer Bar
            Surface(
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text(localized(language, "Ask about this page…", "এই পৃষ্ঠা সম্পর্কে লিখুন…")) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input")
                    )
                    FilledIconButton(
                        onClick = {
                            val text = chatInput.trim()
                            if (text.isNotEmpty()) {
                                onSendChat(selectedDoc?.let { File(it.filePath) }, pageIndex, text)
                                chatInput = ""
                            }
                        },
                        enabled = !isChatBusy && chatInput.isNotBlank(),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_chat_send_button")
                    ) {
                        if (isChatBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                        }
                    }
                }
            }
        }
    }

    if (showDocPicker) {
        DocumentPickerDialog(
            title = "Select PDF for AI Studio",
            documents = documents,
            onDismiss = { showDocPicker = false },
            onSelect = { doc ->
                selectedDocId = doc.id
                pageIndex = 0
                showDocPicker = false
            }
        )
    }
}

@Composable
private fun AiResultCard(
    title: String,
    body: String,
    isStreaming: Boolean,
    onCopy: () -> Unit,
    onSavePdf: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, CobaltTertiary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CobaltTertiary, modifier = Modifier.size(18.dp))
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = CobaltTertiary)
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!isStreaming) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onCopy) {
                        Icon(Icons.Filled.ContentCopy, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy")
                    }
                    Button(onClick = onSavePdf) {
                        Icon(Icons.Filled.PictureAsPdf, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save as PDF")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(msg: AiChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (msg.isUser) 18.dp else 4.dp,
                bottomEnd = if (msg.isUser) 4.dp else 18.dp
            ),
            color = if (msg.isUser) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (msg.text.isEmpty() && msg.isStreaming) {
                    Text(
                        "Thinking…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
