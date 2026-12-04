package com.example.promptlab.sampling.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SamplerTest {

    @Test
    fun probabilities_addUpToOne_atEveryTemperature() {
        listOf(0.1, 0.2, 1.0, 2.0).forEach { temperature ->
            val sum = probabilities(scores, temperature).sumOf { it.second }
            assertEquals("temperature $temperature", 1.0, sum, 1e-9)
        }
    }

    @Test
    fun probabilities_areSortedHighToLow_andFlexibleIsFirst() {
        val result = probabilities(scores, 1.0)
        assertEquals("flexible", result.first().first)
        assertEquals("purple", result.last().first)
        assertEquals(result.map { it.second }.sortedDescending(), result.map { it.second })
    }

    @Test
    fun lowTemperature_favoursTopWordMore_thanHighTemperature() {
        val low = probabilities(scores, 0.2).first().second
        val high = probabilities(scores, 2.0).first().second
        assertTrue("low=$low high=$high", low > high)
    }

    @Test
    fun shortlist_topK1_keepsOnlyFlexible_withProbabilityOne() {
        val result = shortlist(probabilities(scores, 1.0), topK = 1, topP = 1.0)
        assertEquals(1, result.size)
        assertEquals("flexible", result.first().first)
        assertEquals(1.0, result.first().second, 1e-9)
    }

    @Test
    fun shortlist_topP09_atTemperature1_keepsFourWords() {
        val result = shortlist(probabilities(scores, 1.0), topK = 6, topP = 0.9)
        assertEquals(
            listOf("flexible", "open", "fun", "everywhere"),
            result.map { it.first },
        )
    }

    @Test
    fun shortlist_isRescaledToOne() {
        val result = shortlist(probabilities(scores, 1.0), topK = 3, topP = 1.0)
        assertEquals(3, result.size)
        assertEquals(1.0, result.sumOf { it.second }, 1e-9)
    }

    @Test
    fun pick_withTopK1_alwaysReturnsFlexible() {
        val words = shortlist(probabilities(scores, 2.0), topK = 1, topP = 1.0)
        repeat(100) {
            assertEquals("flexible", pick(words))
        }
    }

    @Test
    fun pick_withSameSeed_givesSameResults() {
        val words = probabilities(scores, 1.0)
        val first = List(20) { pick(words, Random(42)) }
        val second = List(20) { pick(words, Random(42)) }
        assertEquals(first, second)
    }

    @Test
    fun pick_atLowTemperature_mostlyReturnsFlexible() {
        val words = probabilities(scores, 0.2)
        val random = Random(7)
        val flexibleCount = List(1000) { pick(words, random) }.count { it == "flexible" }
        // Expected is about 875 out of 1000.
        assertTrue("flexibleCount=$flexibleCount", flexibleCount > 800)
    }

    @Test
    fun pick_atHighTemperature_returnsManyDifferentWords() {
        val words = probabilities(scores, 2.0)
        val random = Random(7)
        val different = List(200) { pick(words, random) }.toSet().size
        assertEquals(6, different)
    }
}