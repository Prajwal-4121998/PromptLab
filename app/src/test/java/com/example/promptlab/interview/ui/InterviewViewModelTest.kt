package com.example.promptlab.interview.ui

import com.example.promptlab.MainDispatcherRule
import com.example.promptlab.interview.domain.InterviewEngine
import com.example.promptlab.interview.domain.InterviewError
import com.example.promptlab.interview.domain.InterviewException
import com.example.promptlab.interview.domain.Reply
import com.example.promptlab.interview.domain.Turn
import com.example.promptlab.interview.domain.Usage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InterviewViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private data class Call(val historySize: Int, val message: String)

    private class ScriptedEngine : InterviewEngine {
        val calls = mutableListOf<Call>()
        var failNext: InterviewError? = null
        var finalText: String =
            "Score: 7/10\nStrongest: Answer 2, clear\nWeakest: Answer 1, vague\nStudy next: Recomposition"

        override suspend fun send(history: List<Turn>, message: String): Reply {
            calls += Call(history.size, message)
            failNext?.let {
                failNext = null
                throw InterviewException(it)
            }
            val text = if (message.startsWith("Answer 5 of 5")) finalText else "next question after: $message"
            return Reply(text = text, usage = Usage(input = 100 + history.size * 50, output = 10))
        }
    }

    private val engine = ScriptedEngine()
    private val logs = mutableListOf<String>()
    private val vm = InterviewViewModel(engineFactory = { _, _ -> engine }, log = { logs += it })

    private fun TestScope.start() {
        vm.onEvent(InterviewEvent.StartClicked)
        advanceUntilIdle()
    }

    private fun TestScope.send(text: String) {
        vm.onEvent(InterviewEvent.DraftChanged(text))
        vm.onEvent(InterviewEvent.SendClicked)
        advanceUntilIdle()
    }

    private fun TestScope.playAllAnswers() {
        start()
        (1..5).forEach { send("a$it") }
    }

    @Test
    fun `start shows the first question and one meter bar`() = runTest {
        start()

        val state = vm.state.value
        assertEquals(InterviewStage.Interview, state.stage)
        assertEquals(1, state.messages.size)
        assertEquals(1, state.meter.size)
        assertEquals("I'm ready. Ask question 1.", engine.calls.first().message)
    }

    @Test
    fun `answers are labelled and the meter grows every request`() = runTest {
        start()
        send("a1")
        send("a2")

        val state = vm.state.value
        assertEquals("Answer 1 of 5: a1", engine.calls[1].message)
        assertEquals("Answer 2 of 5: a2", engine.calls[2].message)
        assertEquals(3, state.meter.size)
        assertTrue(state.meter.zipWithNext().all { (a, b) -> b > a })
        assertEquals(3, state.answerNumber)
        assertEquals(5, state.messages.size)
        assertEquals("", state.draft)
    }

    @Test
    fun `answer 5 asks twice, full memory then last 3, and shows both scorecards`() = runTest {
        playAllAnswers()

        val state = vm.state.value
        val lastTwo = engine.calls.takeLast(2)
        assertEquals(7, engine.calls.size)
        assertEquals(5, lastTwo[0].historySize)
        assertEquals(3, lastTwo[1].historySize)
        assertEquals(lastTwo[0].message, lastTwo[1].message)
        assertEquals(InterviewStage.Scorecard, state.stage)
        assertEquals(7, state.full?.scorecard?.score)
        assertEquals(7, state.last3?.scorecard?.score)
        assertEquals(7, state.meter.size)
        assertEquals(lastTwo[0].historySize, 5)
        assertEquals(state.full?.usage?.input, state.meter[5])
        assertEquals(state.last3?.usage?.input, state.meter[6])
    }

    @Test
    fun `a failed answer keeps the draft and retry continues`() = runTest {
        start()
        engine.failNext = InterviewError.Network
        send("a1")

        val failed = vm.state.value
        assertEquals(InterviewError.Network, failed.error)
        assertEquals("a1", failed.draft)
        assertEquals(1, failed.answerNumber)
        assertEquals(1, failed.messages.size)
        assertEquals(false, failed.isLoading)

        vm.onEvent(InterviewEvent.RetryClicked)
        advanceUntilIdle()

        val retried = vm.state.value
        assertNull(retried.error)
        assertEquals(2, retried.answerNumber)
        assertEquals("", retried.draft)
    }

    @Test
    fun `a failed start can be retried`() = runTest {
        engine.failNext = InterviewError.Network
        start()

        assertEquals(InterviewStage.Interview, vm.state.value.stage)
        assertTrue(vm.state.value.messages.isEmpty())
        assertEquals(InterviewError.Network, vm.state.value.error)

        vm.onEvent(InterviewEvent.RetryClicked)
        advanceUntilIdle()

        assertEquals(1, vm.state.value.messages.size)
        assertNull(vm.state.value.error)
    }

    @Test
    fun `a blank answer is ignored`() = runTest {
        start()
        send("   ")

        assertEquals(1, engine.calls.size)
        assertEquals(1, vm.state.value.answerNumber)
    }

    @Test
    fun `a final reply in the wrong format falls back to plain text and logs the raw reply`() = runTest {
        engine.finalText = "Great job, no format here"
        playAllAnswers()

        val state = vm.state.value
        assertNull(state.full?.scorecard)
        assertEquals("Great job, no format here", state.full?.text)
        assertTrue(logs.any { it.contains("format=BAD") })
        assertTrue(logs.any { it.contains("raw reply") && it.contains("Great job, no format here") })
    }

    @Test
    fun `restart goes back to setup and clears the meter`() = runTest {
        start()
        vm.onEvent(InterviewEvent.RestartClicked)

        val state = vm.state.value
        assertEquals(InterviewStage.Setup, state.stage)
        assertTrue(state.messages.isEmpty())
        assertTrue(state.meter.isEmpty())
    }

    @Test
    fun `in-flight state has empty draft, bubble present, and loading true`() = runTest {
        val deferred = CompletableDeferred<Reply>()
        val waitingEngine = object : InterviewEngine {
            override suspend fun send(history: List<Turn>, message: String): Reply {
                if (message.startsWith("Answer 1")) return deferred.await()
                return Reply("question", Usage(100, 10))
            }
        }
        val testVm = InterviewViewModel(engineFactory = { _, _ -> waitingEngine })
        testVm.onEvent(InterviewEvent.StartClicked)
        advanceUntilIdle()

        testVm.onEvent(InterviewEvent.DraftChanged("my answer"))
        testVm.onEvent(InterviewEvent.SendClicked)

        val inFlightState = testVm.state.value
        assertEquals("", inFlightState.draft)
        assertTrue(inFlightState.isLoading)
        assertEquals(2, inFlightState.messages.size)
        assertEquals("my answer", inFlightState.messages.last().text)
        assertTrue(inFlightState.messages.last().fromUser)
        assertEquals(false, inFlightState.canSend)

        deferred.complete(Reply("next question", Usage(100, 10)))
        advanceUntilIdle()

        val completedState = testVm.state.value
        assertEquals(false, completedState.isLoading)
        assertEquals(3, completedState.messages.size)
    }

    @Test
    fun `failure removes user bubble and restores draft`() = runTest {
        start()
        engine.failNext = InterviewError.Network
        vm.onEvent(InterviewEvent.DraftChanged("failed answer"))
        vm.onEvent(InterviewEvent.SendClicked)
        advanceUntilIdle()

        val state = vm.state.value
        assertEquals(InterviewError.Network, state.error)
        assertEquals("failed answer", state.draft)
        assertEquals(1, state.messages.size)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun `second send while loading is ignored`() = runTest {
        val deferred = CompletableDeferred<Reply>()
        var sendCallCount = 0
        val waitingEngine = object : InterviewEngine {
            override suspend fun send(history: List<Turn>, message: String): Reply {
                sendCallCount++
                if (sendCallCount == 1) {
                    return deferred.await()
                }
                return Reply("question", Usage(100, 10))
            }
        }
        val testVm = InterviewViewModel(engineFactory = { _, _ -> waitingEngine })
        testVm.onEvent(InterviewEvent.StartClicked)
        advanceUntilIdle()

        testVm.onEvent(InterviewEvent.DraftChanged("my answer"))
        testVm.onEvent(InterviewEvent.SendClicked)
        testVm.onEvent(InterviewEvent.SendClicked)
        testVm.onEvent(InterviewEvent.RetryClicked)

        assertEquals(1, sendCallCount)

        deferred.complete(Reply("next question", Usage(100, 10)))
        advanceUntilIdle()

        assertEquals(1, sendCallCount)
    }

    @Test
    fun `failure on answer 5 removes bubble and restores draft`() = runTest {
        start()
        (1..4).forEach { send("a$it") }

        engine.failNext = InterviewError.Network
        vm.onEvent(InterviewEvent.DraftChanged("a5"))
        vm.onEvent(InterviewEvent.SendClicked)
        advanceUntilIdle()

        val state = vm.state.value
        assertEquals(InterviewStage.Interview, state.stage)
        assertEquals(InterviewError.Network, state.error)
        assertEquals("a5", state.draft)
        assertEquals(9, state.messages.size)
        assertEquals(5, state.answerNumber)
    }

    @Test
    fun `click practice weakest topic sends effect with full topic`() = runTest {
        engine.finalText = "Score: 7/10\nStrongest: A2\nWeakest: A1\nStudy next: C\nWeakest topic: Full Coroutines"
        playAllAnswers()

        var emittedEffect: InterviewEffect? = null
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.effect.collect { emittedEffect = it }
        }

        vm.onEvent(InterviewEvent.PracticeWeakestTopicClicked)

        assertEquals(InterviewEffect.NavigateToQuiz("Full Coroutines"), emittedEffect)
    }

    @Test
    fun `click practice weakest topic falls back to last 3 topic when full topic is null`() = runTest {
        val testEngine = object : InterviewEngine {
            override suspend fun send(history: List<Turn>, message: String): Reply {
                val text = if (message.startsWith("Answer 5 of 5")) {
                    if (history.size == 5) {
                        "Score: 7/10\nStrongest: A2\nWeakest: A1\nStudy next: C"
                    } else {
                        "Score: 7/10\nStrongest: A2\nWeakest: A1\nStudy next: C\nWeakest topic: Last3 Coroutines"
                    }
                } else "next question"
                return Reply(text = text, usage = Usage(100, 10))
            }
        }
        val customVm = InterviewViewModel(engineFactory = { _, _ -> testEngine })
        customVm.onEvent(InterviewEvent.StartClicked)
        advanceUntilIdle()
        (1..5).forEach {
            customVm.onEvent(InterviewEvent.DraftChanged("a$it"))
            customVm.onEvent(InterviewEvent.SendClicked)
            advanceUntilIdle()
        }

        var emittedEffect: InterviewEffect? = null
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            customVm.effect.collect { emittedEffect = it }
        }

        customVm.onEvent(InterviewEvent.PracticeWeakestTopicClicked)

        assertEquals(InterviewEffect.NavigateToQuiz("Last3 Coroutines"), emittedEffect)
    }

    @Test
    fun `click practice weakest topic does not emit when both topics are null`() = runTest {
        engine.finalText = "Score: 7/10\nStrongest: A2\nWeakest: A1\nStudy next: C"
        playAllAnswers()

        var emittedEffect: InterviewEffect? = null
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.effect.collect { emittedEffect = it }
        }

        vm.onEvent(InterviewEvent.PracticeWeakestTopicClicked)

        assertNull(emittedEffect)
    }
}
