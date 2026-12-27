// Fills the task cards in one column of the board.
package com.devcollab.app.ui.workspace

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemTaskCardBinding
import com.devcollab.app.models.Task
import com.devcollab.app.utils.label
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.showTextOrHide

class TaskCardAdapter(
    private val onClick: (Task) -> Unit,
    private val onMove: (Task, String) -> Unit
) : ListAdapter<Task, TaskCardAdapter.TaskHolder>(TaskDiff) {

    class TaskHolder(val binding: ItemTaskCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskHolder {
        val inflater = LayoutInflater.from(parent.context)
        return TaskHolder(ItemTaskCardBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: TaskHolder, position: Int) {
        val task = getItem(position)
        val binding = holder.binding
        val assignee = task.assignee

        binding.titleText.text = task.title
        showTextOrHide(binding.labelText, task.label)
        showPriority(binding.priorityText, task.priority)
        showDueDate(binding.dueText, task)
        binding.avatar.root.isVisible = assignee != null
        if (assignee != null) {
            showAvatar(binding.avatar, assignee.name, assignee.username, assignee.avatar)
        }
        binding.assigneeText.text = assignee?.name ?: holder.itemView.context.getString(R.string.unassigned)
        binding.root.setOnClickListener { onClick(task) }
        binding.moveButton.setOnClickListener { button -> openMoveMenu(button, task) }
    }

    // A small menu with the other three columns
    private fun openMoveMenu(button: View, task: Task) {
        val menu = PopupMenu(button.context, button)
        for (status in Task.STATUSES) {
            if (status == task.status) continue
            val item = menu.menu.add(button.context.getString(R.string.move_to, label(status)))
            item.setOnMenuItemClickListener {
                onMove(task, status)
                true
            }
        }
        menu.show()
    }

    object TaskDiff : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(old: Task, new: Task) = old.id == new.id
        override fun areContentsTheSame(old: Task, new: Task) = old == new
    }
}
