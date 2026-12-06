package com.example.promptlab.roast.domain

enum class ScoreBand {
    LOW, MID, HIGH;

    companion object {
        /** 0 to 4 is low, 5 to 7 is mid, 8 to 10 is high. Anything outside 0..10 is clamped. */
        fun of(score: Int): ScoreBand = when {
            score <= 4 -> LOW
            score <= 7 -> MID
            else -> HIGH
        }
    }
}