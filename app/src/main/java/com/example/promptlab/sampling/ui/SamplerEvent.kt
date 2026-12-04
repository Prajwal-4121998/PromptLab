package com.example.promptlab.sampling.ui

sealed interface SamplerEvent {
    data class TemperatureChanged(val value: Double) : SamplerEvent
    data class TopKChanged(val value: Int) : SamplerEvent
    data class TopPChanged(val value: Double) : SamplerEvent
    data object PickClicked : SamplerEvent
    data object ClearClicked : SamplerEvent
    data object ResetClicked : SamplerEvent
}