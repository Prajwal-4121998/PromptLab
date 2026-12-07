package com.example.promptlab.quiz.domain

data class QuizRawResult(
    val questions: List<Question>,
    val receivedCount: Int,
)

interface QuizEngine {
    suspend fun fetchQuestions(topic: String, attempt: Int = 1): QuizRawResult
}
