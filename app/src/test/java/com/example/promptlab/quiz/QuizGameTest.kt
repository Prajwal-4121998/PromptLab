package com.example.promptlab.quiz

import com.example.promptlab.quiz.domain.Question
import com.example.promptlab.quiz.domain.QuizEngine
import com.example.promptlab.quiz.domain.QuizGame
import com.example.promptlab.quiz.domain.QuizGameResult
import com.example.promptlab.quiz.domain.QuizRawResult
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizGameTest {

    private fun createQuestion(id: Int, answerIndex: Int): Question = Question(
        question = "Question $id",
        options = listOf("Opt A$id", "Opt B$id", "Opt C$id", "Opt D$id"),
        answer = answerIndex,
        explanation = "Exp $id",
        level = "easy",
    )

    private class FakeQuizEngine(
        private val attempts: List<QuizRawResult>,
        private val exceptionToThrow: Throwable? = null,
    ) : QuizEngine {
        var fetchCallCount = 0

        override suspend fun fetchQuestions(topic: String, attempt: Int): QuizRawResult {
            fetchCallCount++
            exceptionToThrow?.let { throw it }
            val index = (attempt - 1).coerceIn(0, attempts.lastIndex)
            return attempts[index]
        }
    }

    @Test
    fun game_succeedsOnAttempt1() = runTest {
        val questions = (1..12).map { createQuestion(it, answerIndex = (it - 1) % 4) }
        val engine = FakeQuizEngine(listOf(QuizRawResult(questions, receivedCount = 12)))
        val game = QuizGame(engine)

        val result = game.newGame("Topic", Random(1))

        assertTrue(result is QuizGameResult.Ready)
        val ready = result as QuizGameResult.Ready
        assertEquals(10, ready.batch.questions.size)
        assertEquals(1, engine.fetchCallCount)
    }

    @Test
    fun game_failsThenSucceedsOnAttempt2() = runTest {
        val questionsAttempt1 = (1..5).map { createQuestion(it, 0) }
        val questionsAttempt2 = (1..12).map { createQuestion(it, (it - 1) % 4) }

        val engine = FakeQuizEngine(
            listOf(
                QuizRawResult(questionsAttempt1, receivedCount = 5),
                QuizRawResult(questionsAttempt2, receivedCount = 12),
            )
        )
        val game = QuizGame(engine)

        val result = game.newGame("Topic", Random(1))

        assertTrue(result is QuizGameResult.Ready)
        assertEquals(2, engine.fetchCallCount)
    }

    @Test
    fun game_failsTwice_givesBadQuestions() = runTest {
        val questionsAttempt1 = (1..5).map { createQuestion(it, 0) }
        val questionsAttempt2 = (1..8).map { createQuestion(it, 0) }

        val engine = FakeQuizEngine(
            listOf(
                QuizRawResult(questionsAttempt1, receivedCount = 5),
                QuizRawResult(questionsAttempt2, receivedCount = 8),
            )
        )
        val game = QuizGame(engine)

        val result = game.newGame("Topic", Random(1))

        assertEquals(QuizGameResult.BadQuestions, result)
        assertEquals(2, engine.fetchCallCount)
    }

    @Test
    fun game_takesExactly10_andStatsPositionsAreRight() = runTest {
        val questions = mutableListOf<Question>()
        repeat(4) { questions.add(createQuestion(questions.size + 1, answerIndex = 0)) }
        repeat(3) { questions.add(createQuestion(questions.size + 1, answerIndex = 1)) }
        repeat(2) { questions.add(createQuestion(questions.size + 1, answerIndex = 2)) }
        repeat(3) { questions.add(createQuestion(questions.size + 1, answerIndex = 3)) }

        val engine = FakeQuizEngine(listOf(QuizRawResult(questions, receivedCount = 12)))
        val game = QuizGame(engine)

        val result = game.newGame("Topic", Random(1))

        assertTrue(result is QuizGameResult.Ready)
        val ready = result as QuizGameResult.Ready
        val batch = ready.batch

        assertEquals(10, batch.questions.size)
        assertEquals(12, batch.stats.receivedCount)
        assertEquals(12, batch.stats.validCount)

        assertEquals(4, batch.stats.positions.a)
        assertEquals(3, batch.stats.positions.b)
        assertEquals(2, batch.stats.positions.c)
        assertEquals(1, batch.stats.positions.d)
    }

    @Test(expected = CancellationException::class)
    fun game_cancellationExceptionPassesThrough() = runTest {
        val engine = FakeQuizEngine(emptyList(), exceptionToThrow = CancellationException("cancelled"))
        val game = QuizGame(engine)

        game.newGame("Topic", Random(1))
    }
}
