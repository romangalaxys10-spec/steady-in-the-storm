package com.steadyinthestorm.app.ai

import com.steadyinthestorm.app.data.Audit
import com.steadyinthestorm.app.data.Morning

data class CallContextInput(
    val memories: List<MemoryEntry>,
    val recentMessages: List<ChatMessage>,
    val insights: List<AiInsight>,
    val toolboxTitles: List<String>,
    val recentAudits: List<Pair<String, Audit>>,
    val recentMornings: List<Pair<String, Morning>>,
    val therapist: Therapist?,
    val language: String,
    val limitChars: Int = 4200
)

object TherapistCallContext {
    fun build(input: CallContextInput): String = buildString {
        input.therapist?.let {
            append("Active therapist on this call: ").append(it.name).append(" (").append(it.role).append(")\n")
        }
        append("App language: ").append(input.language).append("\n")

        if (input.memories.isNotEmpty()) {
            append("\nSaved memories (use naturally, do not list them):\n")
            append(buildMemoryContext(input.memories.take(12), 1100))
            append("\n")
        }
        if (input.recentMessages.isNotEmpty()) {
            append("\nRecent coaching chat turns:\n")
            input.recentMessages.takeLast(8).forEach { message ->
                val speaker = if (message.role == "user") "User" else
                    message.therapistName.ifBlank { "Coach" }
                append("- ").append(speaker).append(": ")
                    .append(message.content.replace("\n", " ").take(220)).append("\n")
            }
        }
        if (input.insights.isNotEmpty()) {
            append("\nRecent saved guidance:\n")
            input.insights.take(3).forEach { insight ->
                append("- ").append(insight.title).append(": ")
                    .append(insight.content.replace("\n", " ").take(220)).append("\n")
            }
        }
        if (input.toolboxTitles.isNotEmpty()) {
            append("\nUser's toolbox items: ")
                .append(input.toolboxTitles.take(8).joinToString("; ")).append("\n")
        }
        if (input.recentAudits.isNotEmpty()) {
            append("\nRecent daily checks:\n")
            input.recentAudits.take(3).forEach { (date, audit) ->
                append("- ").append(date).append(": tone=").append(audit.tone)
                    .append(", one-shot=").append(audit.oneshot)
                    .append(", freeze=").append(audit.freeze)
                    .append(", zero-JADE=").append(audit.jade)
                    .append(if (audit.note.isNotBlank()) ", note=" + audit.note.take(120) else "")
                    .append("\n")
            }
        }
        if (input.recentMornings.isNotEmpty()) {
            append("\nRecent morning plans:\n")
            input.recentMornings.take(2).forEach { (date, morning) ->
                append("- ").append(date).append(": if ").append(morning.friction.take(100))
                    .append(" then ").append(morning.anchor.take(100)).append("\n")
            }
        }
        append("\nUse this context if it helps. Never recite it back or say you read app records.")
    }.take(input.limitChars).trim()
}
