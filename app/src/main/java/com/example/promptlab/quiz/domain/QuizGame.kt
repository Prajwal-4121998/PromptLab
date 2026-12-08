package com.example.promptlab.quiz.domain

import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeout

data class PositionCounts(
    val a: Int,
    val b: Int,
    val c: Int,
    val d: Int,
)

data class QuizStats(
    val receivedCount: Int,
    val validCount: Int,
    val positions: PositionCounts,
)

data class QuizBatch(
    val questions: List<Question>,
    val stats: QuizStats,
)

sealed interface QuizGameResult {
    data class Ready(val batch: QuizBatch) : QuizGameResult
    data object BadQuestions : QuizGameResult
}

class QuizGame(private val engine: QuizEngine) {

    suspend fun newGame(topic: String, random: Random = Random): QuizGameResult =
        withTimeout(45.seconds) {
            val result1 = engine.fetchQuestions(topic, attempt = 1)
            val valid1 = result1.questions.filter { QuestionRules.isValid(it) }
            if (valid1.size >= 10) {
                val chosen = valid1.take(10)
                val stats = calculateStats(result1.receivedCount, valid1.size, chosen)
                val shuffled = chosen.map { it.shuffle(random) }
                return@withTimeout QuizGameResult.Ready(QuizBatch(questions = shuffled, stats = stats))
            }

            val result2 = engine.fetchQuestions(topic, attempt = 2)
            val valid2 = result2.questions.filter { QuestionRules.isValid(it) }
            if (valid2.size >= 10) {
                val chosen = valid2.take(10)
                val stats = calculateStats(result2.receivedCount, valid2.size, chosen)
                val shuffled = chosen.map { it.shuffle(random) }
                return@withTimeout QuizGameResult.Ready(QuizBatch(questions = shuffled, stats = stats))
            }

            QuizGameResult.BadQuestions
        }

    private fun calculateStats(receivedCount: Int, validCount: Int, chosenQuestions: List<Question>): QuizStats {
        val a = chosenQuestions.count { it.answer == 0 }
        val b = chosenQuestions.count { it.answer == 1 }
        val c = chosenQuestions.count { it.answer == 2 }
        val d = chosenQuestions.count { it.answer == 3 }
        return QuizStats(
            receivedCount = receivedCount,
            validCount = validCount,
            positions = PositionCounts(a = a, b = b, c = c, d = d),
        )
    }
}
