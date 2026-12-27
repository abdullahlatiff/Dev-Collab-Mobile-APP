// What the person fills in when making or editing a project, and the rules for it.
package com.devcollab.app.models

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

// The whole form. It is sent like this when a project is made.
data class ProjectForm(
    val title: String = "",
    val summary: String = "",
    val description: String = "",
    val category: String = "Web App",
    val status: String = "idea",
    val progress: Int = 0,
    val techStack: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val rolesNeeded: List<String> = emptyList(),
    val repoUrl: String = "",
    val demoUrl: String = "",
    val openToCollab: Boolean = true,
    val sale: Sale = Sale(),
    // The step to continue from, 1 to 5
    val wizardStep: Int = 1
) {
    // Only the fields that changed. The server writes a line in the project's
    // activity each time it gets a status or sale, even when it is the same.
    fun changesSince(old: ProjectForm): ProjectChanges {
        return ProjectChanges(
            title = if (title != old.title) title else null,
            summary = if (summary != old.summary) summary else null,
            description = if (description != old.description) description else null,
            category = if (category != old.category) category else null,
            status = if (status != old.status) status else null,
            progress = if (progress != old.progress) progress else null,
            techStack = if (techStack != old.techStack) techStack else null,
            tags = if (tags != old.tags) tags else null,
            rolesNeeded = if (rolesNeeded != old.rolesNeeded) rolesNeeded else null,
            repoUrl = if (repoUrl != old.repoUrl) repoUrl else null,
            demoUrl = if (demoUrl != old.demoUrl) demoUrl else null,
            openToCollab = if (openToCollab != old.openToCollab) openToCollab else null,
            sale = if (sale != old.sale) sale else null,
            wizardStep = if (wizardStep != old.wizardStep) wizardStep else null
        )
    }

    // The server refuses the whole form if one field is wrong. When the person leaves halfway,
    // wrong fields keep their last saved value, so the rest is still saved.
    fun withoutMistakes(saved: ProjectForm): ProjectForm {
        return copy(
            title = title.ifEmpty { saved.title.ifEmpty { NO_TITLE } },
            techStack = if (isListOk(techStack, MAX_TECH, MAX_TAG_LENGTH)) techStack else saved.techStack,
            tags = if (isListOk(tags, MAX_TAGS, MAX_TAG_LENGTH)) tags else saved.tags,
            rolesNeeded = if (isListOk(rolesNeeded, MAX_ROLES, MAX_ROLE_LENGTH)) rolesNeeded else saved.rolesNeeded,
            repoUrl = if (isLinkOk(repoUrl)) repoUrl else saved.repoUrl,
            demoUrl = if (isLinkOk(demoUrl)) demoUrl else saved.demoUrl,
            sale = if (isSaleOk(sale)) sale else saved.sale
        )
    }

    companion object {
        // The server's name for a draft that has no title yet
        const val NO_TITLE = "Untitled project"
        const val MAX_TECH = 15
        const val MAX_TAGS = 10
        const val MAX_ROLES = 8
        const val MAX_TAG_LENGTH = 30
        const val MAX_ROLE_LENGTH = 40
        const val MAX_PRICE = 100000.0

        // Fills the form from a project that already exists
        fun from(project: Project): ProjectForm {
            return ProjectForm(
                title = if (project.title == NO_TITLE) "" else project.title,
                summary = project.summary,
                description = project.description,
                category = project.category,
                status = project.status,
                progress = project.progress,
                techStack = project.techStack,
                tags = project.tags,
                rolesNeeded = project.rolesNeeded,
                repoUrl = project.repoUrl,
                demoUrl = project.demoUrl,
                openToCollab = project.openToCollab,
                sale = project.sale,
                // A published project is edited from the start
                wizardStep = if (project.isDraft) project.wizardStep else 1
            )
        }

        // "React, Node, " -> ["React", "Node"]
        fun splitList(text: String): List<String> {
            val items = mutableListOf<String>()
            for (part in text.split(",")) {
                val item = part.trim()
                if (item.isNotEmpty() && item !in items) items.add(item)
            }
            return items
        }

        fun isListOk(items: List<String>, maxItems: Int, maxLength: Int): Boolean {
            for (item in items) {
                if (item.length > maxLength) return false
            }
            return items.size <= maxItems
        }

        // Empty, or a full address such as https://github.com/me/app
        fun isLinkOk(link: String): Boolean {
            return link.isEmpty() || (link.toHttpUrlOrNull() != null && link.length <= 300)
        }

        fun isSaleOk(sale: Sale): Boolean {
            return sale.mode == "none" || (sale.price > 0 && sale.price <= MAX_PRICE)
        }
    }
}

// Gson leaves out fields that are null, so the server changes only the others
data class ProjectChanges(
    val title: String? = null,
    val summary: String? = null,
    val description: String? = null,
    val category: String? = null,
    val status: String? = null,
    val progress: Int? = null,
    val techStack: List<String>? = null,
    val tags: List<String>? = null,
    val rolesNeeded: List<String>? = null,
    val repoUrl: String? = null,
    val demoUrl: String? = null,
    val openToCollab: Boolean? = null,
    val sale: Sale? = null,
    val wizardStep: Int? = null
)
