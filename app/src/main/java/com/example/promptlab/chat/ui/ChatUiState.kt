package com.example.promptlab.chat.ui

import com.example.promptlab.core.ai.AiError

data class ChatUiState(
    val prompt: String = "",
    val submittedPrompt: String = "",
    val tokenCount: Int? = null,
    val ttftMs: Long? = null,
    val totalMs: Long? = null,
    val isStreaming: Boolean = false,
    val isStopped: Boolean = false,
    val result: ChatResult = ChatResult.Idle
)

sealed interface ChatResult {
    data object Idle : ChatResult
    data object Loading : ChatResult
    data class Success(val reply: String) : ChatResult
    data class Error(val error: AiError, val partialReply: String? = null) : ChatResult
}
