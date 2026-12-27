// A project, as sent by Explore, the project page and profiles.
// Lists send fewer fields, and the missing ones keep their default values.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class Project(
    @SerializedName("_id") val id: String = "",
    val title: String = "",
    val summary: String = "",
    // Markdown text
    val description: String = "",
    val category: String = "",
    // "idea", "in-progress", "abandoned" or "completed"
    val status: String = "idea",
    val techStack: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val rolesNeeded: List<String> = emptyList(),
    val repoUrl: String = "",
    val demoUrl: String = "",
    val progress: Int = 0,
    // Image id, or null when there is no cover
    val cover: String? = null,
    val images: List<FileInfo> = emptyList(),
    val files: List<FileInfo> = emptyList(),
    val openToCollab: Boolean = false,
    // null if the owner's account was deleted
    val owner: UserCard? = null,
    val members: List<Member> = emptyList(),
    val sale: Sale = Sale(),
    val views: Int = 0,
    val updatedAt: String? = null,
    // A draft is visible only to its owner
    val isDraft: Boolean = false,
    // The step to continue a draft from, 1 to 5
    val wizardStep: Int = 1,
    // Not null while the project is in the trash
    val deletedAt: String? = null,
    // Only an admin can restore such a project
    val removedByAdmin: Boolean = false
)

data class Sale(
    // "none", "copy" or "transfer"
    val mode: String = "none",
    val price: Double = 0.0,
    // After selling the ownership, the seller stays on the team
    val keepSeller: Boolean = false
)

data class Member(
    // null if the account was deleted
    val user: UserCard? = null,
    val title: String = ""
)

data class FileInfo(
    // Missing when the file is locked
    val fileId: String? = null,
    val name: String = "",
    val size: Long = 0,
    // Such as "image/jpeg"
    val type: String = ""
)

data class ProjectResponse(
    val project: Project = Project(),
    val access: ProjectAccess = ProjectAccess()
)

// What the logged-in person may do with the project
data class ProjectAccess(
    val isOwner: Boolean = false,
    val isMember: Boolean = false,
    // The id of my unanswered request to join, or null
    val pendingRequestId: String? = null,
    val canDownload: Boolean = false,
    // I paid for a copy and didn't ask for a refund
    val boughtCopy: Boolean = false
)

data class ProjectList(val items: List<Project> = emptyList())

// The answer to an upload. Only the part that changed is filled in.
data class MediaResponse(
    val cover: String? = null,
    val images: List<FileInfo> = emptyList(),
    val files: List<FileInfo> = emptyList()
)

// Choices for the filter screen and the project wizard
data class BrowseMeta(
    val categories: List<String> = emptyList(),
    val statuses: List<String> = emptyList(),
    val tech: List<String> = emptyList()
)
