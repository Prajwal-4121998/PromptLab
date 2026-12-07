package com.example.promptlab.quiz

import com.example.promptlab.quiz.domain.PrizeLadder
import org.junit.Assert.assertEquals
import org.junit.Test

class PrizeLadderTest {

    @Test
    fun prizeLadder_has10Items_first1000_last1Crore() {
        val prizes = PrizeLadder.prizes

        assertEquals(10, prizes.size)
        assertEquals("₹1,000", prizes.first())
        assertEquals("₹1 crore", prizes.last())
    }
}
