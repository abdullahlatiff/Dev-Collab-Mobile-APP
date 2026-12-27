// Turns raw values from the server into text for the screen, the same way the website does.
package com.devcollab.app.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// "2026-12-23T08:29:39.562Z" -> "3h ago". The tests pass their own "now".
fun timeAgo(date: String?, now: Instant = Instant.now()): String {
    if (date == null) return ""
    val time = Instant.parse(date)
    val seconds = Duration.between(time, now).seconds
    if (seconds < 45) return "just now"

    val minutes = seconds / 60
    if (minutes < 60) return "${minutes}m ago"
    val hours = minutes / 60
    if (hours < 24) return "${hours}h ago"
    val days = hours / 24
    if (days < 7) return "${days}d ago"

    // Older dates are written out, with the year only when it was long ago
    val pattern = if (days > 300) "d MMM yyyy" else "d MMM"
    return DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH).withZone(ZoneId.systemDefault()).format(time)
}

// "2026-12-31T00:00:00.000Z" -> "31 Dec". A due date is a day without a time, saved as midnight UTC.
// Reading only the first 10 characters keeps it the same day in every time zone.
fun dayAndMonth(date: String?): String {
    if (date == null) return ""
    val day = LocalDate.parse(date.take(10))
    return DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH).format(day)
}

// "2026-12-31T11:00:00.000Z" -> "Thu 31 Dec, 4:00 PM" in the time zone of the phone
fun dateTime(date: String, zone: ZoneId = ZoneId.systemDefault()): String {
    return DateTimeFormatter.ofPattern("EEE d MMM, h:mm a", Locale.ENGLISH).withZone(zone).format(Instant.parse(date))
}

// 16:00 -> "4:00 PM"
fun clockTime(time: LocalTime): String {
    return DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH).format(time)
}

// 1234.5 -> "$1,234.5"
fun money(amount: Double): String {
    val format = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))
    return "$" + format.format(amount)
}

// The number keyboard has no "/", so "1228" also counts as "12/28"
fun expiryDate(text: String): String {
    if (text.length == 4 && !text.contains("/")) {
        return text.take(2) + "/" + text.takeLast(2)
    }
    return text
}

// "Ayesha Khan" -> "AK"
fun initials(name: String): String {
    var result = ""
    for (word in name.trim().split(" ")) {
        if (word.isNotEmpty() && result.length < 2) {
            result += word[0].uppercase()
        }
    }
    return result
}

// "in-progress" -> "In progress", "developer" -> "Developer"
fun label(value: String): String {
    if (value == "todo") return "To do"
    return value.replace("-", " ").replaceFirstChar { it.uppercase() }
}

// "copy" -> "Copy", "transfer" -> "Ownership"
fun saleLabel(mode: String): String {
    return if (mode == "transfer") "Ownership" else "Copy"
}

// "2024-06" is a month. "June 2024" and "2024-13" aren't
fun isMonth(text: String): Boolean {
    val parts = text.split("-")
    if (parts.size != 2 || parts[0].length != 4 || parts[1].length != 2) return false
    val year = parts[0].toIntOrNull() ?: return false
    val month = parts[1].toIntOrNull() ?: return false
    return year >= 1900 && month in 1..12
}
