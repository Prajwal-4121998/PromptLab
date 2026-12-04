package com.example.promptlab.sampling.domain

import kotlin.math.exp
import kotlin.random.Random

/**
 * Made-up model scores for the prompt:
 * "The best thing about Android is that it's ___"
 * A real model scores every token it knows, at every step.
 */
val scores: Map<String, Double> = mapOf(
    "flexible" to 3.0,
    "open" to 2.6,
    "fun" to 2.0,
    "everywhere" to 1.4,
    "chaotic" to 0.6,
    "purple" to -1.0,
)

/**
 * Temperature + softmax.
 * Divide each score by temperature, then turn scores into
 * probabilities that add up to 1. Sorted from highest to lowest.
 */
fun probabilities(
    scores: Map<String, Double>,
    temperature: Double,
): List<Pair<String, Double>> {
    require(temperature > 0.0) { "temperature must be above 0" }

    // Subtracting the max score gives the same result,
    // but keeps exp() safe at very low temperature.
    val maxScore = scores.values.max()
    val weights = scores.mapValues { exp((it.value - maxScore) / temperature) }
    val total = weights.values.sum()

    return weights
        .map { (word, w) -> word to w / total }
        .sortedByDescending { it.second }
}

/**
 * Top-K + Top-P.
 * Keep the best K words, then stop once the running total reaches P.
 * Rescale what is left so it adds up to 1 again.
 * The first word is always kept, so the list is never empty.
 */
fun shortlist(
    words: List<Pair<String, Double>>,
    topK: Int,
    topP: Double,
): List<Pair<String, Double>> {
    require(topK >= 1) { "topK must be at least 1" }
    require(topP > 0.0) { "topP must be above 0" }

    var sum = 0.0
    val kept = words.take(topK).takeWhile { (_, p) ->
        (sum < topP).also { sum += p }
    }
    val total = kept.sumOf { it.second }

    return kept.map { (word, p) -> word to p / total }
}

/**
 * Weighted random draw.
 * Draw a number between 0 and 1, then walk down the list.
 * Likely words cover more of the range, so they win more often.
 */
fun pick(
    words: List<Pair<String, Double>>,
    random: Random = Random.Default,
): String {
    require(words.isNotEmpty()) { "words must not be empty" }

    var r = random.nextDouble()
    for ((word, p) in words) {
        r -= p
        if (r < 0) return word
    }
    return words.last().first
}