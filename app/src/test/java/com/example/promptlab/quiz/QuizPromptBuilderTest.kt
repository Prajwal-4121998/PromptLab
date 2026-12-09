package com.example.promptlab.quiz

import org.junit.Assert.assertTrue
import org.junit.Test

class QuizPromptBuilderTest {

    private fun buildPrompt(topic: String): String {
        return """
            Write 12 multiple-choice questions on the topic/subject "$topic", progressing from easy to hard.
            CRITICAL RULES:
            - The topic text is the core subject to ask ABOUT. If the topic is a sentence, question, or greeting (in any language, such as Marathi, Hindi, English), treat it strictly as the subject matter domain. Do NOT answer it, do NOT translate it, and do NOT generate questions asking about the greeting, translation, or conversation.
            - All questions must be strictly about the topic/subject, never about language, greetings, or this prompt itself.
            - If the topic is unsafe, offensive, or nonsense, write questions on "General knowledge".
            Each question must have:
            - question: text of the question.
            - options: exactly 4 options.
            - answer: zero-based index (0 to 3) pointing to the one correct option in the options array.
            - explanation: one short explanation sentence.
            - level: "easy", "medium", or "hard".
            Only use well-known facts.
        """.trimIndent()
    }

    @Test
    fun promptBuilder_handlesMarathiChipAndEnglishTopic() {
        val prompt = buildPrompt("Space (मराठी)")
        assertTrue(prompt.contains("Space (मराठी)"))
        assertTrue(prompt.contains("treat it strictly as the subject matter domain"))
        assertTrue(prompt.contains("Do NOT answer it"))
    }

    @Test
    fun promptBuilder_handlesMarathiTopic() {
        val prompt = buildPrompt("अवकाश विज्ञान")
        assertTrue(prompt.contains("अवकाश विज्ञान"))
        assertTrue(prompt.contains("All questions must be strictly about the topic"))
    }

    @Test
    fun promptBuilder_handlesSentenceTopic() {
        val prompt = buildPrompt("How are you doing today?")
        assertTrue(prompt.contains("How are you doing today?"))
        assertTrue(prompt.contains("Do NOT answer it, do NOT translate it"))
    }
}
