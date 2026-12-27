// Saves copies of the server's data in SQLite, and reads them when the phone is offline.
// Only the repositories use it.
package com.devcollab.app.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import com.devcollab.app.models.AppNotification
import com.devcollab.app.models.Conversation
import com.devcollab.app.models.Message
import com.devcollab.app.models.Post
import com.devcollab.app.models.Project
import com.devcollab.app.models.UserCard
import com.devcollab.app.network.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LocalData {

    // null in the tests that run on the computer, because SQLite needs a phone. Then nothing is saved
    var database: AppDatabase? = null
        private set
    private val gson = ApiClient.createGson()

    // Called once from DevCollabApp, before any screen opens
    fun init(context: Context, fileName: String? = "devcollab.db") {
        database = AppDatabase(context, fileName)
    }

    suspend fun saveUsers(listName: String, users: List<UserCard>, isFirstPage: Boolean) {
        write { db -> saveList(db, "users", listName, isFirstPage, users) { user -> userRow(user, gson) } }
    }

    suspend fun saveProjects(listName: String, projects: List<Project>, isFirstPage: Boolean) {
        write { db -> saveList(db, "projects", listName, isFirstPage, projects) { project -> projectRow(project, gson) } }
    }

    suspend fun savePosts(listName: String, posts: List<Post>, isFirstPage: Boolean) {
        write { db -> saveList(db, "posts", listName, isFirstPage, posts) { post -> postRow(post, gson) } }
    }

    suspend fun saveChats(chats: List<Conversation>) {
        write { db -> saveList(db, "chats", "chats", true, chats) { chat -> chatRow(chat, gson) } }
    }

    suspend fun saveNotifications(listName: String, items: List<AppNotification>, isFirstPage: Boolean) {
        write { db -> saveList(db, "notifications", listName, isFirstPage, items) { item -> notificationRow(item, gson) } }
    }

    suspend fun saveMessages(chatId: String, messages: List<Message>) {
        write { db ->
            for (message in messages) {
                insertOrReplace(db, "messages", messageRow(chatId, message, gson))
            }
        }
    }

    // Saves the whole answer for one screen, such as "project:64f..."
    suspend fun savePage(name: String, page: Any) {
        write { db ->
            val row = ContentValues()
            row.put("name", name)
            row.put("json", gson.toJson(page))
            insertOrReplace(db, "saved_pages", row)
        }
    }

    // The items of one list in the right order. Empty if the list was never saved
    suspend fun <T> readList(table: String, listName: String, type: Class<T>): List<T> {
        val sql = "SELECT $table.json FROM $table JOIN list_items ON list_items.item_id = $table.id " +
            "WHERE list_items.list_name = ? ORDER BY list_items.position"
        return readJson(sql, listName, type)
    }

    // The newest 50 messages, oldest first. The ids of MongoDB start with the time, so they sort by time
    suspend fun readMessages(chatId: String): List<Message> {
        val sql = "SELECT json FROM messages WHERE chat_id = ? ORDER BY id DESC LIMIT 50"
        return readJson(sql, chatId, Message::class.java).reversed()
    }

    // null if this page was never saved
    suspend fun <T> readPage(name: String, type: Class<T>): T? {
        return readJson("SELECT json FROM saved_pages WHERE name = ?", name, type).firstOrNull()
    }

    suspend fun deletePost(id: String) {
        write { db ->
            db.delete("posts", "id = ?", arrayOf(id))
            db.delete("saved_pages", "name = ?", arrayOf("post:$id"))
        }
    }

    // Called at login and logout, so the next person never sees this data. Drafts stay
    suspend fun clear() {
        write { db ->
            val tables = listOf(
                "users", "projects", "posts", "chats", "messages", "notifications", "list_items", "saved_pages"
            )
            for (table in tables) {
                db.delete(table, null, null)
            }
        }
    }

    // The first page replaces the old list. Later pages are added at its end
    private fun <T> saveList(
        db: SQLiteDatabase, table: String, listName: String, isFirstPage: Boolean, items: List<T>,
        toRow: (T) -> ContentValues
    ) {
        if (isFirstPage) db.delete("list_items", "list_name = ?", arrayOf(listName))
        var position = countItems(db, listName)
        for (item in items) {
            val row = toRow(item)
            insertOrReplace(db, table, row)

            val place = ContentValues()
            place.put("list_name", listName)
            place.put("item_id", row.getAsString("id"))
            place.put("position", position)
            insertOrReplace(db, "list_items", place)
            position++
        }
        // Removes items that are in no list any more, so the database doesn't grow forever
        db.execSQL("DELETE FROM $table WHERE id NOT IN (SELECT item_id FROM list_items)")
    }

    private fun countItems(db: SQLiteDatabase, listName: String): Int {
        db.rawQuery("SELECT COUNT(*) FROM list_items WHERE list_name = ?", arrayOf(listName)).use { cursor ->
            cursor.moveToFirst()
            return cursor.getInt(0)
        }
    }

    // REPLACE: a row with the same id is overwritten, so nothing is saved twice
    private fun insertOrReplace(db: SQLiteDatabase, table: String, row: ContentValues) {
        db.insertWithOnConflict(table, null, row, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // Runs the changes away from the main thread, so the screen doesn't freeze.
    // A transaction saves everything or nothing
    private suspend fun write(changes: (SQLiteDatabase) -> Unit) {
        val helper = database ?: return
        withContext(Dispatchers.IO) {
            try {
                val db = helper.writableDatabase
                db.beginTransaction()
                try {
                    changes(db)
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            } catch (e: SQLiteException) {
                // For example a full phone. The app still works with the server
            }
        }
    }

    // Runs a SELECT with one value for the "?", and turns every row back into an object
    private suspend fun <T> readJson(sql: String, value: String, type: Class<T>): List<T> {
        val helper = database ?: return emptyList()
        return withContext(Dispatchers.IO) {
            val items = mutableListOf<T>()
            try {
                // A Cursor walks through the rows of the answer. use {} closes it at the end
                helper.readableDatabase.rawQuery(sql, arrayOf(value)).use { cursor ->
                    while (cursor.moveToNext()) {
                        items.add(gson.fromJson(cursor.getString(0), type))
                    }
                }
            } catch (e: SQLiteException) {
                // Nothing can be read, so it is the same as nothing saved
            }
            items
        }
    }
}
