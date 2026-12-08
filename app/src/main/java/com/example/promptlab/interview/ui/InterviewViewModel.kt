package com.example.promptlab.interview.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.promptlab.interview.domain.FinalResult
import com.example.promptlab.interview.domain.InterviewEngine
import com.example.promptlab.interview.domain.InterviewException
import com.example.promptlab.interview.domain.InterviewSession
import com.example.promptlab.interview.domain.Memory
import com.example.promptlab.interview.domain.READY_MESSAGE
import com.example.promptlab.interview.domain.Reply
import com.example.promptlab.interview.domain.ScorecardParser
import com.example.promptlab.interview.domain.TOTAL_QUESTIONS
import com.example.promptlab.interview.domain.answerMessage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface InterviewEffect {
    data class NavigateToQuiz(val topic: String) : InterviewEffect
}

class InterviewViewModel(
    private val engineFactory: (topic: String, level: String) -> InterviewEngine,
    private val log: (String) -> Unit = {},
) : ViewModel() {

    private val _state = MutableStateFlow(InterviewUiState())
    val state: StateFlow<InterviewUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<InterviewEffect>(replay = 1, extraBufferCapacity = 1)
    val effect: SharedFlow<InterviewEffect> = _effect.asSharedFlow()

    private var session: InterviewSession? = null
    private var nextMessageId = 0L

    fun onEvent(event: InterviewEvent) {
        when (event) {
            is InterviewEvent.TopicChanged -> _state.update { it.copy(topic = event.topic) }
            is InterviewEvent.LevelChanged -> _state.update { it.copy(level = event.level) }
            is InterviewEvent.DraftChanged -> _state.update { it.copy(draft = event.text) }
            InterviewEvent.StartClicked -> begin()
            InterviewEvent.SendClicked -> sendDraft()
            InterviewEvent.RetryClicked -> retry()
            InterviewEvent.RestartClicked -> restart()
            InterviewEvent.PracticeWeakestTopicClicked -> practiceWeakestTopic()
        }
    }

    private fun practiceWeakestTopic() {
        val topic = _state.value.full?.scorecard?.weakestTopic
            ?: _state.value.last3?.scorecard?.weakestTopic
        if (topic != null) {
            _effect.tryEmit(InterviewEffect.NavigateToQuiz(topic))
        }
    }

    private fun begin() {
        val current = _state.value
        if (current.isLoading || current.stage != InterviewStage.Setup) return
        session = InterviewSession(engineFactory(current.topic, current.level))
        _state.update { it.copy(stage = InterviewStage.Interview) }
        requestFirstQuestion()
    }

    private fun requestFirstQuestion() {
        val session = session ?: return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val reply = session.ask(READY_MESSAGE, Memory.FULL)
                session.remember(READY_MESSAGE, reply)
                logRequest("question 1", reply)
                val question = modelMessage(reply.text)
                _state.update {
                    it.copy(
                        messages = it.messages + question,
                        isLoading = false,
                        totalUsage = it.totalUsage + reply.usage,
                        meter = it.meter + reply.usage.input,
                    )
                }
            } catch (e: InterviewException) {
                fail(e)
            }
        }
    }

    private fun sendDraft() {
        val current = _state.value
        val session = session ?: return
        if (!current.canSend) return
        val answer = current.draft.trim()
        val number = current.answerNumber
        val message = answerMessage(number, answer)
        val mine = userMessage(answer)

        _state.update {
            it.copy(
                messages = it.messages + mine,
                draft = "",
                isLoading = true,
                error = null,
            )
        }

        viewModelScope.launch {
            try {
                if (number < TOTAL_QUESTIONS) {
                    val reply = session.ask(message, Memory.FULL)
                    session.remember(message, reply)
                    logRequest("answer $number", reply)
                    val next = modelMessage(reply.text)
                    _state.update {
                        it.copy(
                            messages = it.messages + next,
                            answerNumber = number + 1,
                            isLoading = false,
                            totalUsage = it.totalUsage + reply.usage,
                            meter = it.meter + reply.usage.input,
                        )
                    }
                } else {
                    finish(session, message)
                }
            } catch (e: InterviewException) {
                failAnswer(e, mine, answer)
            }
        }
    }

    /** Answer 5: same message, two memories. Neither reply is remembered. */
    private suspend fun finish(session: InterviewSession, message: String) {
        val fullReply = session.ask(message, Memory.FULL)
        val shortReply = session.ask(message, Memory.LAST_3)
        val full = fullReply.toResult(Memory.FULL)
        val last3 = shortReply.toResult(Memory.LAST_3)
        _state.update {
            it.copy(
                stage = InterviewStage.Scorecard,
                isLoading = false,
                totalUsage = it.totalUsage + fullReply.usage + shortReply.usage,
                meter = it.meter + fullReply.usage.input + shortReply.usage.input,
                full = full,
                last3 = last3,
            )
        }
    }

    private fun retry() {
        val current = _state.value
        if (current.isLoading || current.error == null) return
        if (current.messages.isEmpty()) requestFirstQuestion() else sendDraft()
    }

    private fun restart() {
        if (_state.value.isLoading) return
        session = null
        _state.update { InterviewUiState(topic = it.topic, level = it.level) }
    }

    private fun fail(e: InterviewException) {
        log("INTERVIEW | failed | ${e.error}")
        _state.update { it.copy(isLoading = false, error = e.error) }
    }

    private fun failAnswer(e: InterviewException, mine: ChatMessage, answer: String) {
        log("INTERVIEW | failed | ${e.error}")
        _state.update {
            it.copy(
                messages = it.messages.filterNot { msg -> msg.id == mine.id },
                draft = answer,
                isLoading = false,
                error = e.error,
            )
        }
    }

    private fun Reply.toResult(memory: Memory): FinalResult {
        val scorecard = ScorecardParser.parse(text)
        val format = if (scorecard != null) "OK" else "BAD"
        log(
            "INTERVIEW | final | memory=$memory | format=$format | score=${scorecard?.score} | " +
                "input=${usage.input} | output=${usage.output}",
        )
        val topicLog = scorecard?.weakestTopic ?: "missing"
        log("INTERVIEW | weakestTopic=$topicLog")
        if (scorecard == null) log("INTERVIEW | raw reply | memory=$memory | $text")
        return FinalResult(memory = memory, text = text, scorecard = scorecard, usage = usage)
    }

    private fun logRequest(label: String, reply: Reply) {
        log("INTERVIEW | $label | input=${reply.usage.input} | output=${reply.usage.output}")
    }

    private fun userMessage(text: String) = ChatMessage(nextMessageId++, fromUser = true, text = text)

    private fun modelMessage(text: String) = ChatMessage(nextMessageId++, fromUser = false, text = text)
}
