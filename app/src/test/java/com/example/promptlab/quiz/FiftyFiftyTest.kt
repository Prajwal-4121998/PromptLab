package com.example.promptlab.quiz

import com.example.promptlab.quiz.domain.FiftyFifty
import com.example.promptlab.quiz.domain.Question
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FiftyFiftyTest {

    @Test
    fun fiftyFifty_hidesExactly2WrongOptions_andNeverTheAnswer() {
        val question = Question(
            question = "Sample?",
            options = listOf("Opt0", "Opt1", "Opt2", "Opt3"),
            answer = 2,
            explanation = "Exp",
            level = "easy",
        )

        val random = Random(123)
        val hiddenIndexes = FiftyFifty.getHiddenOptionIndexes(question, random)

        assertEquals(2, hiddenIndexes.size)
        assertFalse(hiddenIndexes.contains(question.answer))
        assertTrue(hiddenIndexes.all { it in 0..3 })
    }
}
