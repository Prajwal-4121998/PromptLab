package com.example.promptlab.ui.chat

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.promptlab.ui.theme.AccentGradient
import com.example.promptlab.ui.theme.ArrowUpIcon
import com.example.promptlab.ui.theme.ErrorIcon
import com.example.promptlab.ui.theme.ErrorTint
import com.example.promptlab.ui.theme.IndigoAccent
import com.example.promptlab.ui.theme.SparkIcon
import com.example.promptlab.ui.theme.TokenTextStyle
import com.example.promptlab.ui.theme.VioletAccent

private val CardShape = RoundedCornerShape(28.dp)

@Composable
fun ChatScreen(
    state: ChatUiState,
    onPromptChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLoading = state.result is ChatResult.Loading
    val canSend = !isLoading && state.prompt.isNotBlank()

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
                IdleContent()
            } else {
                ResultContent(state)
            }
        }

        PromptInputBar(
            value = state.prompt,
            onValueChange = onPromptChange,
            onSend = onSend,
            enabled = !isLoading,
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

@Composable
private fun IdleContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = "What do you want to ask?",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Send a prompt and see how many tokens it uses.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ResultContent(state: ChatUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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
            is ChatResult.Success -> ReplyCard(result.reply)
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
private fun ReplyCard(reply: String) {
    SelectionContainer {
        Text(
            text = reply,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .clip(CardShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(24.dp)
        )
    }
}

@Composable
private fun LoadingCard() {
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    val transition = rememberInfiniteTransition(label = "loading")

    // The gradient line slides from left to right
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "line"
    )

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
        Canvas(
            modifier = Modifier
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

@Composable
private fun PromptInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    enabled: Boolean,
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
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
            modifier = Modifier.weight(1f),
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

        Box(
            modifier = Modifier
                .size(40.dp)
                .alpha(if (canSend) 1f else 0.45f)
                .clip(CircleShape)
                .background(AccentGradient)
                .clickable(enabled = canSend, role = Role.Button, onClick = onSend),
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
}