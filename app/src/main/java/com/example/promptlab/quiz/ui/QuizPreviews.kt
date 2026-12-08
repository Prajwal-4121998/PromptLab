package com.example.promptlab.quiz.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.promptlab.quiz.domain.Question
import com.example.promptlab.quiz.domain.QuizRound
import com.example.promptlab.ui.theme.PromptLabTheme

private const val PREVIEW_BG = 0xFF13131B

@Preview(name = "1 Topic Phase", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizTopicPreview() {
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(phase = QuizPhase.Topic, topicText = "Space"),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "1b Topic Phase - From Interview", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizTopicFromInterviewPreview() {
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(
                phase = QuizPhase.Topic,
                topicText = "Kotlin coroutines",
                isFromInterview = true,
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "2 Topic Selected", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizTopicSelectedPreview() {
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(phase = QuizPhase.Topic, topicText = "Cricket"),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "3 Loading Phase", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizLoadingPreview() {
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(phase = QuizPhase.Loading, topicText = "Space"),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "4 Error Phase", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizErrorPreview() {
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(
                phase = QuizPhase.Error,
                topicText = "Space",
                errorMessage = "Those questions didn't pass our checks. Try again.",
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "5 Question Phase - Fresh", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizQuestionFreshPreview() {
    val q = Question(
        question = "Which planet has the most moons?",
        options = listOf("Jupiter", "Saturn", "Uranus", "Neptune"),
        answer = 1,
        explanation = "Saturn leads the solar system with 146 confirmed moons.",
        level = "easy",
    )
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(
                phase = QuizPhase.Question,
                topicText = "Space",
                round = QuizRound(questions = listOf(q), currentIndex = 3),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "6 Question Phase - Right Reveal", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizQuestionRightRevealPreview() {
    val q = Question(
        question = "Which planet has the most moons?",
        options = listOf("Jupiter", "Saturn", "Uranus", "Neptune"),
        answer = 1,
        explanation = "Saturn leads the solar system with 146 confirmed moons.",
        level = "easy",
    )
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(
                phase = QuizPhase.Question,
                topicText = "Space",
                round = QuizRound(
                    questions = listOf(q),
                    currentIndex = 3,
                    pickedAnswer = 1,
                    isRevealed = true,
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "7 Question Phase - Wrong Reveal", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizQuestionWrongRevealPreview() {
    val q = Question(
        question = "Which planet has the most moons?",
        options = listOf("Jupiter", "Saturn", "Uranus", "Neptune"),
        answer = 1,
        explanation = "Saturn leads the solar system with 146 confirmed moons.",
        level = "easy",
    )
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(
                phase = QuizPhase.Question,
                topicText = "Space",
                round = QuizRound(
                    questions = listOf(q),
                    currentIndex = 3,
                    pickedAnswer = 0,
                    isRevealed = true,
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "8 Question Phase - Lifelines Used", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizQuestionLifelinesUsedPreview() {
    val q = Question(
        question = "Which planet has the most moons?",
        options = listOf("Jupiter", "Saturn", "Uranus", "Neptune"),
        answer = 1,
        explanation = "Saturn leads the solar system with 146 confirmed moons.",
        level = "easy",
    )
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(
                phase = QuizPhase.Question,
                topicText = "Space",
                round = QuizRound(
                    questions = listOf(q),
                    currentIndex = 3,
                    isFiftyFiftyUsed = true,
                    hiddenOptionIndexes = listOf(2, 3),
                    isHintUsed = true,
                    aiHintText = "Think about the ringed planet.",
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "9 Result Phase - Lost", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizResultLostPreview() {
    val q = Question(
        question = "Which planet has the most moons?",
        options = listOf("Jupiter", "Saturn", "Uranus", "Neptune"),
        answer = 1,
        explanation = "Saturn leads the solar system with 146 confirmed moons.",
        level = "easy",
    )
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(
                phase = QuizPhase.Result,
                topicText = "Space",
                round = QuizRound(
                    questions = listOf(q),
                    currentIndex = 3,
                    isGameOver = true,
                    isWon = false,
                    lastMissedQuestion = q,
                    lastMissedUserAnswer = 0,
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "10 Result Phase - Won", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizResultWonPreview() {
    val q = Question(
        question = "Which planet has the most moons?",
        options = listOf("Jupiter", "Saturn", "Uranus", "Neptune"),
        answer = 1,
        explanation = "Saturn leads the solar system with 146 confirmed moons.",
        level = "easy",
    )
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(
                phase = QuizPhase.Result,
                topicText = "Space",
                round = QuizRound(
                    questions = listOf(q),
                    currentIndex = 9,
                    isGameOver = true,
                    isWon = true,
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "11 Exit Dialog", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844)
@Composable
private fun QuizExitDialogPreview() {
    val q = Question(
        question = "Which planet has the most moons?",
        options = listOf("Jupiter", "Saturn", "Uranus", "Neptune"),
        answer = 1,
        explanation = "Saturn leads the solar system with 146 confirmed moons.",
        level = "easy",
    )
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(
                phase = QuizPhase.Question,
                topicText = "Space",
                round = QuizRound(questions = listOf(q), currentIndex = 3),
                showExitDialog = true,
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "12 FontScale 2f", showBackground = true, backgroundColor = PREVIEW_BG, widthDp = 390, heightDp = 844, fontScale = 2f)
@Composable
private fun QuizFontScalePreview() {
    PromptLabTheme {
        QuizScreen(
            state = QuizUiState(phase = QuizPhase.Topic, topicText = "Space"),
            onEvent = {},
            onBack = {},
        )
    }
}
