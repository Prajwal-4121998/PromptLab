package com.example.promptlab.roast.data

import com.example.promptlab.core.ai.AiModels
import com.example.promptlab.core.ai.generateContentStreamWithRetry
import com.example.promptlab.roast.domain.RoastPrompts
import com.example.promptlab.roast.domain.RoastSource
import com.example.promptlab.roast.domain.Style
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull

class FirebaseRoastSource : RoastSource {

    // One model per style. Created once, reused for every run.
    private val models: Map<Style, GenerativeModel> =
        Style.entries.associateWith { modelFor(it) }

    override fun stream(style: Style, code: String): Flow<String> =
        models.getValue(style)
            .generateContentStreamWithRetry(RoastPrompts.userMessage(code), "roast")
            .mapNotNull { it.text }

    private fun modelFor(style: Style): GenerativeModel {
        // PLAIN has no instruction, so systemInstruction stays null.
        val instruction = RoastPrompts.instructionFor(style)
        return Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = MODEL_NAME,
                systemInstruction = instruction?.let { content { text(it) } },
                requestOptions = AiModels.defaultRequestOptions,
            )
    }

    companion object {
        // Later this moves to Remote Config.
        const val MODEL_NAME = "gemini-3.5-flash-lite"
    }
}
