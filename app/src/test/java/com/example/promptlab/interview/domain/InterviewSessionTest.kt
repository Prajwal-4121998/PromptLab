package com.example.promptlab.interview.domain

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InterviewSessionTest {

    private class FakeEngine : InterviewEngine {
        val seen = mutableListOf<List<Turn>>()

        override suspend fun send(history: List<Turn>, message: String): Reply {
            seen += history
            return Reply(text = "reply to $message", usage = Usage(10, 5))
        }
    }

    private suspend fun InterviewSession.playTurns(count: Int) {
        repeat(count) { i ->
            val message = "m${i + 1}"
            remember(message, ask(message, Memory.FULL))
        }
    }

    @Test
    fun `full memory sends every turn`() = runTest {
        val engine = FakeEngine()
        val session = InterviewSession(engine)
        session.playTurns(5)

        session.ask("last", Memory.FULL)

        assertEquals(5, engine.seen.last().size)
    }

    @Test
    fun `last 3 sends only the newest 3 turns`() = runTest {
        val engine = FakeEngine()
        val session = InterviewSession(engine)
        session.playTurns(5)

        session.ask("last", Memory.LAST_3)

        assertEquals(listOf("m3", "m4", "m5"), engine.seen.last().map { it.user })
    }

    @Test
    fun `ask alone does not change the history`() = runTest {
        val session = InterviewSession(FakeEngine())

        session.ask("hello", Memory.FULL)

        assertEquals(0, session.turnCount)
    }

    @Test
    fun `usage adds up and prices tokens`() {
        assertEquals(Usage(1500, 150), Usage(1000, 100) + Usage(500, 50))
        assertEquals(2.8, Usage(1_000_000, 1_000_000).usd, 0.0001)
    }
}
