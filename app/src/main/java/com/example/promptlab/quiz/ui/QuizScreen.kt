package com.example.promptlab.quiz.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.promptlab.quiz.ui.components.QuizErrorContent
import com.example.promptlab.quiz.ui.components.QuizExitDialog
import com.example.promptlab.quiz.ui.components.QuizLoadingContent
import com.example.promptlab.quiz.ui.components.QuizQuestionContent
import com.example.promptlab.quiz.ui.components.QuizResultContent
import com.example.promptlab.quiz.ui.components.QuizTopicContent

@Composable
fun QuizScreen(
    state: QuizUiState,
    onEvent: (QuizEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = true) {
        when {
            state.showExitDialog -> onEvent(QuizEvent.DismissExitDialogClicked)
            state.phase == QuizPhase.Question -> onEvent(QuizEvent.ExitClicked)
            state.phase == QuizPhase.Loading -> onEvent(QuizEvent.CancelLoadingClicked)
            state.phase == QuizPhase.Result || state.phase == QuizPhase.Error -> onEvent(QuizEvent.ChangeTopicClicked)
            else -> onBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (state.phase) {
            QuizPhase.Topic -> QuizTopicContent(
                state = state,
                onEvent = onEvent,
                onBack = onBack,
            )
            QuizPhase.Loading -> QuizLoadingContent(
                onCancel = { onEvent(QuizEvent.CancelLoadingClicked) },
            )
            QuizPhase.Error -> QuizErrorContent(
                errorMessage = state.errorMessage ?: "",
                onRetry = { onEvent(QuizEvent.RetryClicked) },
                onChangeTopic = { onEvent(QuizEvent.ChangeTopicClicked) },
            )
            QuizPhase.Question -> QuizQuestionContent(
                state = state,
                onEvent = onEvent,
            )
            QuizPhase.Result -> QuizResultContent(
                state = state,
                onEvent = onEvent,
            )
        }

        if (state.showExitDialog) {
            QuizExitDialog(
                onConfirm = { onEvent(QuizEvent.ConfirmExitClicked) },
                onDismiss = { onEvent(QuizEvent.DismissExitDialogClicked) },
            )
        }
    }
}
