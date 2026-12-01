package com.example.promptlab.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    // Created once. No API key here. Firebase keeps it safe.
    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
//        .generativeModel("gemini-3.8-flash")
        .generativeModel("gemini-3.5-flash-lite")
    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onPromptChange(text: String) {
        _uiState.update { it.copy(prompt = text) }
    }

    fun send() {
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty() || _uiState.value.result is ChatResult.Loading) return

        // Start fresh: loading, no old token count
        _uiState.update {
            it.copy(
                submittedPrompt = prompt,
                prompt = "",
                tokenCount = null,
                result = ChatResult.Loading
            )
        }

        viewModelScope.launch {
            try {
                // Step 1: count tokens before sending
                val tokens = model.countTokens(prompt).totalTokens
                _uiState.update { it.copy(tokenCount = tokens) }

                // Step 2: get the reply
                val response = model.generateContent(prompt)
                val text = response.text ?: "(Empty reply)"
                _uiState.update { it.copy(result = ChatResult.Success(text)) }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        result = ChatResult.Error(e.message ?: "Something went wrong")
                    )
                }
            }
        }
    }
}