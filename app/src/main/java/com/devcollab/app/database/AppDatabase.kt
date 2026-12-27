// The SQLite database on the phone. Android creates the file the first time it is needed.
// SQLiteOpenHelper is Android's own class for this, so no library is needed.
package com.devcollab.app.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// A null name makes a database in memory. The tests use that
class AppDatabase(context: Context, name: String?) : SQLiteOpenHelper(context, name, null, 1) {

    // Runs only once, when the database is new.
    // "json" holds the whole item. The other columns are the parts that are useful to search or sort by
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE users (id TEXT PRIMARY KEY, name TEXT, username TEXT, headline TEXT, json TEXT)")
        db.execSQL("CREATE TABLE projects (id TEXT PRIMARY KEY, title TEXT, status TEXT, category TEXT, json TEXT)")
        db.execSQL("CREATE TABLE posts (id TEXT PRIMARY KEY, author TEXT, text TEXT, created_at TEXT, json TEXT)")
        db.execSQL("CREATE TABLE chats (id TEXT PRIMARY KEY, title TEXT, last_message TEXT, updated_at TEXT, json TEXT)")
        db.execSQL("CREATE TABLE messages (id TEXT PRIMARY KEY, chat_id TEXT, sender TEXT, text TEXT, created_at TEXT, json TEXT)")
        db.execSQL("CREATE TABLE notifications (id TEXT PRIMARY KEY, title TEXT, is_read INTEGER, created_at TEXT, json TEXT)")

        // Which item is in which list, and at what position. One post can be in "For you" and in "Saved"
        db.execSQL("CREATE TABLE list_items (list_name TEXT, item_id TEXT, position INTEGER, PRIMARY KEY (list_name, item_id))")

        // Everything else, one row for each screen: a project page, a profile, the tasks of a team
        db.execSQL("CREATE TABLE saved_pages (name TEXT PRIMARY KEY, json TEXT)")

        // Posts that aren't finished. These exist only on this phone
        db.execSQL("CREATE TABLE drafts (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, text TEXT, updated_at INTEGER)")
    }

    // Would change the tables of people who already have the app. Version 1 has nothing to change
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
}
