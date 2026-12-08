package com.example.promptlab.quiz.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.promptlab.core.ai.AiError
import com.example.promptlab.core.ai.toAiError
import com.example.promptlab.quiz.domain.GameEndReason
import com.example.promptlab.quiz.domain.HintSource
import com.example.promptlab.quiz.domain.QuestionReports
import com.example.promptlab.quiz.domain.QuizGame
import com.example.promptlab.quiz.domain.QuizGameResult
import com.example.promptlab.quiz.domain.QuizRound
import com.example.promptlab.quiz.domain.TopicCleaner
import com.example.promptlab.quiz.domain.isHintLeaked
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private enum class TopicSource(val logValue: String) {
    INTERVIEW("interview"),
    TYPED("typed"),
    CHIP("chip"),
}

class QuizViewModel(
    private val game: QuizGame,
    private val hintSource: HintSource,
    private val questionReports: QuestionReports,
    private val random: Random = Random.Default,
    initialTopic: String? = null,
    private val log: (String) -> Unit = {},
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var gameJob: Job? = null
    private var activeTopic: String = ""
    private var topicSource: TopicSource = TopicSource.TYPED

    init {
        if (!initialTopic.isNullOrBlank()) {
            val cleaned = TopicCleaner.clean(initialTopic)
            if (cleaned.isNotBlank()) {
                topicSource = TopicSource.INTERVIEW
                _uiState.update { it.copy(topicText = cleaned, isFromInterview = true) }
            }
        }
    }

    fun onEvent(event: QuizEvent) {
        when (event) {
            is QuizEvent.TopicChanged -> onTopicTyped(event.topic)
            is QuizEvent.TopicSelected -> onTopicSelected(event.topic)
            QuizEvent.ClearTopicClicked -> onTopicCleared()
            QuizEvent.StartGameClicked -> startGame()
            QuizEvent.CancelLoadingClicked -> cancelLoading()
            QuizEvent.RetryClicked -> retryGame()
            is QuizEvent.OptionPicked -> pickOption(event.index)
            QuizEvent.NextQuestionClicked -> nextQuestion()
            QuizEvent.UseFiftyFiftyClicked -> useFiftyFifty()
            QuizEvent.UseHintClicked -> useHint()
            QuizEvent.ExitClicked -> _uiState.update { it.copy(showExitDialog = true) }
            QuizEvent.DismissExitDialogClicked -> _uiState.update { it.copy(showExitDialog = false) }
            QuizEvent.ConfirmExitClicked -> confirmExit()
            QuizEvent.PlayAgainClicked -> resetToTopic()
            QuizEvent.ChangeTopicClicked -> resetToTopic()
            QuizEvent.ReportClicked -> reportQuestion()
            QuizEvent.SnackbarDismissed -> _uiState.update { it.copy(showSnackbar = false) }
        }
    }

    private fun onTopicTyped(raw: String) {
        val cleaned = TopicCleaner.clean(raw)
        topicSource = TopicSource.TYPED
        _uiState.update { it.copy(topicText = cleaned, isFromInterview = false) }
    }

    private fun onTopicSelected(raw: String) {
        val cleaned = TopicCleaner.clean(raw)
        topicSource = TopicSource.CHIP
        _uiState.update { it.copy(topicText = cleaned, isFromInterview = false) }
    }

    private fun onTopicCleared() {
        topicSource = TopicSource.TYPED
        _uiState.update { it.copy(topicText = "", isFromInterview = false) }
    }

    private fun startGame() {
        val currentTopic = TopicCleaner.clean(_uiState.value.topicText)
        if (!TopicCleaner.isUsable(currentTopic)) return
        if (_uiState.value.phase == QuizPhase.Loading && gameJob?.isActive == true) return

        activeTopic = currentTopic
        _uiState.update { it.copy(phase = QuizPhase.Loading, errorMessage = null) }
        log("QUIZ | game start topic=$activeTopic source=${topicSource.logValue}")

        gameJob?.cancel()
        gameJob = viewModelScope.launch {
            try {
                when (val result = game.newGame(activeTopic, random)) {
                    is QuizGameResult.Ready -> {
                        val newRound = QuizRound(questions = result.batch.questions)
                        _uiState.update {
                            it.copy(
                                phase = QuizPhase.Question,
                                round = newRound,
                                isReported = false,
                                showSnackbar = false,
                                showExitDialog = false,
                            )
                        }
                    }
                    QuizGameResult.BadQuestions -> {
                        _uiState.update {
                            it.copy(
                                phase = QuizPhase.Error,
                                error = AiError.Unknown,
                                errorMessage = null,
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val aiError = e.toAiError()
                _uiState.update {
                    it.copy(
                        phase = QuizPhase.Error,
                        error = aiError,
                        errorMessage = null,
                    )
                }
            }
        }
    }

    private fun cancelLoading() {
        gameJob?.cancel()
        gameJob = null
        _uiState.update { it.copy(phase = QuizPhase.Topic, errorMessage = null) }
    }

    private fun retryGame() {
        if (_uiState.value.phase == QuizPhase.Loading) return
        startGame()
    }

    private fun pickOption(index: Int) {
        val currentRound = _uiState.value.round ?: return
        if (_uiState.value.phase != QuizPhase.Question) return
        if (currentRound.pickedAnswer != null || currentRound.isRevealed) return

        val updatedRound = currentRound.pickAnswer(index)
        _uiState.update { it.copy(round = updatedRound) }

        if (updatedRound.isGameOver) {
            val qNum = updatedRound.currentIndex + 1
            val correctM = updatedRound.correctCount
            val won = updatedRound.wonAmount
            val reasonStr = when (updatedRound.reason) {
                GameEndReason.Win -> "win"
                GameEndReason.Wrong -> "wrong"
                GameEndReason.Left -> "left"
                null -> "wrong"
            }
            log("QUIZ | game end topic=$activeTopic reached=$qNum correct=$correctM won=$won reason=$reasonStr")
        }
    }

    private fun nextQuestion() {
        val currentRound = _uiState.value.round ?: return
        if (!currentRound.isRevealed) return
        if (currentRound.isGameOver) {
            _uiState.update { it.copy(phase = QuizPhase.Result) }
            return
        }

        val nextRound = currentRound.nextQuestion()
        _uiState.update { it.copy(round = nextRound) }
    }

    private fun useFiftyFifty() {
        val currentRound = _uiState.value.round ?: return
        if (currentRound.isFiftyFiftyUsed || currentRound.isRevealed) return

        val updated = currentRound.useFiftyFifty(random)
        _uiState.update { it.copy(round = updated) }
        log("QUIZ | lifeline=5050 q=${updated.currentIndex + 1}")
    }

    private fun useHint() {
        val currentRound = _uiState.value.round ?: return
        if (currentRound.isHintUsed || currentRound.isRevealed) return
        val currentQ = currentRound.currentQuestion ?: return

        val loadingRound = currentRound.setHintLoading()
        _uiState.update { it.copy(round = loadingRound) }

        viewModelScope.launch {
            try {
                val hint = hintSource.getHint(activeTopic, currentQ)
                val leaked = isHintLeaked(hint, currentQ)
                log("QUIZ | lifeline=hint q=${loadingRound.currentIndex + 1} leaked=$leaked")
                val finalRound = if (leaked) {
                    loadingRound.copy(isHintUsed = false, isHintLoading = false, aiHintText = "No hint this time")
                } else {
                    loadingRound.applyHint(hint)
                }
                _uiState.update { it.copy(round = finalRound) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(round = it.round?.applyHint("Think about the key details of the question."))
                }
            }
        }
    }

    private fun confirmExit() {
        val currentRound = _uiState.value.round ?: return
        val leftRound = currentRound.leaveGame()
        _uiState.update {
            it.copy(
                round = leftRound,
                showExitDialog = false,
                phase = QuizPhase.Result,
            )
        }
        val qNum = leftRound.currentIndex + 1
        val correctM = leftRound.correctCount
        val won = leftRound.wonAmount
        log("QUIZ | game end topic=$activeTopic reached=$qNum correct=$correctM won=$won reason=left")
    }

    private fun resetToTopic() {
        _uiState.update {
            it.copy(
                phase = QuizPhase.Topic,
                round = null,
                errorMessage = null,
                error = null,
                isReported = false,
                showSnackbar = false,
                showExitDialog = false,
            )
        }
    }

    private fun reportQuestion() {
        val currentRound = _uiState.value.round ?: return
        val missedQuestion = currentRound.lastMissedQuestion ?: currentRound.currentQuestion ?: return
        val qNum = currentRound.currentIndex + 1

        if (_uiState.value.isReported) return

        _uiState.update {
            it.copy(
                isReported = true,
                showSnackbar = true,
            )
        }
        log("QUIZ | report q=$qNum topic=$activeTopic")

        viewModelScope.launch {
            try {
                questionReports.report(activeTopic, missedQuestion)
            } catch (_: Exception) {
            }
        }
    }
}
