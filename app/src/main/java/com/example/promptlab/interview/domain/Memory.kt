package com.example.promptlab.interview.domain

/** How much of the old chat we send. null means everything. */
enum class Memory(val maxTurns: Int?) {
    FULL(null),
    LAST_3(3),
}
