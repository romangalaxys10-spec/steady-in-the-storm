package com.steadyinthestorm.app.data

import android.content.Context
import com.steadyinthestorm.app.BuildConfig
import com.steadyinthestorm.app.ai.AiInsight
import com.steadyinthestorm.app.ai.AiSettingsStore
import com.steadyinthestorm.app.ai.AppDatabase
import com.steadyinthestorm.app.ai.ChatMessage
import com.steadyinthestorm.app.ai.Conversation
import com.steadyinthestorm.app.ai.MemoryEntry
import com.steadyinthestorm.app.ai.Therapist
import com.steadyinthestorm.app.ai.ToolboxItem
import com.steadyinthestorm.app.ai.defaultTherapists
import com.steadyinthestorm.app.ai.normalizeMemoryText
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

const val BACKUP_FORMAT = "steady-in-the-storm-backup"
const val BACKUP_VERSION = 1

data class BackupPreview(
    val json: JSONObject,
    val exportedAt: String,
    val appVersion: String,
    val conversations: Int,
    val messages: Int,
    val memories: Int,
    val insights: Int,
    val therapists: Int,
    val toolbox: Int,
    val includesApiKeys: Boolean
)

data class RestoreResult(
    val conversations: Int,
    val messages: Int,
    val memories: Int,
    val insights: Int,
    val therapists: Int,
    val toolbox: Int
)

