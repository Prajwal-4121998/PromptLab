package com.example.promptlab.interview.ui

import android.util.Log
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.promptlab.interview.data.FirebaseInterviewEngine

/** Temporary manual wiring. When Hilt arrives, this file is deleted. */
fun interviewViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        InterviewViewModel(
            engineFactory = { topic, level -> FirebaseInterviewEngine(topic, level) },
            log = { Log.d("PromptLab", it) },
        )
    }
}
