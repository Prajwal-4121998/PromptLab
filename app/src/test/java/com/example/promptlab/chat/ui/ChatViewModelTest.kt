package com.example.promptlab.chat.ui

import com.example.promptlab.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `newChat resets state to idle and clears prompt`() = runTest {
        val viewModel = ChatViewModel()
        viewModel.onPromptChange("Hello AI")
        assertEquals("Hello AI", viewModel.uiState.value.prompt)

        viewModel.newChat()

        assertEquals(ChatUiState(), viewModel.uiState.value)
        assertEquals("", viewModel.uiState.value.prompt)
        assertEquals(ChatResult.Idle, viewModel.uiState.value.result)
    }
}
