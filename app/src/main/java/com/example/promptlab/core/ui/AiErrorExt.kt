package com.example.promptlab.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.promptlab.R
import com.example.promptlab.core.ai.AiError
import com.example.promptlab.core.ai.AiErrorKind

@get:StringRes
val AiError.stringResId: Int
    get() = when (kind) {
        AiErrorKind.NoInternet -> R.string.ai_error_no_internet
        AiErrorKind.Timeout -> R.string.ai_error_timeout
        AiErrorKind.Busy -> R.string.ai_error_busy
        AiErrorKind.QuotaExceeded -> R.string.ai_error_quota
        AiErrorKind.Blocked -> R.string.ai_error_blocked
        AiErrorKind.Stopped -> R.string.ai_error_stopped
        AiErrorKind.Setup -> R.string.ai_error_setup
        AiErrorKind.Unknown -> R.string.ai_error_unknown
    }

@Composable
fun AiError.toLocalizedString(): String = stringResource(stringResId)
