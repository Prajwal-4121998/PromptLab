package com.example.promptlab.quiz.domain

object QuestionRules {

    private val VALID_LEVELS = setOf("easy", "medium", "hard")

    fun isValid(question: Question): Boolean {
        if (question.question.isBlank()) return false
        if (question.explanation.isBlank()) return false
        if (question.answer !in 0..3) return false
        if (question.level.trim().lowercase() !in VALID_LEVELS) return false
        if (question.options.size != 4) return false
        if (question.options.any { it.isBlank() }) return false
        val normalizedOptions = question.options.map { it.trim().lowercase() }
        if (normalizedOptions.distinct().size != 4) return false
        return true
    }
}
