// Fills the timeline, such as "Ayesha Khan added the task ...".
package com.devcollab.app.ui.workspace

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemTimelineBinding
import com.devcollab.app.models.ActivityItem
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.timeAgo

class TimelineAdapter : ListAdapter<ActivityItem, TimelineAdapter.TimelineHolder>(TimelineDiff) {

    class TimelineHolder(val binding: ItemTimelineBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimelineHolder {
        val inflater = LayoutInflater.from(parent.context)
        return TimelineHolder(ItemTimelineBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: TimelineHolder, position: Int) {
        val item = getItem(position)
        val binding = holder.binding
        val context = holder.itemView.context
        val actor = item.actor
        val name = actor?.name ?: context.getString(R.string.deleted_user)

        showAvatar(binding.avatar, name, actor?.username ?: "", actor?.avatar)
        binding.activityText.text = context.getString(R.string.activity_line, name, item.text)
        binding.timeText.text = timeAgo(item.createdAt)
    }

    object TimelineDiff : DiffUtil.ItemCallback<ActivityItem>() {
        override fun areItemsTheSame(old: ActivityItem, new: ActivityItem) = old.id == new.id
        override fun areContentsTheSame(old: ActivityItem, new: ActivityItem) = old == new
    }
}
