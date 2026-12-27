// Prepares the messages for the screen: whose they are, and when to show a time, a name or "Seen".
package com.devcollab.app.ui.chat

import com.devcollab.app.models.ChatContent
import com.devcollab.app.models.Message
import com.devcollab.app.utils.dateTime
import java.time.Duration
import java.time.Instant

data class ChatRow(
    val message: Message,
    val isMine: Boolean,
    // Empty means: don't show it
    val timeText: String,
    val senderName: String,
    val isSeen: Boolean
)

private const val MINUTES_BETWEEN_TIMES = 15L

fun buildChatRows(content: ChatContent, myId: String): List<ChatRow> {
    val isDirect = content.conversation.type == "direct"
    val seenId = if (isDirect) findSeenMessage(content, myId) else null

    val rows = mutableListOf<ChatRow>()
    var previous: Message? = null
    for (message in content.messages) {
        val sender = message.sender
        val isMine = sender != null && sender.id == myId
        // In groups, the name stands above the first of several messages by the same person
        val needsName = sender != null && !isMine && !isDirect && previous?.sender?.id != sender.id

        rows.add(
            ChatRow(
                message = message,
                isMine = isMine,
                timeText = if (needsTime(previous, message)) dateTime(message.createdAt) else "",
                senderName = if (needsName) sender.name else "",
                isSeen = message.id == seenId
            )
        )
        previous = message
    }
    return rows
}

// A time is shown at the start, and after a silence of 15 minutes
private fun needsTime(previous: Message?, message: Message): Boolean {
    if (previous == null) return true
    val silence = Duration.between(Instant.parse(previous.createdAt), Instant.parse(message.createdAt))
    return silence.toMinutes() >= MINUTES_BETWEEN_TIMES
}

// The id of my last message if the other person has read it, or null
private fun findSeenMessage(content: ChatContent, myId: String): String? {
    val myLast = content.messages.lastOrNull { it.sender?.id == myId } ?: return null
    val writtenAt = Instant.parse(myLast.createdAt)
    for (mark in content.readMarks) {
        if (mark.lastReadAt != null && Instant.parse(mark.lastReadAt) >= writtenAt) return myLast.id
    }
    return null
}
