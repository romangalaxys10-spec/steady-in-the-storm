package com.steadyinthestorm.app.ai

import android.content.Context
import java.io.File

val curatedLocalModels = listOf(
    LocalModelSpec(
        id = "smollm-135m",
        name = "SmolLM 135M Instruct",
        description = "The smallest and fastest option. Good for short, simple guidance on almost any phone.",
        url = "https://huggingface.co/litert-community/SmolLM-135M-Instruct/resolve/main/SmolLM-135M-Instruct_multi-prefill-seq_q8_ekv1280.task?download=true",
        fileName = "SmolLM-135M-Instruct_multi-prefill-seq_q8_ekv1280.task",
        sizeBytes = 166_754_726L,
        minRamGb = 2,
        speed = "Fastest · light guidance",
        maxTokens = 1024,
        promptFormat = "chatml"
    ),
    LocalModelSpec(
        id = "qwen2.5-0.5b",
        name = "Qwen2.5 0.5B Instruct",
        description = "Recommended starting model. A good balance of answer quality, download size and speed on a modern phone.",
        url = "https://huggingface.co/litert-community/Qwen2.5-0.5B-Instruct/resolve/main/Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task?download=true",
        fileName = "Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
        sizeBytes = 546_660_344L,
        minRamGb = 2,
        speed = "Balanced · recommended",
        maxTokens = 1024,
        promptFormat = "chatml"
    ),
    LocalModelSpec(
        id = "tinyllama-1.1b",
        name = "TinyLlama 1.1B Chat",
        description = "A small chat model with more parameters than the 0.5B option. Slower on older phones.",
        url = "https://huggingface.co/litert-community/TinyLlama-1.1B-Chat-v1.0/resolve/main/TinyLlama-1.1B-Chat-v1.0_multi-prefill-seq_q8_ekv1280.task?download=true",
        fileName = "TinyLlama-1.1B-Chat-v1.0_multi-prefill-seq_q8_ekv1280.task",
        sizeBytes = 1_148_331_545L,
        minRamGb = 3,
        speed = "Moderate · short answers",
        maxTokens = 1024,
        promptFormat = "tinyllama"
    ),
    LocalModelSpec(
        id = "qwen2.5-1.5b",
        name = "Qwen2.5 1.5B Instruct",
        description = "Best answer quality in this list, with the largest download. Needs a modern phone with at least 4 GB of RAM.",
        url = "https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct/resolve/main/Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv1280.task?download=true",
        fileName = "Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
        sizeBytes = 1_597_913_616L,
        minRamGb = 4,
        speed = "Slower · best quality",
        maxTokens = 1024,
        promptFormat = "chatml"
    )
)

object LocalModels {
    fun directory(context: Context): File {
        val dir = File(context.applicationContext.filesDir, "models")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun file(context: Context, spec: LocalModelSpec): File = File(directory(context), spec.fileName)

    fun partialFile(context: Context, spec: LocalModelSpec): File = File(directory(context), spec.fileName + ".part")

    fun catalog(custom: List<LocalModelSpec>): List<LocalModelSpec> = curatedLocalModels + custom

    fun find(context: Context, custom: List<LocalModelSpec>, id: String): LocalModelSpec? {
        if (id.isBlank()) return null
        return catalog(custom).firstOrNull { it.id == id }
    }

    fun isInstalled(context: Context, spec: LocalModelSpec): Boolean {
        val file = file(context, spec)
        return file.exists() && file.length() > 1_000_000L
    }

    fun isActiveAndInstalled(context: Context, custom: List<LocalModelSpec>, id: String): Boolean {
        val spec = find(context, custom, id) ?: return false
        return isInstalled(context, spec)
    }

    fun promptFormatForFileName(fileName: String): String {
        val lower = fileName.lowercase()
        return when {
            lower.contains("gemma") -> "gemma"
            lower.contains("tinyllama") -> "tinyllama"
            else -> "chatml"
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "Unknown size"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1024.0) String.format(java.util.Locale.US, "%.1f GB", mb / 1024.0)
        else String.format(java.util.Locale.US, "%.0f MB", mb)
    }
}
