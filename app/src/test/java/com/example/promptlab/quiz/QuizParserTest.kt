package com.example.promptlab.quiz

import com.example.promptlab.quiz.data.QuizParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizParserTest {

    @Test
    fun parse_oneBrokenQuestionAmongGoodOnes_returnsGoodOnes() {
        val jsonText = """
            {
              "questions": [
                {
                  "question": "Q1?",
                  "options": ["A", "B", "C", "D"],
                  "answer": 0,
                  "explanation": "Exp1",
                  "level": "easy"
                },
                "this is a broken string item instead of question object",
                {
                  "question": "Q2?",
                  "options": ["W", "X", "Y", "Z"],
                  "answer": 2,
                  "explanation": "Exp2",
                  "level": "medium"
                }
              ]
            }
        """.trimIndent()

        val result = QuizParser.parse(jsonText)

        assertEquals(2, result.size)
        assertEquals("Q1?", result[0].question)
        assertEquals("Q2?", result[1].question)
    }

    @Test
    fun parse_emptyAndGarbageInput_returnsEmptyList() {
        assertTrue(QuizParser.parse("").isEmpty())
        assertTrue(QuizParser.parse("   ").isEmpty())
        assertTrue(QuizParser.parse("Invalid JSON string syntax {{").isEmpty())
    }
}
