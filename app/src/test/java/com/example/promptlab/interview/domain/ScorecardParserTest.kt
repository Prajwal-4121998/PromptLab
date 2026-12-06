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
}
