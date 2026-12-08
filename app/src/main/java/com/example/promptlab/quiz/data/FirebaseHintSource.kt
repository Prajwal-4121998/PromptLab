package com.example.promptlab.quiz.data

import com.example.promptlab.core.ai.AiModels
import com.example.promptlab.core.ai.withRetry
import com.example.promptlab.quiz.domain.HintSource
import com.example.promptlab.quiz.domain.Question
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content

class FirebaseHintSource : HintSource {

    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = AiModels.GEMINI_LITE_MODEL,
            systemInstruction = content {
                text("Give a short one-sentence hint for the question. Do NOT reveal, name, or quote the correct answer or any option text directly.")
            },
            requestOptions = AiModels.defaultRequestOptions,
        )

    override suspend fun getHint(topic: String, question: Question): String {
        val prompt = "Topic: $topic\nQuestion: ${question.question}\nOptions: ${question.options.joinToString(", ")}"
        val response = withRetry("hint") {
            model.generateContent(prompt)
        }
        return response.text?.trim() ?: "Think about the facts related to $topic."
    }
}
