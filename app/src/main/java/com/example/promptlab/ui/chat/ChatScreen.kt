package com.example.promptlab.ui.chat

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.promptlab.ui.theme.AccentGradient
import com.example.promptlab.ui.theme.ArrowUpIcon
import com.example.promptlab.ui.theme.ArrowUpRightIcon
import com.example.promptlab.ui.theme.BoltIcon
import com.example.promptlab.ui.theme.EditNoteIcon
import com.example.promptlab.ui.theme.ErrorIcon
import com.example.promptlab.ui.theme.ErrorTint
import com.example.promptlab.ui.theme.IndigoAccent
import com.example.promptlab.ui.theme.SparkIcon
import com.example.promptlab.ui.theme.SpeedIcon
import com.example.promptlab.ui.theme.TokenTextStyle
import com.example.promptlab.ui.theme.TranslateIcon
import com.example.promptlab.ui.theme.VioletAccent
import java.util.Locale

private val CardShape = RoundedCornerShape(28.dp)

@Composable
fun ChatScreen(
    state: ChatUiState,
    onPromptChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val canSend = !state.isStreaming && state.prompt.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
    ) {
        BrandHeader()

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (state.result is ChatResult.Idle) {
                IdleContent(onSuggestionClick = onSuggestionClick)
            } else {
                ResultContent(state)
            }
        }

        PromptInputBar(
            value = state.prompt,
            onValueChange = onPromptChange,
            onSend = onSend,
            onStop = onStop,
            isStreaming = state.isStreaming,
            canSend = canSend
        )
    }
}

@Composable
private fun BrandHeader() {
    Row(
        modifier = Modifier.padding(vertical = 16.dp),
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
            text = "PromptLab",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private data class Suggestion(
    val icon: ImageVector,
    val label: String,   // what the user sees on the chip
    val prompt: String   // what we send to Gemini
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
        "Explain in 300-word, Job of each structure an hashMap and linkedList in LRU Cache ",
        "Write a 300-word story about a cat."
    ),
    Suggestion(
        SpeedIcon,
        "What is cache locality, in one line?",
        "What is cache locality, in one line?"
    )
)

@Composable
private fun IdleContent(onSuggestionClick: (String) -> Unit) {
    // Box centers the content. The Column scrolls on small screens or with the keyboard open.
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LogoMark()

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "What's on your mind?",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 30.sp,
                            lineHeight = 38.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.4).sp,
                            textAlign = TextAlign.Center
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ask anything. See tokens and speed live.",
                        style = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ModelPill()
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "TRY ONE",
                    style = TokenTextStyle.copy(letterSpacing = 1.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                suggestions.forEach { suggestion ->
                    SuggestionChip(
                        suggestion = suggestion,
                        onClick = { onSuggestionClick(suggestion.prompt) }
                    )
                }
            }
        }
    }
}

