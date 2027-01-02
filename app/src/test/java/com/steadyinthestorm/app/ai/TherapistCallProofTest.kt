package com.steadyinthestorm.app.ai

import com.steadyinthestorm.app.data.Audit
import com.steadyinthestorm.app.data.Morning
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TherapistCallProofTest {

    @Test
    fun callContextIncludesEveryUserDataSection() {
        val text = TherapistCallContext.build(
            CallContextInput(
                memories = listOf(
                    MemoryEntry(1, "Triggers", "Money talk after 10pm", "Manual", 0, 0, false)
                ),
                recentMessages = listOf(ChatMessage(1, 10, "user", "I gave in again", 0)),
                insights = listOf(AiInsight(1, "Morning Plan", "Pause plan", "", "Say one line", 0)),
                toolboxTitles = listOf("Short boundary"),
                recentAudits = listOf(
                    "2027-01-10" to Audit("2027-01-10", true, true, false, true, "Held tone")
                ),
                recentMornings = listOf(
                    "2027-01-10" to Morning("Late-night friction", "15-second exhale", "2027-01-10T08:00:00Z")
                ),
                therapist = defaultTherapists.first(),
                language = "en"
            )
        )
        assertTrue(text.contains("Steady"))
        assertTrue(text.contains("Money talk after 10pm"))
        assertTrue(text.contains("I gave in again"))
        assertTrue(text.contains("Pause plan"))
        assertTrue(text.contains("Short boundary"))
        assertTrue(text.contains("tone=true"))
        assertTrue(text.contains("Late-night friction"))
        assertTrue(text.contains("Never recite it back"))
    }

    @Test
    fun callPromptIsSpokenNotMarkdownAndDisablesGenerativeUi() {
        val prompt = buildSystemPrompt(
            isLocal = false,
            memoryContext = "Saved context",
            outputLanguage = "en",
            feature = THERAPIST_CALL_FEATURE,
            therapist = defaultTherapists.first(),
            includeGenerativeUi = false
        )
        assertTrue(prompt.contains("live voice call"))
        assertTrue(prompt.lowercase().contains("never headings, bullets, markdown"))
        assertTrue(!prompt.contains("steady.v1"))
        assertTrue(prompt.contains("Saved context"))
    }

    @Test
    fun therapistCallIsWiredIntoCoach() {
        val app = File("src/main/java/com/steadyinthestorm/app/ui/SteadyApp.kt").readText()
        val coach = File("src/main/java/com/steadyinthestorm/app/ui/screens/CoachScreen.kt").readText()
        val overlay = File("src/main/java/com/steadyinthestorm/app/ui/screens/TherapistCallOverlay.kt").readText()
        assertTrue(app.contains("TherapistCallOverlay("))
        assertTrue(app.contains("TherapistCallContext.build("))
        assertTrue(coach.contains("Speak to Therapist"))
        assertTrue(overlay.contains("rememberVoiceInput("))
        assertTrue(overlay.contains("tts.speak(reply)"))
        assertTrue(overlay.contains("VoiceTextField("))
        assertTrue(overlay.contains("VoiceTextField("))
        assertTrue(overlay.contains("Type a message..."))
        assertTrue(overlay.contains("WindowInsets.ime"))
        assertTrue(overlay.contains("ImeAction.Send"))
        assertTrue(overlay.contains("sendUserText("))
        assertTrue(overlay.contains("statusBarsPadding()"))
        assertTrue(overlay.contains("navigationBarsPadding()"))
        assertTrue(overlay.contains("BackHandler"))
        assertTrue(overlay.contains("onClick = { onOrbTap() }"))
        assertTrue(overlay.contains("onOrbTap"))
    }
}
