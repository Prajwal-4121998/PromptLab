package com.example.promptlab.interview.data

import android.util.Log
import com.example.promptlab.interview.domain.InterviewException
import com.example.promptlab.interview.domain.InterviewSession
import com.example.promptlab.interview.domain.Memory

private const val TAG = "PromptLab"

suspend fun runInterviewSmoke() {
    try {
        val session = InterviewSession(FirebaseInterviewEngine("Jetpack Compose", "Mid-level"))

        val ready = "I'm ready. Ask question 1."
        val first = session.ask(ready, Memory.FULL)
        session.remember(ready, first)
        Log.d(TAG, "INTERVIEW | request 1 | input=${first.usage.input} | ${first.text}")

        val answer = "Answer 1 of 5: I'd use remember."
        val second = session.ask(answer, Memory.FULL)
        session.remember(answer, second)
        Log.d(
            TAG,
            "INTERVIEW | request 2 | input=${second.usage.input} | turns=${session.turnCount} | ${second.text}",
        )
    } catch (e: InterviewException) {
        Log.e(TAG, "INTERVIEW | failed | ${e.error}", e)
    }
}
