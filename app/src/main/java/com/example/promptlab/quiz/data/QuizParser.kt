package com.example.promptlab.quiz.data

import com.example.promptlab.quiz.domain.Question
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

@Serializable
private data class RawQuestionDto(
    val question: String? = null,
    val options: List<String>? = null,
    val answer: Int? = null,
    val explanation: String? = null,
    val level: String? = null,
) {
    fun toDomain(): Question? {
        val q = question ?: return null
        val opts = options ?: return null
        val ans = answer ?: return null
        val exp = explanation ?: return null
        val lvl = level ?: return null
        return Question(
            question = q,
            options = opts,
            answer = ans,
            explanation = exp,
            level = lvl,
        )
    }
}

object QuizParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    fun parse(text: String): List<Question> {
        if (text.isBlank()) return emptyList()
        val parsedQuestions = mutableListOf<Question>()
        try {
            val rootElement = json.parseToJsonElement(text)
            val questionsArray = rootElement.jsonObject["questions"]?.jsonArray ?: return emptyList()
            for (element in questionsArray) {
                try {
                    val dto = json.decodeFromJsonElement<RawQuestionDto>(element)
                    val question = dto.toDomain()
                    if (question != null) {
                        parsedQuestions.add(question)
                    }
                } catch (_: Exception) {
                    // Skip broken question element
                }
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return parsedQuestions
    }
}
