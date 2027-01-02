package com.steadyinthestorm.app.ai

import android.content.Context

class AiGateway(context: Context) {
    private val appContext = context.applicationContext

    suspend fun fetchModels(provider: AiProvider): List<String> = AiClient.fetchModels(provider)

    suspend fun generate(
        provider: AiProvider,
        localModels: List<LocalModelSpec>,
        systemPrompt: String,
        messages: List<AiMessage>,
        maxTokens: Int = 3072,
        temperature: Float = 0.6f,
        fileParts: List<AiFilePart> = emptyList()
    ): String {
        if (provider.type == ProviderType.LOCAL) {
            if (fileParts.isNotEmpty()) {
                throw AiException("On-device models accept text only. Attached text is included in the message.")
            }
            val spec = LocalModels.find(appContext, localModels, provider.selectedModel)
                ?: throw AiException("No on-device model is selected. Open AI & Models to download or choose one.")
            return LocalLlmEngine.generate(appContext, spec, systemPrompt, messages)
        }
        return AiClient.generate(provider, systemPrompt, messages, maxTokens, temperature, fileParts)
    }

    suspend fun transcribeAudio(provider: AiProvider, wavBytes: ByteArray, fileName: String): String =
        AiClient.transcribeAudio(provider, wavBytes, fileName)

    suspend fun test(provider: AiProvider, localModels: List<LocalModelSpec>): String {
        if (provider.type == ProviderType.LOCAL) {
            val spec = LocalModels.find(appContext, localModels, provider.selectedModel)
                ?: throw AiException("No on-device model is selected. Open AI & Models to download or choose one.")
            return LocalLlmEngine.generate(
                appContext,
                spec,
                "You are a connection test. Reply with the single word OK.",
                listOf(AiMessage("user", "Reply with OK."))
            ).trim()
        }
        return AiClient.test(provider)
    }
}

class AiExecutor(
    val provider: AiProvider,
    val providerLabel: String,
    val memoryContext: String,
    val outputLanguage: String,
    val autoMemory: Boolean,
    val localModels: List<LocalModelSpec>,
    private val gateway: AiGateway,
    val autoToolbox: Boolean = true
) {
    val isLocal: Boolean get() = provider.type == ProviderType.LOCAL

    suspend fun generate(
        systemPrompt: String,
        messages: List<AiMessage>,
        maxTokens: Int = 3072,
        temperature: Float = 0.6f,
        fileParts: List<AiFilePart> = emptyList()
    ): String = gateway.generate(provider, localModels, systemPrompt, messages, maxTokens, temperature, fileParts)

    suspend fun transcribeAudio(wavBytes: ByteArray, fileName: String = "recording.wav"): String =
        gateway.transcribeAudio(provider, wavBytes, fileName)

    suspend fun generateCompact(
        systemPrompt: String,
        messages: List<AiMessage>
    ): String = gateway.generate(provider, localModels, systemPrompt, messages, maxTokens = 768, temperature = 0.2f)
}
