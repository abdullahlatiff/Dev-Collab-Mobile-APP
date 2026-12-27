// Fills the rows of the List tab.
package com.devcollab.app.ui.workspace

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemTaskRowBinding
import com.devcollab.app.models.Task
import com.devcollab.app.utils.label

class TaskRowAdapter(
    private val onClick: (Task) -> Unit,
    private val onDoneClick: (Task) -> Unit
) : ListAdapter<Task, TaskRowAdapter.RowHolder>(TaskCardAdapter.TaskDiff) {

    class RowHolder(val binding: ItemTaskRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder {
        val inflater = LayoutInflater.from(parent.context)
        return RowHolder(ItemTaskRowBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        val task = getItem(position)
        val binding = holder.binding
        val context = holder.itemView.context
        val assigneeName = task.assignee?.name ?: context.getString(R.string.unassigned)

        binding.titleText.text = task.title
        // "In progress · Ayesha Khan"
        binding.infoText.text = context.getString(R.string.two_parts, label(task.status), assigneeName)
        showPriority(binding.priorityText, task.priority)
        showDueDate(binding.dueText, task)

        binding.doneBox.isChecked = task.status == "done"
        binding.doneBox.contentDescription = context.getString(R.string.mark_done, task.title)
        // A click listener runs only for real taps, not when the line above sets the tick
        binding.doneBox.setOnClickListener { onDoneClick(task) }
        binding.root.setOnClickListener { onClick(task) }
    }
}
