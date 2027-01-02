package com.steadyinthestorm.app.ai

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class ToolboxItem(
    val id: String,
    val kind: String,
    val title: String,
    val situation: String,
    val content: String,
    val tags: String = "",
    val source: String = "Manual",
    val language: String = "en",
    val useCount: Int = 0,
    val lastUsedAt: Long = 0L,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class ToolboxDraft(
    val kind: String,
    val title: String,
    val situation: String,
    val content: String
)

object ToolboxKind {
    const val REPLY = "reply"
    const val SUGGESTION = "suggestion"
    const val PREDICTION = "prediction"

    val all = listOf(REPLY, SUGGESTION, PREDICTION)

    fun label(kind: String): String = when (kind) {
        REPLY -> "Predefined reply"
        SUGGESTION -> "Suggestion"
        PREDICTION -> "Upcoming situation"
        else -> "Tool"
    }

    fun shortLabel(kind: String): String = when (kind) {
        REPLY -> "Reply"
        SUGGESTION -> "Suggestion"
        PREDICTION -> "Prediction"
        else -> "Tool"
    }

    fun normalize(raw: String): String {
        val value = raw.trim().lowercase(Locale.US)
        return when {
            value.contains("reply") || value.contains("script") || value.contains("phrase") -> REPLY
            value.contains("predict") || value.contains("upcoming") || value.contains("future") || value.contains("scenario") -> PREDICTION
            else -> SUGGESTION
        }
    }
}

val defaultToolboxItems: List<ToolboxItem> = listOf(
    ToolboxItem(
        id = "tb-starter-tone",
        kind = ToolboxKind.REPLY,
        title = "Tone Gate line",
        situation = "A normal request arrives wrapped in insults, blame or a sharp tone.",
        content = "I will do it, but we are not talking in that tone. If you ask calmly, I am happy to help.",
        tags = "tone,boundary",
        source = "Starter",
        language = "en"
    ),
    ToolboxItem(
        id = "tb-starter-freeze",
        kind = ToolboxKind.REPLY,
        title = "24-hour freeze line",
        situation = "A late-night ultimatum, breakup threat or sudden money demand.",
        content = "I don't make decisions like this while emotions are high, and I am not discussing money right now. We will talk calmly tomorrow.",
        tags = "freeze,ultimatum,money",
        source = "Starter",
        language = "en"
    ),
    ToolboxItem(
        id = "tb-starter-jade",
        kind = ToolboxKind.SUGGESTION,
        title = "Stop the over-explaining loop",
        situation = "You feel the urge to justify, defend or explain against an invented motive.",
        content = "Say one plain correction, close your mouth, and exhale slowly through your nose for 15 seconds. The urge peaks and fades. Do not add a second explanation.",
        tags = "jade,regulation",
        source = "Starter",
        language = "en"
    ),
    ToolboxItem(
        id = "tb-starter-evening",
        kind = ToolboxKind.PREDICTION,
        title = "Evening pressure spike",
        situation = "Friction rises after 10pm, when decisions feel urgent and sleep is short.",
        content = "If a serious topic comes up after 10pm, then I will say: \"Let's pick this up at 10am tomorrow.\" I will put my phone face-down and leave the room if the pressure continues.",
        tags = "evening,if-then",
        source = "Starter",
        language = "en"
    )
)

/**
 * Parses toolbox items suggested by an AI model. Accepts a JSON array (optionally inside code fences)
 * and falls back to simple labeled blocks or pipe-delimited lines for weaker local models.
 */
fun parseToolboxDrafts(raw: String): List<ToolboxDraft> {
    val text = stripThinking(raw)
        .trim()
        .removePrefix("```json").removePrefix("```JSON").removePrefix("```")
        .removeSuffix("```")
        .trim()
    if (text.isBlank()) return emptyList()

    val jsonDrafts = parseJsonDrafts(text)
    if (jsonDrafts.isNotEmpty()) return jsonDrafts

    val labeled = parseLabeledBlocks(text)
    if (labeled.isNotEmpty()) return labeled

    val piped = parsePipeLines(text)
    if (piped.isNotEmpty()) return piped

    return emptyList()
}

private fun stripThinking(raw: String): String {
    var text = raw
    val thinkTag = Regex("(?is)<think>.*?</think>")
    text = thinkTag.replace(text, "")
    val bareThink = Regex("(?is)^\\s*<think>.*")
    text = bareThink.replace(text, "")
    return text.trim()
}

private fun parseJsonDrafts(text: String): List<ToolboxDraft> {
    val start = text.indexOf('[')
    val end = text.lastIndexOf(']')
    if (start >= 0 && end > start) {
        try {
            val array = JSONArray(text.substring(start, end + 1))
            val drafts = draftListFrom(array)
            if (drafts.isNotEmpty()) return drafts
        } catch (_: Exception) {
            // Fall through and salvage complete objects from a truncated array.
        }
    }
    return salvageJsonObjects(text)
}

private fun draftListFrom(array: JSONArray): List<ToolboxDraft> = buildList {
    for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val draft = draftFrom(obj) ?: continue
        add(draft)
    }
}

