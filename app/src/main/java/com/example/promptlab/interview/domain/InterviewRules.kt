package com.example.promptlab.interview.domain

const val TOTAL_QUESTIONS = 5
const val READY_MESSAGE = "I'm ready. Ask question 1."

fun answerMessage(number: Int, answer: String): String =
    "Answer $number of $TOTAL_QUESTIONS: $answer"

object InterviewOptions {
    val topics = listOf("Jetpack Compose", "Kotlin Coroutines", "App Architecture", "Android Testing")
    val levels = listOf("Junior", "Mid-level", "Senior")
}
