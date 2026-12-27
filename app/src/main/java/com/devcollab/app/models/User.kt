// A full user: the logged-in person, or the person on a profile page.
// Every field has a default value, so a field missing from the JSON doesn't become null.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("_id") val id: String = "",
    val name: String = "",
    val username: String = "",
    // Empty on other people's profiles, because it is private
    val email: String = "",
    val role: String = "user",
    val kind: String = "developer",
    val headline: String = "",
    val bio: String = "",
    val location: String = "",
    // "open" or "busy"
    val availability: String = "",
    val skills: List<String> = emptyList(),
    val experience: List<Experience> = emptyList(),
    val links: Links = Links(),
    // Image ids, or null when the person has no picture
    val avatar: String? = null,
    val cover: String? = null,
    val followersCount: Int = 0,
    val followingCount: Int = 0
)

data class Experience(
    @SerializedName("_id") val id: String = "",
    val title: String = "",
    val company: String = "",
    // Dates like "2024-06"
    val from: String = "",
    val to: String = "",
    val current: Boolean = false,
    val description: String = ""
)

// Full web addresses, or empty
data class Links(
    val github: String = "",
    val linkedin: String = "",
    val website: String = "",
    val twitter: String = ""
)

data class ProfileResponse(
    val user: User = User(),
    val projects: List<Project> = emptyList(),
    val postsCount: Int = 0,
    val isMe: Boolean = false,
    val isFollowing: Boolean = false
)
