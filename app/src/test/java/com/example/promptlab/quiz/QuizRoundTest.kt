package com.example.promptlab.quiz

import com.example.promptlab.quiz.domain.GameEndReason
import com.example.promptlab.quiz.domain.Question
import com.example.promptlab.quiz.domain.QuizRound
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizRoundTest {

    private val questions = (1..10).map { id ->
        Question(
            question = "Q$id",
            options = listOf("A", "B", "C", "D"),
            answer = 0,
            explanation = "Exp",
            level = "easy",
        )
    }

    @Test
    fun tableDrivenPrizeTest() {
        val cases = listOf(
            Triple(0, GameEndReason.Wrong, "₹0"),
            Triple(2, GameEndReason.Wrong, "₹2,000"),
            Triple(4, GameEndReason.Wrong, "₹10,000"),
            Triple(9, GameEndReason.Wrong, "₹50,00,000"),
            Triple(10, GameEndReason.Win, "₹1 crore"),
            Triple(2, GameEndReason.Left, "₹2,000"),
            Triple(0, GameEndReason.Left, "₹0"),
        )

        for ((correctCount, endReason, expectedWon) in cases) {
            var round = QuizRound(questions)
            repeat(correctCount) {
                round = round.pickAnswer(0)
                if (!round.isGameOver) {
                    round = round.nextQuestion()
                }
            }
            round = when (endReason) {
                GameEndReason.Wrong -> if (!round.isGameOver) round.pickAnswer(1) else round
                GameEndReason.Win -> round.copy(isGameOver = true, isWon = true, reason = GameEndReason.Win)
                GameEndReason.Left -> round.leaveGame()
            }
            assertEquals(expectedWon, round.wonAmount)
            if (endReason == GameEndReason.Win) {
                assertTrue(round.isWon)
            }
        }
    }

    @Test
    fun rightAnswer_movesUp_and_question10Wins() {
        var round = QuizRound(questions)
        assertEquals(0, round.currentIndex)
        assertEquals("₹1,000", round.currentPrize)

        round = round.pickAnswer(0)
        assertTrue(round.isRevealed)
        assertFalse(round.isGameOver)

        round = round.nextQuestion()
        assertEquals(1, round.currentIndex)

        repeat(8) {
            round = round.pickAnswer(0).nextQuestion()
        }
        assertEquals(9, round.currentIndex)

        round = round.pickAnswer(0)
        assertTrue(round.isGameOver)
        assertTrue(round.isWon)
        assertEquals(GameEndReason.Win, round.reason)
        assertEquals("₹1 crore", round.wonAmount)
    }

    @Test
    fun wrongAnswer_endsGame() {
        var round = QuizRound(questions)
        round = round.pickAnswer(1)
        assertTrue(round.isGameOver)
        assertFalse(round.isWon)
        assertEquals(GameEndReason.Wrong, round.reason)
        assertEquals("₹0", round.wonAmount)
    }

    @Test
    fun fiftyFifty_usedOnce_hides2Wrong() {
        var round = QuizRound(questions)
        assertFalse(round.isFiftyFiftyUsed)
        round = round.useFiftyFifty(Random(1))
        assertTrue(round.isFiftyFiftyUsed)
        assertEquals(2, round.hiddenOptionIndexes.size)
        assertFalse(round.hiddenOptionIndexes.contains(0))
    }

    @Test
    fun optionsLockAfterPick() {
        var round = QuizRound(questions)
        round = round.pickAnswer(0)
        val pickedBefore = round.pickedAnswer
        round = round.pickAnswer(2)
        assertEquals(pickedBefore, round.pickedAnswer)
    }

    @Test
    fun revealedRightThenLeft_countsAsCorrect() {
        var round = QuizRound(questions)
        round = round.pickAnswer(0).nextQuestion()
        round = round.pickAnswer(0).nextQuestion()
        round = round.pickAnswer(0)
        round = round.leaveGame()
        assertEquals(3, round.correctCount)
        assertEquals("₹5,000", round.wonAmount)
    }
}
