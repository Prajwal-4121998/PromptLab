package com.example.promptlab.interview.ui

import com.example.promptlab.interview.domain.FinalResult
import com.example.promptlab.interview.domain.InterviewError
import com.example.promptlab.interview.domain.InterviewOptions
import com.example.promptlab.interview.domain.Usage

enum class InterviewStage { Setup, Interview, Scorecard }

data class ChatMessage(val id: Long, val fromUser: Boolean, val text: String)

data class InterviewUiState(
    val stage: InterviewStage = InterviewStage.Setup,
    val topic: String = InterviewOptions.topics.first(),
    val level: String = InterviewOptions.levels[1],
    val messages: List<ChatMessage> = emptyList(),
    /** The answer the user is about to give, 1 to 5. Also the question number on screen. */
    val answerNumber: Int = 1,
    val draft: String = "",
    val isLoading: Boolean = false,
    val error: InterviewError? = null,
    val totalUsage: Usage = Usage(),
    /** Input tokens of every request so far, one bar each. */
    val meter: List<Int> = emptyList(),
    val full: FinalResult? = null,
    val last3: FinalResult? = null,
) {
    val canSend: Boolean
        get() = stage == InterviewStage.Interview && draft.isNotBlank() && !isLoading
}
