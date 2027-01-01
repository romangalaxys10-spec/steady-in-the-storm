package com.steadyinthestorm.app.ai

import java.util.Locale

enum class ProviderType(val label: String, val hint: String) {
    OPENAI(
        "OpenAI-compatible",
        "Works with OpenAI, OpenRouter, Groq, Together, DeepSeek, Mistral, xAI, LM Studio and most API providers."
    ),
    ANTHROPIC(
        "Anthropic",
        "Claude models through the Anthropic Messages API."
    ),
    GEMINI(
        "Google Gemini",
        "Gemini models through the Google AI Studio API."
    ),
    OLLAMA(
        "Ollama (local server)",
        "An Ollama server on your phone or on a computer in your local network."
    ),
    LOCAL(
        "On-device model",
        "Runs a downloaded model fully on this phone. No network call is made."
    )
}

data class AiProvider(
    val id: String,
    val name: String,
    val type: ProviderType,
    val baseUrl: String = "",
    val apiKey: String = "",
    val models: List<String> = emptyList(),
    val selectedModel: String = "",
    val createdAt: Long = 0L
)

data class ProviderPreset(
    val name: String,
    val type: ProviderType,
    val baseUrl: String,
    val note: String
)

val providerPresets = listOf(
    ProviderPreset("OpenAI", ProviderType.OPENAI, "https://api.openai.com/v1", "Platform key from platform.openai.com"),
    ProviderPreset("OpenRouter", ProviderType.OPENAI, "https://openrouter.ai/api/v1", "One key for many models"),
    ProviderPreset("Groq", ProviderType.OPENAI, "https://api.groq.com/openai/v1", "Very fast open models"),
    ProviderPreset("Together AI", ProviderType.OPENAI, "https://api.together.xyz/v1", "Open models hosted by Together"),
    ProviderPreset("DeepSeek", ProviderType.OPENAI, "https://api.deepseek.com/v1", "DeepSeek chat models"),
    ProviderPreset("Mistral AI", ProviderType.OPENAI, "https://api.mistral.ai/v1", "Mistral platform key"),
    ProviderPreset("xAI (Grok)", ProviderType.OPENAI, "https://api.x.ai/v1", "xAI API key"),
    ProviderPreset("Fireworks AI", ProviderType.OPENAI, "https://api.fireworks.ai/inference/v1", "Fireworks model hosting"),
    ProviderPreset("Cerebras", ProviderType.OPENAI, "https://api.cerebras.ai/v1", "Fast inference cloud"),
    ProviderPreset("Anthropic", ProviderType.ANTHROPIC, "https://api.anthropic.com/v1", "Claude API key"),
    ProviderPreset("Google Gemini", ProviderType.GEMINI, "https://generativelanguage.googleapis.com/v1beta", "Google AI Studio key"),
    ProviderPreset("Ollama (this network)", ProviderType.OLLAMA, "http://localhost:11434", "Replace localhost with your server's IP"),
    ProviderPreset("LM Studio (this network)", ProviderType.OPENAI, "http://localhost:1234/v1", "Enable the local server in LM Studio")
)

data class LocalModelSpec(
    val id: String,
    val name: String,
    val description: String,
    val url: String,
    val fileName: String,
    val sizeBytes: Long,
    val minRamGb: Int,
    val speed: String,
    val maxTokens: Int = 1024,
    val promptFormat: String = "chatml",
    val isCustom: Boolean = false
)

data class AiMessage(
    val role: String,
    val content: String
)

data class ChatMessage(
    val id: Long,
    val conversationId: Long,
    val role: String,
    val content: String,
    val createdAt: Long,
    val therapistId: String = "",
    val therapistName: String = ""
)

data class Conversation(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val mode: String = "single",
    val therapistIds: String = ""
)

data class MemoryEntry(
    val id: Long,
    val category: String,
    val content: String,
    val source: String,
    val createdAt: Long,
    val updatedAt: Long,
    val pinned: Boolean
)

data class AiInsight(
    val id: Long,
    val kind: String,
    val title: String,
    val situation: String,
    val content: String,
    val createdAt: Long
)

class AiException(message: String) : Exception(message)

