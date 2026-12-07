package com.example.promptlab.quiz.domain

interface QuestionReports {
    suspend fun report(topic: String, question: Question)
}
