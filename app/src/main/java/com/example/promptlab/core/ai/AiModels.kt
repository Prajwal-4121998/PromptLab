package com.example.promptlab.core.ai

import com.google.firebase.ai.type.RequestOptions
import kotlin.time.Duration.Companion.seconds

object AiModels {
    const val GEMINI_LITE_MODEL = "gemini-3.5-flash-lite"

    val defaultRequestOptions: RequestOptions = RequestOptions(
        timeoutInMillis = 30.seconds.inWholeMilliseconds
    )
}
