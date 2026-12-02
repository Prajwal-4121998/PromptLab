package com.example.promptlab

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.promptlab.ui.chat.ChatScreen
import com.example.promptlab.ui.chat.ChatViewModel
import com.example.promptlab.ui.theme.PromptLabTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark design, so we force light icons on the system bars
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            PromptLabTheme {
                val state by viewModel.uiState.collectAsState()

                Surface(color = MaterialTheme.colorScheme.background) {
                    ChatScreen(
                        state = state,
                        onPromptChange = viewModel::onPromptChange,
                        onSend = viewModel::send,
                        onStop = viewModel::cancel,
                        onSuggestionClick = viewModel::onSuggestionClick
                    )
                }
            }
        }
    }
}

