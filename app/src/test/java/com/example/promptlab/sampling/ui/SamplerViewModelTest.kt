package com.example.promptlab.sampling.ui

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SamplerViewModelTest {

    private fun viewModel(seed: Int = 1) = SamplerViewModel(Random(seed))

    @Test
    fun initialState_hasDefaults_andFourKeptWords() {
        val state = viewModel().uiState.value

        assertEquals(1.0, state.temperature, 0.0)
        assertEquals(4, state.topK)
        assertEquals(0.9, state.topP, 0.0)
        assertEquals(6, state.words.size)
        assertEquals(
            listOf("flexible", "open", "fun", "everywhere"),
            state.words.filter { it.isKept }.map { it.word },
        )
        assertEquals(4, state.keptCount)
        assertFalse(state.hasPicks)
    }

    @Test
    fun keptProbabilities_addUpToOne_andCutWordsAreZero() {
        val state = viewModel().uiState.value

        assertEquals(1.0, state.words.sumOf { it.keptProbability }, 1e-9)
        assertTrue(state.words.filter { !it.isKept }.all { it.keptProbability == 0.0 })
    }

    @Test
    fun temperatureChange_updatesTheBars() {
        val vm = viewModel()

        vm.onEvent(SamplerEvent.TemperatureChanged(0.2))
        val low = vm.uiState.value.words.first().probability

        vm.onEvent(SamplerEvent.TemperatureChanged(2.0))
        val high = vm.uiState.value.words.first().probability

        assertTrue("low=$low high=$high", low > high)
    }

    @Test
    fun topK1_keepsOnlyFlexible() {
        val vm = viewModel()

        vm.onEvent(SamplerEvent.TopKChanged(1))

        val kept = vm.uiState.value.words.filter { it.isKept }
        assertEquals(listOf("flexible"), kept.map { it.word })
        assertEquals(1.0, kept.first().keptProbability, 1e-9)
    }

    @Test
    fun sliderValues_areRoundedAndClamped() {
        val vm = viewModel()

        vm.onEvent(SamplerEvent.TemperatureChanged(0.30000001))
        assertEquals(0.3, vm.uiState.value.temperature, 0.0)

        vm.onEvent(SamplerEvent.TemperatureChanged(5.0))
        assertEquals(2.0, vm.uiState.value.temperature, 0.0)

        vm.onEvent(SamplerEvent.TopKChanged(0))
        assertEquals(1, vm.uiState.value.topK)

        vm.onEvent(SamplerEvent.TopPChanged(0.0))
        assertEquals(0.1, vm.uiState.value.topP, 0.0)

        vm.onEvent(SamplerEvent.TopPChanged(1.5))
        assertEquals(1.0, vm.uiState.value.topP, 0.0)
    }

    @Test
    fun pick_gives20Picks_fromKeptWordsOnly() {
        val vm = viewModel()

        vm.onEvent(SamplerEvent.PickClicked)

        val state = vm.uiState.value
        val keptWords = state.words.filter { it.isKept }.map { it.word }.toSet()
        assertEquals(20, state.totalPicks)
        assertEquals(20, state.pickCounts.sumOf { it.count })
        assertTrue(state.pickCounts.all { it.word in keptWords })
        assertEquals(state.pickCounts.size, state.differentWords)
    }

    @Test
    fun pick_withTopK1_giveFlexible20Times() {
        val vm = viewModel()

        vm.onEvent(SamplerEvent.TopKChanged(1))
        vm.onEvent(SamplerEvent.PickClicked)

        assertEquals(listOf(PickCount("flexible", 20)), vm.uiState.value.pickCounts)
    }

    @Test
    fun pickCounts_areSortedHighToLow() {
        val vm = viewModel()
        vm.onEvent(SamplerEvent.TopKChanged(6))
        vm.onEvent(SamplerEvent.TopPChanged(1.0))

        vm.onEvent(SamplerEvent.PickClicked)

        val counts = vm.uiState.value.pickCounts.map { it.count }
        assertEquals(counts.sortedDescending(), counts)
    }

    @Test
    fun sameSeed_givesSamePicks() {
        val first = viewModel(seed = 5).apply { onEvent(SamplerEvent.PickClicked) }
        val second = viewModel(seed = 5).apply { onEvent(SamplerEvent.PickClicked) }

        assertEquals(first.uiState.value.pickCounts, second.uiState.value.pickCounts)
    }

    @Test
    fun movingASlider_clearsOldPickResults() {
        val vm = viewModel()
        vm.onEvent(SamplerEvent.PickClicked)
        assertTrue(vm.uiState.value.hasPicks)

        vm.onEvent(SamplerEvent.TemperatureChanged(1.5))

        assertFalse(vm.uiState.value.hasPicks)
        assertTrue(vm.uiState.value.pickCounts.isEmpty())
    }

    @Test
    fun clear_removesPicks_butKeepsSettings() {
        val vm = viewModel()
        vm.onEvent(SamplerEvent.TemperatureChanged(1.5))
        vm.onEvent(SamplerEvent.PickClicked)

        vm.onEvent(SamplerEvent.ClearClicked)

        assertFalse(vm.uiState.value.hasPicks)
        assertEquals(1.5, vm.uiState.value.temperature, 0.0)
    }

    @Test
    fun reset_restoresDefaults() {
        val vm = viewModel()
        vm.onEvent(SamplerEvent.TemperatureChanged(0.2))
        vm.onEvent(SamplerEvent.TopKChanged(1))
        vm.onEvent(SamplerEvent.TopPChanged(0.5))
        vm.onEvent(SamplerEvent.PickClicked)

        vm.onEvent(SamplerEvent.ResetClicked)

        val state = vm.uiState.value
        assertEquals(1.0, state.temperature, 0.0)
        assertEquals(4, state.topK)
        assertEquals(0.9, state.topP, 0.0)
        assertFalse(state.hasPicks)
    }
}