package com.example.promptlab.core.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class TimeoutTest {

    @Test
    fun timeout_cancellation_maps_to_timeout_error() = runTest {
        try {
            withTimeout(1) {
                kotlinx.coroutines.delay(100)
            }
            fail("Expected timeout")
        } catch (e: Exception) {
            val error = e.toAiError()
            assertEquals(AiErrorKind.Timeout, error.kind)
        }
    }

    @Test(expected = CancellationException::class)
    fun user_cancellation_is_rethrown_untouched() = runTest {
        val ex = CancellationException("user cancelled")
        ex.toAiError()
    }
}
