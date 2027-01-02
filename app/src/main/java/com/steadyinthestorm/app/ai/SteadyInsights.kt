package com.steadyinthestorm.app.ai

import com.steadyinthestorm.app.data.Audit
import com.steadyinthestorm.app.data.todayKey
import java.time.LocalDate

data class SteadySummary(
    val streakDays: Int,
    val toneWinsThisWeek: Int,
    val daysLoggedThisWeek: Int,
    val lastSevenDays: List<Boolean>,
    val topTrigger: String?,
    val encouragement: String
)

object SteadyInsights {
    fun summarize(
        audits: Map<String, Audit>,
        memories: List<MemoryEntry>,
        today: String = todayKey()
    ): SteadySummary {
        val todayDate = runCatching { LocalDate.parse(today) }.getOrDefault(LocalDate.now())
        val lastSeven = (6 downTo 0).map { todayDate.minusDays(it.toLong()).toString() }
        val daysLogged = lastSeven.count { audits.containsKey(it) }
        val toneWins = lastSeven.count { audits[it]?.tone == true }

        var streak = 0
        var cursor = if (audits.containsKey(today)) todayDate else todayDate.minusDays(1)
        while (audits.containsKey(cursor.toString())) {
            streak++
            cursor = cursor.minusDays(1)
        }

        val topTrigger = memories
            .filter { it.category.equals("Triggers", ignoreCase = true) && it.content.isNotBlank() }
            .groupBy { it.content.trim().take(90) }
            .maxByOrNull { it.value.size }?.key
            ?: memories.firstOrNull { it.content.isNotBlank() }?.content?.trim()?.take(90)

        val encouragement = when {
            streak >= 3 -> "You're building a steady habit."
            streak == 0 -> "One check-in is enough to start."
            else -> "Small steps count. Keep going."
        }
        return SteadySummary(
            streakDays = streak,
            toneWinsThisWeek = toneWins,
            daysLoggedThisWeek = daysLogged,
            lastSevenDays = lastSeven.map { audits.containsKey(it) },
            topTrigger = topTrigger,
            encouragement = encouragement
        )
    }
}
