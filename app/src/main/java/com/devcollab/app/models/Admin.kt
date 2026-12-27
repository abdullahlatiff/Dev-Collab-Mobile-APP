// What the Admin screens receive and send. Only admins get answers from these endpoints.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class AdminStats(
    val totals: AdminTotals = AdminTotals(),
    // Status -> number of projects
    val byStatus: Map<String, Int> = emptyMap(),
    // The last 14 days, oldest first
    val days: List<AdminDay> = emptyList()
)

data class AdminTotals(
    val users: Int = 0,
    val projects: Int = 0,
    val forSale: Int = 0,
    val orders: Int = 0,
    val revenue: Double = 0.0,
    val posts: Int = 0,
    val openReports: Int = 0
)

data class AdminDay(val date: String = "", val signups: Int = 0, val sales: Int = 0)

data class AdminUser(
    @SerializedName("_id") val id: String = "",
    val name: String = "",
    val username: String = "",
    val email: String = "",
    // "user" or "admin"
    val role: String = "user",
    val isBanned: Boolean = false,
    val createdAt: String? = null
)

// Not the class Order, because here "project" is only an id
data class AdminOrder(
    @SerializedName("_id") val id: String = "",
    val buyer: UserCard? = null,
    val seller: UserCard? = null,
    val projectTitle: String = "",
    val mode: String = "copy",
    val amount: Double = 0.0,
    val status: String = "paid",
    val createdAt: String? = null
)

data class Report(
    @SerializedName("_id") val id: String = "",
    val reporter: UserCard? = null,
    // "user", "project", "post" or "comment"
    val targetType: String = "",
    // null if it was deleted
    val target: ReportTarget? = null,
    val reason: String = "",
    val details: String = "",
    // "open", "resolved" or "dismissed"
    val status: String = "open",
    val resolvedBy: UserCard? = null,
    val resolution: String? = null,
    val createdAt: String? = null
)

data class ReportTarget(
    val label: String = "",
    // A path of the website, such as "/projects/64f..."
    val link: String = "",
    // Such as "live", "removed" or "hidden"
    val state: String = ""
)

// One line of the log of everything admins did
data class AuditEntry(
    @SerializedName("_id") val id: String = "",
    val admin: UserCard? = null,
    // Such as "ban_user"
    val action: String = "",
    val targetType: String = "",
    val details: String = "",
    val createdAt: String? = null
)

// Fields that are null are not sent, so they don't change
data class UserChange(val role: String? = null, val isBanned: Boolean? = null, val note: String = "")

data class AdminNote(val note: String)

data class ReportAnswer(val status: String, val action: String, val resolution: String)
