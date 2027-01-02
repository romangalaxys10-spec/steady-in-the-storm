package com.steadyinthestorm.app.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SteadyUiProofTest {

    private val sample = """
        Here is one line you can send.

        ```steady-ui
        {"catalog":"steady.v1","components":[
          {"type":"actionChips","title":"Say this now","items":[
            {"label":"Use line","action":"fill","value":"Let's pause this until tomorrow."},
            {"label":"Copy line","action":"copy","value":"Let's pause this until tomorrow."}
          ]},
          {"type":"checklist","title":"Next 30 minutes","items":["Drop shoulders","Exhale slowly"]},
          {"type":"ifThen","title":"If-then plan","trigger":"They push for an answer","action":"I will say: Not tonight."},
          {"type":"launch","title":"Need a pause?","button":"30-second reset","action":"openReset"}
        ]}
        ```
    """.trimIndent()

    @Test
    fun neverLeaksCatalogFromRealDevicePayload() {
        val leaked = """
            Has she said this in front of other people, or only to you?

            ```steady-ui
            {"catalog":"steady.v1","components":
            [{"type":"ifThen","title":"If-then plan","trigger":"She keeps going after you've said drop it","action":"Stand up and leave the room. No second speech."}]}
            ```
        """.trimIndent()
        val surface = SteadyUiParser.parse(leaked)
        assertTrue(!surface.text.contains("steady-ui"))
        assertTrue(!surface.text.contains("steady.v1"))
        assertTrue(!surface.text.contains("catalog"))
        assertTrue(surface.text.startsWith("Has she said this in front of other people, or only to you?"))
        assertEquals(1, surface.components.size)
        assertTrue(surface.components[0] is SteadyComponent.IfThen)
    }

    @Test
    fun neverLeaksUnclosedCatalogEither() {
        val leaked = "One question to check.\n\n```steady-ui\n{\"catalog\":\"steady.v1\",\"components\":[{\"type\":\"ifThen\"}]\n```"
        val surface = SteadyUiParser.parse(leaked)
        assertTrue(!surface.text.contains("steady-ui"))
        assertTrue(!surface.text.contains("steady.v1"))
    }

    @Test
    fun parsesAllAllowlistedComponentsAndStripsFenceFromProse() {
        val surface = SteadyUiParser.parse(sample)
        assertTrue(surface.text.startsWith("Here is one line you can send."))
        assertTrue(!surface.text.contains("steady-ui"))
        assertEquals(4, surface.components.size)
        val chips = surface.components[0] as SteadyComponent.ActionChips
        assertEquals(2, chips.items.size)
        assertEquals("fill", chips.items[0].action)
        assertTrue(surface.components[1] is SteadyComponent.Checklist)
        assertTrue(surface.components[2] is SteadyComponent.IfThen)
        assertTrue(surface.components[3] is SteadyComponent.Launch)
    }

    @Test
    fun dropsHallucinatedTypesActionsAndOversizedPayloads() {
        val raw = """
            ```steady-ui
            {"catalog":"steady.v1","components":[
              {"type":"html","html":"<script>alert(1)</script>"},
              {"type":"actionChips","title":"Bad","items":[
                {"label":"Delete","action":"deleteFile","value":"anything"},
                {"label":"Good","action":"fill","value":"${"x".repeat(400)}"}
              ]},
              {"type":"launch","title":"Bad","button":"Run","action":"execShell"}
            ]}
            ```
        """.trimIndent()
        val surface = SteadyUiParser.parse(raw)
        assertEquals(1, surface.components.size)
        val chips = surface.components[0] as SteadyComponent.ActionChips
        assertEquals(1, chips.items.size)
        assertEquals(180, chips.items[0].value.length)
    }

    @Test
    fun plainRepliesPassThroughUntouched() {
        val surface = SteadyUiParser.parse("Just breathe. You've got this.")
        assertEquals("Just breathe. You've got this.", surface.text)
        assertTrue(surface.components.isEmpty())
    }

    @Test
    fun promptTeachesCatalogAndGenerationIsWired() {
        val prompt = buildSystemPrompt(
            isLocal = false,
            memoryContext = "",
            outputLanguage = "en",
            feature = CHAT_FEATURE
        )
        assertTrue(prompt.contains("steady.v1"))
        assertTrue(prompt.contains("actionChips"))
        assertTrue(prompt.contains("ifThen"))
        val localPrompt = buildSystemPrompt(
            isLocal = true,
            memoryContext = "",
            outputLanguage = "en",
            feature = CHAT_FEATURE_LOCAL
        )
        assertTrue(!localPrompt.contains("steady.v1"))
        assertTrue(File("src/main/java/com/steadyinthestorm/app/ui/generative/SteadySurface.kt").exists())
        val chat = File("src/main/java/com/steadyinthestorm/app/ui/screens/CoachChatPanel.kt").readText()
        assertTrue(chat.contains("SteadySurface("))
    }
}
