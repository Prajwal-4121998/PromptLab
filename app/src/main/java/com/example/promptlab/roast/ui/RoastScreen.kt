package com.example.promptlab.roast.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.promptlab.R
import com.example.promptlab.core.ui.toLocalizedString
import com.example.promptlab.roast.domain.RoastParser
import com.example.promptlab.roast.ui.components.CodeInputCard
import com.example.promptlab.roast.ui.components.CodePreviewCard
import com.example.promptlab.roast.ui.components.PlainReplyCard
import com.example.promptlab.roast.ui.components.RoastCard
import com.example.promptlab.roast.ui.components.RoastErrorCard
import com.example.promptlab.roast.ui.components.RoastPrimaryButton
import com.example.promptlab.roast.ui.components.RoastStopButton
import com.example.promptlab.roast.ui.components.RoastTopBar
import com.example.promptlab.roast.ui.components.StreamingCard
import com.example.promptlab.roast.ui.components.StyleChips
import com.example.promptlab.ui.theme.FlameIcon
import com.example.promptlab.ui.theme.RefreshIcon

@Composable
fun RoastScreen(
    state: RoastUiState,
    onEvent: (RoastEvent) -> Unit,
    onBack: () -> Unit,
) {
    val scroll = rememberScrollState()

    // Keep the newest text in view while a long reply streams in.
    val streamingLength = (state.result as? RoastResult.Streaming)?.text?.length
    LaunchedEffect(streamingLength) {
        if (streamingLength != null) scroll.scrollTo(scroll.maxValue)
    }

    Scaffold(
        containerColor = RoastColors.Background,
        topBar = { RoastTopBar(onBack = onBack) },
        bottomBar = {
            when (state.result) {
                RoastResult.Idle -> RoastBottomBar {
                    RoastPrimaryButton(
                        text = stringResource(R.string.roast_button_roast),
                        enabled = state.canRoast,
                        icon = FlameIcon,
                        onClick = { onEvent(RoastEvent.RoastClicked) },
                    )
                }

                is RoastResult.Streaming -> RoastBottomBar {
                    RoastStopButton(onClick = { onEvent(RoastEvent.StopClicked) })
                }

                is RoastResult.Done -> RoastBottomBar {
                    RoastPrimaryButton(
                        text = stringResource(R.string.roast_again),
                        enabled = true,
                        icon = RefreshIcon,
                        onClick = { onEvent(RoastEvent.RoastAgainClicked) },
                    )
                }

                is RoastResult.Error -> Unit
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            when (val result = state.result) {
                RoastResult.Idle -> {
                    CodeInputCard(
                        code = state.code,
                        onCodeChange = { onEvent(RoastEvent.CodeChanged(it)) },
                    )
                    StyleChips(
                        selected = state.style,
                        onSelect = { onEvent(RoastEvent.StyleSelected(it)) },
                    )
                }

                is RoastResult.Streaming -> {
                    CodePreviewCard(code = state.submittedCode)
                    StreamingCard(text = liveText(result.text))
                }

                is RoastResult.Done -> {
                    val review = result.review
                    val roast = review.roast
                    val fix = review.fix
                    val score = review.score
                    if (roast != null && fix != null && score != null) {
                        RoastCard(
                            code = state.submittedCode,
                            roast = roast,
                            fix = fix,
                            score = score,
                        )
                    } else {
                        PlainReplyCard(text = review.raw)
                    }
                }

                is RoastResult.Error -> {
                    CodeInputCard(
                        code = state.code,
                        onCodeChange = { onEvent(RoastEvent.CodeChanged(it)) },
                        minLines = 6,
                    )
                    RoastErrorCard(
                        message = result.error.toLocalizedString(),
                        showRetry = result.error.showRetry,
                        onTryAgain = { onEvent(RoastEvent.RoastClicked) },
                    )
                }
            }
        }
    }
}

/** While streaming, show only the roast line if the reply has labels. Else show the raw text. */
private fun liveText(text: String): String = RoastParser.parse(text).roast ?: text

@Composable
private fun RoastBottomBar(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RoastColors.Background)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        content = content,
    )
}