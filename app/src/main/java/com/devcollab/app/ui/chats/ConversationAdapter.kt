// Fills the rows of the chat list.
package com.devcollab.app.ui.chats

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemConversationBinding
import com.devcollab.app.models.Conversation
import com.devcollab.app.utils.timeAgo

class ConversationAdapter(private val onClick: (Conversation) -> Unit) :
    ListAdapter<Conversation, ConversationAdapter.ConversationHolder>(ConversationDiff) {

    class ConversationHolder(val binding: ItemConversationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ConversationHolder(ItemConversationBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ConversationHolder, position: Int) {
        val chat = getItem(position)
        val binding = holder.binding
        val context = holder.itemView.context
        val isUnread = chat.unread > 0

        showChatPicture(binding.avatar, chat)
        binding.nameText.text = chatName(context, chat)
        binding.lastText.text = chat.lastMessage?.text ?: context.getString(R.string.no_messages)
        binding.lastText.setTypeface(null, if (isUnread) Typeface.BOLD else Typeface.NORMAL)
        binding.timeText.text = timeAgo(chat.lastMessage?.at ?: chat.updatedAt)
        binding.unreadText.isVisible = isUnread
        binding.unreadText.text = chat.unread.toString()
        binding.root.setOnClickListener { onClick(chat) }
    }

    object ConversationDiff : DiffUtil.ItemCallback<Conversation>() {
        override fun areItemsTheSame(old: Conversation, new: Conversation) = old.id == new.id
        override fun areContentsTheSame(old: Conversation, new: Conversation) = old == new
    }
}