/** 72dp gradient logo with a soft indigo glow behind it. */
@Composable
private fun LogoMark() {
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(IndigoAccent.copy(alpha = 0.25f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(AccentGradient),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = SparkIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

/** Small pill: green dot + "Gemini Flash". */
@Composable
private fun ModelPill() {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
            .border(1.dp, primary.copy(alpha = 0.2f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(Color(0xFF34D399), CircleShape)
        )
        Text(
            text = "Gemini Flash",
            style = TokenTextStyle,
            color = primary
        )
    }
}

/** One tappable suggestion. Pressed: brighter border, lighter background. */
@Composable
private fun SuggestionChip(suggestion: Suggestion, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(20.dp)
    val primary = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (pressed) MaterialTheme.colorScheme.surfaceContainerHigh
                else MaterialTheme.colorScheme.surfaceContainer
            )
            .border(
                1.dp,
                if (pressed) primary.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                shape
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = suggestion.icon,
            contentDescription = null,
            tint = primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = suggestion.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = ArrowUpRightIcon,
            contentDescription = null,
            tint = if (pressed) primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Result state (loading, streaming, done, error)
// ─────────────────────────────────────────────────────────────

@Composable
private fun ResultContent(state: ChatUiState) {
    val scrollState = rememberScrollState()

    // While streaming, follow the new text so long replies stay in view.
    val replyLength = (state.result as? ChatResult.Success)?.reply?.length ?: 0
    LaunchedEffect(replyLength) {
        if (state.isStreaming) scrollState.scrollTo(scrollState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(top = 24.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = state.submittedPrompt,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // The pill shows while loading and on success. Not on error.
        val showPill = state.result is ChatResult.Loading || state.result is ChatResult.Success
        state.tokenCount?.let { count ->
            if (showPill) TokenPill(count)
        }

        when (val result = state.result) {
            ChatResult.Idle -> Unit
            ChatResult.Loading -> LoadingCard()
            is ChatResult.Success -> {
                ReplyCard(reply = result.reply, isStreaming = state.isStreaming)
                if (state.ttftMs != null || state.isStopped) {
                    StatsLine(
                        ttftMs = state.ttftMs,
                        totalMs = state.totalMs,
                        isStopped = state.isStopped
                    )
                }
            }
            is ChatResult.Error -> ErrorCard(result.message)
        }
    }
}

@Composable
private fun TokenPill(count: Int) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
            .border(1.dp, primary.copy(alpha = 0.2f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .semantics { contentDescription = "$count tokens in your prompt" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Small ring that looks like a coin
        Box(
            modifier = Modifier
                .size(12.dp)
                .border(1.5.dp, primary, CircleShape)
        )
        Text(
            text = if (count == 1) "1 token" else "$count tokens",
            style = TokenTextStyle,
            color = primary
        )
    }
}

@Composable
private fun StatsLine(ttftMs: Long?, totalMs: Long?, isStopped: Boolean) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val value = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline

    val text = buildAnnotatedString {
        withStyle(SpanStyle(color = muted)) { append("TTFT: ") }
        withStyle(SpanStyle(color = value)) { append(ttftMs?.let { formatTime(it) } ?: "–") }
        withStyle(SpanStyle(color = muted)) { append(" · Total: ") }
        withStyle(SpanStyle(color = value)) { append(totalMs?.let { formatTime(it) } ?: "…") }
        if (isStopped) {
            withStyle(SpanStyle(color = outline)) { append("  ● Stopped") }
        }
    }

    Text(
        text = text,
        style = TokenTextStyle,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

private fun formatTime(ms: Long): String =
    if (ms < 1000) "$ms ms" else String.format(Locale.US, "%.1f s", ms / 1000.0)

@Composable
private fun ReplyCard(reply: String, isStreaming: Boolean) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val text: AnnotatedString = when {
        // Stopped before the first word arrived
        reply.isEmpty() && !isStreaming -> buildAnnotatedString {
            withStyle(SpanStyle(color = muted)) { append("Stopped before any text arrived.") }
        }
        // Streaming: add a blinking cursor at the end
        isStreaming -> {
            val cursorAlpha = blinkingAlpha()
            buildAnnotatedString {
                append(reply)
                withStyle(SpanStyle(color = VioletAccent.copy(alpha = cursorAlpha))) {
                    append("▍")
                }
            }
        }
        else -> AnnotatedString(reply)
    }

    // Box, so the sliding line sits on top of the card and does not push the text down.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        SelectionContainer {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }
        if (isStreaming) {
            SlidingLine(modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}

/** Cursor blink: visible for half a second, hidden for half a second. */
@Composable
private fun blinkingAlpha(): Float {
    val transition = rememberInfiniteTransition(label = "cursor")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1000
                1f at 0
                1f at 499
                0f at 500
                0f at 999
            }
        ),
        label = "cursorAlpha"
    )
    return alpha
}

/** The thin gradient line that slides left to right. */
@Composable
private fun SlidingLine(modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    val transition = rememberInfiniteTransition(label = "line")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lineProgress"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        val barWidth = size.width * 0.6f
        val startX = -barWidth + progress * (size.width + barWidth)
        drawRect(color = track)
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    IndigoAccent,
                    VioletAccent,
                    Color.Transparent
                ),
                startX = startX,
                endX = startX + barWidth
            )
        )
    }
}

@Composable
private fun LoadingCard() {
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    val transition = rememberInfiniteTransition(label = "loading")

    // The skeleton lines gently pulse
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .semantics { contentDescription = "Generating response" }
    ) {
        SlidingLine()

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkeletonLine(fraction = 1f, alpha = pulse, color = track)
            SkeletonLine(fraction = 0.92f, alpha = pulse, color = track)
            SkeletonLine(fraction = 0.66f, alpha = pulse, color = track)
        }
    }
}

@Composable
private fun SkeletonLine(fraction: Float, alpha: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(16.dp)
            .alpha(alpha)
            .background(color, CircleShape)
    )
}

@Composable
private fun ErrorCard(message: String) {
    val errorColor = MaterialTheme.colorScheme.error
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(ErrorTint)
            .border(1.dp, errorColor.copy(alpha = 0.2f), CardShape)
            .padding(24.dp)
            .semantics { contentDescription = "Error" },
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = ErrorIcon,
            contentDescription = null,
            tint = errorColor,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Something went wrong. Check your connection and try again.",
                style = MaterialTheme.typography.bodyMedium,
                color = errorColor
            )
            // The real error text, small. Useful while you build.
            Text(
                text = message,
                style = TokenTextStyle,
                color = errorColor.copy(alpha = 0.7f)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Prompt bar
// ─────────────────────────────────────────────────────────────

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
                            text = "Ask Gemini...",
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
            contentDescription = "Send prompt",
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** Gradient ring, dark fill, small white square inside. */
@Composable
private fun StopButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background)
            .border(2.dp, AccentGradient, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Stop generating" },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.onPrimaryContainer)
        )
    }
}
