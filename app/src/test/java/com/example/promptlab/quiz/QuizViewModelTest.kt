package com.example.promptlab.quiz

import com.example.promptlab.core.ai.AiErrorKind
import com.example.promptlab.quiz.domain.HintSource
import com.example.promptlab.quiz.domain.Question
import com.example.promptlab.quiz.domain.QuestionReports
import com.example.promptlab.quiz.domain.QuizBatch
import com.example.promptlab.quiz.domain.QuizEngine
import com.example.promptlab.quiz.domain.QuizGame
import com.example.promptlab.quiz.domain.QuizGameResult
import com.example.promptlab.quiz.domain.QuizRawResult
import com.example.promptlab.quiz.domain.QuizStats
import com.example.promptlab.quiz.domain.PositionCounts
import com.example.promptlab.quiz.ui.QuizEvent
import com.example.promptlab.quiz.ui.QuizPhase
import com.example.promptlab.quiz.ui.QuizViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val sampleQuestions = (1..10).map { id ->
        Question(
            question = "Q$id",
            options = listOf("A", "B", "C", "D"),
            answer = 0,
            explanation = "Exp",
            level = "easy",
        )
    }

    private class FakeQuizEngine(private val result: QuizGameResult) : QuizEngine {
        override suspend fun fetchQuestions(topic: String, attempt: Int): QuizRawResult {
            if (result is QuizGameResult.Ready) {
                return QuizRawResult(result.batch.questions, 10)
            }
            return QuizRawResult(emptyList(), 0)
        }
    }

    private class FakeHintSource : HintSource {
        override suspend fun getHint(topic: String, question: Question): String = "Think about it."
    }

    private class FakeQuestionReports : QuestionReports {
        var reportCount = 0
        override suspend fun report(topic: String, question: Question) {
            reportCount++
        }
    }

    @Test
    fun viewModel_startSuccess() = runTest {
        val batch = QuizBatch(
            questions = sampleQuestions,
            stats = QuizStats(10, 10, PositionCounts(10, 0, 0, 0)),
        )
        val engine = FakeQuizEngine(QuizGameResult.Ready(batch))
        val viewModel = QuizViewModel(
            game = QuizGame(engine),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
        )

        viewModel.onEvent(QuizEvent.TopicChanged("Space"))
        viewModel.onEvent(QuizEvent.StartGameClicked)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(QuizPhase.Question, viewModel.uiState.value.phase)
    }

    @Test
    fun viewModel_badQuestions() = runTest {
        val engine = FakeQuizEngine(QuizGameResult.BadQuestions)
        val viewModel = QuizViewModel(
            game = QuizGame(engine),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
        )

        viewModel.onEvent(QuizEvent.TopicChanged("Space"))
        viewModel.onEvent(QuizEvent.StartGameClicked)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(QuizPhase.Error, viewModel.uiState.value.phase)
        assertEquals(AiErrorKind.Unknown, viewModel.uiState.value.error?.kind)
    }

    @Test
    fun viewModel_otherError() = runTest {
        val engine = object : QuizEngine {
            override suspend fun fetchQuestions(topic: String, attempt: Int): QuizRawResult {
                throw RuntimeException("Network fail")
            }
        }
        val viewModel = QuizViewModel(
            game = QuizGame(engine),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
        )

        viewModel.onEvent(QuizEvent.TopicChanged("Space"))
        viewModel.onEvent(QuizEvent.StartGameClicked)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(QuizPhase.Error, viewModel.uiState.value.phase)
        assertEquals(AiErrorKind.Unknown, viewModel.uiState.value.error?.kind)
    }

    @Test
    fun viewModel_cancelLoading() = runTest {
        val viewModel = QuizViewModel(
            game = QuizGame(FakeQuizEngine(QuizGameResult.BadQuestions)),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
        )

        viewModel.onEvent(QuizEvent.TopicChanged("Space"))
        viewModel.onEvent(QuizEvent.StartGameClicked)
        assertEquals(QuizPhase.Loading, viewModel.uiState.value.phase)

        viewModel.onEvent(QuizEvent.CancelLoadingClicked)
        assertEquals(QuizPhase.Topic, viewModel.uiState.value.phase)
    }

    @Test
    fun viewModel_doubleStartGuarded() = runTest {
        val engine = FakeQuizEngine(QuizGameResult.Ready(QuizBatch(sampleQuestions, QuizStats(10, 10, PositionCounts(10, 0, 0, 0)))))
        val viewModel = QuizViewModel(
            game = QuizGame(engine),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
        )

        viewModel.onEvent(QuizEvent.TopicChanged("Space"))
        viewModel.onEvent(QuizEvent.StartGameClicked)
        viewModel.onEvent(QuizEvent.StartGameClicked)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(QuizPhase.Question, viewModel.uiState.value.phase)
    }

    @Test
    fun viewModel_reportOnce() = runTest {
        val batch = QuizBatch(
            questions = sampleQuestions,
            stats = QuizStats(10, 10, PositionCounts(10, 0, 0, 0)),
        )
        val engine = FakeQuizEngine(QuizGameResult.Ready(batch))
        val reports = FakeQuestionReports()
        val viewModel = QuizViewModel(
            game = QuizGame(engine),
            hintSource = FakeHintSource(),
            questionReports = reports,
        )

        viewModel.onEvent(QuizEvent.TopicChanged("Space"))
        viewModel.onEvent(QuizEvent.StartGameClicked)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onEvent(QuizEvent.OptionPicked(1))
        viewModel.onEvent(QuizEvent.NextQuestionClicked)

        assertEquals(QuizPhase.Result, viewModel.uiState.value.phase)

        viewModel.onEvent(QuizEvent.ReportClicked)
        viewModel.onEvent(QuizEvent.ReportClicked)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, reports.reportCount)
        assertTrue(viewModel.uiState.value.showSnackbar)
    }

    @Test
    fun viewModel_prefilledTopicIsCleanedAndSetsFromInterview() = runTest {
        val viewModel = QuizViewModel(
            game = QuizGame(FakeQuizEngine(QuizGameResult.BadQuestions)),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
            initialTopic = "   Kotlin coroutines \n",
        )

        assertEquals("Kotlin coroutines", viewModel.uiState.value.topicText)
        assertTrue(viewModel.uiState.value.isFromInterview)
    }

    @Test
    fun viewModel_labelHidesAfterEditAndChipTap() = runTest {
        val viewModel = QuizViewModel(
            game = QuizGame(FakeQuizEngine(QuizGameResult.BadQuestions)),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
            initialTopic = "Kotlin coroutines",
        )
        assertTrue(viewModel.uiState.value.isFromInterview)

        viewModel.onEvent(QuizEvent.TopicChanged("StateFlow"))
        assertEquals("StateFlow", viewModel.uiState.value.topicText)
        assertTrue(!viewModel.uiState.value.isFromInterview)

        // Select chip
        viewModel.onEvent(QuizEvent.TopicSelected("Cricket"))
        assertEquals("Cricket", viewModel.uiState.value.topicText)
        assertTrue(!viewModel.uiState.value.isFromInterview)
    }

    @Test
    fun viewModel_sourceLoggedCorrectlyAndStartUsesCleanedText() = runTest {
        val logs = mutableListOf<String>()
        var queriedTopic = ""
        val trackingEngine = object : QuizEngine {
            override suspend fun fetchQuestions(topic: String, attempt: Int): QuizRawResult {
                queriedTopic = topic
                return QuizRawResult(emptyList(), 0)
            }
        }

        // Case 1: interview source
        val vm1 = QuizViewModel(
            game = QuizGame(trackingEngine),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
            initialTopic = "  Kotlin coroutines  ",
            log = { logs += it },
        )
        vm1.onEvent(QuizEvent.StartGameClicked)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Kotlin coroutines", queriedTopic)
        assertTrue(logs.any { it.contains("topic=Kotlin coroutines source=interview") })

        // Case 2: typed source
        logs.clear()
        val vm2 = QuizViewModel(
            game = QuizGame(trackingEngine),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
            log = { logs += it },
        )
        vm2.onEvent(QuizEvent.TopicChanged(" Space "))
        vm2.onEvent(QuizEvent.StartGameClicked)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Space", queriedTopic)
        assertTrue(logs.any { it.contains("topic=Space source=typed") })

        // Case 3: chip source
        logs.clear()
        val vm3 = QuizViewModel(
            game = QuizGame(trackingEngine),
            hintSource = FakeHintSource(),
            questionReports = FakeQuestionReports(),
            log = { logs += it },
        )
        vm3.onEvent(QuizEvent.TopicSelected("Cricket"))
        vm3.onEvent(QuizEvent.StartGameClicked)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Cricket", queriedTopic)
        assertTrue(logs.any { it.contains("topic=Cricket source=chip") })
    }
}
