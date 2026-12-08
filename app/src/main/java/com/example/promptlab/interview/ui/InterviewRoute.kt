package com.example.promptlab.interview.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun InterviewRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToQuiz: (String) -> Unit = {},
    viewModel: InterviewViewModel = viewModel(factory = interviewViewModelFactory()),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is InterviewEffect.NavigateToQuiz -> onNavigateToQuiz(effect.topic)
            }
        }
    }

    InterviewScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        modifier = modifier,
    )
}
