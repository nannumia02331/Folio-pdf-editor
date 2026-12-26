package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pdf.PdfEngine
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File

private const val TAG = "AiPdfAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class AiAction(val labelEn: String, val labelBn: String) {
    SUMMARIZE("Summarize", "সারসংক্ষেপ"),
    TAKEAWAYS("Key Points", "মূল পয়েন্ট"),
    TRANSLATE_BN("Translate → বাংলা", "বাংলায় অনুবাদ"),
    TRANSLATE_EN("Translate → EN", "ইংরেজিতে অনুবাদ"),
    OCR_EXTRACT("OCR Text", "টেক্সট বের করুন"),
    PROOFREAD("Proofread", "সংশোধন")
}

data class StructuredTakeaways(
    val title: String,
    val summary: String,
    val keyPoints: List<String>,
    val actionItems: List<String>
)

data class AiChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String, val action: AiAction) : AiUiState
    data class Success(val text: String, val action: AiAction) : AiUiState
    data class StructuredSuccess(val data: StructuredTakeaways) : AiUiState
    data class Error(val message: String) : AiUiState
}

class AiAssistantViewModel : ViewModel() {

    private val systemPrompt = content {
        text(
            "You are TalGol PDF AI, a sharp, concise document assistant inside a mobile PDF editor. " +
                "Inspect the attached PDF page images faithfully. Never invent facts not visible in the document. " +
                "Use crisp, readable formatting without clutter."
        )
    }

