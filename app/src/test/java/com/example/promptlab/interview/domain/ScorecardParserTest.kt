package com.example.promptlab.interview.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ScorecardParserTest {

    @Test
    fun `plain well formed reply is parsed`() {
        val card = ScorecardParser.parse(
            "Score: 7/10\nStrongest: Answer 2, clear and exact\nWeakest: Answer 1, too vague\nStudy next: Recomposition",
        )
        assertEquals(
            Scorecard(7, "Answer 2, clear and exact", "Answer 1, too vague", "Recomposition"),
            card,
        )
    }

    @Test
    fun `bold labels and code fences are read loosely`() {
        val card = ScorecardParser.parse(
            "```\n**Score:** 8/10\n**Strongest:** Answer 3, good\n**Weakest:** Answer 5, thin\n**Study next:** Side effects\n```",
        )
        assertNotNull(card)
        assertEquals(8, card?.score)
        assertEquals("Side effects", card?.studyNext)
    }

    @Test
    fun `bullets in front of labels are accepted`() {
        val card = ScorecardParser.parse(
            "- Score: 5/10\n- Strongest: Answer 1, ok\n- Weakest: Answer 4, wrong\n- Study next: State hoisting",
        )
        assertEquals(5, card?.score)
    }

    @Test
    fun `a missing line returns null`() {
        assertNull(ScorecardParser.parse("Score: 7/10\nStrongest: Answer 2, clear\nWeakest: Answer 1, vague"))
    }

    @Test
    fun `a score above 10 returns null`() {
        assertNull(ScorecardParser.parse("Score: 11/10\nStrongest: a\nWeakest: b\nStudy next: c"))
    }

    @Test
    fun `a reply with no score returns null`() {
        assertNull(ScorecardParser.parse("Nice interview, well done."))
    }

    @Test
    fun `weakest topic label present is parsed`() {
        val card = ScorecardParser.parse(
            "Score: 7/10\nStrongest: Answer 2\nWeakest: Answer 1\nStudy next: Coroutines\nWeakest topic: Kotlin coroutines",
        )
        assertNotNull(card)
        assertEquals("Kotlin coroutines", card?.weakestTopic)
    }

    @Test
    fun `weakest topic case bullet markdown and quote variants are accepted`() {
        val card1 = ScorecardParser.parse(
            "Score: 7/10\nStrongest: A2\nWeakest: A1\nStudy next: C\nweakest topic: Kotlin coroutines",
        )
        assertEquals("Kotlin coroutines", card1?.weakestTopic)

        val card2 = ScorecardParser.parse(
            "- Score: 7/10\n- Strongest: A2\n- Weakest: A1\n- Study next: C\n- WEAKEST TOPIC: Kotlin coroutines",
        )
        assertEquals("Kotlin coroutines", card2?.weakestTopic)

        val card3 = ScorecardParser.parse(
            "Score: 7/10\nStrongest: A2\nWeakest: A1\nStudy next: C\n**Weakest topic:** \"Kotlin coroutines\"",
        )
        assertEquals("Kotlin coroutines", card3?.weakestTopic)

        val card4 = ScorecardParser.parse(
            ScorecardParser.parse(
                "Score: 7/10\nStrongest: A2\nWeakest: A1\nStudy next: C\n**Weakest topic:** 'Kotlin coroutines'",
            )?.let { "Score: 7/10\nStrongest: A2\nWeakest: A1\nStudy next: C\n**Weakest topic:** 'Kotlin coroutines'" } ?: "",
        )
        assertEquals("Kotlin coroutines", card4?.weakestTopic)
    }

    @Test
    fun `weakest topic missing line leaves weakestTopic null`() {
        val card = ScorecardParser.parse(
            "Score: 7/10\nStrongest: Answer 2\nWeakest: Answer 1\nStudy next: Coroutines",
        )
        assertNotNull(card)
        assertNull(card?.weakestTopic)
    }

    @Test
    fun `blank weakest topic is rejected as null`() {
        val card = ScorecardParser.parse(
            "Score: 7/10\nStrongest: Answer 2\nWeakest: Answer 1\nStudy next: Coroutines\nWeakest topic:   ",
        )
        assertNotNull(card)
        assertNull(card?.weakestTopic)
    }

    @Test
    fun `weakest topic starting with Answer and number is rejected as null`() {
        val card = ScorecardParser.parse(
            "Score: 7/10\nStrongest: Answer 2\nWeakest: Answer 1\nStudy next: Coroutines\nWeakest topic: Answer 4, wrong",
        )
        assertNotNull(card)
        assertNull(card?.weakestTopic)
    }

    @Test
    fun `weakest topic over 40 characters is rejected as null`() {
        val card = ScorecardParser.parse(
            "Score: 7/10\nStrongest: Answer 2\nWeakest: Answer 1\nStudy next: Coroutines\nWeakest topic: Very long topic name that goes on and on and exceeds forty characters",
        )
        assertNotNull(card)
        assertNull(card?.weakestTopic)
    }

    @Test
    fun `two scorecards one with and one without a topic`() {
        val cardWithTopic = ScorecardParser.parse(
            "Score: 8/10\nStrongest: A1\nWeakest: A2\nStudy next: State\nWeakest topic: Compose state",
        )
        val cardWithoutTopic = ScorecardParser.parse(
            "Score: 6/10\nStrongest: A1\nWeakest: A2\nStudy next: State",
        )
        assertEquals("Compose state", cardWithTopic?.weakestTopic)
        assertNull(cardWithoutTopic?.weakestTopic)
    }
}
