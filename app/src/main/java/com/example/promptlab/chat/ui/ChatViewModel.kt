package com.example.promptlab.chat.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.promptlab.core.ai.AiError
import com.example.promptlab.core.ai.AiModels
import com.example.promptlab.core.ai.AiServiceException
import com.example.promptlab.core.ai.generateContentStreamWithRetry
import com.example.promptlab.core.ai.toAiError
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

class ChatViewModel(
    private val modelProvider: () -> GenerativeModel? = {
        try {
            Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel(
                    modelName = "gemini-3.5-flash-lite",
                    requestOptions = AiModels.defaultRequestOptions
                )
        } catch (_: Throwable) {
            null
        }
    },
    private val streamProvider: suspend (GenerativeModel?, String) -> Flow<GenerateContentResponse> = { model, prompt ->
        if (model != null) {
            model.generateContentStreamWithRetry(prompt, "chat")
        } else {
            throw AiServiceException(AiError.Unknown)
        }
    },
    private val countTokensProvider: suspend (GenerativeModel?, String) -> Int = { model, prompt ->
        if (model != null) {
            model.countTokens(prompt).totalTokens
        } else {
            0
        }
    }
) : ViewModel() {

    private val model by lazy { modelProvider() }

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var streamJob: Job? = null

    fun onPromptChange(text: String) {
        _uiState.update { it.copy(prompt = text) }
    }

    fun onSuggestionClick(text: String) {
        if (_uiState.value.isStreaming) return
        _uiState.update { it.copy(prompt = text) }
        send()
    }

    fun send() {
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty() && _uiState.value.submittedPrompt.isBlank()) return
        val activePrompt = if (prompt.isNotEmpty()) prompt else _uiState.value.submittedPrompt
        if (_uiState.value.isStreaming) return

        _uiState.update {
            it.copy(
                submittedPrompt = activePrompt,
                prompt = "",
                tokenCount = null,
                ttftMs = null,
                totalMs = null,
                isStreaming = true,
                isStopped = false,
                result = ChatResult.Loading
            )
        }

        streamJob = viewModelScope.launch {
            val start = TimeSource.Monotonic.markNow()
            try {
                launch {
                    try {
                        val tokens = countTokensProvider(model, activePrompt)
                        _uiState.update { it.copy(tokenCount = tokens) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        // Token count is a bonus. Ignore its errors.
                    }
                }

                var ttft: Long? = null
                var reply = ""
                var replyTokens: Int? = null
                var thinkingTokens: Int? = null

                streamProvider(model, activePrompt).collect { chunk ->
                    chunk.usageMetadata?.let {
                        replyTokens = it.candidatesTokenCount
                        thinkingTokens = it.thoughtsTokenCount
                    }

                    val text = chunk.text.orEmpty()
                    if (text.isEmpty()) return@collect

                    if (ttft == null) ttft = start.elapsedNow().inWholeMilliseconds
                    reply += text

                    _uiState.update {
                        it.copy(result = ChatResult.Success(reply), ttftMs = ttft)
                    }
                }

                val total = start.elapsedNow().inWholeMilliseconds
                val streamTime = total - (ttft ?: 0L)
                try {
                    Log.d(
                        "PromptLab",
                        "RUN | \"${activePrompt.take(30)}\" | TTFT=$ttft ms | Total=$total ms | " +
                                "Stream=$streamTime ms | Chars=${reply.length} | " +
                                "ReplyTokens=$replyTokens | ThinkingTokens=$thinkingTokens"
                    )
                } catch (_: Throwable) {
                    // Ignore Log.d failure in JVM unit tests
                }

                _uiState.update {
                    it.copy(
                        totalMs = total,
                        isStreaming = false,
                        result = if (reply.isBlank()) ChatResult.Success("(Empty reply)") else it.result
                    )
                }
            } catch (e: CancellationException) {
                val total = start.elapsedNow().inWholeMilliseconds
                _uiState.update { s ->
                    s.copy(
                        totalMs = total,
                        isStreaming = false,
                        isStopped = true,
                        result = if (s.result is ChatResult.Loading) ChatResult.Success("") else s.result
                    )
                }
                throw e
            } catch (e: Exception) {
                val aiError = e.toAiError()
                val partialReply = (_uiState.value.result as? ChatResult.Success)?.reply
                    ?: (_uiState.value.result as? ChatResult.Error)?.partialReply
                _uiState.update {
                    it.copy(
                        isStreaming = false,
                        isStopped = false,
                        result = ChatResult.Error(aiError, partialReply)
                    )
                }
            }
        }
    }

    fun retry() {
        if (_uiState.value.isStreaming) return
        val submitted = _uiState.value.submittedPrompt
        if (submitted.isNotBlank()) {
            _uiState.update { it.copy(prompt = submitted) }
            send()
        }
    }

    fun cancel() {
        streamJob?.cancel()
    }

    fun newChat() {
        cancel()
        _uiState.update { ChatUiState() }
    }
}
