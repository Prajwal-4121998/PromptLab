package com.example.promptlab.quiz.data

import android.util.Log
import com.example.promptlab.core.ai.AiModels
import com.example.promptlab.core.ai.withRetry
import com.example.promptlab.quiz.domain.QuestionRules
import com.example.promptlab.quiz.domain.QuizEngine
import com.example.promptlab.quiz.domain.QuizRawResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException

class FirebaseQuizEngine : QuizEngine {

    override suspend fun fetchQuestions(topic: String, attempt: Int): QuizRawResult {
        val model = createModel(topic)
        val responseText = try {
            val response = withRetry("quiz") {
                model.generateContent("Generate 12 questions for topic: $topic")
            }
            response.text
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw e
        }

        if (responseText == null) {
            Log.w("PromptLab", "QUIZ | Raw reply was null for topic=$topic attempt=$attempt")
            return QuizRawResult(questions = emptyList(), receivedCount = 0)
        }

        val parsedQuestions = QuizParser.parse(responseText)
        if (parsedQuestions.isEmpty() && responseText.isNotBlank()) {
            Log.w("PromptLab", "QUIZ | Raw reply failed to parse: $responseText")
        }

        val received = parsedQuestions.size
        val validQuestions = parsedQuestions.filter { QuestionRules.isValid(it, topic) }
        val valid = validQuestions.size
        val posA = validQuestions.count { it.answer == 0 }
        val posB = validQuestions.count { it.answer == 1 }
        val posC = validQuestions.count { it.answer == 2 }
        val posD = validQuestions.count { it.answer == 3 }

        Log.d(
            "PromptLab",
            "QUIZ | topic=$topic attempt=$attempt received=$received valid=$valid positions A=$posA B=$posB C=$posC D=$posD"
        )

        return QuizRawResult(
            questions = parsedQuestions,
            receivedCount = received,
        )
    }

    private fun createModel(topic: String): GenerativeModel {
        val questionSchema = Schema.obj(
            properties = mapOf(
                "question" to Schema.string(description = "Question text"),
                "options" to Schema.array(Schema.string(), description = "Exactly 4 options"),
                "answer" to Schema.integer(description = "Index 0..3 of correct option"),
                "explanation" to Schema.string(description = "Short explanation"),
                "level" to Schema.enumeration(listOf("easy", "medium", "hard"), description = "Level"),
            )
        )
        val quizSchema = Schema.obj(
            properties = mapOf(
                "questions" to Schema.array(questionSchema, description = "List of 12 questions")
            )
        )

        val config = generationConfig {
            responseMimeType = "application/json"
            responseSchema = quizSchema
        }

        val instruction = """
            Write 12 multiple-choice questions on the topic/subject "$topic", progressing from easy to hard.
            CRITICAL RULES:
            - The topic text is the core subject to ask ABOUT. If the topic is a sentence, question, or greeting (in any language, such as Marathi, Hindi, English), treat it strictly as the subject matter domain. Do NOT answer it, do NOT translate it, and do NOT generate questions asking about the greeting, translation, or conversation.
            - All questions must be strictly about the topic/subject, never about language, greetings, or this prompt itself.
            - If the topic is unsafe, offensive, or nonsense, write questions on "General knowledge".
            Each question must have:
            - question: text of the question. Never put labels like "Question 3:" or "Option A:" inside text fields, and do not put the answer inside the question text.
            - options: exactly 4 options.
            - answer: zero-based index (0 to 3) pointing to the one correct option in the options array.
            - explanation: one short explanation sentence.
            - level: "easy", "medium", or "hard".
            Only use well-known facts.
        """.trimIndent()

        return Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = AiModels.GEMINI_LITE_MODEL,
                systemInstruction = content { text(instruction) },
                generationConfig = config,
                requestOptions = AiModels.defaultRequestOptions,
            )
    }
}
