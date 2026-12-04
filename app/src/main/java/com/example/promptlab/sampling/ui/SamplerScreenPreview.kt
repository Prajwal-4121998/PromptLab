package com.example.promptlab.sampling.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.promptlab.ui.theme.PromptLabTheme
import kotlin.random.Random

private fun previewState(vararg events: SamplerEvent): SamplerUiState =
    SamplerViewModel(Random(3)).apply { events.forEach(::onEvent) }.uiState.value

@Composable
private fun PreviewHost(state: SamplerUiState) {
    PromptLabTheme {
        SamplerScreen(state = state, onEvent = {}, onBack = {})
    }
}

@Preview(name = "A Default", widthDp = 412, heightDp = 1100)
@Composable
private fun SamplerDefaultPreview() = PreviewHost(previewState())

@Preview(name = "B After 20 picks", widthDp = 412, heightDp = 1100)
@Composable
private fun SamplerPicksPreview() = PreviewHost(previewState(SamplerEvent.PickClicked))

@Preview(name = "C Low temperature", widthDp = 412, heightDp = 1100)
@Composable
private fun SamplerLowTempPreview() = PreviewHost(
    previewState(SamplerEvent.TemperatureChanged(0.2), SamplerEvent.PickClicked),
)

@Preview(name = "D High temperature", widthDp = 412, heightDp = 1100)
@Composable
private fun SamplerHighTempPreview() = PreviewHost(
    previewState(
        SamplerEvent.TemperatureChanged(2.0),
        SamplerEvent.TopKChanged(6),
        SamplerEvent.TopPChanged(1.0),
        SamplerEvent.PickClicked,
    ),
)