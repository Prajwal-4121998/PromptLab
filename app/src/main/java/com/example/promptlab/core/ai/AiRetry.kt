package com.example.promptlab.core.ai

import android.util.Log
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.GenerateContentResponse
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

suspend fun <T> withRetry(
    source: String,
    networkMonitor: NetworkMonitor = AndroidNetworkMonitor(),
    maxAttempts: Int = 3,
    random: Random = Random.Default,
    delayMillis: suspend (Long) -> Unit = { delay(it) },
    log: (String) -> Unit = { msg ->
        try {
            Log.d("PromptLab", msg)
        } catch (_: Throwable) {
            println(msg)
        }
    },
    onRetry: ((attempt: Int, kind: AiErrorKind) -> Unit)? = null,
    block: suspend () -> T
): T {
    if (!networkMonitor.isConnected()) {
        throw AiServiceException(AiError.NoInternet)
    }
    var attempt = 1
    while (true) {
        try {
            return block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val aiError = e.toAiError()
            val willRetry = aiError.retry && attempt < maxAttempts
            log("AI | error kind=${aiError.kind} retry=$willRetry attempt=$attempt source=$source")
            if (willRetry) {
                onRetry?.invoke(attempt, aiError.kind)
                val baseWait = if (attempt == 1) 1000L else 2000L
                val jitter = random.nextLong(0, 100)
                val waitTime = baseWait + jitter
                log("AI | retry wait=$waitTime")
                delayMillis(waitTime)
                attempt++
            } else {
                throw e
            }
        }
    }
}

fun GenerativeModel.generateContentStreamWithRetry(
    prompt: String,
    source: String,
    networkMonitor: NetworkMonitor = AndroidNetworkMonitor(),
    random: Random = Random.Default,
    delayMillis: suspend (Long) -> Unit = { delay(it) },
    log: (String) -> Unit = { msg ->
        try {
            Log.d("PromptLab", msg)
        } catch (_: Throwable) {
            println(msg)
        }
    },
    onRetry: ((attempt: Int, kind: AiErrorKind) -> Unit)? = null
): Flow<GenerateContentResponse> = generateContentStreamWithRetry(listOf(com.google.firebase.ai.type.content { text(prompt) }), source, networkMonitor, random, delayMillis, log, onRetry)

fun GenerativeModel.generateContentStreamWithRetry(
    prompt: List<com.google.firebase.ai.type.Content>,
    source: String,
    networkMonitor: NetworkMonitor = AndroidNetworkMonitor(),
    random: Random = Random.Default,
    delayMillis: suspend (Long) -> Unit = { delay(it) },
    log: (String) -> Unit = { msg ->
        try {
            Log.d("PromptLab", msg)
        } catch (_: Throwable) {
            println(msg)
        }
    },
    onRetry: ((attempt: Int, kind: AiErrorKind) -> Unit)? = null
): Flow<GenerateContentResponse> = flow {
    if (!networkMonitor.isConnected()) {
        throw AiServiceException(AiError.NoInternet)
    }
    var attempt = 1
    val maxAttempts = 3
    while (true) {
        var hasReceivedText = false
        try {
            generateContentStream(prompt).collect { response ->
                if (!response.text.isNullOrEmpty()) {
                    hasReceivedText = true
                }
                emit(response)
            }
            break
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (hasReceivedText) {
                throw e
            }
            val aiError = e.toAiError()
            val willRetry = aiError.retry && attempt < maxAttempts
            log("AI | error kind=${aiError.kind} retry=$willRetry attempt=$attempt source=$source")
            if (willRetry) {
                onRetry?.invoke(attempt, aiError.kind)
                val baseWait = if (attempt == 1) 1000L else 2000L
                val jitter = random.nextLong(0, 100)
                val waitTime = baseWait + jitter
                log("AI | retry wait=$waitTime")
                delayMillis(waitTime)
                attempt++
            } else {
                throw e
            }
        }
    }
}
