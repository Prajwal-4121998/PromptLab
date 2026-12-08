package com.example.promptlab.roast.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.promptlab.core.ai.AiError
import com.example.promptlab.roast.domain.RoastReview
import com.example.promptlab.ui.theme.PromptLabTheme

private val SampleCode = """
    fun loadUser(id: String?): User {
      GlobalScope.launch {
        println("Loading " + id!!)
      }
      return cache[id!!]!!
    }
""".trimIndent()

private const val PREVIEW_BG = 0xFF13131B

private fun doneState(roast: String, fix: String, score: Int) = RoastUiState(
    code = SampleCode,
    submittedCode = SampleCode,
    result = RoastResult.Done(
        review = RoastReview(
            roast = roast,
            fix = fix,
            score = score,
            raw = "Roast: $roast\nFix: $fix\nScore: $score/10",
            followsFormat = true,
        ),
        wasStopped = false,
    ),
)

@Preview(name = "1 Empty", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun RoastEmptyPreview() {
    PromptLabTheme { RoastScreen(RoastUiState(), onEvent = {}, onBack = {}) }
}

@Preview(name = "2 With code", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun RoastWithCodePreview() {
    PromptLabTheme { RoastScreen(RoastUiState(code = SampleCode), onEvent = {}, onBack = {}) }
}

@Preview(name = "3 Streaming", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun RoastStreamingPreview() {
    PromptLabTheme {
        RoastScreen(
            state = RoastUiState(
                code = SampleCode,
                submittedCode = SampleCode,
                result = RoastResult.Streaming(
                    "Three double-bangs and a GlobalScope in five lines? This isn't Kotlin, it's a",
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "4 Done low (red)", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun RoastDoneLowPreview() {
    PromptLabTheme {
        RoastScreen(
            state = doneState(
                roast = "Three double-bangs and a GlobalScope in five lines? This isn't Kotlin, it's a crash report waiting for a user.",
                fix = "suspend fun loadUser(id: String?): User? {\n  val key = id ?: return null\n  return cache[key]\n}",
                score = 2,
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "5 Done mid (amber)", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun RoastDoneMidPreview() {
    PromptLabTheme {
        RoastScreen(
            state = doneState(
                roast = "Works, but the naming says you wrote it at 2 a.m.",
                fix = "val users = repository.loadUsers()",
                score = 6,
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "6 Done high (green)", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun RoastDoneHighPreview() {
    PromptLabTheme {
        RoastScreen(
            state = doneState(
                roast = "Clean dispatcher, proper Result wrapper. I came here to roast and left taking notes.",
                fix = "// Tiny polish: rethrow CancellationException\nrunCatching { api.getUser(id) }\n  .onFailure { if (it is CancellationException) throw it }",
                score = 9,
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "7 Plain reply", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun RoastPlainReplyPreview() {
    PromptLabTheme {
        RoastScreen(
            state = RoastUiState(
                code = SampleCode,
                submittedCode = SampleCode,
                result = RoastResult.Done(
                    review = RoastReview(
                        roast = null,
                        fix = null,
                        score = null,
                        raw = "Thread.sleep blocks the calling thread. On the main thread this freezes the UI. Use delay() inside a coroutine instead.",
                        followsFormat = false,
                    ),
                    wasStopped = false,
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "8 Error", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun RoastErrorPreview() {
    PromptLabTheme {
        RoastScreen(
            state = RoastUiState(code = SampleCode, result = RoastResult.Error(AiError.NoInternet)),
            onEvent = {},
            onBack = {},
        )
    }
}
