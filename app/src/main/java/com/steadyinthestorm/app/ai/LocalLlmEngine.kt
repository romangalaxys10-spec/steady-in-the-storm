package com.steadyinthestorm.app.ai

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Runs MediaPipe-compatible .task models on the phone CPU.
 * The loaded engine is kept in memory between calls so follow-up questions load faster.
 */
object LocalLlmEngine {
    private val lock = Any()
    private var engine: LlmInference? = null
    private var loadedPath: String? = null
    private var loadedMaxTokens: Int = -1

    suspend fun generate(
        context: Context,
        spec: LocalModelSpec,
        systemPrompt: String,
        messages: List<AiMessage>
    ): String = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val modelFile = LocalModels.file(appContext, spec)
        if (!LocalModels.isInstalled(appContext, spec)) {
            throw AiException("This local model is not downloaded. Open AI & Models to download it or choose another model.")
        }

        synchronized(lock) {
            try {
                if (engine == null || loadedPath != modelFile.absolutePath || loadedMaxTokens != spec.maxTokens) {
                    closeLocked()
                    val options = LlmInference.LlmInferenceOptions.builder()
                        .setModelPath(modelFile.absolutePath)
                        .setMaxTokens(spec.maxTokens)
                        .setMaxTopK(40)
                        .setPreferredBackend(LlmInference.Backend.CPU)
                        .build()
                    engine = LlmInference.createFromOptions(appContext, options)
                    loadedPath = modelFile.absolutePath
                    loadedMaxTokens = spec.maxTokens
                }

                val prompt = buildPrompt(spec.promptFormat, systemPrompt, messages, LOCAL_PROMPT_CHAR_BUDGET)
                val raw = engine?.generateResponse(prompt)
                    ?: throw AiException("The local model is not loaded. Try again.")
                val cleaned = cleanOutput(raw)
                if (cleaned.isBlank()) {
                    throw AiException("The local model returned an empty response. Try a shorter message or a smaller model.")
                }
                cleaned
            } catch (e: AiException) {
                throw e
            } catch (e: OutOfMemoryError) {
                closeLocked()
                throw AiException("The phone ran out of memory loading this local model. Try a smaller model or close other apps.")
            } catch (e: Throwable) {
                closeLocked()
                throw AiException(
                    "Could not run the local model: ${e.message ?: "unknown error"}. " +
                        "Try a smaller model or close other apps."
                )
            }
        }
    }

    fun unload(modelPath: String? = null) {
        synchronized(lock) {
            if (modelPath == null || loadedPath == modelPath) closeLocked()
        }
    }

    private fun closeLocked() {
        runCatching { engine?.close() }
        engine = null
        loadedPath = null
        loadedMaxTokens = -1
    }

    private fun cleanOutput(raw: String): String {
        var text = raw
        listOf("<|im_end|>", "<|endoftext|>", "</s>", "<|eot_id|>", "<end_of_turn>", "<|file_separator|>").forEach {
            text = text.replace(it, "")
        }
        text = text.substringBefore("<|im_start|>")
        text = text.substringBefore("<|user|>")
        return text.trim()
    }

    private fun buildPrompt(format: String, systemPrompt: String, messages: List<AiMessage>, budgetChars: Int): String {
        val system = trimTo(systemPrompt.trim(), 1500)
        val kept = mutableListOf<AiMessage>()
        var remaining = (budgetChars - system.length - 160).coerceAtLeast(700)

        for (message in messages.takeLast(8).reversed()) {
            if (kept.isNotEmpty() && remaining <= 60) break
            val cap = minOf(1300, maxOf(240, remaining))
            val content = trimTo(message.content.trim(), cap)
            if (content.isBlank()) continue
            kept.add(0, AiMessage(if (message.role == "assistant") "assistant" else "user", content))
            remaining -= content.length + 25
        }
        if (kept.isEmpty()) {
            kept.add(AiMessage("user", "Help me stay steady."))
        }

        return when (format) {
            "tinyllama" -> buildString {
                append("<|system|>\n").append(system).append("</s>\n")
                kept.forEach { message ->
                    val role = if (message.role == "assistant") "assistant" else "user"
                    append("<|").append(role).append("|>\n").append(message.content).append("</s>\n")
                }
                append("<|assistant|>\n")
            }
            "gemma" -> buildString {
                var systemInjected = false
                kept.forEach { message ->
                    val role = if (message.role == "assistant") "model" else "user"
                    val content = if (!systemInjected && role == "user") {
                        systemInjected = true
                        system + "\n\n" + message.content
                    } else {
                        message.content
                    }
                    append("<start_of_turn>").append(role).append("\n")
                        .append(content).append("<end_of_turn>\n")
                }
                if (!systemInjected) {
                    append("<start_of_turn>user\n").append(system).append("<end_of_turn>\n")
                }
                append("<start_of_turn>model\n")
            }
            "plain" -> buildString {
                append("System: ").append(system).append("\n\n")
                kept.forEach { message ->
                    val label = if (message.role == "assistant") "Assistant" else "User"
                    append(label).append(": ").append(message.content).append("\n\n")
                }
                append("Assistant:")
            }
            else -> buildString {
                append("<|im_start|>system\n").append(system).append("<|im_end|>\n")
                kept.forEach { message ->
                    val role = if (message.role == "assistant") "assistant" else "user"
                    append("<|im_start|>").append(role).append("\n")
                        .append(message.content).append("<|im_end|>\n")
                }
                append("<|im_start|>assistant\n")
            }
        }
    }

    private fun trimTo(text: String, maxChars: Int): String {
        if (text.length <= maxChars) return text
        return text.take(maxChars).trimEnd() + "…"
    }

    private const val LOCAL_PROMPT_CHAR_BUDGET = 3600
}
