package com.example.promptlab.interview.domain

/** Stateless. The caller decides which turns the model gets to see. */
interface InterviewEngine {
    suspend fun send(history: List<Turn>, message: String): Reply
}

data class Reply(val text: String, val usage: Usage)

sealed interface InterviewError {
    data object Network : InterviewError
    data object EmptyReply : InterviewError
    data class Unknown(val detail: String?) : InterviewError
}

class InterviewException(
    val error: InterviewError,
    cause: Throwable? = null,
) : Exception(cause)
