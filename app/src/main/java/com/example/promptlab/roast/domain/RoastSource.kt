package com.example.promptlab.roast.domain

import kotlinx.coroutines.flow.Flow

fun interface RoastSource {
    /** Streams the reply as small text chunks, in order. */
    fun stream(style: Style, code: String): Flow<String>
}