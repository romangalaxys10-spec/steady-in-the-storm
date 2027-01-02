package com.steadyinthestorm.app.ai

import java.io.BufferedInputStream
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.concurrent.thread
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.fail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI

class AiFeaturesProofTest {

    private val cloudFeatures = listOf(
        CHAT_FEATURE, QUICK_SOS_FEATURE, REPLY_FEATURE, DEBRIEF_FEATURE,
        MORNING_FEATURE, EVENING_FEATURE, PANEL_MEMBER_FEATURE, PANEL_SYNTHESIS_FEATURE
    )
    private val localFeatures = listOf(
        CHAT_FEATURE_LOCAL, QUICK_SOS_FEATURE_LOCAL, REPLY_FEATURE_LOCAL,
        DEBRIEF_FEATURE_LOCAL, MORNING_FEATURE_LOCAL, EVENING_FEATURE_LOCAL,
        PANEL_MEMBER_FEATURE_LOCAL, PANEL_SYNTHESIS_FEATURE_LOCAL
    )

    @Test
    fun humanVoiceAppliesToEveryTherapistAndFeature() {
        for (feature in cloudFeatures) {
            for (therapist in defaultTherapists) {
                val prompt = buildSystemPrompt(
                    isLocal = false,
                    memoryContext = "- [Triggers] Late-night criticism",
                    outputLanguage = "en",
                    feature = feature,
                    therapist = therapist
                )
                assertTrue("Missing persona for ${therapist.name}", prompt.contains("You are ${therapist.name}"))
                assertTrue("Missing human voice rule", prompt.contains("Sound like a real person who knows this user"))
                assertTrue("Missing safety foundation", prompt.contains("contact local emergency services"))
                assertTrue("Missing memory", prompt.contains("Late-night criticism"))
                assertTrue("Missing language", prompt.contains("Reply language: English"))
            }
        }
        for (feature in localFeatures) {
            val prompt = buildSystemPrompt(
                isLocal = true,
                memoryContext = "",
                outputLanguage = "ru",
                feature = CHAT_FEATURE,
                localFeature = feature
            )
            assertTrue("Missing short human voice rule", prompt.contains("Sound like a real person texting a friend"))
            assertTrue("Missing local feature", prompt.contains(feature.trim().take(30)))
            assertTrue("Missing Russian language", prompt.contains("Reply language: Russian"))
        }
    }

    @Test
    fun leanToolboxPromptsDropLongBaseAndHumanVoice() {
        for (feature in listOf(TOOLBOX_GROW_FEATURE, TOOLBOX_AUTO_FEATURE)) {
            val prompt = buildSystemPrompt(
                isLocal = false,
                memoryContext = "- [Triggers] Money talk after 10pm",
                outputLanguage = "en",
                feature = feature,
                humanVoice = false,
                includeBase = false
            )
            assertFalse(prompt.contains("Foundations you use"))
            assertFalse(prompt.contains("Human voice"))
            assertTrue(prompt.contains("Return ONLY a JSON array"))
            assertTrue(prompt.contains("Money talk after 10pm"))
            assertTrue(prompt.contains("Reply language: English"))
        }
    }

    @Test
    fun reasoningModelDetectionCoversCommonFamilies() {
        assertTrue(isReasoningModel("glm-4.6"))
        assertTrue(isReasoningModel("glm-4.7"))
        assertTrue(isReasoningModel("glm-5.2"))
        assertTrue(isReasoningModel("deepseek-reasoner"))
        assertTrue(isReasoningModel("qwen3-32b"))
        assertTrue(isReasoningModel("o3-mini"))
        assertTrue(isReasoningModel("gpt-5"))
        assertTrue(isReasoningModel("gemini-2.5-pro"))
        assertFalse(isReasoningModel("gpt-4o-mini"))
        assertFalse(isReasoningModel("glm-4-flash"))
    }

    private fun zaiProvider(model: String) = AiProvider(
        id = "prv-zai",
        name = "Z.AI Coding Plan",
        type = ProviderType.OPENAI,
        baseUrl = "https://api.z.ai/api/coding/paas/v4",
        selectedModel = model
    )

