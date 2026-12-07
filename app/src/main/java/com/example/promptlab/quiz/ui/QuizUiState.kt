package com.example.promptlab.quiz.ui

import com.example.promptlab.quiz.domain.QuizRound

enum class QuizPhase { Topic, Loading, Error, Question, Result }

data class QuizUiState(
    val phase: QuizPhase = QuizPhase.Topic,
    val topicText: String = "",
    val errorMessage: String? = null,
    val round: QuizRound? = null,
    val isReported: Boolean = false,
    val showSnackbar: Boolean = false,
    val showExitDialog: Boolean = false,
) {
    val isStartEnabled: Boolean
        get() = topicText.trim().isNotBlank() && phase == QuizPhase.Topic
}
