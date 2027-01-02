package com.steadyinthestorm.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.io.InputStream
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import java.util.Locale
import javax.net.ssl.SSLException

object AiClient {

    suspend fun fetchModels(provider: AiProvider): List<String> = withContext(Dispatchers.IO) {
        if (provider.type == ProviderType.LOCAL) return@withContext emptyList()
        val base = baseFor(provider)
        when (provider.type) {
            ProviderType.OPENAI -> fetchOpenAiModels(base, provider.apiKey)
            ProviderType.ANTHROPIC -> fetchAnthropicModels(base, provider.apiKey)
            ProviderType.GEMINI -> fetchGeminiModels(base, provider.apiKey)
            ProviderType.OLLAMA -> fetchOllamaModels(base, provider.apiKey)
            ProviderType.LOCAL -> emptyList()
        }
    }

    suspend fun generate(
        provider: AiProvider,
        systemPrompt: String,
        messages: List<AiMessage>,
        maxTokens: Int = 2048,
        temperature: Float = 0.6f
    ): String = withContext(Dispatchers.IO) {
        if (provider.selectedModel.isBlank()) {
            throw AiException("No model is selected for ${provider.name}. Open AI & Models and choose a model.")
        }
        val base = baseFor(provider)
        when (provider.type) {
            ProviderType.OPENAI -> generateOpenAi(base, provider, systemPrompt, messages, maxTokens, temperature)
            ProviderType.ANTHROPIC -> generateAnthropic(base, provider, systemPrompt, messages, maxTokens, temperature)
            ProviderType.GEMINI -> generateGemini(base, provider, systemPrompt, messages, maxTokens, temperature)
            ProviderType.OLLAMA -> generateOllama(base, provider, systemPrompt, messages, maxTokens, temperature)
            ProviderType.LOCAL -> throw AiException("Local models are handled by the on-device engine.")
        }
    }

    suspend fun test(provider: AiProvider): String = generate(
        provider = provider,
        systemPrompt = "You are a connection test. Reply with the single word OK.",
        messages = listOf(AiMessage("user", "Reply with OK.")),
        maxTokens = 512,
        temperature = 0f
    ).trim()

    // ---------- Model discovery ----------

    private fun fetchOpenAiModels(base: String, apiKey: String): List<String> {
        val headers = buildMap {
            put("Accept", "application/json")
            if (apiKey.isNotBlank()) put("Authorization", "Bearer ${apiKey.trim()}")
        }
        val uri = runCatching { URI(base) }.getOrNull()
        // Perplexity serves chat at /chat/completions but lists models at /v1/models.
        val modelsUrl = if (isPerplexityHost(uri)) "$base/v1/models" else "$base/models"
        val root = JSONObject(httpGet(modelsUrl, headers, readTimeoutMs = 35_000))
        val data = root.optJSONArray("data") ?: JSONArray()
        val ids = buildList {
            for (i in 0 until data.length()) {
                val obj = data.optJSONObject(i) ?: continue
                val id = obj.optString("id").ifBlank { obj.optString("name") }
                if (id.isNotBlank()) add(id)
            }
        }
        return ids.filter { isChatModelId(it) }.distinct().sorted()
    }

    private fun fetchAnthropicModels(base: String, apiKey: String): List<String> {
        val headers = mapOf(
            "x-api-key" to apiKey.trim(),
            "anthropic-version" to "2023-06-01",
            "Accept" to "application/json"
        )
        val ids = mutableListOf<String>()
        var afterId: String? = null
        var pages = 0
        while (pages < 5) {
            pages++
            var url = "$base/models?limit=1000"
            if (!afterId.isNullOrBlank()) {
                url += "&after_id=" + URLEncoder.encode(afterId, "UTF-8")
            }
            val root = JSONObject(httpGet(url, headers, readTimeoutMs = 35_000))
            val data = root.optJSONArray("data") ?: JSONArray()
            for (i in 0 until data.length()) {
                val id = data.optJSONObject(i)?.optString("id").orEmpty()
                if (id.isNotBlank()) ids.add(id)
            }
            if (!root.optBoolean("has_more", false)) break
            val nextAfter = root.optString("last_id")
            if (nextAfter.isBlank()) break
            afterId = nextAfter
        }
        return ids.distinct().sorted()
    }

