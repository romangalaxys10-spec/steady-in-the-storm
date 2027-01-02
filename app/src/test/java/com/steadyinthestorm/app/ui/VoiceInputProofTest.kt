package com.steadyinthestorm.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class VoiceInputProofTest {

    @Test
    fun speechLocaleMatchesSupportedAppLanguages() {
        assertEquals("en-US", speechLocale("en"))
        assertEquals("ru-RU", speechLocale("ru"))
        assertEquals("he-IL", speechLocale("he"))
        assertEquals("ar-SA", speechLocale("ar"))
        assertEquals("uk-UA", speechLocale("uk"))
        assertEquals("ka-GE", speechLocale("ka"))
        assertEquals("en-US", speechLocale("both"))
    }

    @Test
    fun manifestDeclaresMicrophoneAndRecognitionService() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertTrue(manifest.contains("android.permission.RECORD_AUDIO"))
        assertTrue(manifest.contains("android.speech.RecognitionService"))
    }

    @Test
    fun mainTextFieldsUseVoiceInput() {
        val dir = File("src/main/java/com/steadyinthestorm/app/ui/screens")
        for (name in listOf("CoachChatPanel.kt", "CoachToolPanels.kt", "MemoryScreen.kt", "DailyLoopScreen.kt")) {
            val source = File(dir, name).readText()
            assertTrue("$name should expose voice input", source.contains("VoiceTextField("))
        }
    }
}
