package com.example.promptlab.roast.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoastParserTest {

    @Test
    fun perfect_reply_is_parsed_and_follows_format() {
        val reply = """
            Roast: Thread.sleep on the main thread. Bold.
            Fix: viewModelScope.launch { delay(5000) }
            Score: 2/10
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertEquals("Thread.sleep on the main thread. Bold.", r.roast)
        assertEquals("viewModelScope.launch { delay(5000) }", r.fix)
        assertEquals(2, r.score)
        assertTrue(r.isComplete)
        assertTrue(r.followsFormat)
    }

    @Test
    fun fix_can_have_many_lines() {
        val reply = """
            Roast: Blocking the UI thread is a lifestyle choice.
            Fix:
            suspend fun loadUsers() {
                val users = api.getUsers()
                textView.text = users.toString()
            }
            Score: 4/10
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertEquals(
            "suspend fun loadUsers() {\n" +
                    "    val users = api.getUsers()\n" +
                    "    textView.text = users.toString()\n" +
                    "}",
            r.fix,
        )
        assertEquals(4, r.score)
        assertTrue(r.followsFormat)
    }

    @Test
    fun code_fence_is_removed_from_the_fix() {
        val reply = """
            Roast: Nice try.
            Fix:
            ```kotlin
            val a = 1
            ```
            Score: 3/10
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertEquals("val a = 1", r.fix)
        assertEquals(3, r.score)
        assertTrue(r.followsFormat)
    }

    @Test
    fun label_like_line_inside_a_fence_is_not_a_label() {
        val reply = """
            Roast: Named arguments, finally.
            Fix:
            ```kotlin
            foo(
                score: 5,
            )
            ```
            Score: 3/10
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertTrue(r.fix!!.contains("score: 5,"))
        assertEquals(3, r.score)
        assertTrue(r.followsFormat)
    }

    @Test
    fun bold_labels_are_read_but_do_not_follow_format() {
        val reply = """
            **Roast:** Too many bangs.
            **Fix:** use ?.
            **Score:** 3/10
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertEquals("Too many bangs.", r.roast)
        assertEquals("use ?.", r.fix)
        assertEquals(3, r.score)
        assertTrue(r.isComplete)
        assertFalse(r.followsFormat)
    }

    @Test
    fun missing_score_is_not_complete() {
        val reply = """
            Roast: Hmm.
            Fix: Do better.
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertEquals("Hmm.", r.roast)
        assertEquals("Do better.", r.fix)
        assertNull(r.score)
        assertFalse(r.isComplete)
        assertFalse(r.followsFormat)
    }

    @Test
    fun plain_text_has_no_parts() {
        val r = RoastParser.parse("Thread.sleep blocks the thread, so avoid it.")

        assertNull(r.roast)
        assertNull(r.fix)
        assertNull(r.score)
        assertFalse(r.isComplete)
        assertFalse(r.followsFormat)
    }

    @Test
    fun text_before_roast_breaks_the_format() {
        val reply = """
            Sure! Here is your roast.
            Roast: Ouch.
            Fix: Fix it.
            Score: 1/10
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertTrue(r.isComplete)
        assertFalse(r.followsFormat)
    }

    @Test
    fun wrong_order_breaks_the_format() {
        val reply = """
            Fix: Fix it.
            Roast: Ouch.
            Score: 1/10
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertTrue(r.isComplete)
        assertFalse(r.followsFormat)
    }

    @Test
    fun text_after_the_score_breaks_the_format() {
        val reply = """
            Roast: Ouch.
            Fix: Fix it.
            Score: 3/10
            Hope this helps!
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertEquals(3, r.score)
        assertFalse(r.followsFormat)
    }

    @Test
    fun score_without_slash_ten_is_read_but_not_exact() {
        val reply = """
            Roast: Ouch.
            Fix: Fix it.
            Score: 9
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertEquals(9, r.score)
        assertFalse(r.followsFormat)
    }

    @Test
    fun score_above_ten_is_ignored() {
        val reply = """
            Roast: Wow.
            Fix: Nothing.
            Score: 11/10
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertNull(r.score)
        assertFalse(r.isComplete)
        assertFalse(r.followsFormat)
    }

    @Test
    fun ten_out_of_ten_is_valid() {
        val reply = """
            Roast: Reluctantly, this is fine.
            Fix: None needed.
            Score: 10/10
        """.trimIndent()

        val r = RoastParser.parse(reply)

        assertEquals(10, r.score)
        assertTrue(r.followsFormat)
    }

    @Test
    fun empty_reply_has_no_parts() {
        val r = RoastParser.parse("")

        assertNull(r.roast)
        assertNull(r.fix)
        assertNull(r.score)
        assertFalse(r.followsFormat)
    }
}