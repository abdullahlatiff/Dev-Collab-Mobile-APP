// Fills the messages of a chat: mine on the right, others on the left, system lines in the middle.
package com.devcollab.app.ui.chat

import android.content.res.ColorStateList
import android.text.format.Formatter
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.TextViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemChatFileBinding
import com.devcollab.app.databinding.ItemChatPictureBinding
import com.devcollab.app.databinding.ItemMessageBinding
import com.devcollab.app.models.FileInfo
import com.devcollab.app.network.ApiClient
import com.devcollab.app.utils.showPicture
import com.devcollab.app.utils.showTextOrHide

class MessageAdapter(private val onFileClick: (FileInfo) -> Unit) : ListAdapter<ChatRow, MessageAdapter.MessageHolder>(RowDiff) {

    class MessageHolder(val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root)

    // Needed for the address of the pictures
    var chatId = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageHolder {
        val inflater = LayoutInflater.from(parent.context)
        return MessageHolder(ItemMessageBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: MessageHolder, position: Int) {
        val row = getItem(position)
        val binding = holder.binding
        val isSystemLine = row.message.sender == null

        showTextOrHide(binding.timeText, row.timeText)
        showTextOrHide(binding.nameText, row.senderName)
        showTextOrHide(binding.systemText, if (isSystemLine) row.message.text else "")
        binding.seenText.isVisible = row.isSeen
        binding.bubble.isVisible = !isSystemLine
        if (!isSystemLine) showBubble(binding, row)
    }

    private fun showBubble(binding: ItemMessageBinding, row: ChatRow) {
        val textColor = if (row.isMine) R.color.white else R.color.text
        binding.bubble.setBackgroundResource(if (row.isMine) R.drawable.bg_bubble_mine else R.drawable.bg_bubble_other)
        binding.messageText.setTextColor(ContextCompat.getColor(binding.root.context, textColor))
        // Links are underlined, so they don't need a colour of their own
        binding.messageText.setLinkTextColor(ContextCompat.getColor(binding.root.context, textColor))
        showTextOrHide(binding.messageText, row.message.text)

        // Moves the bubble to the right or left side
        val params = binding.bubble.layoutParams as LinearLayout.LayoutParams
        params.gravity = if (row.isMine) Gravity.END else Gravity.START
        binding.bubble.layoutParams = params

        // Rows are used again for other messages, so remove the old files first
        binding.filesBox.removeAllViews()
        for (file in row.message.files) {
            if (file.type.startsWith("image/")) {
                addPicture(binding.filesBox, file)
            } else {
                addFile(binding.filesBox, file, textColor)
            }
        }
    }

    private fun addPicture(box: LinearLayout, file: FileInfo) {
        val url = ApiClient.chatPictureUrl(chatId, file.fileId)
        val picture = ItemChatPictureBinding.inflate(LayoutInflater.from(box.context), box, true).root
        picture.contentDescription = file.name
        picture.load(url)
        picture.setOnClickListener { showPicture(box.context, url, file.name) }
    }

    // Such as "notes.pdf · 1.2 MB". Tapping it downloads the file
    private fun addFile(box: LinearLayout, file: FileInfo, textColor: Int) {
        val view = ItemChatFileBinding.inflate(LayoutInflater.from(box.context), box, true).root
        val size = Formatter.formatShortFileSize(box.context, file.size)
        view.text = box.context.getString(R.string.two_parts, file.name, size)
        val color = ContextCompat.getColor(box.context, textColor)
        view.setTextColor(color)
        TextViewCompat.setCompoundDrawableTintList(view, ColorStateList.valueOf(color))
        view.setOnClickListener { onFileClick(file) }
    }

    object RowDiff : DiffUtil.ItemCallback<ChatRow>() {
        override fun areItemsTheSame(old: ChatRow, new: ChatRow) = old.message.id == new.message.id
        override fun areContentsTheSame(old: ChatRow, new: ChatRow) = old == new
    }
}