    private val messages = listOf(AiMessage("user", "My partner just accused me of something."))

    @Test
    fun zaiRequestBodyDisablesThinkingForGlm46() {
        val body = AiClient.buildOpenAiBody(
            provider = zaiProvider("glm-4.6"),
            uri = URI("https://api.z.ai/api/coding/paas/v4"),
            systemPrompt = "Return ONLY a JSON array.",
            messages = messages,
            maxTokens = 4096,
            temperature = 0.5f
        )
        assertEquals("disabled", body.getJSONObject("thinking").getString("type"))
        assertEquals(4096, body.getInt("max_completion_tokens"))
        assertEquals("Return ONLY a JSON array.", body.getJSONArray("messages").getJSONObject(0).getString("content"))
    }

    @Test
    fun forcedThinkingGlmUsesLowEffortInsteadOfDisabled() {
        val body = AiClient.buildOpenAiBody(
            provider = zaiProvider("glm-5.3"),
            uri = URI("https://api.z.ai/api/coding/paas/v4"),
            systemPrompt = "You are a coach.",
            messages = messages,
            maxTokens = 4096,
            temperature = 0.5f
        )
        assertEquals("low", body.getString("reasoning_effort"))
        assertFalse(body.has("thinking"))
    }

    @Test
    fun reasoningControlsCanBeDroppedOnRetry() {
        val body = AiClient.buildOpenAiBody(
            provider = zaiProvider("glm-4.6"),
            uri = URI("https://api.z.ai/api/coding/paas/v4"),
            systemPrompt = "Return ONLY a JSON array.",
            messages = messages,
            maxTokens = 8192,
            temperature = 0.5f,
            includeReasoningControls = false
        )
        assertFalse(body.has("thinking"))
        assertFalse(body.has("reasoning_effort"))
        assertEquals(8192, body.getInt("max_completion_tokens"))
    }

    @Test
    fun plainOpenAiModelUsesMaxTokensAndTemperature() {
        val body = AiClient.buildOpenAiBody(
            provider = AiProvider("p", "OpenAI", ProviderType.OPENAI, selectedModel = "gpt-4o-mini"),
            uri = URI("https://api.openai.com/v1"),
            systemPrompt = "You are a coach.",
            messages = messages,
            maxTokens = 3072,
            temperature = 0.6f
        )
        assertEquals(3072, body.getInt("max_tokens"))
        assertEquals(0.6, body.getDouble("temperature"), 0.001)
        assertFalse(body.has("thinking"))
        assertFalse(body.has("reasoning_effort"))
    }

    @Test
    fun openAiBodyIncludesImagePartAndRejectsUnsupportedFiles() {
        val provider = AiProvider("p", "OpenAI", ProviderType.OPENAI, selectedModel = "gpt-4o")
        val image = AiFilePart("image/png", "AAAA", "shot.png")
        val body = AiClient.buildOpenAiBody(
            provider = provider,
            uri = URI("https://api.openai.com/v1"),
            systemPrompt = "Coach",
            messages = messages,
            maxTokens = 2048,
            temperature = 0.6f,
            fileParts = listOf(image)
        )
        val content = body.getJSONArray("messages").getJSONObject(1).getJSONArray("content")
        assertEquals("text", content.getJSONObject(0).getString("type"))
        assertEquals("image_url", content.getJSONObject(1).getString("type"))
        assertTrue(content.getJSONObject(1).getJSONObject("image_url").getString("url").startsWith("data:image/png;base64,"))
        try {
            AiClient.buildOpenAiBody(
                provider = provider,
                uri = URI("https://api.openai.com/v1"),
                systemPrompt = "Coach",
                messages = messages,
                maxTokens = 2048,
                temperature = 0.6f,
                fileParts = listOf(AiFilePart("application/pdf", "AAAA", "notes.pdf"))
            )
            fail("Expected unsupported file exception")
        } catch (e: AiException) {
            assertTrue(e.message.orEmpty().contains("notes.pdf"))
        }
    }

