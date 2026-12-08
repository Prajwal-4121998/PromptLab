package com.example.promptlab.chat.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.promptlab.core.ai.AiModels
import com.example.promptlab.core.ai.generateContentStreamWithRetry
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

class ChatViewModel : ViewModel() {

    private val model by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = "gemini-3.5-flash-lite",
                requestOptions = AiModels.defaultRequestOptions
            )
    }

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
        if (prompt.isEmpty() || _uiState.value.isStreaming) return

        _uiState.update {
            it.copy(
                submittedPrompt = prompt,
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
                // Token count runs in parallel, so it cannot slow down TTFT.
                launch {
                    try {
                        val tokens = model.countTokens(prompt).totalTokens
                        _uiState.update { it.copy(tokenCount = tokens) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        // Token count is a bonus. Ignore its errors.
                    }
                }

                var ttft: Long? = null
                var reply = ""
                var replyTokens: Int? = null
                var thinkingTokens: Int? = null

                model.generateContentStreamWithRetry(prompt, "chat").collect { chunk ->
                    // Usage numbers usually arrive on the last chunks. Keep the latest.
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
                Log.d(
                    "PromptLab",
                    "RUN | \"${prompt.take(30)}\" | TTFT=$ttft ms | Total=$total ms | " +
                            "Stream=$streamTime ms | Chars=${reply.length} | " +
                            "ReplyTokens=$replyTokens | ThinkingTokens=$thinkingTokens"
                )

                _uiState.update {
                    it.copy(
                        totalMs = total,
                        isStreaming = false,
                        result = if (reply.isBlank()) ChatResult.Success("(Empty reply)") else it.result
                    )
                }
            } catch (e: CancellationException) {
                // User tapped Stop. Keep the partial reply and record the time.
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
                _uiState.update {
                    it.copy(
                        isStreaming = false,
                        result = ChatResult.Error(e.message ?: "Something went wrong")
                    )
                }
            }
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
