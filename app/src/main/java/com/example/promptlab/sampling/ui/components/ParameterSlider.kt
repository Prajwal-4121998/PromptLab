@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.promptlab.sampling.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.promptlab.sampling.ui.AccentBrush
import com.example.promptlab.sampling.ui.SamplerColors
import com.example.promptlab.sampling.ui.SamplerText

@Composable
internal fun ParameterSlider(
    label: String,
    valueText: String,
    hint: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    showTicks: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = SamplerText.LabelMd, color = SamplerColors.OnSurface)
            MonoPill(valueText)
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            interactionSource = interactionSource,
            thumb = { state -> SliderThumb(state, interactionSource) },
            track = { state -> SliderTrack(state, showTicks) },
            modifier = Modifier.semantics {
                contentDescription = label
                stateDescription = valueText
            },
        )

        Text(hint, style = SamplerText.BodyMd, color = SamplerColors.OnSurfaceVariant)
    }
}

@Composable
private fun SliderThumb(state: SliderState, interactionSource: MutableInteractionSource) {
    val active by interactionSource.collectIsDraggedAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (active || pressed) 1.2f else 1f,
        label = "thumbScale",
    )
    // The ring colour follows the gradient, so it matches the end of the filled track.
    val ring = lerp(SamplerColors.Indigo, SamplerColors.Violet, state.fraction())

    Box(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .size(20.dp)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(SamplerColors.OnPrimaryContainer)
            .border(2.dp, ring, CircleShape),
    )
}

@Composable
private fun SliderTrack(state: SliderState, showTicks: Boolean) {
    val fraction = state.fraction()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(SamplerColors.SurfaceHigh),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction)
                .background(AccentBrush),
        )

        if (showTicks) {
            val tickCount = state.steps + 2
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(tickCount) { index ->
                    val reached = index.toFloat() / (tickCount - 1) <= fraction + 0.001f
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (reached) {
                                    SamplerColors.OnPrimaryContainer.copy(alpha = 0.7f)
                                } else {
                                    SamplerColors.Outline.copy(alpha = 0.6f)
                                },
                            ),
                    )
                }
            }
        }
    }
}

/** Where the thumb is, from 0 (start) to 1 (end). */
private fun SliderState.fraction(): Float {
    val span = valueRange.endInclusive - valueRange.start
    return if (span == 0f) 0f else ((value - valueRange.start) / span).coerceIn(0f, 1f)
}