    private fun createGeneralModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createGeneralModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createGeneralModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val takeawaysSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Document or page title"),
            "summary" to Schema.string(description = "Concise 2-sentence executive summary"),
            "keyPoints" to Schema.array(
                items = Schema.string(),
                description = "Up to 5 essential bullet points visible on the page"
            ),
            "actionItems" to Schema.array(
                items = Schema.string(),
                description = "Actionable next steps, deadlines, or signatures needed"
            )
        )
    )

    private fun createTakeawaysModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = takeawaysSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryTakeawaysModel by lazy {
        createTakeawaysModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackTakeawaysModel by lazy {
        createTakeawaysModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatBusy = MutableStateFlow(false)
    val isChatBusy: StateFlow<Boolean> = _isChatBusy.asStateFlow()

    private val chatHistory = mutableListOf<Content>()
    private var lastLoadedDocKey: String? = null

    fun resetState() {
        _uiState.value = AiUiState.Idle
    }

    fun clearChat() {
        chatHistory.clear()
        _chatMessages.value = emptyList()
        lastLoadedDocKey = null
    }

    fun runActionOnPdfPage(
        pdfFile: File,
        pageIndex: Int,
        action: AiAction,
        targetLanguage: String = "Bengali"
    ) {
        viewModelScope.launch {
            _uiState.value = AiUiState.Loading
            var bitmap: Bitmap? = null
            try {
                bitmap = PdfEngine.renderForAi(pdfFile, pageIndex)
                if (bitmap == null) {
                    _uiState.value = AiUiState.Error("Could not render this PDF page for AI analysis.")
                    return@launch
                }
                if (action == AiAction.TAKEAWAYS) {
                    runStructuredTakeaways(bitmap)
                    return@launch
                }
                val instruction = when (action) {
                    AiAction.SUMMARIZE ->
                        "Provide a clear executive summary of this PDF page in bullet points with any key figures or dates."
                    AiAction.TRANSLATE_BN ->
                        "Translate all readable text on this PDF page accurately into natural, fluent Bengali (বাংলা). Preserve structure and numbers."
                    AiAction.TRANSLATE_EN ->
                        "Translate all readable text on this PDF page accurately into clear English. Preserve structure and numbers."
                    AiAction.OCR_EXTRACT ->
                        "Extract all visible text from this PDF page verbatim using clean line breaks and paragraphs. Output only the extracted text."
                    AiAction.PROOFREAD ->
                        "Proofread the text on this PDF page. List any grammar, spelling, or clarity issues and offer an improved rewrite."
                    AiAction.TAKEAWAYS ->
                        "Summarize key points."
                }
                val prompt = content {
                    image(bitmap)
                    text(instruction)
                }
                val result = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.value = AiUiState.Streaming(buffer.toString(), action)
                        }
                    }
                    buffer.toString()
                }
                if (result.isNotBlank()) {
                    _uiState.value = AiUiState.Success(result, action)
                } else {
                    _uiState.value = AiUiState.Error("AI returned an empty response. Try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI action timed out", e)
                _uiState.value = AiUiState.Error("Request timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI action failed", e)
                _uiState.value = AiUiState.Error(e.localizedMessage ?: "AI analysis failed.")
            } finally {
                bitmap?.recycle()
            }
        }
    }

    private suspend fun runStructuredTakeaways(bitmap: Bitmap) {
        val prompt = content {
            image(bitmap)
            text(
                "Analyze this PDF page and return the document title, a crisp 2-sentence summary, " +
                    "up to 5 key points, and any action items or next steps shown."
            )
        }
        val jsonString = runWithFallback(
            primary = primaryTakeawaysModel,
            fallback = fallbackTakeawaysModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            _uiState.value = AiUiState.Error("AI returned empty structured output.")
            return
        }
        val json = JSONObject(jsonString)
        val title = json.optString("title", "Document Overview")
        val summary = json.optString("summary", "")
        val pointsArr = json.optJSONArray("keyPoints")
        val keyPoints = buildList {
            if (pointsArr != null) {
                for (i in 0 until pointsArr.length()) {
                    add(pointsArr.optString(i))
                }
            }
        }
        val actionsArr = json.optJSONArray("actionItems")
        val actionItems = buildList {
            if (actionsArr != null) {
                for (i in 0 until actionsArr.length()) {
                    add(actionsArr.optString(i))
                }
            }
        }
        _uiState.value = AiUiState.StructuredSuccess(
            StructuredTakeaways(
                title = title,
                summary = summary,
                keyPoints = keyPoints.filter { it.isNotBlank() },
                actionItems = actionItems.filter { it.isNotBlank() }
            )
        )
    }

    fun sendChatMessage(pdfFile: File?, pageIndex: Int, userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isChatBusy.value) return
        viewModelScope.launch {
            _isChatBusy.value = true
            val docKey = pdfFile?.let { "${it.absolutePath}#$pageIndex" }
            if (docKey != lastLoadedDocKey) {
                chatHistory.clear()
                lastLoadedDocKey = docKey
            }
            val userMsg = AiChatMessage(isUser = true, text = trimmed)
            val botPlaceholder = AiChatMessage(isUser = false, text = "", isStreaming = true)
            _chatMessages.value = _chatMessages.value + userMsg + botPlaceholder

            var pageBitmap: Bitmap? = null
            try {
                if (pdfFile != null && chatHistory.isEmpty()) {
                    pageBitmap = PdfEngine.renderForAi(pdfFile, pageIndex)
                }
                val requestContent = content("user") {
                    if (pageBitmap != null) image(pageBitmap)
                    text(trimmed)
                }
                val reply = runWithFallback { model ->
                    val chat = model.startChat(history = chatHistory.toList())
                    val buffer = StringBuilder()
                    chat.sendMessageStream(requestContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            updateBotMessage(botPlaceholder.id, buffer.toString(), streaming = true)
                        }
                    }
                    buffer.toString()
                }
                if (reply.isNotBlank()) {
                    updateBotMessage(botPlaceholder.id, reply, streaming = false)
                    chatHistory.add(content("user") { text(trimmed) })
                    chatHistory.add(content("model") { text(reply) })
                } else {
                    updateBotMessage(botPlaceholder.id, "Empty reply received. Please try again.", streaming = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                updateBotMessage(botPlaceholder.id, "Timed out waiting for response. Please retry.", streaming = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                updateBotMessage(botPlaceholder.id, "Error: ${e.localizedMessage ?: "Failed to reply."}", streaming = false)
            } finally {
                pageBitmap?.recycle()
                _isChatBusy.value = false
            }
        }
    }

    private fun updateBotMessage(id: String, text: String, streaming: Boolean) {
        _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg.id == id) msg.copy(text = text, isStreaming = streaming) else msg
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T = runWithFallback(primaryModel, fallbackModel, block)

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }
}
