package com.example.promptlab.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.promptlab.chat.ui.ChatResult
import com.example.promptlab.chat.ui.ChatScreen
import com.example.promptlab.chat.ui.ChatViewModel
import com.example.promptlab.sampling.ui.SamplerScreen
import com.example.promptlab.sampling.ui.SamplerViewModel

/** The one place that knows every screen. Features do not know each other. */
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(AppRoute.Chat)

    fun openPlayground() {
        // Ignore a fast double tap.
        if (backStack.lastOrNull() != AppRoute.Sampler) backStack.add(AppRoute.Sampler)
    }

    fun navigateUp() {
        backStack.removeLastOrNull()
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = ::navigateUp,
        entryDecorators = listOf(
            // Order matters: saved state first, then ViewModel store.
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<AppRoute.Chat> {
                ChatEntry(onOpenPlayground = ::openPlayground)
            }
            entry<AppRoute.Sampler> {
                SamplerEntry(onBack = ::navigateUp)
            }
        },
    )
}

@Composable
private fun ChatEntry(onOpenPlayground: () -> Unit) {
    // Scoped to this back stack entry.
    val viewModel: ChatViewModel = viewModel { ChatViewModel() }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        ChatScreen(
            state = state,
            onPromptChange = viewModel::onPromptChange,
            onSend = viewModel::send,
            onStop = viewModel::cancel,
            onSuggestionClick = viewModel::onSuggestionClick,
        )

        // Only on the Idle screen, as in the Stitch design.
        AnimatedVisibility(
            visible = state.result is ChatResult.Idle,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 8.dp, end = 12.dp),
        ) {
            PlaygroundEntryPill(onClick = onOpenPlayground)
        }
    }
}

@Composable
private fun SamplerEntry(onBack: () -> Unit) {
    val viewModel: SamplerViewModel = viewModel { SamplerViewModel() }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SamplerScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
    )
}