package com.steadyinthestorm.app.ai

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase(context: Context) : SQLiteOpenHelper(context.applicationContext, "steady_memory.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE conversations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                mode TEXT NOT NULL DEFAULT 'single',
                therapist_ids TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                conversation_id INTEGER NOT NULL,
                role TEXT NOT NULL,
                content TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                therapist_id TEXT NOT NULL DEFAULT '',
                therapist_name TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE memories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                category TEXT NOT NULL,
                content TEXT NOT NULL,
                source TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                pinned INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE insights (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                kind TEXT NOT NULL,
                title TEXT NOT NULL,
                situation TEXT NOT NULL,
                content TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE therapists (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                role TEXT NOT NULL,
                description TEXT NOT NULL DEFAULT '',
                prompt TEXT NOT NULL DEFAULT '',
                emoji TEXT NOT NULL DEFAULT '🧭',
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE toolbox_items (
                id TEXT PRIMARY KEY,
                kind TEXT NOT NULL,
                title TEXT NOT NULL,
                situation TEXT NOT NULL DEFAULT '',
                content TEXT NOT NULL,
                tags TEXT NOT NULL DEFAULT '',
                source TEXT NOT NULL DEFAULT 'Manual',
                language TEXT NOT NULL DEFAULT 'en',
                use_count INTEGER NOT NULL DEFAULT 0,
                last_used_at INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_messages_conversation ON messages(conversation_id)")
        seedDefaults(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE conversations ADD COLUMN mode TEXT NOT NULL DEFAULT 'single'")
            db.execSQL("ALTER TABLE conversations ADD COLUMN therapist_ids TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE messages ADD COLUMN therapist_id TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE messages ADD COLUMN therapist_name TEXT NOT NULL DEFAULT ''")
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS therapists (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    role TEXT NOT NULL,
                    description TEXT NOT NULL DEFAULT '',
                    prompt TEXT NOT NULL DEFAULT '',
                    emoji TEXT NOT NULL DEFAULT '🧭',
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS toolbox_items (
                    id TEXT PRIMARY KEY,
                    kind TEXT NOT NULL,
                    title TEXT NOT NULL,
                    situation TEXT NOT NULL DEFAULT '',
                    content TEXT NOT NULL,
                    tags TEXT NOT NULL DEFAULT '',
                    source TEXT NOT NULL DEFAULT 'Manual',
                    language TEXT NOT NULL DEFAULT 'en',
                    use_count INTEGER NOT NULL DEFAULT 0,
                    last_used_at INTEGER NOT NULL DEFAULT 0,
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            seedDefaults(db)
        }
    }

    private fun seedDefaults(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val therapistCount = db.rawQuery("SELECT COUNT(*) FROM therapists", null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
        if (therapistCount == 0) {
            defaultTherapists.forEachIndexed { index, therapist ->
                val createdAt = now - (defaultTherapists.size - index) * 1000L
                db.insertWithOnConflict(
                    "therapists",
                    null,
                    ContentValues().apply {
                        put("id", therapist.id)
                        put("name", therapist.name)
                        put("role", therapist.role)
                        put("description", therapist.description)
                        put("prompt", therapist.prompt)
                        put("emoji", therapist.emoji)
                        put("created_at", createdAt)
                        put("updated_at", createdAt)
                    },
                    SQLiteDatabase.CONFLICT_IGNORE
                )
            }
        }
        val toolboxCount = db.rawQuery("SELECT COUNT(*) FROM toolbox_items", null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
        if (toolboxCount == 0) {
            defaultToolboxItems.forEachIndexed { index, item ->
                val createdAt = now - (defaultToolboxItems.size - index) * 1000L
                db.insertWithOnConflict(
                    "toolbox_items",
                    null,
                    ContentValues().apply {
                        put("id", item.id)
                        put("kind", item.kind)
                        put("title", item.title)
                        put("situation", item.situation)
                        put("content", item.content)
                        put("tags", item.tags)
                        put("source", item.source)
                        put("language", item.language)
                        put("use_count", 0)
                        put("last_used_at", 0L)
                        put("created_at", createdAt)
                        put("updated_at", createdAt)
                    },
                    SQLiteDatabase.CONFLICT_IGNORE
                )
            }
        }
    }

    // ---------- Conversations ----------

    fun createConversation(
        title: String,
        mode: String = "single",
        therapistIds: List<String> = emptyList()
    ): Long {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("title", title.take(80))
            put("created_at", now)
            put("updated_at", now)
            put("mode", mode)
            put("therapist_ids", therapistIds.joinToString(","))
        }
        return writableDatabase.insert("conversations", null, values)
    }

    fun conversations(): List<Conversation> {
        val result = mutableListOf<Conversation>()
        readableDatabase.rawQuery(
            "SELECT id, title, created_at, updated_at, mode, therapist_ids FROM conversations ORDER BY updated_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Conversation(
                        id = cursor.getLong(0),
                        title = cursor.getString(1),
                        createdAt = cursor.getLong(2),
                        updatedAt = cursor.getLong(3),
                        mode = cursor.getString(4) ?: "single",
                        therapistIds = cursor.getString(5) ?: ""
                    )
                )
            }
        }
        return result
    }

    fun latestConversationId(): Long? = conversations().firstOrNull()?.id

    fun updateConversationMeta(id: Long, mode: String, therapistIds: List<String>) {
        val values = ContentValues().apply {
            put("mode", mode)
            put("therapist_ids", therapistIds.joinToString(","))
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update("conversations", values, "id = ?", arrayOf(id.toString()))
    }

    fun renameConversation(id: Long, title: String) {
        val values = ContentValues().apply {
            put("title", title.take(80))
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update("conversations", values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteConversation(id: Long) {
        writableDatabase.delete("messages", "conversation_id = ?", arrayOf(id.toString()))
        writableDatabase.delete("conversations", "id = ?", arrayOf(id.toString()))
    }

    fun clearConversations() {
        writableDatabase.delete("messages", null, null)
        writableDatabase.delete("conversations", null, null)
    }

    // ---------- Messages ----------

    fun messages(conversationId: Long): List<ChatMessage> {
        val result = mutableListOf<ChatMessage>()
        readableDatabase.rawQuery(
            "SELECT id, conversation_id, role, content, created_at, therapist_id, therapist_name " +
                "FROM messages WHERE conversation_id = ? ORDER BY id ASC",
            arrayOf(conversationId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    ChatMessage(
                        id = cursor.getLong(0),
                        conversationId = cursor.getLong(1),
                        role = cursor.getString(2),
                        content = cursor.getString(3),
                        createdAt = cursor.getLong(4),
                        therapistId = cursor.getString(5) ?: "",
                        therapistName = cursor.getString(6) ?: ""
                    )
                )
            }
        }
        return result
    }

    fun addMessage(
        conversationId: Long,
        role: String,
        content: String,
        therapistId: String = "",
        therapistName: String = ""
    ): Long {
        val now = System.currentTimeMillis()
        return addMessageWithTime(conversationId, role, content, now, therapistId, therapistName)
    }

    fun addMessageWithTime(
        conversationId: Long,
        role: String,
        content: String,
        createdAt: Long,
        therapistId: String = "",
        therapistName: String = ""
    ): Long {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("conversation_id", conversationId)
            put("role", role)
            put("content", content)
            put("created_at", createdAt)
            put("therapist_id", therapistId)
            put("therapist_name", therapistName)
        }
        val id = writableDatabase.insert("messages", null, values)
        val update = ContentValues().apply { put("updated_at", now) }
        writableDatabase.update("conversations", update, "id = ?", arrayOf(conversationId.toString()))
        return id
    }

    // ---------- Memory ----------

    fun memories(): List<MemoryEntry> {
        val result = mutableListOf<MemoryEntry>()
        readableDatabase.rawQuery(
            "SELECT id, category, content, source, created_at, updated_at, pinned FROM memories ORDER BY pinned DESC, updated_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    MemoryEntry(
                        id = cursor.getLong(0),
                        category = cursor.getString(1),
                        content = cursor.getString(2),
                        source = cursor.getString(3),
                        createdAt = cursor.getLong(4),
                        updatedAt = cursor.getLong(5),
                        pinned = cursor.getInt(6) != 0
                    )
                )
            }
        }
        return result
    }

    fun addMemory(category: String, content: String, source: String): Long {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("category", category)
            put("content", content.trim())
            put("source", source)
            put("created_at", now)
            put("updated_at", now)
            put("pinned", 0)
        }
        return writableDatabase.insert("memories", null, values)
    }

    fun addMemoryWithTimes(
        category: String,
        content: String,
        source: String,
        createdAt: Long,
        updatedAt: Long,
        pinned: Boolean
    ): Long {
        val values = ContentValues().apply {
            put("category", category)
            put("content", content.trim())
            put("source", source)
            put("created_at", createdAt)
            put("updated_at", updatedAt)
            put("pinned", if (pinned) 1 else 0)
        }
        return writableDatabase.insert("memories", null, values)
    }

    fun updateMemory(id: Long, category: String, content: String, pinned: Boolean) {
        val values = ContentValues().apply {
            put("category", category)
            put("content", content.trim())
            put("pinned", if (pinned) 1 else 0)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update("memories", values, "id = ?", arrayOf(id.toString()))
    }

    fun setMemoryPinned(id: Long, pinned: Boolean) {
        val values = ContentValues().apply {
            put("pinned", if (pinned) 1 else 0)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update("memories", values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteMemory(id: Long) {
        writableDatabase.delete("memories", "id = ?", arrayOf(id.toString()))
    }

    fun clearMemories() {
        writableDatabase.delete("memories", null, null)
    }

    // ---------- Saved insights ----------

    fun insights(): List<AiInsight> {
        val result = mutableListOf<AiInsight>()
        readableDatabase.rawQuery(
            "SELECT id, kind, title, situation, content, created_at FROM insights ORDER BY created_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    AiInsight(
                        id = cursor.getLong(0),
                        kind = cursor.getString(1),
                        title = cursor.getString(2),
                        situation = cursor.getString(3),
                        content = cursor.getString(4),
                        createdAt = cursor.getLong(5)
                    )
                )
            }
        }
        return result
    }

    fun addInsight(kind: String, title: String, situation: String, content: String): Long {
        val values = ContentValues().apply {
            put("kind", kind)
            put("title", title.take(120))
            put("situation", situation.take(4000))
            put("content", content)
            put("created_at", System.currentTimeMillis())
        }
        return writableDatabase.insert("insights", null, values)
    }

    fun addInsightWithTime(
        kind: String,
        title: String,
        situation: String,
        content: String,
        createdAt: Long
    ): Long {
        val values = ContentValues().apply {
            put("kind", kind)
            put("title", title.take(120))
            put("situation", situation.take(4000))
            put("content", content)
            put("created_at", createdAt)
        }
        return writableDatabase.insert("insights", null, values)
    }

    fun deleteInsight(id: Long) {
        writableDatabase.delete("insights", "id = ?", arrayOf(id.toString()))
    }

    fun clearInsights() {
        writableDatabase.delete("insights", null, null)
    }

    // ---------- Therapists ----------

    fun therapists(): List<Therapist> {
        val result = mutableListOf<Therapist>()
        readableDatabase.rawQuery(
            "SELECT id, name, role, description, prompt, emoji, created_at, updated_at FROM therapists ORDER BY created_at ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Therapist(
                        id = cursor.getString(0),
                        name = cursor.getString(1),
                        role = cursor.getString(2),
                        description = cursor.getString(3) ?: "",
                        prompt = cursor.getString(4) ?: "",
                        emoji = cursor.getString(5) ?: "🧭",
                        createdAt = cursor.getLong(6),
                        updatedAt = cursor.getLong(7)
                    )
                )
            }
        }
        return result
    }

    fun saveTherapist(therapist: Therapist, replace: Boolean = true): Boolean {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("id", therapist.id)
            put("name", therapist.name.trim().take(60))
            put("role", therapist.role.trim().take(80))
            put("description", therapist.description.trim().take(400))
            put("prompt", therapist.prompt.trim().take(5000))
            put("emoji", therapist.emoji.trim().take(8).ifBlank { "🧭" })
            put("created_at", if (therapist.createdAt > 0L) therapist.createdAt else now)
            put("updated_at", now)
        }
        val conflict = if (replace) SQLiteDatabase.CONFLICT_REPLACE else SQLiteDatabase.CONFLICT_IGNORE
        return writableDatabase.insertWithOnConflict("therapists", null, values, conflict) != -1L
    }

    fun deleteTherapist(id: String) {
        writableDatabase.delete("therapists", "id = ?", arrayOf(id))
    }

    fun clearTherapists() {
        writableDatabase.delete("therapists", null, null)
    }

    // ---------- Toolbox ----------

    fun toolboxItems(): List<ToolboxItem> {
        val result = mutableListOf<ToolboxItem>()
        readableDatabase.rawQuery(
            "SELECT id, kind, title, situation, content, tags, source, language, use_count, last_used_at, created_at, updated_at " +
                "FROM toolbox_items ORDER BY updated_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    ToolboxItem(
                        id = cursor.getString(0),
                        kind = cursor.getString(1),
                        title = cursor.getString(2),
                        situation = cursor.getString(3) ?: "",
                        content = cursor.getString(4),
                        tags = cursor.getString(5) ?: "",
                        source = cursor.getString(6) ?: "Manual",
                        language = cursor.getString(7) ?: "en",
                        useCount = cursor.getInt(8),
                        lastUsedAt = cursor.getLong(9),
                        createdAt = cursor.getLong(10),
                        updatedAt = cursor.getLong(11)
                    )
                )
            }
        }
        return result
    }

    fun saveToolboxItem(item: ToolboxItem, replace: Boolean = true): Boolean {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("id", item.id)
            put("kind", item.kind)
            put("title", item.title.trim().take(120))
            put("situation", item.situation.trim().take(500))
            put("content", item.content.trim().take(4000))
            put("tags", item.tags.trim().take(200))
            put("source", item.source.trim().take(60))
            put("language", item.language)
            put("use_count", item.useCount)
            put("last_used_at", item.lastUsedAt)
            put("created_at", if (item.createdAt > 0L) item.createdAt else now)
            put("updated_at", now)
        }
        val conflict = if (replace) SQLiteDatabase.CONFLICT_REPLACE else SQLiteDatabase.CONFLICT_IGNORE
        return writableDatabase.insertWithOnConflict("toolbox_items", null, values, conflict) != -1L
    }

    fun deleteToolboxItem(id: String) {
        writableDatabase.delete("toolbox_items", "id = ?", arrayOf(id))
    }

    fun incrementToolboxUse(id: String) {
        val now = System.currentTimeMillis()
        writableDatabase.execSQL(
            "UPDATE toolbox_items SET use_count = use_count + 1, last_used_at = ? WHERE id = ?",
            arrayOf(now.toString(), id)
        )
    }

    fun clearToolboxItems() {
        writableDatabase.delete("toolbox_items", null, null)
    }

    fun clearAllAiData() {
        clearConversations()
        clearMemories()
        clearInsights()
    }

    fun clearAllPersonalData() {
        clearConversations()
        clearMemories()
        clearInsights()
        clearToolboxItems()
    }

    fun hasUserContent(): Boolean {
        val tables = listOf("conversations", "messages", "memories", "insights")
        return readableDatabase.use { db ->
            tables.any { table ->
                db.rawQuery("SELECT 1 FROM $table LIMIT 1", null).use { it.moveToFirst() }
            }
        }
    }
}
