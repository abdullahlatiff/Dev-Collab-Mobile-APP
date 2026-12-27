// Fills the cards of all five Admin lists.
package com.devcollab.app.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemAdminBinding
import com.devcollab.app.utils.showTextOrHide

class AdminAdapter(private val listener: Listener) : ListAdapter<AdminRow, AdminAdapter.RowHolder>(RowDiff) {

    interface Listener {
        fun onRowClick(row: AdminRow)
        fun onMoreClick(row: AdminRow, button: View)
    }

    class RowHolder(val binding: ItemAdminBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder {
        val inflater = LayoutInflater.from(parent.context)
        return RowHolder(ItemAdminBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        val row = getItem(position)
        val binding = holder.binding
        binding.titleText.text = row.title
        binding.subtitleText.text = row.subtitle
        showTextOrHide(binding.detailsText, row.details)
        showTextOrHide(binding.statusText, row.status)
        val color = if (row.isStatusBad) R.color.danger else R.color.success
        binding.statusText.setTextColor(ContextCompat.getColor(binding.root.context, color))

        binding.moreButton.isVisible = row.actions.isNotEmpty()
        binding.moreButton.setOnClickListener { listener.onMoreClick(row, binding.moreButton) }
        binding.root.setOnClickListener { listener.onRowClick(row) }
    }

    object RowDiff : DiffUtil.ItemCallback<AdminRow>() {
        override fun areItemsTheSame(old: AdminRow, new: AdminRow) = old.id == new.id
        override fun areContentsTheSame(old: AdminRow, new: AdminRow) = old == new
    }
}
