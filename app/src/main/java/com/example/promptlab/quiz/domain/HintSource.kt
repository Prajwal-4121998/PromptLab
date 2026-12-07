package com.example.promptlab.quiz.domain

interface HintSource {
    suspend fun getHint(topic: String, question: Question): String
}

fun isHintLeaked(hint: String, question: Question): Boolean {
    val answerText = question.options.getOrNull(question.answer)?.trim() ?: return false
    if (answerText.length < 2) return false
    return hint.trim().lowercase().contains(answerText.lowercase())
}
