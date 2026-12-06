package com.example.promptlab.roast.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreBandTest {

    @Test
    fun zero_to_four_is_low() {
        assertEquals(ScoreBand.LOW, ScoreBand.of(0))
        assertEquals(ScoreBand.LOW, ScoreBand.of(4))
    }

    @Test
    fun five_to_seven_is_mid() {
        assertEquals(ScoreBand.MID, ScoreBand.of(5))
        assertEquals(ScoreBand.MID, ScoreBand.of(7))
    }

    @Test
    fun eight_to_ten_is_high() {
        assertEquals(ScoreBand.HIGH, ScoreBand.of(8))
        assertEquals(ScoreBand.HIGH, ScoreBand.of(10))
    }

    @Test
    fun values_outside_the_range_are_clamped() {
        assertEquals(ScoreBand.LOW, ScoreBand.of(-3))
        assertEquals(ScoreBand.HIGH, ScoreBand.of(11))
    }
}