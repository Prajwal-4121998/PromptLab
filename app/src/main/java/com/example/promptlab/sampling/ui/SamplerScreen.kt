package com.example.promptlab.sampling.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.appendInlineContent
import com.example.promptlab.R
import com.example.promptlab.sampling.ui.components.MonoPill
import com.example.promptlab.sampling.ui.components.ParameterSlider
import com.example.promptlab.sampling.ui.components.SamplerCard
import com.example.promptlab.sampling.ui.components.SectionLabel
import com.example.promptlab.sampling.ui.components.WordBarRow
import com.example.promptlab.ui.theme.ArrowBackIcon
import java.util.Locale
import kotlin.math.roundToInt

private const val TEMPERATURE_STEP = 0.1
private const val TOP_P_STEP = 0.1
private const val BLANK_ID = "blank"

/** Stateless screen. State goes in, events come out. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SamplerScreen(
    state: SamplerUiState,
    onEvent: (SamplerEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = SamplerColors.Background,
        topBar = { SamplerTopBar(onBack = onBack, scrollBehavior = scrollBehavior) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PromptCard()
            ControlsCard(state = state, onEvent = onEvent)
            ChancesCard(state = state)
            PickCard(state = state, onEvent = onEvent)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SamplerTopBar(onBack: () -> Unit, scrollBehavior: TopAppBarScrollBehavior) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.sampler_title),
                style = SamplerText.Title,
                color = SamplerColors.OnSurface,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = ArrowBackIcon,
                    contentDescription = stringResource(R.string.sampler_back),
                    tint = SamplerColors.OnSurface,
                )
            }
        },
        actions = {
            MonoPill(
                text = stringResource(R.string.sampler_badge_no_ai),
                horizontalPadding = 12.dp,
                modifier = Modifier.padding(end = 16.dp),
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = SamplerColors.Background,
            scrolledContainerColor = SamplerColors.Background,
            titleContentColor = SamplerColors.OnSurface,
        ),
        scrollBehavior = scrollBehavior,
    )
}

// ---------- 1. Prompt card ----------

@Composable
private fun PromptCard() {
    val sentence = stringResource(R.string.sampler_prompt_sentence)
    val description = stringResource(R.string.sampler_prompt_description)

    val text = buildAnnotatedString {
        append(sentence)
        append(" ")
        appendInlineContent(BLANK_ID, "___")
    }
    // The blank is a small box with a gradient line at the bottom.
    val inlineContent = mapOf(
        BLANK_ID to InlineTextContent(
            Placeholder(
                width = 56.sp,
                height = 22.sp,
                placeholderVerticalAlign = PlaceholderVerticalAlign.TextBottom,
            ),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(AccentBrush),
                )
            }
        },
    )

    SamplerCard(spacing = 8.dp) {
        SectionLabel(stringResource(R.string.sampler_label_prompt))
        Text(
            text = text,
            inlineContent = inlineContent,
            style = SamplerText.BodyLg,
            color = SamplerColors.OnSurface,
            modifier = Modifier.semantics { contentDescription = description },
        )
        Text(
            text = stringResource(R.string.sampler_prompt_hint),
            style = SamplerText.BodyMd,
            color = SamplerColors.OnSurfaceVariant,
        )
    }
}

// ---------- 2. Controls card ----------

@Composable
private fun ControlsCard(state: SamplerUiState, onEvent: (SamplerEvent) -> Unit) {
    SamplerCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(stringResource(R.string.sampler_label_parameters))
            TextButton(
                onClick = { onEvent(SamplerEvent.ResetClicked) },
                contentPadding = PaddingValues(horizontal = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.sampler_reset),
                    style = SamplerText.LabelMd,
                    color = SamplerColors.Primary,
                )
            }
        }

        ParameterSlider(
            label = stringResource(R.string.sampler_temperature),
            valueText = state.temperature.oneDecimal(),
            hint = stringResource(R.string.sampler_temperature_hint),
            value = state.temperature.toFloat(),
            valueRange = SamplerLimits.MIN_TEMPERATURE.toFloat()..SamplerLimits.MAX_TEMPERATURE.toFloat(),
            steps = stepsBetween(
                SamplerLimits.MIN_TEMPERATURE, SamplerLimits.MAX_TEMPERATURE, TEMPERATURE_STEP,
            ),
            onValueChange = { onEvent(SamplerEvent.TemperatureChanged(it.toDouble())) },
        )

        ParameterSlider(
            label = stringResource(R.string.sampler_top_k),
            valueText = state.topK.toString(),
            hint = stringResource(R.string.sampler_top_k_hint),
            value = state.topK.toFloat(),
            valueRange = SamplerLimits.MIN_TOP_K.toFloat()..SamplerLimits.MAX_TOP_K.toFloat(),
            steps = SamplerLimits.MAX_TOP_K - SamplerLimits.MIN_TOP_K - 1,
            onValueChange = { onEvent(SamplerEvent.TopKChanged(it.roundToInt())) },
            showTicks = true,
        )

        ParameterSlider(
            label = stringResource(R.string.sampler_top_p),
            valueText = state.topP.oneDecimal(),
            hint = stringResource(R.string.sampler_top_p_hint),
            value = state.topP.toFloat(),
            valueRange = SamplerLimits.MIN_TOP_P.toFloat()..SamplerLimits.MAX_TOP_P.toFloat(),
            steps = stepsBetween(SamplerLimits.MIN_TOP_P, SamplerLimits.MAX_TOP_P, TOP_P_STEP),
            onValueChange = { onEvent(SamplerEvent.TopPChanged(it.toDouble())) },
        )
    }
}

// ---------- 3. Next word chances card ----------

@Composable
private fun ChancesCard(state: SamplerUiState) {
    SamplerCard(spacing = 12.dp) {
        Text(
            text = stringResource(R.string.sampler_chances_title),
            style = SamplerText.Title,
            color = SamplerColors.OnSurface,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.words.forEach { word ->
                WordBarRow(
                    word = word.word,
                    fraction = word.probability.toFloat(),
                    valueText = "${(word.probability * 100).roundToInt()}%",
                    isCut = !word.isKept,
                )
            }
        }

        Text(
            text = stringResource(
                R.string.sampler_kept_summary,
                state.keptCount,
                state.words.size,
            ),
            style = SamplerText.MonoSm,
            color = SamplerColors.OnSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

// ---------- 4. Pick card ----------

@Composable
private fun PickCard(state: SamplerUiState, onEvent: (SamplerEvent) -> Unit) {
    SamplerCard(modifier = Modifier.animateContentSize()) {
        GradientButton(
            text = stringResource(R.string.sampler_pick_button, SamplerLimits.PICKS_PER_RUN),
            onClick = { onEvent(SamplerEvent.PickClicked) },
        )

        if (state.hasPicks) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.pickCounts.forEach { pick ->
                    WordBarRow(
                        word = pick.word,
                        fraction = pick.count.toFloat() / state.totalPicks,
                        valueText = pick.count.toString(),
                        valueWidth = 32.dp,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = pluralStringResource(
                        R.plurals.sampler_different_words,
                        state.differentWords,
                        state.differentWords,
                        state.totalPicks,
                    ),
                    style = SamplerText.MonoSm,
                    color = SamplerColors.OnSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = { onEvent(SamplerEvent.ClearClicked) },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, SamplerColors.OutlineVariant.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.sampler_clear),
                        style = SamplerText.LabelMd,
                        color = SamplerColors.OnSurface,
                    )
                }
            }
        } else {
            Text(
                text = stringResource(R.string.sampler_pick_empty, SamplerLimits.PICKS_PER_RUN),
                style = SamplerText.BodyMd,
                color = SamplerColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun GradientButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ButtonBrush),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, style = SamplerText.LabelMd, color = Color.White)
        }
    }
}

// ---------- helpers ----------

private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)

/** Number of in-between stops for a Slider that moves in fixed steps. */
private fun stepsBetween(min: Double, max: Double, step: Double): Int =
    ((max - min) / step).roundToInt() - 1