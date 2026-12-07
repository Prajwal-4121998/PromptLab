package com.example.promptlab.quiz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.promptlab.R
import com.example.promptlab.quiz.domain.PrizeLadder
import com.example.promptlab.quiz.ui.QuizEvent
import com.example.promptlab.quiz.ui.QuizUiState
import com.example.promptlab.ui.theme.AccentGradient
import com.example.promptlab.ui.theme.AmberYellow
import com.example.promptlab.ui.theme.AutoAwesomeIcon
import com.example.promptlab.ui.theme.CancelIcon
import com.example.promptlab.ui.theme.CheckCircleIcon
import com.example.promptlab.ui.theme.CheckIcon
import com.example.promptlab.ui.theme.CloseIcon
import com.example.promptlab.ui.theme.EmeraldGreen
import com.example.promptlab.ui.theme.FiftyFiftyIcon
import com.example.promptlab.ui.theme.LockIcon

@Composable
fun QuizQuestionContent(
    state: QuizUiState,
    onEvent: (QuizEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val round = state.round ?: return
    val question = round.currentQuestion ?: return
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = { onEvent(QuizEvent.ExitClicked) },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = CloseIcon,
                        contentDescription = "Leave game",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Text(
                    text = state.topicText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = stringResource(
                        R.string.quiz_question_progress,
                        round.currentIndex + 1,
                        round.questions.size,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Prize Ladder Strip
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    repeat(10) { stepIndex ->
                        when {
                            stepIndex < round.currentIndex -> {
                                // Completed step
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0D3B2E)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = CheckIcon,
                                        contentDescription = "Step ${stepIndex + 1} completed",
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                            stepIndex == round.currentIndex -> {
                                // Current active step
                                Box(
                                    modifier = Modifier
                                        .height(28.dp)
                                        .clip(CircleShape)
                                        .background(AmberYellow)
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = round.currentPrize,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF291D00),
                                    )
                                }
                            }
                            else -> {
                                // Upcoming step
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                )
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.quiz_playing_for, round.currentPrize),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = AmberYellow,
                )
            }

            // Question Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(16.dp),
                    )
                    .padding(20.dp),
            ) {
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // AI Hint Card
            if (round.isHintLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2E2510).copy(alpha = 0.6f))
                        .border(
                            width = 1.dp,
                            color = AmberYellow.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = AmberYellow,
                            strokeWidth = 2.dp,
                        )
                        Text(
                            text = "Asking the AI...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AmberYellow,
                        )
                    }
                }
            } else if (round.aiHintText != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2E2510).copy(alpha = 0.6f))
                        .border(
                            width = 1.dp,
                            color = AmberYellow.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = AutoAwesomeIcon,
                                contentDescription = null,
                                tint = AmberYellow,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.quiz_hint_label),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = AmberYellow,
                            )
                        }
                        Text(
                            text = round.aiHintText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFFDE68A),
                        )
                    }
                }
            }

            // Options list
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val optionLabels = listOf("A", "B", "C", "D")

                question.options.forEachIndexed { index, optionText ->
                    val isHidden = round.hiddenOptionIndexes.contains(index)
                    val isPicked = round.pickedAnswer == index
                    val isCorrect = index == question.answer

                    val containerColor = when {
                        round.isRevealed && isCorrect -> Color(0xFF0D3B2E)
                        round.isRevealed && isPicked && !isCorrect -> Color(0xFF3B151A)
                        isHidden -> MaterialTheme.colorScheme.surfaceContainerLow
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    }

                    val borderColor = when {
                        round.isRevealed && isCorrect -> EmeraldGreen
                        round.isRevealed && isPicked && !isCorrect -> Color(0xFFF87171)
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    }

                    val interaction = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(containerColor)
                            .border(
                                width = 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .then(
                                if (!round.isRevealed && !isHidden) {
                                    Modifier.clickable(
                                        interactionSource = interaction,
                                        indication = null,
                                        role = Role.Button,
                                        onClick = { onEvent(QuizEvent.OptionPicked(index)) },
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                val badgeBg = when {
                                    round.isRevealed && isCorrect -> EmeraldGreen
                                    round.isRevealed && isPicked && !isCorrect -> Color(0xFFF87171)
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                }

                                val badgeText = when {
                                    round.isRevealed && isCorrect -> Color(0xFF06281E)
                                    round.isRevealed && isPicked && !isCorrect -> Color(0xFF2B070B)
                                    else -> MaterialTheme.colorScheme.primary
                                }

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(badgeBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = optionLabels.getOrElse(index) { "" },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = badgeText,
                                    )
                                }

                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        textDecoration = if (isHidden) TextDecoration.LineThrough else TextDecoration.None,
                                    ),
                                    color = when {
                                        round.isRevealed && isCorrect -> Color(0xFFD1FAE5)
                                        round.isRevealed && isPicked && !isCorrect -> Color(0xFFFECACA)
                                        isHidden -> MaterialTheme.colorScheme.onSurfaceVariant
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            }

                            if (round.isRevealed && isCorrect) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.quiz_correct),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = EmeraldGreen,
                                    )
                                    Icon(
                                        imageVector = CheckCircleIcon,
                                        contentDescription = "Correct answer",
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            } else if (round.isRevealed && isPicked && !isCorrect) {
                                Icon(
                                    imageVector = CancelIcon,
                                    contentDescription = "Wrong answer",
                                    tint = Color(0xFFF87171),
                                    modifier = Modifier.size(22.dp),
                                )
                            } else if (isHidden) {
                                Icon(
                                    imageVector = LockIcon,
                                    contentDescription = "Eliminated",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Explanation Card (shown when revealed)
            if (round.isRevealed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (round.pickedAnswer != question.answer) {
                            Text(
                                text = stringResource(R.string.quiz_not_quite),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFF87171),
                            )
                        }
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Lifelines Row (if not revealed)
            if (!round.isRevealed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val isFiftyFiftyEnabled = !round.isFiftyFiftyUsed
                    val fiftyFiftyInteraction = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .then(
                                if (isFiftyFiftyEnabled) {
                                    Modifier
                                        .background(Color(0xFF2E2510).copy(alpha = 0.4f))
                                        .border(
                                            width = 1.dp,
                                            color = AmberYellow.copy(alpha = 0.7f),
                                            shape = CircleShape,
                                        )
                                        .clickable(
                                            interactionSource = fiftyFiftyInteraction,
                                            indication = null,
                                            role = Role.Button,
                                            onClick = { onEvent(QuizEvent.UseFiftyFiftyClicked) },
                                        )
                                } else {
                                    Modifier
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                            shape = CircleShape,
                                        )
                                }
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isFiftyFiftyEnabled) FiftyFiftyIcon else LockIcon,
                                contentDescription = null,
                                tint = if (isFiftyFiftyEnabled) AmberYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.quiz_lifeline_5050),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = if (!isFiftyFiftyEnabled) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                                color = if (isFiftyFiftyEnabled) AmberYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    val isHintEnabled = !round.isHintUsed
                    val hintInteraction = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .then(
                                if (isHintEnabled) {
                                    Modifier
                                        .background(Color(0xFF2E2510).copy(alpha = 0.4f))
                                        .border(
                                            width = 1.dp,
                                            color = AmberYellow.copy(alpha = 0.7f),
                                            shape = CircleShape,
                                        )
                                        .clickable(
                                            interactionSource = hintInteraction,
                                            indication = null,
                                            role = Role.Button,
                                            onClick = { onEvent(QuizEvent.UseHintClicked) },
                                        )
                                } else {
                                    Modifier
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                            shape = CircleShape,
                                        )
                                }
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isHintEnabled) AutoAwesomeIcon else LockIcon,
                                contentDescription = null,
                                tint = if (isHintEnabled) AmberYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.quiz_lifeline_hint),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = if (!isHintEnabled) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                                color = if (isHintEnabled) AmberYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Bottom Action (shown when revealed)
        if (round.isRevealed) {
            val nextInteraction = remember { MutableInteractionSource() }
            val buttonText = if (round.pickedAnswer == question.answer && !round.isGameOver) {
                stringResource(R.string.quiz_next_question)
            } else {
                stringResource(R.string.quiz_see_result)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(AccentGradient)
                    .clickable(
                        interactionSource = nextInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = { onEvent(QuizEvent.NextQuestionClicked) },
                    )
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                )
            }
        }
    }
}
