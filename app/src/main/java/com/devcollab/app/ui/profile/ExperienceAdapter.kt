// Fills the Experience tab on a profile.
package com.devcollab.app.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemExperienceBinding
import com.devcollab.app.models.Experience
import com.devcollab.app.utils.showTextOrHide

class ExperienceAdapter : ListAdapter<Experience, ExperienceAdapter.ExperienceHolder>(ExperienceDiff) {

    class ExperienceHolder(val binding: ItemExperienceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExperienceHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ExperienceHolder(ItemExperienceBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ExperienceHolder, position: Int) {
        val item = getItem(position)
        val present = holder.itemView.context.getString(R.string.present)

        holder.binding.titleText.text = item.title
        showTextOrHide(holder.binding.companyText, item.company)
        showTextOrHide(holder.binding.datesText, dates(item, present))
        showTextOrHide(holder.binding.descriptionText, item.description)
    }

    // "2024-06 – Present". Either date can be missing
    private fun dates(item: Experience, present: String): String {
        val end = if (item.current) present else item.to
        if (item.from.isEmpty()) return end
        if (end.isEmpty()) return item.from
        return item.from + " – " + end
    }

    object ExperienceDiff : DiffUtil.ItemCallback<Experience>() {
        override fun areItemsTheSame(old: Experience, new: Experience) = old.id == new.id
        override fun areContentsTheSame(old: Experience, new: Experience) = old == new
    }
}
