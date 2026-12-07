package com.example.promptlab.quiz.domain

import kotlin.random.Random

enum class GameEndReason { Wrong, Win, Left }

data class QuizRound(
    val questions: List<Question>,
    val currentIndex: Int = 0,
    val pickedAnswer: Int? = null,
    val isRevealed: Boolean = false,
    val isFiftyFiftyUsed: Boolean = false,
    val hiddenOptionIndexes: List<Int> = emptyList(),
    val isHintUsed: Boolean = false,
    val aiHintText: String? = null,
    val isHintLoading: Boolean = false,
    val isGameOver: Boolean = false,
    val isWon: Boolean = false,
    val lastMissedQuestion: Question? = null,
    val lastMissedUserAnswer: Int? = null,
    val reason: GameEndReason? = null,
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentIndex)

    val currentPrize: String
        get() = PrizeLadder.prizes.getOrNull(currentIndex) ?: "₹0"

    val correctCount: Int
        get() = when {
            isWon -> questions.size
            isGameOver && reason == GameEndReason.Wrong -> currentIndex
            isGameOver && reason == GameEndReason.Left -> if (isRevealed && pickedAnswer == currentQuestion?.answer) currentIndex + 1 else currentIndex
            isRevealed && pickedAnswer == currentQuestion?.answer -> currentIndex + 1
            else -> currentIndex
        }

    val wonAmount: String
        get() = when {
            isWon -> PrizeLadder.prizes.last()
            correctCount > 0 -> PrizeLadder.prizes[correctCount - 1]
            else -> "₹0"
        }

    val questionNumberString: String
        get() = "Question ${currentIndex + 1} of ${questions.size}"

    fun pickAnswer(answerIndex: Int): QuizRound {
        if (pickedAnswer != null || isRevealed || isGameOver) return this
        val q = currentQuestion ?: return this
        val isCorrect = answerIndex == q.answer

        return if (isCorrect) {
            if (currentIndex == questions.lastIndex) {
                copy(
                    pickedAnswer = answerIndex,
                    isRevealed = true,
                    isGameOver = true,
                    isWon = true,
                    reason = GameEndReason.Win,
                )
            } else {
                copy(
                    pickedAnswer = answerIndex,
                    isRevealed = true,
                )
            }
        } else {
            copy(
                pickedAnswer = answerIndex,
                isRevealed = true,
                isGameOver = true,
                isWon = false,
                lastMissedQuestion = q,
                lastMissedUserAnswer = answerIndex,
                reason = GameEndReason.Wrong,
            )
        }
    }

    fun nextQuestion(): QuizRound {
        if (!isRevealed || isGameOver || currentIndex >= questions.lastIndex) return this
        val q = currentQuestion ?: return this
        if (pickedAnswer != q.answer) return this

        return copy(
            currentIndex = currentIndex + 1,
            pickedAnswer = null,
            isRevealed = false,
            hiddenOptionIndexes = emptyList(),
            aiHintText = null,
        )
    }

    fun useFiftyFifty(random: Random): QuizRound {
        if (isFiftyFiftyUsed || isRevealed || isGameOver) return this
        val q = currentQuestion ?: return this
        val hidden = FiftyFifty.getHiddenOptionIndexes(q, random)
        return copy(
            isFiftyFiftyUsed = true,
            hiddenOptionIndexes = hidden,
        )
    }

    fun setHintLoading(): QuizRound {
        if (isHintUsed || isRevealed || isGameOver) return this
        return copy(
            isHintUsed = true,
            isHintLoading = true,
        )
    }

    fun applyHint(hintText: String): QuizRound {
        return copy(
            isHintLoading = false,
            aiHintText = hintText,
        )
    }

    fun leaveGame(): QuizRound {
        return copy(
            isGameOver = true,
            reason = GameEndReason.Left,
        )
    }
}
