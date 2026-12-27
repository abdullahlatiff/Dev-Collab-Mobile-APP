// The workspace of a team: its header, meetings and activity. Tasks are in Task.kt.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

data class WorkspaceResponse(
    val project: Project = Project(),
    val nextMeeting: Meeting? = null,
    val isOwner: Boolean = false,
    // The team chat
    val chatId: String = ""
)

data class Meeting(
    @SerializedName("_id") val id: String = "",
    val title: String = "",
    val agenda: String = "",
    val startsAt: String = "",
    val durationMins: Int = 30,
    val meetUrl: String = "",
    val createdBy: UserCard? = null
) {
    // True from the start of the meeting until its end
    fun isLive(now: Instant): Boolean {
        val start = Instant.parse(startsAt)
        val end = start.plus(Duration.ofMinutes(durationMins.toLong()))
        return now >= start && now < end
    }
}

data class MeetingList(
    val upcoming: List<Meeting> = emptyList(),
    val past: List<Meeting> = emptyList()
)

// What the person fills in to plan a meeting
data class MeetingForm(
    val title: String = "",
    val agenda: String = "",
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val durationMins: Int = 30,
    val meetUrl: String = ""
) {
    // The date and time on this phone as UTC, such as "2026-12-31T11:00:00Z".
    // null when the date or the time isn't chosen yet
    fun startsAt(zone: ZoneId): String? {
        if (date == null || time == null) return null
        return LocalDateTime.of(date, time).atZone(zone).toInstant().toString()
    }

    companion object {
        val DURATIONS = listOf(15, 30, 45, 60, 90, 120)
        private val MEET_LINK = Regex("https://meet\\.google\\.com/[a-z]{3}-[a-z]{4}-[a-z]{3}(\\?.*)?")

        // The same rule as on the server
        fun isMeetLinkOk(link: String): Boolean = MEET_LINK.matches(link)
    }
}

// The form in the shape the server wants
data class NewMeeting(
    val title: String,
    val agenda: String,
    val startsAt: String,
    val durationMins: Int,
    val meetUrl: String
)

// One line of the timeline, such as "added the task ..."
data class ActivityItem(
    @SerializedName("_id") val id: String = "",
    val actor: UserCard? = null,
    val text: String = "",
    val createdAt: String? = null
)

data class ActivityList(val items: List<ActivityItem> = emptyList())