fun guessModel(type: ProviderType, models: List<String>): String {
    if (models.isEmpty()) return ""
    val preferred = when (type) {
        ProviderType.OPENAI -> listOf(
            "gpt-4o-mini", "gpt-4.1-mini", "gpt-5-mini", "gpt-5.1-mini", "gpt-4o", "gpt-4.1", "gpt-5"
        )
        ProviderType.ANTHROPIC -> listOf(
            "claude-3-5-haiku", "claude-haiku-4-5", "claude-3-5-sonnet", "claude-sonnet-4", "claude-3-7-sonnet"
        )
        ProviderType.GEMINI -> listOf(
            "gemini-2.0-flash", "gemini-2.5-flash", "gemini-2.5-flash-lite", "gemini-2.0-flash-lite", "gemini-1.5-flash"
        )
        ProviderType.OLLAMA -> listOf("qwen2.5", "llama3.1", "llama3", "mistral", "gemma")
        ProviderType.LOCAL -> emptyList()
    }
    val sorted = models.sorted()
    for (want in preferred) {
        sorted.firstOrNull { it.lowercase(Locale.US).contains(want) }?.let { return it }
    }
    sorted.firstOrNull { id ->
        val lower = id.lowercase(Locale.US)
        !lower.contains("embed") && !lower.contains("audio") && !lower.contains("tts") &&
            !lower.contains("image") && !lower.contains("vision-only")
    }?.let { return it }
    return sorted.first()
}

fun isReasoningModel(modelId: String): Boolean {
    val base = modelId.substringAfterLast('/').lowercase(Locale.US)
    return base.startsWith("o1") || base.startsWith("o3") || base.startsWith("o4") || base.startsWith("gpt-5")
}

val memoryCategories = listOf(
    "About me",
    "Partner patterns",
    "Triggers",
    "What helps",
    "Boundaries & values",
    "Important events"
)

fun normalizeCategory(raw: String): String {
    val value = raw.trim().lowercase(Locale.US)
    return memoryCategories.firstOrNull { it.lowercase(Locale.US) == value }
        ?: when {
            value.contains("bound") || value.contains("value") -> "Boundaries & values"
            value.contains("trigger") -> "Triggers"
            value.contains("partner") || value.contains("pattern") -> "Partner patterns"
            value.contains("help") || value.contains("cope") || value.contains("calm") -> "What helps"
            value.contains("event") || value.contains("incident") -> "Important events"
            else -> "About me"
        }
}

fun normalizeMemoryText(text: String): String {
    return text.lowercase(Locale.US)
        .replace(Regex("[^a-z0-9а-яё\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}

fun isDuplicateMemory(existing: List<MemoryEntry>, candidate: String): Boolean {
    val norm = normalizeMemoryText(candidate)
    if (norm.length < 6) return true
    return existing.any { entry ->
        val old = normalizeMemoryText(entry.content)
        old == norm || (norm.length > 14 && old.contains(norm)) || (old.length > 14 && norm.contains(old))
    }
}

fun parseMemoryCandidate(raw: String): Pair<String, String>? {
    val lines = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.isEmpty()) return null
    if (lines.any { it.equals("NONE", ignoreCase = true) || it.startsWith("NONE ", ignoreCase = true) }) return null
    for (line in lines) {
        val cleaned = line.removePrefix("-").removePrefix("*").trim()
            .removePrefix("CATEGORY:").trim()
        val match = Regex("^([A-Za-z &]+):\\s*(.+)$").find(cleaned) ?: continue
        val category = normalizeCategory(match.groupValues[1])
        val content = match.groupValues[2].trim().trim('"')
        if (content.equals("none", ignoreCase = true) || content.length < 8) continue
        return category to content.take(280)
    }
    return null
}

fun extractSection(markdown: String, headingContains: String): String? {
    val lines = markdown.lines()
    var collecting = false
    val collected = mutableListOf<String>()
    for (line in lines) {
        val trimmed = line.trim()
        val isHeading = trimmed.startsWith("#")
        if (isHeading) {
            if (collecting) break
            if (trimmed.trimStart('#').trim().contains(headingContains, ignoreCase = true)) {
                collecting = true
            }
            continue
        }
        if (collecting) collected.add(line)
    }
    return collected.joinToString("\n").trim().ifBlank { null }
}
