package com.example.promptlab.interview.domain

/** Owns the history. You choose what the model sees on every ask. */
class InterviewSession(private val engine: InterviewEngine) {

    private val turns = mutableListOf<Turn>()

    val turnCount: Int get() = turns.size

    suspend fun ask(message: String, memory: Memory): Reply {
        val visible = memory.maxTurns?.let { turns.takeLast(it) } ?: turns.toList()
        return engine.send(visible, message)
    }

    /** Call only after a successful reply, so a failed request cannot damage the history. */
    fun remember(message: String, reply: Reply) {
        turns += Turn(user = message, model = reply.text)
    }
}