private fun draftFrom(obj: JSONObject): ToolboxDraft? {
    val title = obj.optString("title").trim()
    val content = obj.optString("content").trim()
    if (title.isBlank() || content.isBlank()) return null
    return ToolboxDraft(
        kind = ToolboxKind.normalize(obj.optString("kind")),
        title = title.take(100),
        situation = obj.optString("situation").trim().take(400),
        content = content.take(2400)
    )
}

private fun salvageJsonObjects(text: String): List<ToolboxDraft> {
    val drafts = mutableListOf<ToolboxDraft>()
    var index = 0
    while (index < text.length) {
        val open = text.indexOf('{', index)
        if (open < 0) break
        var depth = 0
        var inString = false
        var escaped = false
        var close = -1
        for (i in open until text.length) {
            val ch = text[i]
            if (inString) {
                when {
                    escaped -> escaped = false
                    ch == '\\' -> escaped = true
                    ch == '"' -> inString = false
                }
                continue
            }
            when (ch) {
                '"' -> inString = true
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) {
                        close = i
                        break
                    }
                }
            }
        }
        if (close < 0) break
        runCatching { draftFrom(JSONObject(text.substring(open, close + 1))) }
            .getOrNull()?.let { drafts.add(it) }
        index = close + 1
    }
    return drafts
}

private fun parseLabeledBlocks(text: String): List<ToolboxDraft> {
    val drafts = mutableListOf<ToolboxDraft>()
    var kind = ToolboxKind.SUGGESTION
    var title = ""
    var situation = ""
    val contentLines = mutableListOf<String>()

    fun flush() {
        if (title.isNotBlank() && contentLines.joinToString("\n").trim().isNotBlank()) {
            drafts.add(
                ToolboxDraft(
                    kind = ToolboxKind.normalize(kind),
                    title = title.take(100),
                    situation = situation.trim().take(400),
                    content = contentLines.joinToString("\n").trim().take(2400)
                )
            )
        }
        kind = ToolboxKind.SUGGESTION
        title = ""
        situation = ""
        contentLines.clear()
    }

    val fieldRegex = Regex("^\\s*(KIND|TYPE|TITLE|SITUATION|WHEN|CONTENT|TEXT)\\s*[:=]\\s*(.*)$", RegexOption.IGNORE_CASE)
    for (line in text.lines()) {
        val trimmed = line.trim()
        if (trimmed == "---" || trimmed == "===") {
            flush()
            continue
        }
        val match = fieldRegex.find(line)
        if (match != null) {
            val key = match.groupValues[1].uppercase(Locale.US)
            val value = match.groupValues[2].trim()
            when (key) {
                "KIND", "TYPE" -> {
                    if (contentLines.isNotEmpty() || title.isNotBlank() && key == "KIND") {
                        if (contentLines.isNotEmpty()) flush()
                    }
                    kind = value.ifBlank { ToolboxKind.SUGGESTION }
                }
                "TITLE" -> {
                    if (title.isNotBlank() && contentLines.isNotEmpty()) flush()
                    title = value
                }
                "SITUATION", "WHEN" -> situation = value
                "CONTENT", "TEXT" -> if (value.isNotBlank()) contentLines.add(value)
            }
        } else if (trimmed.isNotBlank() && contentLines.isNotEmpty() || (trimmed.isNotBlank() && title.isNotBlank() && situation.isNotBlank())) {
            contentLines.add(line)
        }
    }
    flush()
    return drafts
}

private fun parsePipeLines(text: String): List<ToolboxDraft> {
    val drafts = mutableListOf<ToolboxDraft>()
    for (line in text.lines()) {
        if (!line.contains("|")) continue
        val parts = line.split("|").map { it.trim() }
        if (parts.size < 4) continue
        val kind = ToolboxKind.normalize(parts[0])
        val title = parts[1]
        val situation = parts[2]
        val content = parts.drop(3).joinToString(" | ")
        if (title.isBlank() || content.isBlank()) continue
        drafts.add(
            ToolboxDraft(
                kind = kind,
                title = title.take(100),
                situation = situation.take(400),
                content = content.take(2400)
            )
        )
    }
    return drafts
}
