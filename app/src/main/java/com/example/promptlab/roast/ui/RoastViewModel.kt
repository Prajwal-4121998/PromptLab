package com.example.promptlab.roast.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.promptlab.core.ai.AiError
import com.example.promptlab.core.ai.toAiError
import com.example.promptlab.roast.domain.RoastParser
import com.example.promptlab.roast.domain.RoastSource
import com.example.promptlab.roast.domain.Style
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RoastViewModel(
    private val source: RoastSource,
    private val log: (String) -> Unit = {},
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoastUiState())
    val uiState: StateFlow<RoastUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun onEvent(event: RoastEvent) {
        when (event) {
            is RoastEvent.CodeChanged -> {
                if (!_uiState.value.isStreaming) {
                    _uiState.update {
                        it.copy(code = event.code.take(RoastLimits.MAX_CODE_CHARS))
                    }
                }
            }

            is RoastEvent.StyleSelected -> {
                if (!_uiState.value.isStreaming) {
                    _uiState.update { it.copy(style = event.style) }
                }
            }

            RoastEvent.RoastClicked -> roast()
            RoastEvent.StopClicked -> stop()

            RoastEvent.RoastAgainClicked -> {
                _uiState.update {
                    if (it.isStreaming) it else it.copy(result = RoastResult.Idle)
                }
            }
        }
    }

    private fun roast() {
        val state = _uiState.value
        if (!state.canRoast) return

        val code = state.code.trim()
        val style = state.style

        _uiState.update {
            it.copy(submittedCode = code, result = RoastResult.Streaming(""))
        }

        job = viewModelScope.launch {
            val text = StringBuilder()
            try {
                source.stream(style, code).collect { chunk ->
                    text.append(chunk)
                    _uiState.update { it.copy(result = RoastResult.Streaming(text.toString())) }
                }
                if (text.isBlank()) {
                    _uiState.update { it.copy(result = RoastResult.Error(AiError.Unknown)) }
                } else {
                    finish(style, code, text.toString(), wasStopped = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val aiError = e.toAiError()
                _uiState.update { it.copy(result = RoastResult.Error(aiError)) }
            }
        }
    }

    private fun stop() {
        val streaming = _uiState.value.result as? RoastResult.Streaming ?: return
        job?.cancel()

        if (streaming.text.isBlank()) {
            _uiState.update { it.copy(result = RoastResult.Idle) }
        } else {
            val state = _uiState.value
            finish(state.style, state.submittedCode, streaming.text, wasStopped = true)
        }
    }

    private fun finish(style: Style, code: String, text: String, wasStopped: Boolean) {
        val review = RoastParser.parse(text)
        val format = if (review.followsFormat) "OK" else "BAD"
        val codeTag = code.lineSequence().first().take(30)
        log("ROAST | style=$style | format=$format | score=${review.score ?: "-"} | stopped=$wasStopped | code=$codeTag")

        _uiState.update { it.copy(result = RoastResult.Done(review, wasStopped)) }
    }
}
