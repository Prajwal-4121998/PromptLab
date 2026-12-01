package com.example.promptlab.ui.chat

data class ChatUiState(
    val prompt: String = "",
    val submittedPrompt: String = "",
    val tokenCount: Int? = null,
    val result: ChatResult = ChatResult.Idle
)

sealed interface ChatResult {
    data object Idle : ChatResult
    data object Loading : ChatResult
    data class Success(val reply: String) : ChatResult
    data class Error(val message: String) : ChatResult
}