// The top of an open chat: picture, name, a second line and one button.
package com.devcollab.app.ui.chat

import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentChatBinding
import com.devcollab.app.models.Conversation
import com.devcollab.app.models.UserCard
import com.devcollab.app.ui.chats.chatName
import com.devcollab.app.ui.chats.showChatPicture
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.timeAgo
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.Duration
import java.time.Instant

class ChatHeader(
    private val fragment: ChatFragment,
    private val binding: FragmentChatBinding,
    private val onLeaveGroup: () -> Unit
) {

    private var shownChat: Conversation? = null

    fun show(conversation: Conversation, myId: String) {
        // This is called with every check for new messages, but the header stays the same
        if (conversation == shownChat) return
        shownChat = conversation

        // Only the chat list sends "other", so look for it among the members
        val chat = conversation.copy(other = conversation.findOther(myId))
        showChatPicture(binding.avatar, chat)
        binding.nameText.text = chatName(fragment.requireContext(), chat)
        when (chat.type) {
            "direct" -> showPerson(chat.other)
            "project" -> showProject(chat)
            else -> showGroup(chat)
        }
    }

    private fun showPerson(person: UserCard?) {
        binding.headerButton.isVisible = false
        binding.infoText.text = activeText(person?.lastSeenAt)
        if (person != null) {
            binding.header.setOnClickListener {
                fragment.findNavController().navigate(R.id.profileFragment, argument("username", person.username))
            }
        }
    }

    // The website also says "Active now" for people seen in the last 2 minutes
    private fun activeText(lastSeenAt: String?): String {
        if (lastSeenAt == null) return ""
        val silence = Duration.between(Instant.parse(lastSeenAt), Instant.now())
        if (silence.toMinutes() < 2) return fragment.getString(R.string.active_now)
        return fragment.getString(R.string.active_ago, timeAgo(lastSeenAt))
    }

    private fun showProject(chat: Conversation) {
        binding.infoText.text = fragment.getString(R.string.team_chat_members, chat.members.size)
        val project = chat.project
        binding.headerButton.isVisible = project != null
        binding.headerButton.setText(R.string.workspace)
        if (project != null) {
            binding.headerButton.setOnClickListener {
                fragment.findNavController().navigate(R.id.workspaceFragment, argument("projectId", project.id))
            }
        }
    }

    private fun showGroup(chat: Conversation) {
        binding.infoText.text = memberNames(chat)
        binding.headerButton.isVisible = true
        binding.headerButton.setText(R.string.leave)
        binding.headerButton.setOnClickListener { askLeave() }
    }

    // "Abdullah Lateef, Ayesha Khan"
    private fun memberNames(chat: Conversation): String {
        val names = mutableListOf<String>()
        for (member in chat.members) {
            names.add(member.user?.name ?: fragment.getString(R.string.deleted_user))
        }
        return names.joinToString(", ")
    }

    private fun askLeave() {
        MaterialAlertDialogBuilder(fragment.requireContext())
            .setTitle(R.string.leave_group_question)
            .setMessage(R.string.leave_group_explanation)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.leave) { _, _ -> onLeaveGroup() }
            .show()
    }
}
