// Fills the list of drafts on the New post screen.
package com.devcollab.app.ui.newpost

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.databinding.ItemDraftBinding
import com.devcollab.app.models.Draft

class DraftAdapter(
    private val onDraftClick: (Draft) -> Unit,
    private val onDeleteClick: (Draft) -> Unit
) : ListAdapter<Draft, DraftAdapter.DraftHolder>(DraftDiff) {

    class DraftHolder(val binding: ItemDraftBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DraftHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DraftHolder(ItemDraftBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: DraftHolder, position: Int) {
        val draft = getItem(position)
        holder.binding.draftText.text = draft.text
        holder.binding.draftText.setOnClickListener { onDraftClick(draft) }
        holder.binding.deleteButton.setOnClickListener { onDeleteClick(draft) }
    }

    object DraftDiff : DiffUtil.ItemCallback<Draft>() {
        override fun areItemsTheSame(old: Draft, new: Draft) = old.id == new.id
        override fun areContentsTheSame(old: Draft, new: Draft) = old == new
    }
}
