package com.example.promptlab.roast.domain

data class RoastReview(
    val roast: String?,
    val fix: String?,
    val score: Int?,
    val raw: String,
    /** True only if the reply matches the example format exactly. */
    val followsFormat: Boolean,
) {
    /** All three parts found. The UI can show the Roast Card. */
    val isComplete: Boolean get() = roast != null && fix != null && score != null
}

object RoastParser {

    private enum class Label { ROAST, FIX, SCORE }

    // Forgiving: allows **bold**, # headings, spaces, any letter case.
    private val looseLabel = Regex(
        """^\s*[*#_>\s]*(roast|fix|score)\s*[*_]*\s*:\s*[*_]*\s*(.*)$""",
        RegexOption.IGNORE_CASE,
    )

    // Strict: exactly "Roast:", "Fix:" or "Score:" at the start of the line.
    private val strictLabel = Regex("""^(Roast|Fix|Score): ?(.*)$""")
    private val strictScore = Regex("""^\d{1,2}/10$""")
    private val number = Regex("""\d{1,2}""")

    fun parse(reply: String): RoastReview {
        val sections = linkedMapOf<Label, MutableList<String>>()
        val order = mutableListOf<Label>()
        val preamble = mutableListOf<String>()
        var current: Label? = null
        var inFence = false
        var allLabelsStrict = true

        for (line in reply.lines()) {
            val isFence = line.trim().startsWith("```")
            // Inside a code fence, nothing is a label.
            val match = if (inFence || isFence) null else looseLabel.matchEntire(line)
            val label = match?.let { labelOf(it.groupValues[1]) }

            if (match != null && label != null && label !in sections) {
                sections[label] = mutableListOf(match.groupValues[2])
                order += label
                if (strictLabel.matchEntire(line) == null) allLabelsStrict = false
                current = label
            } else {
                if (isFence) inFence = !inFence
                val target = current
                if (target == null) preamble += line else sections.getValue(target).add(line)
            }
        }

        val roast = sections[Label.ROAST]?.joinToString("\n")?.trim()?.ifEmpty { null }
        val fix = sections[Label.FIX]
            ?.filterNot { it.trim().startsWith("```") }
            ?.joinToString("\n")
            ?.trimStart('\n')
            ?.trimEnd()
            ?.ifEmpty { null }
        val scoreText = sections[Label.SCORE]?.joinToString("\n")?.trim()?.ifEmpty { null }
        val score = scoreText
            ?.let { number.find(it)?.value?.toInt() }
            ?.takeIf { it in 0..10 }

        val followsFormat = allLabelsStrict &&
                order == listOf(Label.ROAST, Label.FIX, Label.SCORE) &&
                preamble.all { it.isBlank() } &&
                roast != null &&
                fix != null &&
                scoreText != null &&
                strictScore.matches(scoreText) &&
                score != null

        return RoastReview(roast, fix, score, reply, followsFormat)
    }

    private fun labelOf(word: String): Label? = when (word.lowercase()) {
        "roast" -> Label.ROAST
        "fix" -> Label.FIX
        "score" -> Label.SCORE
        else -> null
    }
}