    @Test
    fun shorterSystemPromptKeepsJsonFormatAndLanguage() {
        val longPrompt = buildSystemPrompt(
            isLocal = false,
            memoryContext = "- [Triggers] Money after 10pm",
            outputLanguage = "ru",
            feature = TOOLBOX_GROW_FEATURE,
            humanVoice = false,
            includeBase = false
        )
        val short = AiClient.shorterSystemPrompt(longPrompt)
        assertTrue(short.startsWith("Return ONLY a JSON array"))
        assertTrue(short.contains("Reply language: Russian"))
        assertTrue(short.length < longPrompt.length)
    }

    @Test
    fun toolboxParserHandlesCodeFencesProseThinkingAndTruncatedArrays() {
        val fenced = "```json\n[{\"kind\":\"reply\",\"title\":\"One line\",\"situation\":\"Tonight\",\"content\":\"Let's pause.\"}]\n```"
        assertEquals(1, parseToolboxDrafts(fenced).size)

        val prose = "Here are some ideas:\n" +
            "[{\"kind\":\"suggestion\",\"title\":\"Pause\",\"situation\":\"Flooding\",\"content\":\"Exhale for 15 seconds.\"}]\n" +
            "Hope that helps."
        assertEquals(1, parseToolboxDrafts(prose).size)

        val thinking = "<think>Internal reasoning with {\"kind\":\"fake\"} here</think>\n" +
            "[{\"kind\":\"prediction\",\"title\":\"Late fight\",\"situation\":\"After 10pm\",\"content\":\"If it starts, then I will say tomorrow.\"}]"
        val parsedThink = parseToolboxDrafts(thinking)
        assertEquals(1, parsedThink.size)
        assertEquals("Late fight", parsedThink[0].title)

        val truncated = "[{\"kind\":\"reply\",\"title\":\"Boundary\",\"situation\":\"Ultimatum\",\"content\":\"I will decide tomorrow.\"}," +
            "{\"kind\":\"suggestion\",\"title\":\"Ground\",\"situation\":\"Flooded\",\"content\":\"Sit down and breathe.\"}," +
            "{\"kind\":\"prediction\",\"title\":\"Cut off half\",\"situation\":\"Later"
        val salvaged = parseToolboxDrafts(truncated)
        assertEquals(2, salvaged.size)
        assertEquals("Boundary", salvaged[0].title)
        assertEquals("Ground", salvaged[1].title)
    }

    @Test
    fun toolboxParserStillAcceptsLabeledFallback() {
        val labeled = """
            Kind: reply
            Title: Short boundary
            Situation: When blamed
            Content: I am not discussing this while we are both escalated.
        """.trimIndent()
        val drafts = parseToolboxDrafts(labeled)
        assertEquals(1, drafts.size)
        assertEquals("Short boundary", drafts[0].title)
        assertTrue(drafts[0].content.contains("not discussing this"))
    }

    private fun startMockServer(handler: (String) -> Pair<Int, String>): ServerSocket {
        val server = ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"))
        thread(isDaemon = true) {
            while (!server.isClosed) {
                val socket = try {
                    server.accept()
                } catch (_: IOException) {
                    break
                }
                try {
                    socket.use { client ->
                        val input = BufferedInputStream(client.getInputStream())
                        val header = StringBuilder()
                        var prev = -1
                        while (true) {
                            val b = input.read()
                            if (b < 0) break
                            header.append(b.toChar())
                            if (prev == '\r'.code && b == '\n'.code && header.endsWith("\r\n\r\n")) break
                            prev = b
                        }
                        val headerText = header.toString()
                        val length = headerText.lineSequence()
                            .firstOrNull { it.lowercase().startsWith("content-length:") }
                            ?.substringAfter(':')?.trim()?.toIntOrNull() ?: 0
                        val body = if (length > 0) {
                            val bytes = ByteArray(length)
                            var read = 0
                            while (read < length) {
                                val n = input.read(bytes, read, length - read)
                                if (n < 0) break
                                read += n
                            }
                            bytes.copyOf(read).toString(Charsets.UTF_8)
                        } else ""
                        val (code, answer) = handler(body)
                        val bytes = answer.toByteArray(Charsets.UTF_8)
                        val status = if (code == 200) "OK" else "Bad Request"
                        val response = "HTTP/1.1 $code $status\r\nContent-Type: application/json\r\n" +
                            "Content-Length: ${bytes.size}\r\nConnection: close\r\n\r\n"
                        client.getOutputStream().use { out ->
                            out.write(response.toByteArray(Charsets.UTF_8))
                            out.write(bytes)
                            out.flush()
                        }
                    }
                } catch (_: IOException) {
                    // Client closed early; keep serving the next attempt.
                }
            }
        }
        return server
    }

