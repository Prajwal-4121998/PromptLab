package com.example.promptlab.roast.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoastPromptsTest {

    @Test
    fun plain_style_has_no_instruction() {
        assertNull(RoastPrompts.instructionFor(Style.PLAIN))
    }

    @Test
    fun persona_style_uses_only_the_persona() {
        assertEquals(RoastPrompts.persona, RoastPrompts.instructionFor(Style.PERSONA))
    }

    @Test
    fun examples_style_has_persona_and_examples() {
        val text = RoastPrompts.instructionFor(Style.EXAMPLES)!!

        assertTrue(text.contains(RoastPrompts.persona))
        assertTrue(text.contains(RoastPrompts.examples))
    }

    @Test
    fun every_example_has_all_three_labels() {
        val lines = RoastPrompts.examples.lines()
        val roasts = lines.count { it.startsWith("Roast:") }
        val fixes = lines.count { it.startsWith("Fix:") }
        val scores = lines.count { it.startsWith("Score:") }

        assertTrue(roasts >= 2)
        assertEquals(roasts, fixes)
        assertEquals(roasts, scores)
    }

    @Test
    fun example_roasts_are_under_25_words() {
        val roasts = RoastPrompts.examples.lines()
            .filter { it.startsWith("Roast:") }
            .map { it.removePrefix("Roast:").trim() }

        roasts.forEach { roast ->
            val words = roast.split(Regex("\\s+")).size
            assertTrue("Roast too long ($words words): $roast", words < 25)
        }
    }

    @Test
    fun user_message_uses_the_same_code_label_as_the_examples() {
        assertEquals("Code: val a = 1", RoastPrompts.userMessage("val a = 1"))
    }

    @Test
    fun every_example_starts_with_a_code_line() {
        val lines = RoastPrompts.examples.lines()

        assertEquals(
            lines.count { it.startsWith("Roast:") },
            lines.count { it.startsWith("Code:") },
        )
    }
}
