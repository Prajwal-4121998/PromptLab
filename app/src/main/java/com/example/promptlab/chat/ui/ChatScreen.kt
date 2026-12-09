package com.example.promptlab.chat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.promptlab.R
import com.example.promptlab.core.ui.PromptLabTopBarCustom
import com.example.promptlab.core.ui.rememberDebouncedClick
import com.example.promptlab.quiz.ui.components.QuizErrorContent
import com.example.promptlab.ui.theme.AccentGradient
import com.example.promptlab.ui.theme.ArrowUpIcon
import com.example.promptlab.ui.theme.ArrowUpRightIcon
import com.example.promptlab.ui.theme.BoltIcon
import com.example.promptlab.ui.theme.EditNoteIcon
import com.example.promptlab.ui.theme.EmeraldGreen
import com.example.promptlab.ui.theme.IndigoAccent
import com.example.promptlab.ui.theme.MenuIcon
import com.example.promptlab.ui.theme.PromptLabTheme
import com.example.promptlab.ui.theme.SparkIcon
import com.example.promptlab.ui.theme.SpeedIcon
import com.example.promptlab.ui.theme.TokenTextStyle
import com.example.promptlab.ui.theme.TranslateIcon

private val CardShape = RoundedCornerShape(28.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    state: ChatUiState,
    onPromptChange: (String) -> Unit,
    onSend: () -> Unit,
    onRetry: () -> Unit,
    onNewChat: () -> Unit,
    onStop: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canSend = !state.isStreaming && state.prompt.isNotBlank()
    val debouncedMenu = rememberDebouncedClick(onClick = onMenuClick)
    val debouncedSend = rememberDebouncedClick(onClick = onSend)
    val debouncedStop = rememberDebouncedClick(onClick = onStop)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PromptLabTopBarCustom(
                onBack = debouncedMenu,
                navigationIcon = MenuIcon,
                navigationContentDescription = stringResource(R.string.drawer_menu_content_desc),
                titleContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AccentGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = SparkIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        bottomBar = {
            PromptInputBar(
                value = state.prompt,
                onValueChange = onPromptChange,
                onSend = debouncedSend,
                onStop = debouncedStop,
                isStreaming = state.isStreaming,
                canSend = canSend
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (state.result is ChatResult.Idle) {
                IdleContent(
                    onSuggestionClick = onSuggestionClick
                )
            } else {
                ResultContent(
                    state = state,
                    onRetry = onRetry,
                    onNewChat = onNewChat
                )
            }
        }
    }
}

private data class Suggestion(
    val icon: ImageVector,
    val label: String,
    val prompt: String
)

private val suggestions = listOf(
    Suggestion(
        BoltIcon,
        "Explain what a token is, in one sentence",
        "Explain what a token is, in one sentence."
    ),
    Suggestion(
        TranslateIcon,
        "Same question in English and Hindi",
        "Explain what a token is, in one sentence. Then say the same in Hindi."
    ),
    Suggestion(
        EditNoteIcon,
        "Write a 300-word story about a cat",
        "Write a 300-word story about a cat."
    ),
    Suggestion(
        SpeedIcon,
        "What is cache locality, in one line?",
        "What is cache locality, in one line?"
    )
)

@Composable
private fun IdleContent(
    onSuggestionClick: (String) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Spacer to keep top 100dp glow aura inside scroll viewport bounds
            Spacer(modifier = Modifier.height(60.dp))

            // Centered Hero Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { clip = false },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 72px Rounded-Square Logo Mark with Soft Indigo Glow
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer { clip = false }
                        .drawBehind {
                            val glowRadius = 120.dp.toPx()
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        IndigoAccent.copy(alpha = 0.2f),
                                        IndigoAccent.copy(alpha = 0.15f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = glowRadius
                                ),
                                radius = glowRadius,
                                center = center
                            )
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(AccentGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = SparkIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Single-Line Greeting & Subtitle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.chat_idle_heading),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 24.sp,
                            lineHeight = 32.sp,
                            letterSpacing = (-0.3).sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.chat_idle_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Gemini Flash Model Pill
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(EmeraldGreen)
                    )
                    Text(
                        text = stringResource(R.string.model_gemini_flash),
                        style = TokenTextStyle,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Suggestion Chips
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { suggestion ->
                    val labelText = when (suggestion.prompt) {
                        "Explain what a token is, in one sentence." -> stringResource(R.string.suggestion_token_explanation)
                        "Explain what a token is, in one sentence. Then say the same in Hindi." -> stringResource(R.string.suggestion_bilingual)
                        "Write a 300-word story about a cat." -> stringResource(R.string.suggestion_story)
                        "What is cache locality, in one line?" -> stringResource(R.string.suggestion_cache_locality)
                        else -> suggestion.label
                    }
                    SuggestionRow(
                        suggestion = suggestion,
                        label = labelText,
                        onClick = { onSuggestionClick(suggestion.prompt) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SuggestionRow(
    suggestion: Suggestion,
    label: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val primary = MaterialTheme.colorScheme.primary
    val debouncedClick = rememberDebouncedClick(onClick = onClick)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (pressed) MaterialTheme.colorScheme.surfaceContainerHigh
                else MaterialTheme.colorScheme.surfaceContainer
            )
            .border(
                1.dp,
                if (pressed) primary.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = debouncedClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = suggestion.icon,
            contentDescription = null,
            tint = primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = ArrowUpRightIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun ResultContent(
    state: ChatUiState,
    onRetry: () -> Unit,
    onNewChat: () -> Unit
) {
    val scrollState = rememberScrollState()

    val resultText = (state.result as? ChatResult.Success)?.reply.orEmpty()
    LaunchedEffect(resultText.length) {
        if (resultText.isNotEmpty()) scrollState.scrollTo(scrollState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(20.dp)
            ) {
                Text(
                    text = state.submittedPrompt,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), CardShape)
                    .padding(20.dp)
            ) {
                when (val res = state.result) {
                    ChatResult.Loading -> {
                        Text(
                            text = "Thinking...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is ChatResult.Success -> {
                        SelectionContainer {
                            Text(
                                text = res.reply,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    is ChatResult.Error -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            if (!res.partialReply.isNullOrEmpty()) {
                                SelectionContainer {
                                    Text(
                                        text = res.partialReply,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            QuizErrorContent(
                                error = res.error,
                                onRetry = onRetry,
                                onChangeTopic = onNewChat,
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }

        if (state.totalMs != null || state.tokenCount != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val stats = buildString {
                    state.tokenCount?.let { append("$it tokens") }
                    if (state.tokenCount != null && state.totalMs != null) append(" · ")
                    state.totalMs?.let { append("${it}ms") }
                    state.ttftMs?.let { append(" (TTFT ${it}ms)") }
                }
                Text(
                    text = stats,
                    style = TokenTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.isStopped) {
                    Text(
                        text = "Stopped",
                        style = TokenTextStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PromptInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    isStreaming: Boolean,
    canSend: Boolean
) {
    val glow = IndigoAccent.copy(alpha = 0.24f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .shadow(16.dp, CircleShape, ambientColor = glow, spotColor = glow)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), CircleShape)
            .padding(start = 24.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = !isStreaming,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = if (!isStreaming) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
            modifier = Modifier
                .weight(1f)
                .alpha(if (isStreaming) 0.55f else 1f),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.chat_input_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            }
        )

        if (isStreaming) {
            StopButton(onClick = onStop)
        } else {
            SendButton(enabled = canSend, onClick = onSend)
        }
    }
}

@Composable
private fun SendButton(enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(CircleShape)
            .background(AccentGradient)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ArrowUpIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun StopButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.errorContainer)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.onErrorContainer)
        )
    }
}

@Preview(name = "Chat Idle - Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Chat Idle - Light", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun ChatScreenIdlePreview() {
    PromptLabTheme {
        ChatScreen(
            state = ChatUiState(),
            onPromptChange = {},
            onSend = {},
            onRetry = {},
            onNewChat = {},
            onStop = {},
            onSuggestionClick = {},
            onMenuClick = {}
        )
    }
}