class BackupManager(
    context: Context,
    private val db: AppDatabase,
    private val store: Store,
    private val aiPrefs: AiSettingsStore
) {
    private val appContext = context.applicationContext

    fun buildBackup(includeApiKeys: Boolean): String {
        val data = JSONObject()

        val conversationsArray = JSONArray()
        var messageCount = 0
        db.conversations().forEach { conversation ->
            val messages = db.messages(conversation.id)
            messageCount += messages.size
            val messageArray = JSONArray()
            messages.forEach { message ->
                messageArray.put(
                    JSONObject()
                        .put("role", message.role)
                        .put("content", message.content)
                        .put("createdAt", message.createdAt)
                        .put("therapistId", message.therapistId)
                        .put("therapistName", message.therapistName)
                )
            }
            conversationsArray.put(
                JSONObject()
                    .put("title", conversation.title)
                    .put("createdAt", conversation.createdAt)
                    .put("updatedAt", conversation.updatedAt)
                    .put("mode", conversation.mode)
                    .put("therapistIds", conversation.therapistIds)
                    .put("messages", messageArray)
            )
        }
        data.put("conversations", conversationsArray)

        val memoriesArray = JSONArray()
        db.memories().forEach { memory ->
            memoriesArray.put(
                JSONObject()
                    .put("category", memory.category)
                    .put("content", memory.content)
                    .put("source", memory.source)
                    .put("createdAt", memory.createdAt)
                    .put("updatedAt", memory.updatedAt)
                    .put("pinned", memory.pinned)
            )
        }
        data.put("memories", memoriesArray)

        val insightsArray = JSONArray()
        db.insights().forEach { insight ->
            insightsArray.put(
                JSONObject()
                    .put("kind", insight.kind)
                    .put("title", insight.title)
                    .put("situation", insight.situation)
                    .put("content", insight.content)
                    .put("createdAt", insight.createdAt)
            )
        }
        data.put("insights", insightsArray)

        val therapistsArray = JSONArray()
        db.therapists().forEach { therapist ->
            therapistsArray.put(
                JSONObject()
                    .put("id", therapist.id)
                    .put("name", therapist.name)
                    .put("role", therapist.role)
                    .put("description", therapist.description)
                    .put("prompt", therapist.prompt)
                    .put("emoji", therapist.emoji)
                    .put("createdAt", therapist.createdAt)
                    .put("updatedAt", therapist.updatedAt)
            )
        }
        data.put("therapists", therapistsArray)

        val toolboxArray = JSONArray()
        db.toolboxItems().forEach { item ->
            toolboxArray.put(
                JSONObject()
                    .put("id", item.id)
                    .put("kind", item.kind)
                    .put("title", item.title)
                    .put("situation", item.situation)
                    .put("content", item.content)
                    .put("tags", item.tags)
                    .put("source", item.source)
                    .put("language", item.language)
                    .put("useCount", item.useCount)
                    .put("lastUsedAt", item.lastUsedAt)
                    .put("createdAt", item.createdAt)
                    .put("updatedAt", item.updatedAt)
            )
        }
        data.put("toolbox", toolboxArray)

        val aiSettings = aiPrefs.exportSettings(includeApiKeys)
        data.put("settings", store.exportSettings())
        data.put("ai", aiSettings)

        val root = JSONObject()
            .put("format", BACKUP_FORMAT)
            .put("version", BACKUP_VERSION)
            .put("exportedAt", Instant.now().toString())
            .put("appVersion", BuildConfig.VERSION_NAME)
            .put("excludedApiKeys", !includeApiKeys)
            .put("data", data)
        return root.toString(2)
    }

    fun parseBackup(raw: String): BackupPreview {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) throw IllegalArgumentException("The backup file is empty.")
        val json = try {
            JSONObject(trimmed)
        } catch (e: Exception) {
            throw IllegalArgumentException("This file is not a valid Steady backup.")
        }
        val format = json.optString("format")
        if (format != BACKUP_FORMAT) {
            throw IllegalArgumentException("This file is not a Steady in the Storm backup.")
        }
        val data = json.optJSONObject("data") ?: throw IllegalArgumentException("The backup has no data section.")
        val conversations = data.optJSONArray("conversations") ?: JSONArray()
        val messages = countMessages(conversations)
        val memories = data.optJSONArray("memories")?.length() ?: 0
        val insights = data.optJSONArray("insights")?.length() ?: 0
        val therapists = data.optJSONArray("therapists")?.length() ?: 0
        val toolbox = data.optJSONArray("toolbox")?.length() ?: 0
        val ai = data.optJSONObject("ai")
        val includesKeys = if (ai != null) {
            val providers = ai.optJSONArray("providers") ?: JSONArray()
            (0 until providers.length()).any { i ->
                providers.optJSONObject(i)?.optString("apiKey").orEmpty().isNotBlank()
            }
        } else {
            false
        }
        return BackupPreview(
            json = json,
            exportedAt = json.optString("exportedAt"),
            appVersion = json.optString("appVersion"),
            conversations = conversations.length(),
            messages = messages,
            memories = memories,
            insights = insights,
            therapists = therapists,
            toolbox = toolbox,
            includesApiKeys = includesKeys
        )
    }

    private fun countMessages(conversations: JSONArray): Int {
        var total = 0
        for (i in 0 until conversations.length()) {
            val conv = conversations.optJSONObject(i) ?: continue
            total += conv.optJSONArray("messages")?.length() ?: 0
        }
        return total
    }

    fun applyBackup(preview: BackupPreview, replace: Boolean): RestoreResult {
        val data = preview.json.optJSONObject("data") ?: JSONObject()

        data.optJSONObject("settings")?.let { store.importSettings(it, replace) }
        data.optJSONObject("ai")?.let { aiPrefs.importSettings(it, replace) }

        if (replace) {
            db.clearAllPersonalData()
            db.clearTherapists()
        }

        val existingMemories = db.memories()
        val existingMemoryKeys = existingMemories.map { normalizeMemoryText(it.content) }.toMutableSet()
        val existingInsights = db.insights()
        val existingInsightKeys = existingInsights.map { "${it.kind}|${it.title}|${it.content}" }.toMutableSet()
        val existingConversations = db.conversations()
        val existingConversationKeys = existingConversations.map { "${it.title}|${it.createdAt}" }.toMutableSet()
        val existingTherapists = db.therapists().map { it.id }.toMutableSet()
        val existingToolbox = db.toolboxItems()
        val existingToolboxKeys = existingToolbox.map { "${it.kind}|${it.title.lowercase()}|${normalizeMemoryText(it.content)}" }.toMutableSet()

        var conversationsImported = 0
        var messagesImported = 0

        data.optJSONArray("conversations")?.let { array ->
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val title = obj.optString("title", "Conversation").ifBlank { "Conversation" }
                val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                val convKey = "$title|$createdAt"
                if (!replace && convKey in existingConversationKeys) continue
                val messagesArray = obj.optJSONArray("messages") ?: JSONArray()
                val mode = obj.optString("mode", "single").ifBlank { "single" }
                val therapistIds = obj.optString("therapistIds", "")
                    .split(",").map { it.trim() }.filter { it.isNotBlank() }
                val newConversationId = db.createConversation(title, mode, therapistIds)
                conversationsImported++
                existingConversationKeys.add(convKey)
                for (j in 0 until messagesArray.length()) {
                    val message = messagesArray.optJSONObject(j) ?: continue
                    val role = message.optString("role", "user").let { if (it == "assistant") "assistant" else "user" }
                    val content = message.optString("content")
                    if (content.isBlank()) continue
                    db.addMessageWithTime(
                        newConversationId,
                        role,
                        content,
                        message.optLong("createdAt", createdAt),
                        message.optString("therapistId"),
                        message.optString("therapistName")
                    )
                    messagesImported++
                }
            }
        }

        var memoriesImported = 0
        data.optJSONArray("memories")?.let { array ->
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val content = obj.optString("content").trim()
                if (content.isBlank()) continue
                val key = normalizeMemoryText(content)
                if (!replace && key in existingMemoryKeys) continue
                db.addMemoryWithTimes(
                    category = obj.optString("category", "About me"),
                    content = content,
                    source = obj.optString("source", "Restored"),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                    pinned = obj.optBoolean("pinned", false)
                )
                existingMemoryKeys.add(key)
                memoriesImported++
            }
        }

        var insightsImported = 0
        data.optJSONArray("insights")?.let { array ->
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val title = obj.optString("title").trim()
                val content = obj.optString("content").trim()
                if (title.isBlank() || content.isBlank()) continue
                val kind = obj.optString("kind", "Saved")
                val key = "$kind|$title|$content"
                if (!replace && key in existingInsightKeys) continue
                db.addInsightWithTime(
                    kind = kind,
                    title = title,
                    situation = obj.optString("situation"),
                    content = content,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                existingInsightKeys.add(key)
                insightsImported++
            }
        }

        var therapistsImported = 0
        data.optJSONArray("therapists")?.let { array ->
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").ifBlank { "th-restored-${System.currentTimeMillis()}-$i" }
                val name = obj.optString("name").trim()
                val role = obj.optString("role").trim()
                if (name.isBlank() || role.isBlank()) continue
                if (!replace && id in existingTherapists) continue
                db.saveTherapist(
                    Therapist(
                        id = id,
                        name = name,
                        role = role,
                        description = obj.optString("description"),
                        prompt = obj.optString("prompt"),
                        emoji = obj.optString("emoji", "🧭"),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                    ),
                    replace = true
                )
                existingTherapists.add(id)
                therapistsImported++
            }
        }
        if (db.therapists().isEmpty()) {
            defaultTherapists.forEach { db.saveTherapist(it, replace = false) }
        }

        var toolboxImported = 0
        data.optJSONArray("toolbox")?.let { array ->
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val title = obj.optString("title").trim()
                val content = obj.optString("content").trim()
                if (title.isBlank() || content.isBlank()) continue
                val kind = obj.optString("kind", "suggestion")
                val key = "$kind|${title.lowercase()}|${normalizeMemoryText(content)}"
                if (!replace && key in existingToolboxKeys) continue
                db.saveToolboxItem(
                    ToolboxItem(
                        id = obj.optString("id").ifBlank { "tb-restored-${System.currentTimeMillis()}-$i" },
                        kind = kind,
                        title = title,
                        situation = obj.optString("situation"),
                        content = content,
                        tags = obj.optString("tags"),
                        source = obj.optString("source", "Restored"),
                        language = obj.optString("language", "en"),
                        useCount = obj.optInt("useCount", 0),
                        lastUsedAt = obj.optLong("lastUsedAt", 0L),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                    ),
                    replace = true
                )
                existingToolboxKeys.add(key)
                toolboxImported++
            }
        }

        return RestoreResult(
            conversations = conversationsImported,
            messages = messagesImported,
            memories = memoriesImported,
            insights = insightsImported,
            therapists = therapistsImported,
            toolbox = toolboxImported
        )
    }
}
