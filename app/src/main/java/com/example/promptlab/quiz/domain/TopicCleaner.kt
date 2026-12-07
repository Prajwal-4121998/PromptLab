package com.example.promptlab.quiz.domain

object TopicCleaner {

    fun clean(raw: String): String {
        return raw.replace(Regex("""[\x00-\x1F\x7F]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .take(40)
    }

    fun isUsable(raw: String): Boolean {
        return clean(raw).isNotBlank()
    }
}
