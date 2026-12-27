// Fills the cards on the Requests screen.
package com.devcollab.app.ui.requests

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemRequestBinding
import com.devcollab.app.models.JoinRequest
import com.devcollab.app.models.Project
import com.devcollab.app.models.UserCard
import com.devcollab.app.utils.label
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.showTextOrHide
import com.devcollab.app.utils.timeAgo

class RequestAdapter(private val listener: Listener) :
    ListAdapter<JoinRequest, RequestAdapter.RequestHolder>(RequestDiff) {

    // What can be tapped on a card. RequestsFragment decides what happens
    interface Listener {
        fun onAnswer(request: JoinRequest, action: String)
        fun onPersonClick(person: UserCard?)
        fun onProjectClick(project: Project)
        fun onWorkspaceClick(project: Project)
    }

    class RequestHolder(val binding: ItemRequestBinding) : RecyclerView.ViewHolder(binding.root)

    // true on the Received tab
    var isIncoming = true

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestHolder {
        val inflater = LayoutInflater.from(parent.context)
        return RequestHolder(ItemRequestBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RequestHolder, position: Int) {
        val request = getItem(position)
        val binding = holder.binding
        val context = holder.itemView.context
        val person = if (isIncoming) request.from else request.to
        val personName = person?.name ?: context.getString(R.string.deleted_user)
        val project = request.project

        showAvatar(binding.avatar, personName, person?.username ?: "", person?.avatar)
        binding.avatar.root.setOnClickListener { listener.onPersonClick(person) }
        binding.titleText.text = context.getString(
            titleFor(request), personName, project?.title ?: context.getString(R.string.deleted_project)
        )
        binding.timeText.text = timeAgo(request.createdAt)
        showTextOrHide(binding.roleText, request.role)
        showTextOrHide(binding.messageText, request.message)
        showRequestStatus(binding.statusText, request.status)

        val isPending = request.status == "pending"
        binding.acceptButton.isVisible = isPending && isIncoming
        binding.declineButton.isVisible = isPending && isIncoming
        binding.cancelButton.isVisible = isPending && !isIncoming
        binding.workspaceButton.isVisible = request.status == "accepted" && project != null
        binding.acceptButton.setOnClickListener { listener.onAnswer(request, "accept") }
        binding.declineButton.setOnClickListener { listener.onAnswer(request, "reject") }
        binding.cancelButton.setOnClickListener { listener.onAnswer(request, "cancel") }
        if (project != null) {
            binding.root.setOnClickListener { listener.onProjectClick(project) }
            binding.workspaceButton.setOnClickListener { listener.onWorkspaceClick(project) }
        } else {
            binding.root.setOnClickListener(null)
        }
    }

    // There are four sentences: a request or an invite, received or sent
    private fun titleFor(request: JoinRequest): Int {
        if (request.type == "invite") {
            return if (isIncoming) R.string.request_invited_you else R.string.request_you_invited
        }
        return if (isIncoming) R.string.request_wants_to_join else R.string.request_you_asked
    }

    private fun showRequestStatus(view: TextView, status: String) {
        val colorId = when (status) {
            "pending" -> R.color.accent
            "accepted" -> R.color.success
            "rejected" -> R.color.danger
            else -> R.color.text_muted
        }
        view.text = label(status)
        view.setTextColor(ContextCompat.getColor(view.context, colorId))
    }

    object RequestDiff : DiffUtil.ItemCallback<JoinRequest>() {
        override fun areItemsTheSame(old: JoinRequest, new: JoinRequest) = old.id == new.id
        override fun areContentsTheSame(old: JoinRequest, new: JoinRequest) = old == new
    }
}
