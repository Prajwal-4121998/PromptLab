package com.example.promptlab.roast.ui

import com.example.promptlab.MainDispatcherRule
import com.example.promptlab.core.ai.AiError
import com.example.promptlab.core.ai.AiErrorKind
import com.example.promptlab.roast.domain.RoastSource
import com.example.promptlab.roast.domain.Style
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RoastViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val goodReply = listOf("Roast: Ouch.\n", "Fix: Fix it.\n", "Score: 2/10")

    private fun viewModel(
        source: RoastSource,
        logs: MutableList<String> = mutableListOf(),
    ) = RoastViewModel(source = source, log = { logs.add(it) })

    private fun RoastViewModel.submit(code: String = "val a = 1") {
        onEvent(RoastEvent.CodeChanged(code))
        onEvent(RoastEvent.RoastClicked)
    }

    @Test
    fun starts_idle_with_defaults() {
        val vm = viewModel(RoastSource { _, _ -> flowOf() })

        val state = vm.uiState.value

        assertEquals("", state.code)
        assertEquals(Style.EXAMPLES, state.style)
        assertEquals(RoastResult.Idle, state.result)
        assertFalse(state.canRoast)
    }

    @Test
    fun code_is_capped() {
        val vm = viewModel(RoastSource { _, _ -> flowOf() })

        vm.onEvent(RoastEvent.CodeChanged("a".repeat(RoastLimits.MAX_CODE_CHARS + 50)))

        assertEquals(RoastLimits.MAX_CODE_CHARS, vm.uiState.value.code.length)
    }

    @Test
    fun style_selected_updates_the_style() {
        val vm = viewModel(RoastSource { _, _ -> flowOf() })

        vm.onEvent(RoastEvent.StyleSelected(Style.PLAIN))

        assertEquals(Style.PLAIN, vm.uiState.value.style)
    }

    @Test
    fun blank_code_does_not_start_a_run() = runTest {
        var calls = 0
        val vm = viewModel(RoastSource { _, _ -> calls++; flowOf() })

        vm.submit("   ")
        runCurrent()

        assertEquals(0, calls)
        assertEquals(RoastResult.Idle, vm.uiState.value.result)
    }

    @Test
    fun full_reply_ends_in_done() = runTest {
        val logs = mutableListOf<String>()
        val vm = viewModel(RoastSource { _, _ -> goodReply.asFlow() }, logs)

        vm.submit("  val a = 1  ")
        assertTrue(vm.uiState.value.isStreaming)
        runCurrent()

        val state = vm.uiState.value
        val done = state.result as RoastResult.Done
        assertEquals(2, done.review.score)
        assertTrue(done.review.followsFormat)
        assertFalse(done.wasStopped)
        assertEquals("val a = 1", state.submittedCode)
        assertEquals(1, logs.size)
        assertTrue(logs.single().contains("format=OK"))
    }

    @Test
    fun text_streams_in_before_done() = runTest {
        val channel = Channel<String>(Channel.UNLIMITED)
        val vm = viewModel(RoastSource { _, _ -> channel.receiveAsFlow() })

        vm.submit()
        runCurrent()
        channel.send("Roast: a\n")
        runCurrent()

        assertEquals(RoastResult.Streaming("Roast: a\n"), vm.uiState.value.result)

        channel.send("Fix: b\nScore: 1/10")
        channel.close()
        runCurrent()

        assertTrue(vm.uiState.value.result is RoastResult.Done)
    }

    @Test
    fun stop_keeps_the_partial_reply() = runTest {
        val channel = Channel<String>(Channel.UNLIMITED)
        val vm = viewModel(RoastSource { _, _ -> channel.receiveAsFlow() })

        vm.submit()
        runCurrent()
        channel.send("Roast: a\nFix: b")
        runCurrent()
        vm.onEvent(RoastEvent.StopClicked)

        val done = vm.uiState.value.result as RoastResult.Done
        assertTrue(done.wasStopped)
        assertEquals("a", done.review.roast)
        assertFalse(done.review.followsFormat)

        channel.send("more text")
        runCurrent()
        assertEquals(done, vm.uiState.value.result)
    }

    @Test
    fun stop_before_any_text_goes_back_to_idle() = runTest {
        val channel = Channel<String>(Channel.UNLIMITED)
        val vm = viewModel(RoastSource { _, _ -> channel.receiveAsFlow() })

        vm.submit()
        runCurrent()
        vm.onEvent(RoastEvent.StopClicked)

        assertEquals(RoastResult.Idle, vm.uiState.value.result)
    }

    @Test
    fun source_error_shows_error_and_keeps_the_code() = runTest {
        val vm = viewModel(RoastSource { _, _ ->
            flow<String> { throw IllegalStateException("boom") }
        })

        vm.submit()
        runCurrent()

        val state = vm.uiState.value
        assertEquals(RoastResult.Error(AiError.Unknown), state.result)
        assertEquals("val a = 1", state.code)
    }

    @Test
    fun empty_reply_is_an_error_without_a_message() = runTest {
        val vm = viewModel(RoastSource { _, _ -> flowOf<String>() })

        vm.submit()
        runCurrent()

        val error = vm.uiState.value.result as RoastResult.Error
        assertEquals(AiErrorKind.Unknown, error.error.kind)
    }

    @Test
    fun try_again_after_an_error_works() = runTest {
        var calls = 0
        val vm = viewModel(RoastSource { _, _ ->
            if (calls++ == 0) flow<String> { throw IllegalStateException("net") }
            else goodReply.asFlow()
        })

        vm.submit()
        runCurrent()
        assertTrue(vm.uiState.value.result is RoastResult.Error)

        vm.onEvent(RoastEvent.RoastClicked)
        runCurrent()
        assertTrue(vm.uiState.value.result is RoastResult.Done)
    }

    @Test
    fun edits_are_ignored_while_streaming() = runTest {
        val channel = Channel<String>(Channel.UNLIMITED)
        val vm = viewModel(RoastSource { _, _ -> channel.receiveAsFlow() })

        vm.submit()
        runCurrent()
        vm.onEvent(RoastEvent.CodeChanged("other code"))
        vm.onEvent(RoastEvent.StyleSelected(Style.PLAIN))

        assertEquals("val a = 1", vm.uiState.value.code)
        assertEquals(Style.EXAMPLES, vm.uiState.value.style)
    }

    @Test
    fun second_click_while_streaming_does_not_start_another_run() = runTest {
        val channel = Channel<String>(Channel.UNLIMITED)
        var calls = 0
        val vm = viewModel(RoastSource { _, _ -> calls++; channel.receiveAsFlow() })

        vm.submit()
        runCurrent()
        vm.onEvent(RoastEvent.RoastClicked)
        runCurrent()

        assertEquals(1, calls)
    }

    @Test
    fun roast_again_goes_back_to_idle_and_keeps_the_code() = runTest {
        val vm = viewModel(RoastSource { _, _ -> goodReply.asFlow() })

        vm.submit()
        runCurrent()
        vm.onEvent(RoastEvent.RoastAgainClicked)

        val state = vm.uiState.value
        assertEquals(RoastResult.Idle, state.result)
        assertEquals("val a = 1", state.code)
    }

    @Test
    fun source_gets_the_chosen_style_and_trimmed_code() = runTest {
        var seenStyle: Style? = null
        var seenCode: String? = null
        val vm = viewModel(RoastSource { style, code ->
            seenStyle = style
            seenCode = code
            goodReply.asFlow()
        })

        vm.onEvent(RoastEvent.StyleSelected(Style.PLAIN))
        vm.submit("  x  ")
        runCurrent()

        assertEquals(Style.PLAIN, seenStyle)
        assertEquals("x", seenCode)
    }

    @Test
    fun unexpected_reply_still_gives_a_review_to_show_as_plain_text() = runTest {
        val logs = mutableListOf<String>()
        val vm = viewModel(RoastSource { _, _ -> flowOf("Thread.sleep is bad.") }, logs)

        vm.submit()
        runCurrent()

        val done = vm.uiState.value.result as RoastResult.Done
        assertFalse(done.review.isComplete)
        assertEquals("Thread.sleep is bad.", done.review.raw)
        assertTrue(logs.single().contains("format=BAD"))
    }
}