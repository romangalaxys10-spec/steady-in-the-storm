package com.steadyinthestorm.app.ai

import com.steadyinthestorm.app.data.Audit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SteadyInsightsTest {

    private fun audit(day: String, tone: Boolean = true) = Audit(
        date = day, tone = tone, oneshot = true, freeze = false, jade = tone, note = ""
    )

    private fun memory(category: String, content: String) = MemoryEntry(
        id = 1, category = category, content = content, source = "Manual",
        createdAt = 0, updatedAt = 0, pinned = false
    )

    @Test
    fun computesStreakToneWinsAndTopTrigger() {
        val today = "2027-01-10"
        val audits = mapOf(
            "2027-01-10" to audit("2027-01-10", tone = true),
            "2027-01-09" to audit("2027-01-09", tone = true),
            "2027-01-08" to audit("2027-01-08", tone = false),
            "2026-12-20" to audit("2026-12-20", tone = true)
        )
        val memories = listOf(
            memory("Triggers", "Money after 10pm"),
            memory("Triggers", "Money after 10pm"),
            memory("Triggers", "Criticism about chores"),
            memory("About me", "I value calm mornings")
        )
        val summary = SteadyInsights.summarize(audits, memories, today)
        assertEquals(3, summary.streakDays)
        assertEquals(2, summary.toneWinsThisWeek)
        assertEquals(3, summary.daysLoggedThisWeek)
        assertEquals(7, summary.lastSevenDays.size)
        assertEquals("Money after 10pm", summary.topTrigger)
        assertTrue(summary.encouragement.contains("steady habit"))
    }

    @Test
    fun emptyHistoryGivesGentleStart() {
        val summary = SteadyInsights.summarize(emptyMap(), emptyList(), "2027-01-10")
        assertEquals(0, summary.streakDays)
        assertEquals(null, summary.topTrigger)
        assertTrue(summary.encouragement.contains("start"))
    }

    @Test
    fun threeNewFeaturesAreWired() {
        val screens = File("src/main/java/com/steadyinthestorm/app/ui/screens")
        val ui = File("src/main/java/com/steadyinthestorm/app/ui")
        assertTrue(File(screens, "ResetOverlay.kt").exists())
        assertTrue(File(screens, "SteadySummaryCard.kt").exists())
        assertTrue(File(ui, "SpeechPlayback.kt").exists())
        assertTrue(File(screens, "SosScreen.kt").readText().contains("ResetOverlay("))
        assertTrue(File(screens, "DailyLoopScreen.kt").readText().contains("SteadySummaryCard("))
        assertTrue(File(screens, "CoachScreen.kt").readText().contains("ListenButton("))
        assertTrue(File(screens, "CoachChatPanel.kt").readText().contains("ListenIconButton("))
    }
}