    private fun fetchGeminiModels(base: String, apiKey: String): List<String> {
        val headers = mapOf(
            "x-goog-api-key" to apiKey.trim(),
            "Accept" to "application/json"
        )
        val ids = mutableListOf<String>()
        var pageToken: String? = null
        var pages = 0
        while (pages < 5) {
            pages++
            var url = "$base/models?pageSize=1000"
            if (!pageToken.isNullOrBlank()) {
                url += "&pageToken=" + URLEncoder.encode(pageToken, "UTF-8")
            }
            val root = JSONObject(httpGet(url, headers, readTimeoutMs = 35_000))
            val models = root.optJSONArray("models") ?: JSONArray()
            for (i in 0 until models.length()) {
                val obj = models.optJSONObject(i) ?: continue
                val methods = obj.optJSONArray("supportedGenerationMethods")
                val supportsGenerate = methods == null || (0 until methods.length()).any {
                    methods.optString(it).equals("generateContent", ignoreCase = true)
                }
                if (!supportsGenerate) continue
                val id = obj.optString("name").removePrefix("models/")
                if (id.isNotBlank()) ids.add(id)
            }
            pageToken = root.optString("nextPageToken").ifBlank { null }
            if (pageToken == null) break
        }
        return ids.distinct().sorted()
    }

    private fun fetchOllamaModels(base: String, apiKey: String): List<String> {
        val headers = buildMap {
            put("Accept", "application/json")
            if (apiKey.isNotBlank()) put("Authorization", "Bearer ${apiKey.trim()}")
        }
        val root = JSONObject(httpGet(ollamaUrl(base, "tags"), headers, readTimeoutMs = 35_000))
        val models = root.optJSONArray("models") ?: JSONArray()
        val ids = buildList {
            for (i in 0 until models.length()) {
                val obj = models.optJSONObject(i) ?: continue
                val id = obj.optString("name").ifBlank { obj.optString("model") }
                if (id.isNotBlank()) add(id)
            }
        }
        return ids.filter { isChatModelId(it) }.distinct().sorted()
    }

    private fun isChatModelId(id: String): Boolean {
        val lower = id.lowercase(Locale.US)
        val excluded = listOf(
            "embed", "whisper", "tts", "dall-e", "moderation", "transcribe", "realtime",
            "audio", "image", "sora", "veo", "imagen", "lyria", "guard", "rerank", "nomic"
        )
        return excluded.none { lower.contains(it) }
    }

    // ---------- Generation ----------

    private fun generateOpenAi(
        base: String,
        provider: AiProvider,
        systemPrompt: String,
        messages: List<AiMessage>,
        maxTokens: Int,
        temperature: Float
    ): String {
        val uri = runCatching { URI(base) }.getOrNull()
        val headers = buildMap {
            put("Content-Type", "application/json")
            put("Accept", "application/json")
            if (provider.apiKey.isNotBlank()) put("Authorization", "Bearer ${provider.apiKey.trim()}")
        }
        var system = systemPrompt.trim()
        var limit = maxTokens
        var controls = true
        var lastReason = ""
        for (attempt in 0 until 3) {
            val body = buildOpenAiBody(
                provider = provider,
                uri = uri,
                systemPrompt = system,
                messages = messages,
                maxTokens = limit,
                temperature = temperature,
                includeReasoningControls = controls
            )
            val raw = try {
                httpPostJson("$base/chat/completions", headers, body.toString(), readTimeoutMs = 180_000)
            } catch (e: AiException) {
                // Some OpenAI-compatible servers reject thinking or effort fields.
                if (controls && attempt == 0 && e.message.orEmpty().startsWith("HTTP 400")) {
                    controls = false
                    limit = (limit * 2).coerceAtMost(16_384)
                    system = shorterSystemPrompt(system)
                    continue
                }
                throw e
            }
            val (text, reason, refusal) = parseOpenAiChoice(raw)
            if (text.isNotBlank()) return text
            if (refusal.isNotBlank()) throw AiException("The provider refused this request: $refusal")
            if (reason.equals("content_filter", true)) throw AiException("The provider's safety filter blocked this answer.")
            lastReason = reason
            if (attempt < 2) {
                limit = (limit * 3).coerceAtMost(16_384)
                system = shorterSystemPrompt(system)
            }
        }
        if (lastReason.equals("length", true)) {
            throw AiException("The answer was cut off before any text appeared. Try a shorter request.")
        }
        throw AiException("The provider returned an empty response. Try another model or a shorter request.")
    }

