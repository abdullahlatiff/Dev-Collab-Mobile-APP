// Tests which part of a long conversation is sent to Ask AI.
package com.devcollab.app.ui.assistant

import com.devcollab.app.models.AssistantMessage
import org.junit.Assert.assertEquals
import org.junit.Test

class AssistantMessagesTest {

    @Test
    fun lastMessages_keepsTheNewestAndCutsLongTexts() {
        val lines = mutableListOf<AssistantLine>()
        for (number in 1..20) {
            lines.add(AssistantLine(AssistantMessage("user", "question $number")))
        }
        lines.add(AssistantLine(AssistantMessage("assistant", "x".repeat(3000))))

        val messages = AssistantViewModel.lastMessages(lines)

        assertEquals(12, messages.size)
        assertEquals("question 10", messages[0].text)
        assertEquals(2000, messages.last().text.length)
    }
}
