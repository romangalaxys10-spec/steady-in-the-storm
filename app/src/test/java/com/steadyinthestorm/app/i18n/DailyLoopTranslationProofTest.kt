package com.steadyinthestorm.app.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DailyLoopTranslationProofTest {

    private val keys = listOf(
        "Today's 2-minute loop",
        "One tap now. One tap tonight.",
        "Why this helps",
        "STEP 1 OF 2",
        "STEP 2 OF 2",
        "What might set you off today?",
        "Tap one. That's it.",
        "What will your body do?",
        "Save my plan",
        "Next: Evening check",
        "How did today go?",
        "Kept my tone",
        "Save tonight's check",
        "Saved. Both steps done today",
        "See past days",
        "0 of 2 done today",
        "1 of 2 done today",
        "2 of 2 done today",
        "I need help now",
        "Add details (optional)",
        "Get a plan now",
        "What happened?",
        "Who should help?",
        "Everything else",
        "All tools",
        "Save memory",
        "Choose category",
        "Use this provider",
        "Delete this provider? Tap to confirm",
        "Save or load a file",
        "Privacy & data",
        "Change coach",
        "Voice input",
        "Stop listening",
        "Microphone permission is needed for voice input.",
        "Attach file",
        "Remove attachment",
        "Reading file...",
        "Up to 3 files at once",
        "30-SECOND RESET",
        "One breath at a time.",
        "Breathe in",
        "Exhale slowly",
        "I'm ready",
        "Day steady streak",
        "Listen",
        "Voice for this language is not installed.",
        "2 of 2 done. That counts.",
        "A quiet place for hard moments.",
        "No account. Works offline. Your words stay on this phone.",
        "Choose your language",
        "What brings you here?",
        "Calm down fast",
        "Say the right thing",
        "See the pattern",
        "Build a steady habit",
        "Your space is ready.",
        "Open my space",
        "SPEAK TO THERAPIST",
        "Listening...",
        "Hands-free: on",
        "Copy transcript",
        "Type a message..."
    )

    @Test
    fun englishKeepsOriginalText() {
        val strings = AppStrings("en")
        for (key in keys) assertEquals(key, strings.t(key))
    }

    @Test
    fun everyNonEnglishLanguageTranslatesTheNewFlow() {
        for (code in listOf("ru", "he", "ar", "uk", "ka")) {
            val strings = AppStrings(code)
            for (key in keys) {
                assertNotEquals("Missing $code translation for '$key'", key, strings.t(key))
            }
        }
    }
}
