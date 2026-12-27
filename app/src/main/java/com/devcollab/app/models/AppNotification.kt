// One line on the Notifications screen, and the numbers for the badges.
// Called AppNotification because Android has its own class named Notification.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class AppNotification(
    @SerializedName("_id") val id: String = "",
    // Who caused it. null if nobody did or the account was deleted
    val actor: UserCard? = null,
    val title: String = "",
    val body: String = "",
    // A path of the website, such as "/projects/64f...". Can be empty
    val link: String = "",
    val read: Boolean = false,
    val createdAt: String? = null
)

data class Badges(
    val notifications: Int = 0,
    // Join requests waiting for my answer
    val requests: Int = 0,
    // The number of chats with something new, not the number of messages
    val messages: Int = 0,
    // Open reports. Always 0 for people who aren't admins
    val reports: Int = 0
)