    internal fun buildOpenAiBody(
        provider: AiProvider,
        uri: URI?,
        systemPrompt: String,
        messages: List<AiMessage>,
        maxTokens: Int,
        temperature: Float,
        includeReasoningControls: Boolean = true
    ): JSONObject {
        val chatMessages = JSONArray()
        chatMessages.put(JSONObject().put("role", "system").put("content", systemPrompt.trim()))
        mergeConsecutive(messages).forEach { message ->
            chatMessages.put(JSONObject().put("role", message.role).put("content", message.content.trim()))
        }
        val body = JSONObject()
            .put("model", provider.selectedModel.trim())
            .put("messages", chatMessages)
        val model = provider.selectedModel.trim()
        val modelBase = model.substringAfterLast('/').lowercase(Locale.US)
        val reasoning = isReasoningModel(model)
        if (reasoning) {
            body.put("max_completion_tokens", maxTokens)
        } else {
            body.put("max_tokens", maxTokens)
            body.put("temperature", temperature.toDouble())
        }
        if (includeReasoningControls) {
            when {
                isZaiHost(uri) && modelBase.startsWith("glm-") -> {
                    // Z.AI GLM reasoning models burn the output budget on thinking unless it is
                    // disabled. Forced-thinking GLM 5.3/5.4 accept a low effort instead.
                    if (modelBase.startsWith("glm-5.3") || modelBase.startsWith("glm-5.4")) {
                        body.put("reasoning_effort", "low")
                    } else {
                        body.put("thinking", JSONObject().put("type", "disabled"))
                    }
                }
                modelBase.startsWith("o1") || modelBase.startsWith("o3") ||
                    modelBase.startsWith("o4") || modelBase.startsWith("gpt-5") ->
                    body.put("reasoning_effort", "low")
                modelBase.startsWith("qwen3") && uri?.host?.lowercase(Locale.US) == "dashscope.aliyuncs.com" ->
                    body.put("enable_thinking", false)
            }
        }
        return body
    }

    private fun isZaiHost(uri: URI?): Boolean {
        val host = uri?.host?.lowercase(Locale.US) ?: return false
        return host == "api.z.ai" || host.endsWith(".z.ai") ||
            host == "open.bigmodel.cn" || host.endsWith(".bigmodel.cn")
    }

    internal fun shorterSystemPrompt(system: String): String {
        val trimmed = system.trim()
        val jsonMarker = trimmed.indexOf("Return ONLY a JSON array")
        if (jsonMarker >= 0) {
            val jsonPart = trimmed.substring(jsonMarker)
            val languageMarker = "Reply language: "
            val languageIndex = trimmed.lastIndexOf(languageMarker)
            return if (languageIndex >= 0 && !jsonPart.contains(languageMarker)) {
                jsonPart + "\n\n" + trimmed.substring(languageIndex)
            } else {
                jsonPart
            }
        }
        return trimmed.takeLast(1800).trim()
    }

    private fun parseOpenAiChoice(raw: String): Triple<String, String, String> {
        val root = JSONObject(raw)
        val choice = root.optJSONArray("choices")?.optJSONObject(0)
        val message = choice?.optJSONObject("message")
        val content = message?.opt("content")
        val text = when (content) {
            is String -> content
            is JSONArray -> buildString {
                for (i in 0 until content.length()) {
                    val part = content.optJSONObject(i)
                    if (part != null && part.optString("type", "text") == "text") {
                        append(part.optString("text"))
                    }
                }
            }
            else -> ""
        }.trim()
        val refusal = message?.optString("refusal").orEmpty()
        val reason = choice?.optString("finish_reason").orEmpty()
        return Triple(text, reason, refusal)
    }

    private fun generateAnthropic(
        base: String,
        provider: AiProvider,
        systemPrompt: String,
        messages: List<AiMessage>,
        maxTokens: Int,
        temperature: Float
    ): String {
        val headers = mapOf(
            "x-api-key" to provider.apiKey.trim(),
            "anthropic-version" to "2023-06-01",
            "Content-Type" to "application/json",
            "Accept" to "application/json"
        )
        var system = systemPrompt.trim()
        var limit = maxTokens
        for (attempt in 0 until 2) {
            val chatArray = JSONArray()
            mergeConsecutive(messages).forEach { message ->
                chatArray.put(JSONObject().put("role", message.role).put("content", message.content.trim()))
            }
            val body = JSONObject()
                .put("model", provider.selectedModel.trim())
                .put("max_tokens", limit)
                .put("system", system)
                .put("messages", chatArray)
                .put("temperature", temperature.toDouble())
            val root = JSONObject(httpPostJson("$base/messages", headers, body.toString(), readTimeoutMs = 180_000))
            val content = root.optJSONArray("content")
            val text = buildString {
                if (content != null) {
                    for (i in 0 until content.length()) {
                        val part = content.optJSONObject(i) ?: continue
                        if (part.optString("type") == "text") append(part.optString("text"))
                    }
                }
            }.trim()
            if (text.isNotBlank()) return text
            if (root.optString("stop_reason") == "refusal") throw AiException("Claude refused this request.")
            limit = (limit * 3).coerceAtMost(16_384)
            system = shorterSystemPrompt(system)
        }
        throw AiException("Claude returned an empty response. Try another model or a shorter request.")
    }

