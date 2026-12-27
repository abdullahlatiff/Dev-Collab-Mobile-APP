// Tests the text formats against the website's rules.
package com.devcollab.app.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class FormatsTest {

    private val now = Instant.parse("2026-12-20T12:00:00Z")

    @Test
    fun timeAgo_picksTheRightUnit() {
        assertEquals("just now", timeAgo("2026-12-20T11:59:30.000Z", now))
        assertEquals("5m ago", timeAgo("2026-12-20T11:55:00.000Z", now))
        assertEquals("3h ago", timeAgo("2026-12-20T09:00:00.000Z", now))
        assertEquals("2d ago", timeAgo("2026-12-18T12:00:00.000Z", now))
        assertEquals("1 Dec", timeAgo("2026-12-01T12:00:00.000Z", now))
        assertEquals("", timeAgo(null, now))
    }

    @Test
    fun money_showsDecimalsOnlyWhenNeeded() {
        assertEquals("$15", money(15.0))
        assertEquals("$1,234.5", money(1234.5))
    }

    @Test
    fun initials_useTheFirstTwoWords() {
        assertEquals("AK", initials("Ayesha Khan"))
        assertEquals("A", initials("admin"))
        assertEquals("AB", initials("  Ali  Bin Omar "))
    }

    @Test
    fun label_makesServerWordsReadable() {
        assertEquals("In progress", label("in-progress"))
    }

    // Worked out with the website's own gradientFor()
    @Test
    fun gradientIndex_matchesTheWebsite() {
        assertEquals(1, gradientIndex("abdullah"))
        assertEquals(7, gradientIndex("ayesha"))
        assertEquals(4, gradientIndex("StudySync"))
        assertEquals(5, gradientIndex("Campus Lost & Found"))
    }

    // The time zone of the phone must not change a due date
    @Test
    fun dayAndMonth_usesTheDateAsItIsSaved() {
        assertEquals("31 Dec", dayAndMonth("2026-12-31T00:00:00.000Z"))
        assertEquals("", dayAndMonth(null))
    }

    @Test
    fun dateTime_usesTheTimeZoneOfThePhone() {
        assertEquals("Thu 31 Dec, 4:00 PM", dateTime("2026-12-31T11:00:00.000Z", ZoneId.of("Asia/Karachi")))
    }

    @Test
    fun expiryDate_addsTheMissingSlash() {
        assertEquals("12/28", expiryDate("1228"))
        assertEquals("12/28", expiryDate("12/28"))
        assertEquals("1", expiryDate("1"))
    }

    @Test
    fun isMonth_acceptsOnlyAYearAndAMonth() {
        assertTrue(isMonth("2024-06"))
        assertFalse(isMonth("2024-13"))
        assertFalse(isMonth("June 2024"))
        assertFalse(isMonth("2024-6"))
    }
}
