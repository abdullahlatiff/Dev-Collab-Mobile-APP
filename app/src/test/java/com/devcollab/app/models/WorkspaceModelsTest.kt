// Tests the rules for tasks and meetings.
package com.devcollab.app.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class WorkspaceModelsTest {

    @Test
    fun isOverdue_startsTheDayAfterTheDueDate() {
        val task = Task(status = "todo", dueDate = "2026-12-31T00:00:00.000Z")

        assertFalse(task.isOverdue("2026-12-31"))
        assertTrue(task.isOverdue("2027-01-01"))
        // A finished task is never overdue
        assertFalse(task.copy(status = "done").isOverdue("2027-01-01"))
    }

    @Test
    fun startsAt_isSentInUtc() {
        val form = MeetingForm(date = LocalDate.of(2026, 12, 31), time = LocalTime.of(16, 0))

        // Pakistan is 5 hours ahead of UTC
        assertEquals("2026-12-31T11:00:00Z", form.startsAt(ZoneId.of("Asia/Karachi")))
        assertNull(form.copy(time = null).startsAt(ZoneId.of("Asia/Karachi")))
    }

    @Test
    fun isLive_onlyDuringTheMeeting() {
        val meeting = Meeting(startsAt = "2026-12-31T11:00:00.000Z", durationMins = 30)

        assertFalse(meeting.isLive(Instant.parse("2026-12-31T10:59:00Z")))
        assertTrue(meeting.isLive(Instant.parse("2026-12-31T11:10:00Z")))
        assertFalse(meeting.isLive(Instant.parse("2026-12-31T11:30:00Z")))
    }

    @Test
    fun isMeetLinkOk_wantsAGoogleMeetCode() {
        assertTrue(MeetingForm.isMeetLinkOk("https://meet.google.com/abc-defg-hij"))
        assertFalse(MeetingForm.isMeetLinkOk("https://meet.google.com/new"))
        assertFalse(MeetingForm.isMeetLinkOk("https://zoom.us/j/123"))
    }
}
