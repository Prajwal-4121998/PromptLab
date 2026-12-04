package com.example.promptlab.sampling.ui

/** Slider limits and defaults. The screen and the ViewModel share these. */
object SamplerLimits {
    const val MIN_TEMPERATURE = 0.1
    const val MAX_TEMPERATURE = 2.0
    const val MIN_TOP_K = 1
    const val MAX_TOP_K = 6
    const val MIN_TOP_P = 0.1
    const val MAX_TOP_P = 1.0

    const val DEFAULT_TEMPERATURE = 1.0
    const val DEFAULT_TOP_K = 4
    const val DEFAULT_TOP_P = 0.9

    const val PICKS_PER_RUN = 20
}

/**
 * One row in the "Next word chances" card.
 *
 * probability      = chance after temperature (all words add up to 1)
 * keptProbability  = chance after Top-K / Top-P cut and rescale (0 if cut)
 */
data class WordChance(
    val word: String,
    val probability: Double,
    val keptProbability: Double,
    val isKept: Boolean,
)

/** One row in the pick results. */
data class PickCount(
    val word: String,
    val count: Int,
)

data class SamplerUiState(
    val temperature: Double = SamplerLimits.DEFAULT_TEMPERATURE,
    val topK: Int = SamplerLimits.DEFAULT_TOP_K,
    val topP: Double = SamplerLimits.DEFAULT_TOP_P,
    val words: List<WordChance> = emptyList(),
    val pickCounts: List<PickCount> = emptyList(),
    val totalPicks: Int = 0,
) {
    val keptCount: Int get() = words.count { it.isKept }
    val differentWords: Int get() = pickCounts.size
    val hasPicks: Boolean get() = totalPicks > 0
}