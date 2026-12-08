package com.example.promptlab.core.ai

import com.google.firebase.ai.type.APINotConfiguredException
import com.google.firebase.ai.type.ContentBlockedException
import com.google.firebase.ai.type.InvalidAPIKeyException
import com.google.firebase.ai.type.InvalidLocationException
import com.google.firebase.ai.type.InvalidStateException
import com.google.firebase.ai.type.PermissionMissingException
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ServiceDisabledException
import com.google.firebase.ai.type.UnsupportedUserLocationException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException

enum class AiErrorKind {
    NoInternet,
    Timeout,
    Busy,
    QuotaExceeded,
    Blocked,
    Stopped,
    Setup,
    Unknown
}

sealed class AiError(val kind: AiErrorKind) {
    val retry: Boolean
        get() = when (kind) {
            AiErrorKind.NoInternet,
            AiErrorKind.Timeout,
            AiErrorKind.Busy,
            AiErrorKind.QuotaExceeded -> true
            else -> false
        }

    val showRetry: Boolean
        get() = retry || kind == AiErrorKind.Unknown || kind == AiErrorKind.Stopped

    data object NoInternet : AiError(AiErrorKind.NoInternet)
    data object Timeout : AiError(AiErrorKind.Timeout)
    data object Busy : AiError(AiErrorKind.Busy)
    data object QuotaExceeded : AiError(AiErrorKind.QuotaExceeded)
    data object Blocked : AiError(AiErrorKind.Blocked)
    data object Stopped : AiError(AiErrorKind.Stopped)
    data object Setup : AiError(AiErrorKind.Setup)
    data object Unknown : AiError(AiErrorKind.Unknown)
}

class AiServiceException(val aiError: AiError, cause: Throwable? = null) : RuntimeException(aiError.kind.name, cause)

fun Throwable.toAiError(): AiError {
    if (this is TimeoutCancellationException || this.javaClass.name.contains("TimeoutCancellationException")) {
        return AiError.Timeout
    }
    if (this is CancellationException) throw this
    var current: Throwable? = this
    while (current != null) {
        if (current is TimeoutCancellationException || current.javaClass.name.contains("TimeoutCancellationException")) {
            return AiError.Timeout
        }
        if (current is CancellationException) throw current
        when (current) {
            is AiServiceException -> return current.aiError
            is QuotaExceededException -> return AiError.QuotaExceeded
            is RequestTimeoutException,
            is java.util.concurrent.TimeoutException,
            is java.net.SocketTimeoutException -> return AiError.Timeout
            is ServerException -> return AiError.Busy
            is PromptBlockedException,
            is ContentBlockedException -> return AiError.Blocked
            is ResponseStoppedException -> return AiError.Stopped
            is InvalidAPIKeyException,
            is ServiceDisabledException,
            is APINotConfiguredException,
            is UnsupportedUserLocationException,
            is InvalidLocationException,
            is InvalidStateException,
            is PermissionMissingException -> return AiError.Setup
            is IOException,
            is java.net.UnknownHostException,
            is java.net.ConnectException -> return AiError.NoInternet
        }
        if (current.javaClass.name.contains("Timeout", ignoreCase = true)) {
            return AiError.Timeout
        }
        current = current.cause
    }
    return AiError.Unknown
}
