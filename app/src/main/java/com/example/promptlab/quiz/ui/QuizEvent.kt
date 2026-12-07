package com.example.promptlab.quiz.ui

sealed interface QuizEvent {
    data class TopicChanged(val topic: String) : QuizEvent
    data class TopicSelected(val topic: String) : QuizEvent
    data object ClearTopicClicked : QuizEvent
    data object StartGameClicked : QuizEvent
    data object CancelLoadingClicked : QuizEvent
    data object RetryClicked : QuizEvent
    data class OptionPicked(val index: Int) : QuizEvent
    data object NextQuestionClicked : QuizEvent
    data object UseFiftyFiftyClicked : QuizEvent
    data object UseHintClicked : QuizEvent
    data object ExitClicked : QuizEvent
    data object ConfirmExitClicked : QuizEvent
    data object DismissExitDialogClicked : QuizEvent
    data object PlayAgainClicked : QuizEvent
    data object ChangeTopicClicked : QuizEvent
    data object ReportClicked : QuizEvent
    data object SnackbarDismissed : QuizEvent
}
