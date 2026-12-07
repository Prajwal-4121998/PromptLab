package com.example.promptlab.quiz.data

import com.example.promptlab.quiz.domain.Question
import com.example.promptlab.quiz.domain.QuestionReports

class InMemoryQuestionReports : QuestionReports {
    private val reported = mutableListOf<Pair<String, Question>>()

    override suspend fun report(topic: String, question: Question) {
        reported.add(topic to question)
    }

    fun getReported(): List<Pair<String, Question>> = reported.toList()
}
