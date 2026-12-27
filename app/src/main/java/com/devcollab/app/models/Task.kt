// A task on the workspace board, and the form to add or edit one.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class Task(
    @SerializedName("_id") val id: String = "",
    val title: String = "",
    val description: String = "",
    // "todo", "in-progress", "review" or "done"
    val status: String = "todo",
    // "low", "medium" or "high"
    val priority: String = "medium",
    val label: String = "",
    // null when nobody has the task
    val assignee: UserCard? = null,
    val dueDate: String? = null,
    // The place in its column, starting at 0
    val order: Int = 0,
    val createdAt: String? = null
) {
    // today is a date like "2026-12-31". Dates in this form can be compared as text
    fun isOverdue(today: String): Boolean {
        return dueDate != null && status != "done" && dueDate.take(10) < today
    }

    companion object {
        // The board columns, from left to right
        val STATUSES = listOf("todo", "in-progress", "review", "done")
        val PRIORITIES = listOf("low", "medium", "high")
    }
}

data class TaskList(val items: List<Task> = emptyList())

data class TaskResponse(val task: Task = Task())

// Always sent with all 7 fields: the server resets every field that is missing
data class TaskForm(
    val title: String = "",
    val description: String = "",
    val status: String = "todo",
    val priority: String = "medium",
    val label: String = "",
    // A user id, or null for nobody
    val assignee: String? = null,
    // A date like "2026-12-31", or null
    val dueDate: String? = null
) {
    companion object {
        fun from(task: Task): TaskForm {
            return TaskForm(
                title = task.title,
                description = task.description,
                status = task.status,
                priority = task.priority,
                label = task.label,
                assignee = task.assignee?.id,
                dueDate = task.dueDate?.take(10)
            )
        }
    }
}

// All task ids of one column, in their new order
data class ColumnOrder(val status: String, val ids: List<String>)
