package com.example.promptlab.navigation

import androidx.compose.runtime.Composable
import com.example.promptlab.interview.ui.InterviewRoute

@Composable
fun InterviewEntry(
    onBack: () -> Unit,
    onNavigateToQuiz: (String) -> Unit = {},
) {
    InterviewRoute(
        onBack = onBack,
        onNavigateToQuiz = onNavigateToQuiz,
    )
}
