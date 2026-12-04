package com.example.promptlab.sampling.ui

import androidx.lifecycle.ViewModel
import com.example.promptlab.sampling.domain.pick
import com.example.promptlab.sampling.domain.probabilities
import com.example.promptlab.sampling.domain.scores
import com.example.promptlab.sampling.domain.shortlist
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SamplerViewModel(
    private val random: Random = Random.Default,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<SamplerUiState> = _uiState.asStateFlow()

    fun onEvent(event: SamplerEvent) {
        when (event) {
            is SamplerEvent.TemperatureChanged -> _uiState.update {
                it.withSettings(
                    temperature = event.value.round2()
                        .coerceIn(SamplerLimits.MIN_TEMPERATURE, SamplerLimits.MAX_TEMPERATURE),
                )
            }

            is SamplerEvent.TopKChanged -> _uiState.update {
                it.withSettings(
                    topK = event.value.coerceIn(SamplerLimits.MIN_TOP_K, SamplerLimits.MAX_TOP_K),
                )
            }

            is SamplerEvent.TopPChanged -> _uiState.update {
                it.withSettings(
                    topP = event.value.round2()
                        .coerceIn(SamplerLimits.MIN_TOP_P, SamplerLimits.MAX_TOP_P),
                )
            }

            SamplerEvent.PickClicked -> _uiState.update { it.withPicks(random) }

            SamplerEvent.ClearClicked -> _uiState.update {
                it.copy(pickCounts = emptyList(), totalPicks = 0)
            }

            SamplerEvent.ResetClicked -> _uiState.value = initialState()
        }
    }
}

// ---------- helpers (private to this file) ----------

private fun initialState(): SamplerUiState = SamplerUiState().withSettings()

/** Round to 2 decimals. Slider floats like 0.30000001 become 0.3. */
private fun Double.round2(): Double = (this * 100).roundToInt() / 100.0

/**
 * New settings -> new bars.
 * Old pick results are cleared, because they no longer match the settings.
 */
private fun SamplerUiState.withSettings(
    temperature: Double = this.temperature,
    topK: Int = this.topK,
    topP: Double = this.topP,
): SamplerUiState {
    val all = probabilities(scores, temperature)
    val kept = shortlist(all, topK, topP).toMap()

    return copy(
        temperature = temperature,
        topK = topK,
        topP = topP,
        words = all.map { (word, probability) ->
            WordChance(
                word = word,
                probability = probability,
                keptProbability = kept[word] ?: 0.0,
                isKept = word in kept,
            )
        },
        pickCounts = emptyList(),
        totalPicks = 0,
    )
}

/** Draw words from the kept list, exactly what the bars show. */
private fun SamplerUiState.withPicks(random: Random): SamplerUiState {
    val keptWords = words
        .filter { it.isKept }
        .map { it.word to it.keptProbability }

    val counts = HashMap<String, Int>()
    repeat(SamplerLimits.PICKS_PER_RUN) {
        val word = pick(keptWords, random)
        counts[word] = (counts[word] ?: 0) + 1
    }

    // keptWords is already high-to-low, and the sort is stable,
    // so ties stay in probability order.
    val ordered = keptWords
        .mapNotNull { (word, _) -> counts[word]?.let { PickCount(word, it) } }
        .sortedByDescending { it.count }

    return copy(pickCounts = ordered, totalPicks = SamplerLimits.PICKS_PER_RUN)
}