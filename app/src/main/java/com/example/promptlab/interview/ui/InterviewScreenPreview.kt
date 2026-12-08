package com.example.promptlab.interview.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.promptlab.interview.domain.FinalResult
import com.example.promptlab.interview.domain.InterviewError
import com.example.promptlab.interview.domain.Memory
import com.example.promptlab.interview.domain.Scorecard
import com.example.promptlab.interview.domain.Usage
import com.example.promptlab.ui.theme.PromptLabTheme

private const val PREVIEW_BG = 0xFF13131B

@Preview(name = "1 Setup", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun SetupScreenPreview() {
    PromptLabTheme {
        InterviewScreen(
            state = InterviewUiState(stage = InterviewStage.Setup),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "2 Interview - Normal", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun InterviewNormalPreview() {
    PromptLabTheme {
        InterviewScreen(
            state = InterviewUiState(
                stage = InterviewStage.Interview,
                answerNumber = 3,
                messages = listOf(
                    ChatMessage(1, false, "How does Compose decide which composables to skip during recomposition?"),
                    ChatMessage(2, true, "If all parameters are stable and haven't changed by equals, Compose skips the scope."),
                    ChatMessage(3, false, "Good. Now what happens if you pass a standard Kotlin List<User> into that composable?"),
                ),
                totalUsage = Usage(1240, 320),
                meter = listOf(420, 820),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "3 Interview - Loading", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun InterviewLoadingPreview() {
    PromptLabTheme {
        InterviewScreen(
            state = InterviewUiState(
                stage = InterviewStage.Interview,
                answerNumber = 1,
                isLoading = true,
                messages = listOf(
                    ChatMessage(1, false, "How do coroutines manage cancellation with SupervisorJob?"),
                ),
                totalUsage = Usage(450, 150),
                meter = listOf(450),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "4 Interview - Error", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun InterviewErrorPreview() {
    PromptLabTheme {
        InterviewScreen(
            state = InterviewUiState(
                stage = InterviewStage.Interview,
                answerNumber = 2,
                draft = "I would use SupervisorJob so children fail independently.",
                error = InterviewError.Network,
                messages = listOf(
                    ChatMessage(1, false, "What is the difference between Job and SupervisorJob?"),
                ),
                totalUsage = Usage(500, 100),
                meter = listOf(500),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "5 Scorecard - With Weakest Topic", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun ScorecardWithWeakestTopicPreview() {
    val sampleScorecard = Scorecard(
        score = 7,
        strongest = "Clear explanation of Compose stability and skippable recomposition scopes.",
        weakest = "Missed how structured concurrency cancels child coroutines on SupervisorJob.",
        studyNext = "ImmutableList vs @Immutable wrappers and CoroutineExceptionHandler propagation.",
        weakestTopic = "Kotlin coroutines",
    )
    PromptLabTheme {
        InterviewScreen(
            state = InterviewUiState(
                stage = InterviewStage.Scorecard,
                totalUsage = Usage(2480, 890),
                meter = listOf(400, 550, 600, 480, 450),
                full = FinalResult(
                    memory = Memory.FULL,
                    text = "Score: 7/10\nStrongest: ...\nWeakest: ...\nStudy next: ...\nWeakest topic: Kotlin coroutines",
                    scorecard = sampleScorecard,
                    usage = Usage(2480, 500),
                ),
                last3 = FinalResult(
                    memory = Memory.LAST_3,
                    text = "Score: 6/10\nStrongest: ...\nWeakest: ...\nStudy next: ...\nWeakest topic: Kotlin coroutines",
                    scorecard = sampleScorecard.copy(score = 6),
                    usage = Usage(1120, 390),
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "6 Scorecard - Without Weakest Topic", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun ScorecardWithoutWeakestTopicPreview() {
    val sampleScorecard = Scorecard(
        score = 7,
        strongest = "Clear explanation of Compose stability and skippable recomposition scopes.",
        weakest = "Missed how structured concurrency cancels child coroutines on SupervisorJob.",
        studyNext = "ImmutableList vs @Immutable wrappers and CoroutineExceptionHandler propagation.",
        weakestTopic = null,
    )
    PromptLabTheme {
        InterviewScreen(
            state = InterviewUiState(
                stage = InterviewStage.Scorecard,
                totalUsage = Usage(2480, 890),
                meter = listOf(400, 550, 600, 480, 450),
                full = FinalResult(
                    memory = Memory.FULL,
                    text = "Score: 7/10\nStrongest: ...\nWeakest: ...\nStudy next: ...",
                    scorecard = sampleScorecard,
                    usage = Usage(2480, 500),
                ),
                last3 = FinalResult(
                    memory = Memory.LAST_3,
                    text = "Score: 6/10\nStrongest: ...\nWeakest: ...\nStudy next: ...",
                    scorecard = sampleScorecard.copy(score = 6),
                    usage = Usage(1120, 390),
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "7 Scorecard - Plain Reply", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun ScorecardPlainReplyPreview() {
    PromptLabTheme {
        InterviewScreen(
            state = InterviewUiState(
                stage = InterviewStage.Scorecard,
                totalUsage = Usage(1800, 400),
                meter = listOf(350, 450, 500, 500),
                full = FinalResult(
                    memory = Memory.FULL,
                    text = "Here is a summary of your interview performance across 5 questions...",
                    scorecard = null,
                    usage = Usage(1800, 400),
                ),
                last3 = null,
            ),
            onEvent = {},
            onBack = {},
        )
    }
}
