package com.example.promptlab.quiz.ui

import android.util.Log
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.promptlab.quiz.data.FirebaseHintSource
import com.example.promptlab.quiz.data.FirebaseQuizEngine
import com.example.promptlab.quiz.data.InMemoryQuestionReports
import com.example.promptlab.quiz.domain.QuizGame

fun quizViewModelFactory(initialTopic: String? = null): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        QuizViewModel(
            game = QuizGame(FirebaseQuizEngine()),
            hintSource = FirebaseHintSource(),
            questionReports = InMemoryQuestionReports(),
            initialTopic = initialTopic,
            log = { Log.d("PromptLab", it) },
        )
    }
}