    private fun generateGemini(
        base: String,
        provider: AiProvider,
        systemPrompt: String,
        messages: List<AiMessage>,
        maxTokens: Int,
        temperature: Float
    ): String {
        val headers = mapOf(
            "x-goog-api-key" to provider.apiKey.trim(),
            "Content-Type" to "application/json",
            "Accept" to "application/json"
        )
        val model = provider.selectedModel.trim().removePrefix("models/")
        var system = systemPrompt.trim()
        var limit = maxTokens
        for (attempt in 0 until 2) {
            val contents = JSONArray()
            mergeConsecutive(messages).forEach { message ->
                val role = if (message.role == "assistant") "model" else "user"
                contents.put(
                    JSONObject()
                        .put("role", role)
                        .put("parts", JSONArray().put(JSONObject().put("text", message.content.trim())))
                )
            }
            val body = JSONObject()
                .put(
                    "systemInstruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system)))
                )
                .put("contents", contents)
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", temperature.toDouble())
                        .put("maxOutputTokens", limit)
                )
            val root = JSONObject(
                httpPostJson("$base/models/$model:generateContent", headers, body.toString(), readTimeoutMs = 180_000)
            )
            val candidate = root.optJSONArray("candidates")?.optJSONObject(0)
            val parts = candidate?.optJSONObject("content")?.optJSONArray("parts")
            val text = buildString {
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val part = parts.optJSONObject(i) ?: continue
                        if (!part.has("thought") || !part.optBoolean("thought")) {
                            append(part.optString("text"))
                        }
                    }
                }
            }.trim()
            if (text.isNotBlank()) return text
            val block = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
            if (block.isNotBlank()) throw AiException("Gemini blocked this request ($block). Try rephrasing it.")
            limit = (limit * 3).coerceAtMost(16_384)
            system = shorterSystemPrompt(system)
        }
        throw AiException("Gemini returned an empty response. Try another model or a shorter request.")
    }

    private fun generateOllama(
        base: String,
        provider: AiProvider,
        systemPrompt: String,
        messages: List<AiMessage>,
        maxTokens: Int,
        temperature: Float
    ): String {
        val headers = buildMap {
            put("Content-Type", "application/json")
            put("Accept", "application/json")
            if (provider.apiKey.isNotBlank()) put("Authorization", "Bearer ${provider.apiKey.trim()}")
        }
        var system = systemPrompt.trim()
        var limit = maxTokens
        for (attempt in 0 until 2) {
            val chatMessages = JSONArray()
            chatMessages.put(JSONObject().put("role", "system").put("content", system))
            mergeConsecutive(messages).forEach { message ->
                chatMessages.put(JSONObject().put("role", message.role).put("content", message.content.trim()))
            }
            val body = JSONObject()
                .put("model", provider.selectedModel.trim())
                .put("messages", chatMessages)
                .put("stream", false)
                .put(
                    "options",
                    JSONObject()
                        .put("temperature", temperature.toDouble())
                        .put("num_predict", limit)
                )
            val root = JSONObject(
                httpPostJson(ollamaUrl(base, "chat"), headers, body.toString(), readTimeoutMs = 300_000)
            )
            root.optString("error").takeIf { it.isNotBlank() }?.let { throw AiException("Ollama: $it") }
            val text = root.optJSONObject("message")?.optString("content").orEmpty().trim()
            if (text.isNotBlank()) return text
            limit = (limit * 2).coerceAtMost(8192)
            system = shorterSystemPrompt(system)
        }
        throw AiException("The Ollama server returned an empty response. Check that the model is loaded.")
    }

    // ---------- HTTP helpers ----------

    private fun baseFor(provider: AiProvider): String {
        var base = provider.baseUrl.trim().trimEnd('/')
        if (base.isBlank()) throw AiException("Add a base URL in the provider settings.")
        if (!base.startsWith("http://") && !base.startsWith("https://")) base = "https://$base"
        val uri = runCatching { URI(base) }.getOrNull()
        val hasNoPath = uri != null && (uri.path.isNullOrBlank() || uri.path == "/")
        return when (provider.type) {
            ProviderType.OPENAI -> {
                var root = base.removeSuffix("/chat/completions").removeSuffix("/models").trimEnd('/')
                if (isPerplexityHost(uri)) {
                    // Perplexity's OpenAI-compatible chat endpoint is /chat/completions, without /v1.
                    root = root.removeSuffix("/v1").trimEnd('/')
                } else if (hasNoPath) {
                    root = "$root/v1"
                }
                root
            }
            ProviderType.ANTHROPIC -> if (hasNoPath) "$base/v1" else base
            ProviderType.GEMINI -> if (hasNoPath) "$base/v1beta" else base
            ProviderType.OLLAMA -> base
            ProviderType.LOCAL -> base
        }
    }

    private fun isPerplexityHost(uri: URI?): Boolean =
        uri?.host?.equals("api.perplexity.ai", ignoreCase = true) == true

    private fun ollamaUrl(base: String, path: String): String {
        val root = base.trim().trimEnd('/')
        return if (root.endsWith("/api")) "$root/$path" else "$root/api/$path"
    }

    private fun mergeConsecutive(messages: List<AiMessage>): List<AiMessage> {
        val result = mutableListOf<AiMessage>()
        for (message in messages) {
            if (message.content.isBlank()) continue
            val role = if (message.role == "assistant") "assistant" else "user"
            val content = message.content.trim()
            if (result.isNotEmpty() && result.last().role == role) {
                val previous = result.removeAt(result.lastIndex)
                result.add(AiMessage(role, previous.content + "\n\n" + content))
            } else {
                result.add(AiMessage(role, content))
            }
        }
        return result
    }

    private fun openConnection(
        url: String,
        method: String,
        headers: Map<String, String>,
        readTimeoutMs: Int
    ): HttpURLConnection {
        val connection = try {
            URL(url).openConnection() as HttpURLConnection
        } catch (e: Exception) {
            throw AiException("The base URL is not valid. Check it in the provider settings.")
        }
        connection.requestMethod = method
        connection.connectTimeout = 20_000
        connection.readTimeout = readTimeoutMs
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "SteadyInTheStorm/2.0 (Android)")
        headers.forEach { (key, value) -> connection.setRequestProperty(key, value) }
        return connection
    }

    private fun httpGet(url: String, headers: Map<String, String>, readTimeoutMs: Int): String {
        val connection = openConnection(url, "GET", headers, readTimeoutMs)
        return execute(connection, null)
    }

    private fun httpPostJson(
        url: String,
        headers: Map<String, String>,
        jsonBody: String,
        readTimeoutMs: Int
    ): String {
        val connection = openConnection(url, "POST", headers, readTimeoutMs)
        return execute(connection, jsonBody)
    }

    private fun execute(connection: HttpURLConnection, body: String?): String {
        try {
            if (body != null) {
                connection.doOutput = true
                connection.outputStream.use { output ->
                    output.write(body.toByteArray(Charsets.UTF_8))
                }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = readStream(stream)
            if (code !in 200..299) throw AiException(httpError(code, text))
            return text
        } catch (e: AiException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw AiException("The provider did not answer in time. Check your connection, or try a faster model or smaller request.")
        } catch (e: UnknownHostException) {
            throw AiException("Could not find the server. Check the base URL and your internet connection.")
        } catch (e: ConnectException) {
            throw AiException("Could not connect to the provider. Check the base URL and that the local server is running.")
        } catch (e: SSLException) {
            throw AiException("The secure connection failed. Check the base URL and the server certificate.")
        } catch (e: IOException) {
            throw AiException("Network error: ${e.message ?: "the connection failed"}")
        } finally {
            connection.disconnect()
        }
    }

    private fun readStream(stream: InputStream?): String {
        if (stream == null) return ""
        return stream.bufferedReader(Charsets.UTF_8).use { reader -> reader.readText() }
    }

    private fun httpError(code: Int, body: String): String {
        var message = ""
        try {
            val root = JSONObject(body)
            val error = root.opt("error")
            message = when (error) {
                is JSONObject -> error.optString("message")
                is String -> error
                else -> root.optString("message")
            }
        } catch (e: Exception) {
            message = body.trim().take(280)
        }
        val hint = when (code) {
            401, 403 -> "Check the API key and permissions"
            404 -> "Check the base URL and model name"
            429 -> "Rate limit or quota reached"
            else -> ""
        }
        return buildString {
            append("HTTP ").append(code)
            if (message.isNotBlank()) append(": ").append(message)
            if (hint.isNotBlank()) append(" (").append(hint).append(")")
        }
    }
}
