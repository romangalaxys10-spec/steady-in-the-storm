package com.steadyinthestorm.app.ai

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase(context: Context) : SQLiteOpenHelper(context.applicationContext, "steady_memory.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE conversations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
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
                created_at INTEGER NOT NULL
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
        db.execSQL("CREATE INDEX idx_messages_conversation ON messages(conversation_id)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Version 1 is the first database version.
    }

    // ---------- Conversations ----------

    fun createConversation(title: String): Long {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("title", title.take(80))
            put("created_at", now)
            put("updated_at", now)
        }
        return writableDatabase.insert("conversations", null, values)
    }

    fun conversations(): List<Conversation> {
        val result = mutableListOf<Conversation>()
        readableDatabase.rawQuery(
            "SELECT id, title, created_at, updated_at FROM conversations ORDER BY updated_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Conversation(
                        id = cursor.getLong(0),
                        title = cursor.getString(1),
                        createdAt = cursor.getLong(2),
                        updatedAt = cursor.getLong(3)
                    )
                )
            }
        }
        return result
    }

    fun latestConversationId(): Long? = conversations().firstOrNull()?.id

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
            "SELECT id, conversation_id, role, content, created_at FROM messages WHERE conversation_id = ? ORDER BY id ASC",
            arrayOf(conversationId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    ChatMessage(
                        id = cursor.getLong(0),
                        conversationId = cursor.getLong(1),
                        role = cursor.getString(2),
                        content = cursor.getString(3),
                        createdAt = cursor.getLong(4)
                    )
                )
            }
        }
        return result
    }

    fun addMessage(conversationId: Long, role: String, content: String): Long {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("conversation_id", conversationId)
            put("role", role)
            put("content", content)
            put("created_at", now)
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

    fun deleteInsight(id: Long) {
        writableDatabase.delete("insights", "id = ?", arrayOf(id.toString()))
    }

    fun clearInsights() {
        writableDatabase.delete("insights", null, null)
    }

    fun clearAllAiData() {
        clearConversations()
        clearMemories()
        clearInsights()
    }
}

@Suppress("unused")
private fun Cursor.unusedHelper() = Unit
