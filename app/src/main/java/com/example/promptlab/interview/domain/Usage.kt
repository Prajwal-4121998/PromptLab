package com.example.promptlab.interview.domain

data class Usage(val input: Int = 0, val output: Int = 0) {

    val usd: Double
        get() = (input * INPUT_USD_PER_MILLION + output * OUTPUT_USD_PER_MILLION) / 1_000_000

    operator fun plus(other: Usage) = Usage(input + other.input, output + other.output)

    companion object {
        // gemini-3.5-flash-lite, paid tier, Dec 2026. Taken from the Day 5 guide.
        // Not verified. Check the Gemini pricing page before relying on it.
        const val INPUT_USD_PER_MILLION = 0.30
        const val OUTPUT_USD_PER_MILLION = 2.50
    }
}
