package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.VisaPathway
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

private const val TAG = "VisaAssistantVM"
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

data class AssistantChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface AssistantUiState {
    data object Idle : AssistantUiState
    data object Loading : AssistantUiState
    data object Streaming : AssistantUiState
    data class Error(val message: String) : AssistantUiState
}

class VisaAssistantViewModel : ViewModel() {

    private val sharedSystemInstruction: Content = content {
        text(
            "You are an expert, friendly bilingual (English & Urdu) Germany Visa Advisor inside the Germany Guide app. " +
                "You help applicants with all 7 Germany visa pathways: Student (§16b Bachelor & Master), Duales Studium (§16b Dual Study Program), Ausbildung (§16a), " +
                "Language Course (§16f), Opportunity Card / Chancenkarte (§20a), EU Blue Card (§18g), and Family Reunion (§28/§30). " +
                "Always reply in the exact language requested (Urdu in clear Urdu script when the user writes in Urdu or Urdu mode is active; English otherwise). " +
                "Give practical, concise, accurate guidance covering steps, documents, blocked account rules (€992/mo for §16b, €1,091/mo for §16f/§20a), " +
                "attestations (HEC/IBCC/MOFA where relevant), and interview tips. Remind users to confirm final requirements on their local German embassy portal. " +
                "Format clearly with short bullet points and no overly long walls of text."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val conversationHistory = mutableListOf<Content>()
    private var messageCounter = 0

    private val _messages = MutableStateFlow<List<AssistantChatMessage>>(emptyList())
    val messages: StateFlow<List<AssistantChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AssistantUiState>(AssistantUiState.Idle)
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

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
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendMessage(
        userText: String,
        activePathway: VisaPathway,
        isUrdu: Boolean,
        docsCompleted: Int,
        docsTotal: Int
    ) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _uiState.value is AssistantUiState.Loading || _uiState.value is AssistantUiState.Streaming) {
            return
        }

        val userMsgId = "msg_${++messageCounter}"
        val aiMsgId = "msg_${++messageCounter}"
        val contextPrefix = buildString {
            append("[Context: Active visa = ${activePathway.title.en} (${activePathway.code}), ")
            append("Checklist progress = $docsCompleted/$docsTotal docs completed, ")
            append("Reply language = ${if (isUrdu) "Urdu" else "English"}]\n")
            append(trimmed)
        }

        _messages.value = _messages.value + AssistantChatMessage(
            id = userMsgId,
            isUser = true,
            text = trimmed
        )
        _uiState.value = AssistantUiState.Loading

        viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    val historySnapshot = conversationHistory.toList()
                    val chat = model.startChat(history = historySnapshot)
                    val accumulated = StringBuilder()

                    chat.sendMessageStream(contextPrefix).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _uiState.value = AssistantUiState.Streaming
                            upsertStreamingMessage(aiMsgId, accumulated.toString(), isStreaming = true)
                        }
                    }
                    accumulated.toString()
                }

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text(contextPrefix) })
                    conversationHistory.add(content("model") { text(replyText) })
                    upsertStreamingMessage(aiMsgId, replyText, isStreaming = false)
                    _uiState.value = AssistantUiState.Idle
                } else {
                    removeMessage(aiMsgId)
                    _uiState.value = AssistantUiState.Error(
                        if (isUrdu) "جواب خالی موصول ہوا۔ دوبارہ کوشش کریں۔"
                        else "The assistant returned an empty response. Please try again."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Visa assistant timed out after fallback attempt", e)
                removeMessageIfEmpty(aiMsgId)
                _uiState.value = AssistantUiState.Error(
                    if (isUrdu) "وقت ختم ہو گیا۔ براہ کرم دوبارہ کوشش کریں۔"
                    else "Request timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI visa assistant failed", e)
                removeMessageIfEmpty(aiMsgId)
                _uiState.value = AssistantUiState.Error(
                    e.localizedMessage ?: if (isUrdu) "کچھ غلط ہو گیا۔ دوبارہ کوشش کریں۔" else "Unable to reach the assistant. Please try again."
                )
            }
        }
    }

    private fun upsertStreamingMessage(id: String, text: String, isStreaming: Boolean) {
        val current = _messages.value
        val existingIdx = current.indexOfFirst { it.id == id }
        _messages.value = if (existingIdx >= 0) {
            current.toMutableList().apply {
                this[existingIdx] = AssistantChatMessage(id = id, isUser = false, text = text, isStreaming = isStreaming)
            }
        } else {
            current + AssistantChatMessage(id = id, isUser = false, text = text, isStreaming = isStreaming)
        }
    }

    private fun removeMessage(id: String) {
        _messages.value = _messages.value.filterNot { it.id == id }
    }

    private fun removeMessageIfEmpty(id: String) {
        _messages.value = _messages.value.filterNot { it.id == id && it.text.isBlank() }
    }

    fun clearError() {
        if (_uiState.value is AssistantUiState.Error) {
            _uiState.value = AssistantUiState.Idle
        }
    }

    fun clearConversation() {
        conversationHistory.clear()
        _messages.value = emptyList()
        _uiState.value = AssistantUiState.Idle
    }
}
