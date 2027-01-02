package com.steadyinthestorm.app.ui

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SteadyDotProofTest {

    private fun source(relative: String): String =
        File("src/main/java/com/steadyinthestorm/app/$relative").readText()

    @Test
    fun presenceIsDrawnNotAStockAvatar() {
        val dot = source("ui/SteadyDot.kt")
        assertTrue(dot.contains("fun SteadyDot("))
        assertTrue(dot.contains("enum class DotMood"))
        assertTrue(dot.contains("pebblePath("))
        assertTrue(dot.contains("eyeOpen"))
        assertTrue(dot.contains("TypingDots("))
    }

    @Test
    fun coachChatUsesPresencePillComposerAndClocks() {
        val chat = source("ui/screens/CoachChatPanel.kt")
        assertTrue(chat.contains("SteadyDot("))
        assertTrue(chat.contains("DotCircleButton("))
        assertTrue(chat.contains("Message \$dotName"))
        assertTrue(chat.contains("chatClockLabel("))
        assertTrue(chat.contains("pill = true"))
        assertTrue(chat.contains("DotMood.THINKING"))
        assertTrue(chat.contains("VoiceTextField("))
        assertTrue(chat.contains("ListenIconButton("))
        assertTrue(chat.contains("SteadySurface("))
        assertTrue(chat.contains("TypingDots("))
    }

    @Test
    fun therapistCallUsesTheSamePresence() {
        val call = source("ui/screens/TherapistCallOverlay.kt")
        assertTrue(call.contains("SteadyDot("))
        assertTrue(call.contains("DotMood.LISTENING"))
        assertTrue(call.contains("DotMood.SPEAKING"))
        assertTrue(call.contains("onClick = { onOrbTap() }"))
        assertTrue(call.contains("onOrbTap"))
        assertTrue(call.contains("VoiceTextField("))
        assertTrue(call.contains("Type a message..."))
        assertTrue(call.contains("statusBarsPadding()"))
        assertTrue(call.contains("navigationBarsPadding()"))
        assertTrue(call.contains("BackHandler"))
    }
}
