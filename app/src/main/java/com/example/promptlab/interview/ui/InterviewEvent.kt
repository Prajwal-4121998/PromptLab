package com.example.promptlab.interview.ui

sealed interface InterviewEvent {
    data class TopicChanged(val topic: String) : InterviewEvent
    data class LevelChanged(val level: String) : InterviewEvent
    data object StartClicked : InterviewEvent
    data class DraftChanged(val text: String) : InterviewEvent
    data object SendClicked : InterviewEvent
    data object RetryClicked : InterviewEvent
    data object RestartClicked : InterviewEvent
    data object PracticeWeakestTopicClicked : InterviewEvent
}
