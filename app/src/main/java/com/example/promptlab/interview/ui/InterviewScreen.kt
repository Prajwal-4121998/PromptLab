package com.example.promptlab.interview.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.promptlab.interview.ui.components.InterviewChatScreen
import com.example.promptlab.interview.ui.components.ScorecardScreen
import com.example.promptlab.interview.ui.components.SetupScreen

@Composable
fun InterviewScreen(
    state: InterviewUiState,
    onEvent: (InterviewEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state.stage) {
        InterviewStage.Setup -> SetupScreen(
            state = state,
            onEvent = onEvent,
            onBack = onBack,
            modifier = modifier,
        )

        InterviewStage.Interview -> InterviewChatScreen(
            state = state,
            onEvent = onEvent,
            onBack = onBack,
            modifier = modifier,
        )

        InterviewStage.Scorecard -> ScorecardScreen(
            state = state,
            onEvent = onEvent,
            onBack = onBack,
            modifier = modifier,
        )
    }
}
