// The short version of a person, used in lists, cards and teams.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class UserCard(
    @SerializedName("_id") val id: String = "",
    val name: String = "",
    val username: String = "",
    val avatar: String? = null,
    val headline: String = "",
    val kind: String = "developer",
    // "open" or "busy"
    val availability: String = "",
    val skills: List<String> = emptyList(),
    // These two are only sent by the People list
    val followersCount: Int = 0,
    val location: String = "",
    // Only sent by an open chat
    val lastSeenAt: String? = null
)
