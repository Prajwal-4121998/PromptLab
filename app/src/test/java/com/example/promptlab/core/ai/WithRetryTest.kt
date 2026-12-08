package com.example.promptlab.core.ai

import java.io.IOException
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class WithRetryTest {

    private val fakeNetworkMonitor = object : NetworkMonitor {
        override fun isConnected(): Boolean = true
    }

    @Test
    fun success_on_try_one() = runTest {
        val result = withRetry("quiz", networkMonitor = fakeNetworkMonitor) {
            "success"
        }
        assertEquals("success", result)
    }

    @Test
    fun temporary_then_success() = runTest {
        var attempts = 0
        val delays = mutableListOf<Long>()
        val retries = mutableListOf<Pair<Int, AiErrorKind>>()

        val result = withRetry(
            source = "quiz",
            networkMonitor = fakeNetworkMonitor,
            random = Random(42),
            delayMillis = { delays.add(it) },
            onRetry = { attempt, kind -> retries.add(attempt to kind) }
        ) {
            attempts++
            if (attempts < 2) {
                throw IOException("temporary")
            }
            "ok"
        }

        assertEquals("ok", result)
        assertEquals(2, attempts)
        assertEquals(1, delays.size)
        assertEquals(1, retries.size)
        assertEquals(AiErrorKind.NoInternet, retries[0].second)
    }

    @Test
    fun temporary_three_times_throws_last_error() = runTest {
        var attempts = 0
        try {
            withRetry(
                source = "quiz",
                networkMonitor = fakeNetworkMonitor,
                maxAttempts = 3,
                random = Random(42),
                delayMillis = {}
            ) {
                attempts++
                throw IOException("fail $attempts")
            }
            fail("Expected exception")
        } catch (e: IOException) {
            assertEquals("fail 3", e.message)
            assertEquals(3, attempts)
        }
    }

    @Test
    fun permanent_thrown_at_once() = runTest {
        var attempts = 0
        try {
            withRetry(
                source = "quiz",
                networkMonitor = fakeNetworkMonitor,
                maxAttempts = 3,
                delayMillis = {}
            ) {
                attempts++
                throw AiServiceException(AiError.Blocked)
            }
            fail("Expected exception")
        } catch (e: AiServiceException) {
            assertEquals(AiErrorKind.Blocked, e.aiError.kind)
            assertEquals(1, attempts)
        }
    }

    @Test(expected = CancellationException::class)
    fun cancellation_exception_thrown_at_once() = runTest {
        withRetry(
            source = "quiz",
            networkMonitor = fakeNetworkMonitor,
            delayMillis = {}
        ) {
            throw CancellationException("cancel")
        }
    }

    @Test
    fun offline_pre_check_fails_at_once() = runTest {
        val offlineMonitor = object : NetworkMonitor {
            override fun isConnected(): Boolean = false
        }
        var called = false
        try {
            withRetry(
                source = "quiz",
                networkMonitor = offlineMonitor
            ) {
                called = true
                "data"
            }
            fail("Expected exception")
        } catch (e: AiServiceException) {
            assertEquals(AiErrorKind.NoInternet, e.aiError.kind)
            assertFalse(called)
        }
    }
}
