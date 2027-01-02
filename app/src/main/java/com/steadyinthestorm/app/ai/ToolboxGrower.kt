package com.steadyinthestorm.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Turns recent context into new toolbox items using the active AI model.
 * All failures are handled by callers; this file only contains generation and storage helpers.
 */
object ToolboxGrower {

    suspend fun growWithAi(
        ai: AiExecutor,
        db: AppDatabase,
        extraContext: String = "",
        maxItems: Int = 5
    ): List<ToolboxItem> {
        val existing = withContext(Dispatchers.IO) { db.toolboxItems() }
        val context = buildContext(db, existing, extraContext, local = ai.isLocal)
            .take(if (ai.isLocal) 1200 else 2600)
        val system = systemPrompt(
            ai = ai,
            feature = TOOLBOX_GROW_FEATURE,
            localFeature = TOOLBOX_GROW_FEATURE_LOCAL,
            includeMemory = true,
            humanVoice = false,
            includeBase = false
        )
        var drafts = generateDrafts(
            ai = ai,
            system = system,
            userMessage = context,
            maxTokens = if (ai.isLocal) 800 else 4096
        )
        if (drafts.isEmpty() && !ai.isLocal) {
            // Fall back to a shorter prompt and a smaller batch before giving up.
            val lean = buildContext(db, existing, extraContext, local = false).take(1400)
            drafts = generateDrafts(
                ai = ai,
                system = system,
                userMessage = "Suggest 2 specific toolbox items from this context. Return a JSON array only.\n\n$lean",
                maxTokens = 4096
            )
        }
        return saveDrafts(db, drafts, existing, source = "AI grown", language = ai.outputLanguage, maxItems = maxItems)
    }

    suspend fun autoGrowFromExchange(
        ai: AiExecutor,
        db: AppDatabase,
        userText: String,
        assistantText: String
    ): List<ToolboxItem> {
        if (ai.isLocal) return emptyList()
        val existing = withContext(Dispatchers.IO) { db.toolboxItems() }
        val titles = existing.take(40).joinToString("; ") { it.title }
        val context = buildString {
            append("Existing toolbox titles (do not duplicate): ").append(titles.ifBlank { "none" })
            append("\n\nRecent exchange:\n")
            append("User: ").append(userText.trim().take(1000))
            append("\n\nCoach: ").append(assistantText.trim().take(1500))
            append("\n\nReturn [] if nothing reusable is present, or a JSON array with one new item.")
        }
        val system = systemPrompt(
            ai = ai,
            feature = TOOLBOX_AUTO_FEATURE,
            localFeature = TOOLBOX_AUTO_FEATURE,
            includeMemory = false,
            humanVoice = false,
            includeBase = false
        )
        val drafts = generateDrafts(ai, system, context, maxTokens = 2048)
        return saveDrafts(db, drafts, existing, source = "AI auto", language = ai.outputLanguage, maxItems = 1)
    }

    private suspend fun generateDrafts(
        ai: AiExecutor,
        system: String,
        userMessage: String,
        maxTokens: Int
    ): List<ToolboxDraft> = try {
        val reply = ai.generate(
            systemPrompt = system,
            messages = listOf(AiMessage("user", userMessage)),
            maxTokens = maxTokens,
            temperature = 0.5f
        ).trim()
        parseToolboxDrafts(reply)
    } catch (e: Exception) {
        val message = e.message.orEmpty().lowercase(Locale.US)
        if (message.contains("cut off") || message.contains("empty") || message.startsWith("http 400")) {
            emptyList()
        } else {
            throw e
        }
    }

    suspend fun saveManualDraft(
        db: AppDatabase,
        draft: ToolboxDraft,
        source: String = "Manual",
        language: String = "en"
    ): ToolboxItem? {
        val existing = withContext(Dispatchers.IO) { db.toolboxItems() }
        return saveDrafts(db, listOf(draft), existing, source, language, maxItems = 1).firstOrNull()
    }

    private suspend fun saveDrafts(
        db: AppDatabase,
        drafts: List<ToolboxDraft>,
        existing: List<ToolboxItem>,
        source: String,
        language: String,
        maxItems: Int
    ): List<ToolboxItem> {
        if (drafts.isEmpty()) return emptyList()
        val normalizedTitles = existing.map { it.title.trim().lowercase(Locale.US) }.toMutableSet()
        val normalizedContents = existing.map { normalizeMemoryText(it.content) }.toMutableSet()
        val saved = mutableListOf<ToolboxItem>()
        val now = System.currentTimeMillis()
        for ((index, draft) in drafts.withIndex()) {
            if (saved.size >= maxItems) break
            val title = draft.title.trim().take(100)
            val content = draft.content.trim().take(2400)
            if (title.length < 3 || content.length < 8) continue
            val titleKey = title.lowercase(Locale.US)
            val contentKey = normalizeMemoryText(content)
            if (titleKey in normalizedTitles || contentKey in normalizedContents) continue
            val item = ToolboxItem(
                id = "tb-${now}-${index}-${(100..999).random()}",
                kind = ToolboxKind.normalize(draft.kind),
                title = title,
                situation = draft.situation.trim().take(400),
                content = content,
                source = source,
                language = language.ifBlank { "en" },
                createdAt = now + index,
                updatedAt = now + index
            )
            withContext(Dispatchers.IO) { db.saveToolboxItem(item) }
            normalizedTitles.add(titleKey)
            normalizedContents.add(contentKey)
            saved.add(item)
        }
        return saved
    }

    private fun buildContext(
        db: AppDatabase,
        existing: List<ToolboxItem>,
        extraContext: String,
        local: Boolean
    ): String {
        val limit = if (local) 1200 else 4500
        val builder = StringBuilder()
        builder.append("Existing toolbox titles (do not duplicate): ")
        builder.append(existing.take(40).joinToString("; ") { it.title }.ifBlank { "none" })
        builder.append("\n")

        val memories = db.memories().take(if (local) 6 else 14)
        if (memories.isNotEmpty()) {
            builder.append("\nUser memories:\n")
            memories.forEach { builder.append("- [").append(it.category).append("] ").append(it.content.take(160)).append("\n") }
        }

        val insights = db.insights().take(if (local) 2 else 5)
        if (insights.isNotEmpty()) {
            builder.append("\nRecent saved guidance:\n")
            insights.forEach { builder.append("- ").append(it.kind).append(": ").append(it.title).append(" — ").append(it.content.replace("\n", " ").take(220)).append("\n") }
        }

        val conversations = db.conversations().take(if (local) 1 else 3)
        if (conversations.isNotEmpty()) {
            builder.append("\nRecent chat turns:\n")
            conversations.forEach { conversation ->
                val messages = db.messages(conversation.id).takeLast(if (local) 2 else 4)
                if (messages.isNotEmpty()) {
                    builder.append("Conversation ").append(conversation.title).append(":\n")
                    messages.forEach { message ->
                        val who = if (message.role == "user") "User" else (message.therapistName.ifBlank { "Coach" })
                        builder.append("- ").append(who).append(": ").append(message.content.replace("\n", " ").take(200)).append("\n")
                    }
                }
            }
        }

        if (extraContext.isNotBlank()) {
            builder.append("\nExtra context:\n").append(extraContext.trim().take(1200)).append("\n")
        }
        builder.append("\nGenerate toolbox items that fit this user and situation now.")
        return builder.toString().take(limit)
    }
}
