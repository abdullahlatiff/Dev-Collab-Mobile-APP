// Turns an item from the server into a row for its table.
// ContentValues is Android's class for one row: column name -> value.
package com.devcollab.app.database

import android.content.ContentValues
import com.devcollab.app.models.AppNotification
import com.devcollab.app.models.Conversation
import com.devcollab.app.models.Message
import com.devcollab.app.models.Post
import com.devcollab.app.models.Project
import com.devcollab.app.models.UserCard
import com.google.gson.Gson

fun userRow(user: UserCard, gson: Gson): ContentValues {
    val row = ContentValues()
    row.put("id", user.id)
    row.put("name", user.name)
    row.put("username", user.username)
    row.put("headline", user.headline)
    row.put("json", gson.toJson(user))
    return row
}

fun projectRow(project: Project, gson: Gson): ContentValues {
    val row = ContentValues()
    row.put("id", project.id)
    row.put("title", project.title)
    row.put("status", project.status)
    row.put("category", project.category)
    row.put("json", gson.toJson(project))
    return row
}

fun postRow(post: Post, gson: Gson): ContentValues {
    val row = ContentValues()
    row.put("id", post.id)
    row.put("author", post.author?.name)
    row.put("text", post.text)
    row.put("created_at", post.createdAt)
    row.put("json", gson.toJson(post))
    return row
}

fun chatRow(chat: Conversation, gson: Gson): ContentValues {
    val row = ContentValues()
    row.put("id", chat.id)
    // A chat with one person has no title, so use the person's name
    row.put("title", chat.title.ifEmpty { chat.other?.name })
    row.put("last_message", chat.lastMessage?.text)
    row.put("updated_at", chat.updatedAt)
    row.put("json", gson.toJson(chat))
    return row
}

fun messageRow(chatId: String, message: Message, gson: Gson): ContentValues {
    val row = ContentValues()
    row.put("id", message.id)
    row.put("chat_id", chatId)
    row.put("sender", message.sender?.name)
    row.put("text", message.text)
    row.put("created_at", message.createdAt)
    row.put("json", gson.toJson(message))
    return row
}

fun notificationRow(notification: AppNotification, gson: Gson): ContentValues {
    val row = ContentValues()
    row.put("id", notification.id)
    row.put("title", notification.title)
    row.put("is_read", if (notification.read) 1 else 0)
    row.put("created_at", notification.createdAt)
    row.put("json", gson.toJson(notification))
    return row
}
