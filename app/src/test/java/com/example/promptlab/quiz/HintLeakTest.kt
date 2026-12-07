package com.example.promptlab.quiz

import com.example.promptlab.quiz.domain.Question
import com.example.promptlab.quiz.domain.isHintLeaked
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HintLeakTest {

    @Test
    fun hintLeakCheck_detectsCorrectOptionInHint() {
        val q = Question(
            question = "Planet?",
            options = listOf("Jupiter", "Saturn", "Uranus", "Neptune"),
            answer = 1,
            explanation = "Exp",
            level = "easy",
        )

        assertTrue(isHintLeaked("The answer is Saturn.", q))
        assertFalse(isHintLeaked("Think about rings.", q))
    }
}
