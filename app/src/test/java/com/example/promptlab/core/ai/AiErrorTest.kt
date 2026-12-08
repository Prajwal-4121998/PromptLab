package com.example.promptlab.core.ai

import java.io.IOException
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiErrorTest {

    @Test
    fun maps_quota_exceeded() {
        val error = AiServiceException(AiError.QuotaExceeded).toAiError()
        assertEquals(AiErrorKind.QuotaExceeded, error.kind)
        assertTrue(error.retry)
    }

    @Test
    fun maps_server_exception() {
        val error = AiServiceException(AiError.Busy).toAiError()
        assertEquals(AiErrorKind.Busy, error.kind)
        assertTrue(error.retry)
    }

    @Test
    fun maps_timeout() {
        val error = AiServiceException(AiError.Timeout).toAiError()
        assertEquals(AiErrorKind.Timeout, error.kind)
        assertTrue(error.retry)
    }

    @Test
    fun maps_blocked() {
        val error = AiServiceException(AiError.Blocked).toAiError()
        assertEquals(AiErrorKind.Blocked, error.kind)
        assertFalse(error.retry)
    }

    @Test
    fun maps_setup() {
        val error = AiServiceException(AiError.Setup).toAiError()
        assertEquals(AiErrorKind.Setup, error.kind)
        assertFalse(error.retry)
    }

    @Test
    fun maps_io_exception() {
        val error = IOException("no network").toAiError()
        assertEquals(AiErrorKind.NoInternet, error.kind)
        assertTrue(error.retry)
    }

    @Test(expected = CancellationException::class)
    fun cancellation_exception_is_never_mapped() {
        CancellationException("cancel").toAiError()
    }
}
