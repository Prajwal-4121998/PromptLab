package com.example.promptlab.roast.ui

import com.example.promptlab.roast.domain.Style

sealed interface RoastEvent {
    data class CodeChanged(val code: String) : RoastEvent
    data class StyleSelected(val style: Style) : RoastEvent
    data object RoastClicked : RoastEvent
    data object StopClicked : RoastEvent
    data object RoastAgainClicked : RoastEvent
}