package com.example.promptlab.interview.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun InterviewRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InterviewViewModel = viewModel(factory = interviewViewModelFactory()),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    InterviewScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        modifier = modifier,
    )
}
