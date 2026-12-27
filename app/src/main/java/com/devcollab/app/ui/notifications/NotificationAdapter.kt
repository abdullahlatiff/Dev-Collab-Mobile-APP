// Fills the rows on the Notifications screen.
package com.devcollab.app.ui.notifications

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.databinding.ItemNotificationBinding
import com.devcollab.app.models.AppNotification
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.showTextOrHide
import com.devcollab.app.utils.timeAgo

class NotificationAdapter(
    private val onClick: (AppNotification) -> Unit,
    private val onDeleteClick: (AppNotification) -> Unit
) : ListAdapter<AppNotification, NotificationAdapter.NotificationHolder>(NotificationDiff) {

    class NotificationHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationHolder {
        val inflater = LayoutInflater.from(parent.context)
        return NotificationHolder(ItemNotificationBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: NotificationHolder, position: Int) {
        val notification = getItem(position)
        val binding = holder.binding
        val actor = notification.actor

        // Without a person, a bell takes the place of the photo
        binding.avatar.root.isVisible = actor != null
        binding.bellIcon.isVisible = actor == null
        if (actor != null) showAvatar(binding.avatar, actor.name, actor.username, actor.avatar)

        binding.titleText.text = notification.title
        binding.titleText.setTypeface(null, if (notification.read) Typeface.NORMAL else Typeface.BOLD)
        showTextOrHide(binding.bodyText, notification.body)
        binding.timeText.text = timeAgo(notification.createdAt)
        binding.unreadDot.isVisible = !notification.read
        binding.root.setOnClickListener { onClick(notification) }
        binding.deleteButton.setOnClickListener { onDeleteClick(notification) }
    }

    object NotificationDiff : DiffUtil.ItemCallback<AppNotification>() {
        override fun areItemsTheSame(old: AppNotification, new: AppNotification) = old.id == new.id
        override fun areContentsTheSame(old: AppNotification, new: AppNotification) = old == new
    }
}
