package com.example.promptlab.quiz.domain

import kotlin.random.Random

data class Question(
    val question: String,
    val options: List<String>,
    val answer: Int,
    val explanation: String,
    val level: String,
)

fun Question.shuffle(random: Random): Question {
    val correctOptionText = options[answer]
    val shuffledOptions = options.shuffled(random)
    val newAnswerIndex = shuffledOptions.indexOf(correctOptionText)
    return copy(
        options = shuffledOptions,
        answer = newAnswerIndex,
    )
}
