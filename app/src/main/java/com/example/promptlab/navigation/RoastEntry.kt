package com.example.promptlab.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.promptlab.roast.data.FirebaseRoastSource
import com.example.promptlab.roast.ui.RoastScreen
import com.example.promptlab.roast.ui.RoastViewModel

@Composable
fun RoastEntry(onBack: () -> Unit) {
    // navigation/ is the one place that knows both Roast and Firebase.
    val viewModel: RoastViewModel = viewModel {
        RoastViewModel(FirebaseRoastSource()) { Log.d("PromptLab", it) }
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    RoastScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
    )
}