package com.example.promptlab.interview.domain

data class Scorecard(
    val score: Int,
    val strongest: String,
    val weakest: String,
    val studyNext: String,
)

/** One final request: which memory it used, the raw reply, and the parsed card if the format was right. */
data class FinalResult(
    val memory: Memory,
    val text: String,
    val scorecard: Scorecard?,
    val usage: Usage,
)

/** Reads loosely (bold labels, fences, bullets). Judges strictly: any missing line returns null. */
object ScorecardParser {

    private val scoreRegex = Regex("""score\s*:\s*(\d{1,2})\s*/\s*10""", RegexOption.IGNORE_CASE)

    fun parse(text: String): Scorecard? {
        val lines = text.lines().map { line ->
            line.replace("*", "").replace("`", "").trim().trimStart('-', '•').trim()
        }
        val score = lines
            .firstNotNullOfOrNull { scoreRegex.find(it)?.groupValues?.get(1)?.toIntOrNull() }
            ?.takeIf { it in 0..10 }
            ?: return null
        return Scorecard(
            score = score,
            strongest = lines.valueAfter("Strongest:") ?: return null,
            weakest = lines.valueAfter("Weakest:") ?: return null,
            studyNext = lines.valueAfter("Study next:") ?: return null,
        )
    }

    private fun List<String>.valueAfter(label: String): String? =
        firstOrNull { it.startsWith(label, ignoreCase = true) }
            ?.drop(label.length)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
}