    @Test
    fun lengthCutoffTriggersRetryWithLargerBudgetAndLeanerPrompt() {
        var attempts = 0
        val limits = mutableListOf<Int>()
        val systemLengths = mutableListOf<Int>()
        val server = startMockServer { body ->
            attempts++
            val request = JSONObject(body)
            limits.add(request.optInt("max_completion_tokens", request.optInt("max_tokens")))
            systemLengths.add(request.getJSONArray("messages").getJSONObject(0).getString("content").length)
            val answer = if (attempts == 1) {
                """{"choices":[{"finish_reason":"length","message":{"content":""}}]}"""
            } else {
                """{"choices":[{"finish_reason":"stop","message":{"content":"[{\"kind\":\"reply\",\"title\":\"Line\",\"situation\":\"Tonight\",\"content\":\"Let's pause.\"}]"}}]}"""
            }
            200 to answer
        }
        try {
            val provider = AiProvider(
                id = "mock",
                name = "Mock",
                type = ProviderType.OPENAI,
                baseUrl = "http://127.0.0.1:${server.localPort}/v1",
                selectedModel = "gpt-4o-mini"
            )
            val longSystem = "Coaching foundation ".repeat(120) + TOOLBOX_GROW_FEATURE
            val result = runBlocking {
                AiClient.generate(provider, longSystem, listOf(AiMessage("user", "context")), maxTokens = 1500, temperature = 0.5f)
            }
            assertEquals(2, attempts)
            assertTrue("Retry did not raise the token budget", limits[1] > limits[0])
            assertTrue("Retry did not shorten the system prompt", systemLengths[1] < systemLengths[0])
            assertEquals(1, parseToolboxDrafts(result).size)
        } finally {
            server.close()
        }
    }

    @Test
    fun http400RetriesWithLargerBudgetAndNoThinkingField() {
        var attempts = 0
        val hadThinking = mutableListOf<Boolean>()
        val limits = mutableListOf<Int>()
        val server = startMockServer { body ->
            attempts++
            val request = JSONObject(body)
            hadThinking.add(request.has("thinking"))
            limits.add(request.optInt("max_completion_tokens", request.optInt("max_tokens")))
            if (attempts == 1) {
                400 to """{"error":{"message":"Unsupported parameter"}}"""
            } else {
                200 to """{"choices":[{"finish_reason":"stop","message":{"content":"OK"}}]}"""
            }
        }
        try {
            val provider = AiProvider(
                id = "mock-zai",
                name = "Mock Z.AI",
                type = ProviderType.OPENAI,
                baseUrl = "http://127.0.0.1:${server.localPort}/v1",
                selectedModel = "glm-4.6"
            )
            val result = runBlocking {
                AiClient.generate(provider, "You are a coach.", listOf(AiMessage("user", "Hi")), maxTokens = 1000, temperature = 0.5f)
            }
            assertEquals(2, attempts)
            assertFalse("Retry sent a thinking field", hadThinking[1])
            assertTrue("Retry did not raise the token budget", limits[1] > limits[0])
            assertEquals("OK", result)
        } finally {
            server.close()
        }
    }
}
