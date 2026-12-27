// Fills the bubbles of Ask AI. My questions are on the right, the answers on the left.
package com.devcollab.app.ui.assistant

import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemAssistantBinding
import io.noties.markwon.Markwon

class AssistantAdapter(private val markwon: Markwon) :
    ListAdapter<AssistantLine, AssistantAdapter.LineHolder>(LineDiff) {

    class LineHolder(val binding: ItemAssistantBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LineHolder {
        val inflater = LayoutInflater.from(parent.context)
        return LineHolder(ItemAssistantBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: LineHolder, position: Int) {
        val line = getItem(position)
        val binding = holder.binding
        val isMine = line.message.role == "user"

        val textColor = if (isMine) R.color.white else R.color.text
        binding.messageText.setTextColor(ContextCompat.getColor(binding.root.context, textColor))
        binding.bubble.setBackgroundResource(if (isMine) R.drawable.bg_bubble_mine else R.drawable.bg_bubble_other)
        binding.basicText.isVisible = line.isBasicAnswer

        // The answers are Markdown: lists, bold text and links
        if (isMine) {
            binding.messageText.text = line.message.text
        } else {
            markwon.setMarkdown(binding.messageText, line.message.text)
        }

        // Moves the bubble to the right or left side
        val params = binding.bubble.layoutParams as FrameLayout.LayoutParams
        params.gravity = if (isMine) Gravity.END else Gravity.START
        binding.bubble.layoutParams = params
    }

    object LineDiff : DiffUtil.ItemCallback<AssistantLine>() {
        // Lines are never changed or removed, so the same line is the same object
        override fun areItemsTheSame(old: AssistantLine, new: AssistantLine) = old === new
        override fun areContentsTheSame(old: AssistantLine, new: AssistantLine) = old == new
    }
}
