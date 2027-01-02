package com.steadyinthestorm.app.ai

/**
 * Conservative post-generation cleanup for the worst AI-writing tells.
 * It never invents facts or rewrites the speaker's meaning; the real work happens
 * in the human-voice system prompt distilled from the public humanization skills.
 */
object HumanizeText {

    private val cannedLines = listOf(
        "Great question!", "I hope this helps!", "Hope this helps!",
        "Let me know if you have any other questions!", "Let me know if you'd like to dive deeper!",
        "In conclusion,", "To summarize,", "Overall,", "Ultimately,",
        "It's important to note that", "It is important to note that",
        "It's worth noting that", "It is worth noting that",
        "Additionally,", "Moreover,", "Furthermore,", "Notably,",
        "In today's fast-paced world,", "In today's world,"
    )

    fun cleanReply(raw: String): String = clean(SteadyUiParser.stripCatalog(raw))

    fun clean(raw: String): String {
        var text = raw.replace("\r\n", "\n").trim()
        text = text
            .replace('\u2018', '\'')
            .replace('\u2019', '\'')
            .replace('\u201C', '"')
            .replace('\u201D', '"')
            .replace('\u2014', ',')
            .replace('\u2013', '-')
        cannedLines.forEach { phrase ->
            val lineRegex = Regex("(?m)^\\s*" + Regex.escape(phrase) + ".*\\n?")
            text = if (phrase.endsWith(",")) {
                text.replace(phrase, "", ignoreCase = true)
            } else {
                text.replace(lineRegex, "")
            }
        }
        // Remove excessive boldface when a reply turns into a highlighted list.
        val boldCount = Regex("\\*\\*[^*]+\\*\\*").findAll(text).count()
        if (boldCount > 3) {
            text = text.replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
        }
        return text
            .replace(" ,", ",")
            .replace(Regex("[ \\t]{2,}"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }
}
