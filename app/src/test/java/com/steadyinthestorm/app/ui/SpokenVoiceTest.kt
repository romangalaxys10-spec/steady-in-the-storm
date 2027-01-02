package com.steadyinthestorm.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpokenVoiceTest {

    @Test
    fun stripsMarkdownEmojiAndUrls() {
        val raw = "**Stop.** Read this https://x.co/abc 🙂 and `code` #tag"
        val out = spokenText(raw, english = true)
        assertFalse(out.contains("*"))
        assertFalse(out.contains("https"))
        assertFalse(out.contains("🙂"))
        assertFalse(out.contains("`"))
        assertTrue(out.contains("Stop."))
    }

    @Test
    fun expandsEnglishAbbreviations() {
        assertEquals("for example", spokenText("e.g.", english = true))
        assertEquals("that is", spokenText("i.e.", english = true))
        assertEquals("e.g.", spokenText("e.g.", english = false))
    }

    @Test
    fun splitsIntoSentences() {
        val chunks = spokenChunks("Breathe. Name the feeling. Then say one sentence.")
        assertEquals(3, chunks.size)
        assertEquals("Breathe.", chunks[0])
        assertEquals("Then say one sentence.", chunks[2])
    }

    @Test
    fun capsRunawaySentenceCounts() {
        val text = (1..40).joinToString(" ") { "Sentence $it." }
        val chunks = spokenChunks(text)
        assertTrue(chunks.size <= 12)
        assertTrue(chunks.last().endsWith("Sentence 40."))
    }

    @Test
    fun keepsCalmProsodyConstants() {
        // Slightly slower than default, slightly brighter pitch: a calm phone voice.
        assertTrue(SPEAK_RATE in 0.90f..1.0f)
        assertTrue(SPEAK_PITCH in 1.0f..1.15f)
        assertTrue(SENTENCE_PAUSE_MS in 80..400)
    }
}
