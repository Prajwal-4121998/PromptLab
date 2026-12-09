package com.example.promptlab.chat.ui

import com.example.promptlab.MainDispatcherRule
import com.example.promptlab.core.ai.AiError
import com.example.promptlab.core.ai.AiServiceException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test
    fun `error NoInternet is handled correctly`() = runTest {
        val vm = ChatViewModel(
            modelProvider = { null },
            streamProvider = { _, _ -> throw AiServiceException(AiError.NoInternet) },
            countTokensProvider = { _, _ -> 0 }
        )
        vm.onPromptChange("Test prompt")
        vm.send()
        runCurrent()

        val result = vm.uiState.value.result as ChatResult.Error
        assertEquals(AiError.NoInternet, result.error)
    }

    @Test
    fun `error Timeout is handled correctly`() = runTest {
        val vm = ChatViewModel(
            modelProvider = { null },
            streamProvider = { _, _ -> throw AiServiceException(AiError.Timeout) },
            countTokensProvider = { _, _ -> 0 }
        )
        vm.onPromptChange("Test prompt")
        vm.send()
        runCurrent()

        val result = vm.uiState.value.result as ChatResult.Error
        assertEquals(AiError.Timeout, result.error)
    }

    @Test
    fun `error Busy is handled correctly`() = runTest {
        val vm = ChatViewModel(
            modelProvider = { null },
            streamProvider = { _, _ -> throw AiServiceException(AiError.Busy) },
            countTokensProvider = { _, _ -> 0 }
        )
        vm.onPromptChange("Test prompt")
        vm.send()
        runCurrent()

        val result = vm.uiState.value.result as ChatResult.Error
        assertEquals(AiError.Busy, result.error)
    }

    @Test
    fun `error QuotaExceeded is handled correctly`() = runTest {
        val vm = ChatViewModel(
            modelProvider = { null },
            streamProvider = { _, _ -> throw AiServiceException(AiError.QuotaExceeded) },
            countTokensProvider = { _, _ -> 0 }
        )
        vm.onPromptChange("Test prompt")
        vm.send()
        runCurrent()

        val result = vm.uiState.value.result as ChatResult.Error
        assertEquals(AiError.QuotaExceeded, result.error)
    }

    @Test
    fun `error Blocked is handled correctly`() = runTest {
        val vm = ChatViewModel(
            modelProvider = { null },
            streamProvider = { _, _ -> throw AiServiceException(AiError.Blocked) },
            countTokensProvider = { _, _ -> 0 }
        )
        vm.onPromptChange("Test prompt")
        vm.send()
        runCurrent()

        val result = vm.uiState.value.result as ChatResult.Error
        assertEquals(AiError.Blocked, result.error)
    }

    @Test
    fun `error Stopped is handled correctly`() = runTest {
        val vm = ChatViewModel(
            modelProvider = { null },
            streamProvider = { _, _ -> throw AiServiceException(AiError.Stopped) },
            countTokensProvider = { _, _ -> 0 }
        )
        vm.onPromptChange("Test prompt")
        vm.send()
        runCurrent()

        val result = vm.uiState.value.result as ChatResult.Error
        assertEquals(AiError.Stopped, result.error)
    }

    @Test
    fun `error Setup is handled correctly`() = runTest {
        val vm = ChatViewModel(
            modelProvider = { null },
            streamProvider = { _, _ -> throw AiServiceException(AiError.Setup) },
            countTokensProvider = { _, _ -> 0 }
        )
        vm.onPromptChange("Test prompt")
        vm.send()
        runCurrent()

        val result = vm.uiState.value.result as ChatResult.Error
        assertEquals(AiError.Setup, result.error)
    }

    @Test
    fun `error Unknown is handled correctly`() = runTest {
        val vm = ChatViewModel(
            modelProvider = { null },
            streamProvider = { _, _ -> throw AiServiceException(AiError.Unknown) },
            countTokensProvider = { _, _ -> 0 }
        )
        vm.onPromptChange("Test prompt")
        vm.send()
        runCurrent()

        val result = vm.uiState.value.result as ChatResult.Error
        assertEquals(AiError.Unknown, result.error)
    }

    @Test
    fun `retry resends last submitted message`() = runTest {
        var attempts = 0
        val vm = ChatViewModel(
            modelProvider = { null },
            streamProvider = { _, _ ->
                attempts++
                if (attempts == 1) {
                    throw AiServiceException(AiError.NoInternet)
                } else {
                    flow {}
                }
            },
            countTokensProvider = { _, _ -> 0 }
        )
        vm.onPromptChange("Hello AI")
        vm.send()
        runCurrent()

        assertTrue(vm.uiState.value.result is ChatResult.Error)

        vm.retry()
        advanceUntilIdle()

        assertEquals(2, attempts)
        assertTrue(vm.uiState.value.result is ChatResult.Success)
    }
}
