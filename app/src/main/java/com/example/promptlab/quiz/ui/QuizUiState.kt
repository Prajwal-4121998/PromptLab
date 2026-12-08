package com.example.promptlab.quiz.ui

import com.example.promptlab.core.ai.AiError
import com.example.promptlab.quiz.domain.QuizRound
import com.example.promptlab.quiz.domain.TopicCleaner

enum class QuizPhase { Topic, Loading, Error, Question, Result }

data class QuizUiState(
    val phase: QuizPhase = QuizPhase.Topic,
    val topicText: String = "",
    val isFromInterview: Boolean = false,
    val errorMessage: String? = null,
    val error: AiError? = null,
    val round: QuizRound? = null,
    val isReported: Boolean = false,
    val showSnackbar: Boolean = false,
    val showExitDialog: Boolean = false,
) {
    val isStartEnabled: Boolean
        get() = TopicCleaner.isUsable(topicText) && phase == QuizPhase.Topic
}
