package com.example.promptlab.roast.ui

import com.example.promptlab.roast.domain.RoastReview
import com.example.promptlab.roast.domain.Style

object RoastLimits {
    /** Longer code costs more tokens and quota. */
    const val MAX_CODE_CHARS = 4_000
}

data class RoastUiState(
    val code: String = "",
    val style: Style = Style.EXAMPLES,
    /** The code that was actually sent. The card shows this one. */
    val submittedCode: String = "",
    val result: RoastResult = RoastResult.Idle,
) {
    val isStreaming: Boolean get() = result is RoastResult.Streaming
    val canRoast: Boolean get() = code.isNotBlank() && !isStreaming
}

sealed interface RoastResult {
    data object Idle : RoastResult

    /** [text] is everything received so far. */
    data class Streaming(val text: String) : RoastResult

    data class Done(
        val review: RoastReview,
        val wasStopped: Boolean,
    ) : RoastResult

    /** A null [message] means: show the default text from strings.xml. */
    data class Error(val message: String?) : RoastResult
}