package com.example.promptlab.quiz.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun QuizRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialTopic: String? = null,
    viewModel: QuizViewModel = viewModel(
        key = initialTopic,
        factory = quizViewModelFactory(initialTopic),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    QuizScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        modifier = modifier,
    )
}
