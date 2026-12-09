package com.example.promptlab.quiz

import com.example.promptlab.quiz.domain.TopicCleaner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicCleanerTest {

    @Test
    fun cleanTopic_trimsCollapsesAndCapsLength() {
        val raw = "  Space\n\tflight   and\u0000 rockets  "
        val cleaned = TopicCleaner.clean(raw)
        assertEquals("Space flight and rockets", cleaned)
    }

    @Test
    fun topicUsable_checksBlank() {
        assertTrue(TopicCleaner.isUsable("  Space  "))
        assertFalse(TopicCleaner.isUsable("   \n\t "))
    }

    @Test
    fun cleanTopic_capsAt40Characters() {
        val longRaw = "A".repeat(50)
        val cleaned = TopicCleaner.clean(longRaw)
        assertEquals(40, cleaned.length)
    }

    @Test
    fun cleanTopic_collapsesMultipleSpaces() {
        val raw = "Hello     World"
        val cleaned = TopicCleaner.clean(raw)
        assertEquals("Hello World", cleaned)
    }
}
