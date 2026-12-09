package com.example.promptlab.quiz.domain

object QuestionRules {

    private val VALID_LEVELS = setOf("easy", "medium", "hard")
    private val SMALL_TALK_PHRASES = listOf(
        "how are you", "how are you doing", "hello there", "good morning",
        "नमस्ते", "कसे आहात", "नमस्कार", "कसा आहेस", "काय चाललंय"
    )

    fun isValid(question: Question, topic: String = ""): Boolean {
        if (question.question.isBlank()) return false
        if (question.explanation.isBlank()) return false
        if (question.answer !in 0..3) return false
        if (question.level.trim().lowercase() !in VALID_LEVELS) return false
        if (question.options.size != 4) return false
        if (question.options.any { it.isBlank() }) return false
        val normalizedOptions = question.options.map { it.trim().lowercase() }
        if (normalizedOptions.distinct().size != 4) return false

        val combinedText = (question.question + " " + question.explanation + " " + question.options.joinToString(" ")).lowercase()

        // Check for small talk / greetings
        if (SMALL_TALK_PHRASES.any { combinedText.contains(it) }) {
            return false
        }

        // Check topic linkage if topic is specified and question is long enough
        if (topic.isNotBlank() && !topic.equals("General knowledge", ignoreCase = true)) {
            val topicWords = topic.lowercase().split(Regex("\\s+")).filter { it.length > 2 }
            if (topicWords.isNotEmpty() && question.question.length > 15) {
                val hasLink = topicWords.any { word -> combinedText.contains(word) }
                if (!hasLink && SMALL_TALK_PHRASES.any { combinedText.contains(it) }) {
                    return false
                }
            }
        }

        return true
    }
}
