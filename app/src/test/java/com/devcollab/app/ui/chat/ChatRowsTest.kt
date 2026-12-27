// Tests when a chat shows a time, a name or "Seen".
package com.devcollab.app.ui.chat

import com.devcollab.app.models.ChatContent
import com.devcollab.app.models.Conversation
import com.devcollab.app.models.Message
import com.devcollab.app.models.ReadMark
import com.devcollab.app.models.UserCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatRowsTest {

    private val me = UserCard(id = "me", name = "Abdullah")
    private val ali = UserCard(id = "ali", name = "Ali")

    private fun message(id: String, sender: UserCard?, time: String): Message {
        return Message(id = id, sender = sender, text = "Hi", createdAt = "2026-12-27T$time:00.000Z")
    }

    private fun rows(type: String, messages: List<Message>, readAt: String? = null): List<ChatRow> {
        val content = ChatContent(Conversation(type = type), messages, listOf(ReadMark(readAt)), false)
        return buildChatRows(content, "me")
    }

    @Test
    fun time_isShownAtTheStartAndAfter15Minutes() {
        val rows = rows("direct", listOf(message("1", me, "10:00"), message("2", ali, "10:14"), message("3", me, "10:29")))

        assertTrue(rows[0].timeText.isNotEmpty())
        assertEquals("", rows[1].timeText)
        assertTrue(rows[2].timeText.isNotEmpty())
    }

    @Test
    fun name_isShownOnceForSeveralMessagesInAGroup() {
        val messages = listOf(
            message("1", null, "10:00"), message("2", ali, "10:00"), message("3", ali, "10:01"), message("4", me, "10:02")
        )

        val names = rows("group", messages).map { it.senderName }

        assertEquals(listOf("", "Ali", "", ""), names)
        assertEquals("", rows("direct", messages)[1].senderName)
    }

    @Test
    fun seen_isShownUnderMyLastMessageOnlyWhenItWasRead() {
        val messages = listOf(message("1", me, "10:00"), message("2", me, "10:01"), message("3", ali, "10:02"))

        assertTrue(rows("direct", messages, "2026-12-27T10:01:30.000Z")[1].isSeen)
        assertFalse(rows("direct", messages, "2026-12-27T10:00:30.000Z")[1].isSeen)
        assertFalse(rows("group", messages, "2026-12-27T10:01:30.000Z")[1].isSeen)
    }
}
