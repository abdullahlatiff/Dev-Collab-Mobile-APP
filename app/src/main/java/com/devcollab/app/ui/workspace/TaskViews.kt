// Shows a task's priority and due date. The board cards and the list rows share it.
package com.devcollab.app.ui.workspace

import android.widget.TextView
import androidx.core.content.ContextCompat
import com.devcollab.app.R
import com.devcollab.app.models.Task
import com.devcollab.app.utils.dayAndMonth
import com.devcollab.app.utils.label
import com.devcollab.app.utils.showTextOrHide
import java.time.LocalDate

fun showPriority(view: TextView, priority: String) {
    val colorId = when (priority) {
        "high" -> R.color.danger
        "medium" -> R.color.status_abandoned
        else -> R.color.text_muted
    }
    view.text = label(priority)
    view.setTextColor(ContextCompat.getColor(view.context, colorId))
}

// "3 Jan", or "Overdue · 3 Jan" in red
fun showDueDate(view: TextView, task: Task) {
    val isOverdue = task.isOverdue(LocalDate.now().toString())
    var text = dayAndMonth(task.dueDate)
    if (isOverdue) text = view.context.getString(R.string.overdue, text)
    showTextOrHide(view, text)
    val colorId = if (isOverdue) R.color.danger else R.color.text_muted
    view.setTextColor(ContextCompat.getColor(view.context, colorId))
}
