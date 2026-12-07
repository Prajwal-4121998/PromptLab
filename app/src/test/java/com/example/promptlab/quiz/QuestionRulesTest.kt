package com.example.promptlab.quiz

import com.example.promptlab.quiz.domain.Question
import com.example.promptlab.quiz.domain.QuestionRules
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionRulesTest {

    private val validQuestion = Question(
        question = "What is the capital of India?",
        options = listOf("New Delhi", "Mumbai", "Kolkata", "Chennai"),
        answer = 0,
        explanation = "New Delhi is the capital of India.",
        level = "easy",
    )

    @Test
    fun validQuestion_isAccepted() {
        assertTrue(QuestionRules.isValid(validQuestion))
    }

    @Test
    fun blankQuestion_isRejected() {
        assertFalse(QuestionRules.isValid(validQuestion.copy(question = "   ")))
    }

    @Test
    fun blankExplanation_isRejected() {
        assertFalse(QuestionRules.isValid(validQuestion.copy(explanation = "")))
    }

    @Test
    fun invalidAnswerIndex_isRejected() {
        assertFalse(QuestionRules.isValid(validQuestion.copy(answer = -1)))
        assertFalse(QuestionRules.isValid(validQuestion.copy(answer = 4)))
    }

    @Test
    fun invalidLevel_isRejected() {
        assertFalse(QuestionRules.isValid(validQuestion.copy(level = "expert")))
    }

    @Test
    fun validLevelCaseInsensitive_isAccepted() {
        assertTrue(QuestionRules.isValid(validQuestion.copy(level = "EASY")))
        assertTrue(QuestionRules.isValid(validQuestion.copy(level = "Medium")))
        assertTrue(QuestionRules.isValid(validQuestion.copy(level = "HARD")))
    }

    @Test
    fun invalidOptionsSize_isRejected() {
        assertFalse(QuestionRules.isValid(validQuestion.copy(options = listOf("A", "B", "C"))))
        assertFalse(QuestionRules.isValid(validQuestion.copy(options = listOf("A", "B", "C", "D", "E"))))
    }

    @Test
    fun blankOption_isRejected() {
        assertFalse(QuestionRules.isValid(validQuestion.copy(options = listOf("A", "B", "", "D"))))
    }

    @Test
    fun duplicateOptionsAfterTrimAndCase_isRejected() {
        assertFalse(QuestionRules.isValid(validQuestion.copy(options = listOf("New Delhi", "new delhi ", "Mumbai", "Chennai"))))
    }
}
