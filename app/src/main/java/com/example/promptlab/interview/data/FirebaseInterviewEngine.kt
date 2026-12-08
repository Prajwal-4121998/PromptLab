package com.example.promptlab.interview.data

import com.example.promptlab.core.ai.AiModels
import com.example.promptlab.core.ai.toAiError
import com.example.promptlab.core.ai.withRetry
import com.example.promptlab.interview.domain.InterviewEngine
import com.example.promptlab.interview.domain.InterviewError
import com.example.promptlab.interview.domain.InterviewException
import com.example.promptlab.interview.domain.Reply
import com.example.promptlab.interview.domain.Turn
import com.example.promptlab.interview.domain.Usage
import com.example.promptlab.interview.domain.interviewerPrompt
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import java.io.IOException
import kotlinx.coroutines.CancellationException

class FirebaseInterviewEngine(topic: String, level: String) : InterviewEngine {

    private val model: GenerativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content { text(interviewerPrompt(topic, level)) },
            requestOptions = AiModels.defaultRequestOptions,
        )

    override suspend fun send(history: List<Turn>, message: String): Reply {
        val response: GenerateContentResponse = try {
            withRetry("interview") {
                model.startChat(history.toContents()).sendMessage(message)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: InterviewException) {
            throw e
        } catch (e: Exception) {
            val aiError = e.toAiError()
            val interviewError = when (aiError.kind) {
                com.example.promptlab.core.ai.AiErrorKind.NoInternet,
                com.example.promptlab.core.ai.AiErrorKind.Timeout -> InterviewError.Network
                else -> InterviewError.Unknown(e.message)
            }
            throw InterviewException(interviewError, e)
        }

        val text = response.text?.takeIf { it.isNotBlank() }
            ?: throw InterviewException(InterviewError.EmptyReply)

        return Reply(text = text, usage = response.toUsage())
    }

    private fun List<Turn>.toContents(): List<Content> = flatMap { turn ->
        listOf(
            content("user") { text(turn.user) },
            content("model") { text(turn.model) },
        )
    }

    private fun GenerateContentResponse.toUsage() = Usage(
        input = usageMetadata?.promptTokenCount ?: 0,
        output = (usageMetadata?.candidatesTokenCount ?: 0) +
            (usageMetadata?.thoughtsTokenCount ?: 0),
    )

    companion object {
        const val MODEL_NAME = "gemini-3.5-flash-lite"
    }
}
