// A chat (conversation), its messages, and what the app sends about them.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class Conversation(
    @SerializedName("_id") val id: String = "",
    // "direct" (two people), "group" or "project" (the chat of a team)
    val type: String = "direct",
    // Empty for direct chats
    val title: String = "",
    val project: Project? = null,
    val members: List<ChatMember> = emptyList(),
    // null until someone writes
    val lastMessage: LastMessage? = null,
    val unread: Int = 0,
    // The other person of a direct chat, null if the account was deleted. Only the list sends it
    val other: UserCard? = null,
    val updatedAt: String? = null
) {
    // Finds the other person of a direct chat among the members
    fun findOther(myId: String): UserCard? {
        for (member in members) {
            val user = member.user
            if (user != null && user.id != myId) return user
        }
        return null
    }
}

data class ChatMember(
    // null if the account was deleted
    val user: UserCard? = null
)

data class LastMessage(val text: String = "", val at: String? = null)

data class Message(
    @SerializedName("_id") val id: String = "",
    // null for lines such as "Ali created the group"
    val sender: UserCard? = null,
    val text: String = "",
    val files: List<FileInfo> = emptyList(),
    val createdAt: String = ""
)

// Until when another member has read the chat. Used for "Seen"
data class ReadMark(val lastReadAt: String? = null)

data class ConversationList(val items: List<Conversation> = emptyList())

data class ConversationResponse(val conversation: Conversation = Conversation())

// Up to 50 messages, oldest first
data class MessagePage(
    val items: List<Message> = emptyList(),
    val readMarks: List<ReadMark> = emptyList(),
    // true when there are older messages
    val hasMore: Boolean = false
)

// Everything the chat screen shows
data class ChatContent(
    val conversation: Conversation,
    val messages: List<Message>,
    val readMarks: List<ReadMark>,
    val hasMore: Boolean
)

data class NewDirectChat(val userId: String)

data class NewGroup(val title: String, val memberIds: List<String>)

data class NewMessage(val text: String)
