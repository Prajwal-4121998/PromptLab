package com.example.promptlab.quiz.domain

import kotlin.random.Random

object FiftyFifty {

    fun getHiddenOptionIndexes(question: Question, random: Random): List<Int> {
        val wrongIndexes = (0..3).filter { it != question.answer }
        return wrongIndexes.shuffled(random).take(2).sorted()
    }
}
