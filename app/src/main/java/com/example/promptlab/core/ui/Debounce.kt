package com.example.promptlab.core.ui

import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.Role

@Composable
fun rememberDebouncedClick(
    debounceTimeMs: Long = 500L,
    onClick: () -> Unit
): () -> Unit {
    var lastClickTime by remember { mutableStateOf(0L) }
    return {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime > debounceTimeMs) {
            lastClickTime = currentTime
            onClick()
        }
    }
}

fun Modifier.debouncedClickable(
    debounceTimeMs: Long = 500L,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
    role: Role? = null,
    onClick: () -> Unit
): Modifier = this.composed {
    var lastClickTime by remember { mutableStateOf(0L) }
    val actualInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    this.clickable(
        enabled = enabled,
        interactionSource = actualInteractionSource,
        indication = indication,
        role = role,
        onClick = {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastClickTime > debounceTimeMs) {
                lastClickTime = currentTime
                onClick()
            }
        }
    )
}
