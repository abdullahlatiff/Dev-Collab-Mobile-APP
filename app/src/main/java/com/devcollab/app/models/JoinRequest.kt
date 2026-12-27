// A request to join a project, or an invite from its owner, as sent by /collab.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class JoinRequest(
    @SerializedName("_id") val id: String = "",
    // "request": from wants to join. "invite": the owner asks someone to join
    val type: String = "request",
    // "pending", "accepted", "rejected" or "cancelled"
    val status: String = "pending",
    val role: String = "",
    val message: String = "",
    // These three are null if the account or project was deleted
    val from: UserCard? = null,
    val to: UserCard? = null,
    val project: Project? = null,
    val createdAt: String? = null
)

data class JoinRequestList(val items: List<JoinRequest> = emptyList())

data class JoinRequestResponse(val request: JoinRequest = JoinRequest())

// What the app sends to ask for a place in a team
data class NewJoinRequest(val projectId: String, val role: String, val message: String)

// action is "accept", "reject" or "cancel"
data class JoinRequestAnswer(val action: String)
