package com.example.promptlab.quiz

import com.example.promptlab.quiz.domain.Question
import com.example.promptlab.quiz.domain.shuffle
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

class QuestionShuffleTest {

    @Test
    fun shuffle_keepsSameCorrectOptionText() {
        val original = Question(
            question = "Which language is used for Android apps?",
            options = listOf("Java", "Kotlin", "Swift", "Python"),
            answer = 1,
            explanation = "Kotlin is official for Android.",
            level = "easy",
        )
        val originalCorrectText = original.options[original.answer]

        val random = Random(42)
        val shuffled = original.shuffle(random)

        val shuffledCorrectText = shuffled.options[shuffled.answer]
        assertEquals(originalCorrectText, shuffledCorrectText)
        assertEquals("Kotlin", shuffledCorrectText)
    }
}
