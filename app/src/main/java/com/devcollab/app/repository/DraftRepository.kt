// Drafts of posts. They never go to the server: this repository talks only to SQLite.
// It shows the four basic actions of a database: create, read, update and delete.
package com.devcollab.app.repository

import android.content.ContentValues
import com.devcollab.app.database.LocalData
import com.devcollab.app.models.Draft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DraftRepository {

    // CREATE
    suspend fun add(userId: String, text: String) {
        val database = LocalData.database ?: return
        withContext(Dispatchers.IO) {
            val row = ContentValues()
            row.put("user_id", userId)
            row.put("text", text)
            row.put("updated_at", System.currentTimeMillis())
            database.writableDatabase.insert("drafts", null, row)
        }
    }

    // READ: only my drafts, because two people can use the same phone. The newest is first
    suspend fun getAll(userId: String): List<Draft> {
        val database = LocalData.database ?: return emptyList()
        return withContext(Dispatchers.IO) {
            val drafts = mutableListOf<Draft>()
            val sql = "SELECT id, text FROM drafts WHERE user_id = ? ORDER BY updated_at DESC"
            database.readableDatabase.rawQuery(sql, arrayOf(userId)).use { cursor ->
                while (cursor.moveToNext()) {
                    drafts.add(Draft(id = cursor.getLong(0), text = cursor.getString(1)))
                }
            }
            drafts
        }
    }

    // UPDATE
    suspend fun update(id: Long, text: String) {
        val database = LocalData.database ?: return
        withContext(Dispatchers.IO) {
            val row = ContentValues()
            row.put("text", text)
            row.put("updated_at", System.currentTimeMillis())
            database.writableDatabase.update("drafts", row, "id = ?", arrayOf(id.toString()))
        }
    }

    // DELETE
    suspend fun delete(id: Long) {
        val database = LocalData.database ?: return
        withContext(Dispatchers.IO) {
            database.writableDatabase.delete("drafts", "id = ?", arrayOf(id.toString()))
        }
    }
}
