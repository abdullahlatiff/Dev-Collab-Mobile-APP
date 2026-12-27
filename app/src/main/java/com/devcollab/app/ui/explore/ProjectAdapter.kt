// Fills project cards for a RecyclerView. Used by Explore, profiles and the landing screen.
package com.devcollab.app.ui.explore

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemProjectBinding
import com.devcollab.app.models.Project
import com.devcollab.app.utils.money
import com.devcollab.app.utils.saleLabel
import com.devcollab.app.utils.showCover
import com.devcollab.app.utils.showStatus
import com.devcollab.app.utils.showTextOrHide
import com.devcollab.app.utils.timeAgo

class ProjectAdapter(private val onClick: (Project) -> Unit) :
    ListAdapter<Project, ProjectAdapter.ProjectHolder>(ProjectDiff) {

    // Holds the views of one card, so they can be reused while scrolling
    class ProjectHolder(val binding: ItemProjectBinding) : RecyclerView.ViewHolder(binding.root)

    init {
        // Keeps the scroll position when coming back from another screen
        stateRestorationPolicy = StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ProjectHolder(ItemProjectBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ProjectHolder, position: Int) {
        val project = getItem(position)
        val binding = holder.binding

        showCover(binding.coverImage, project.title, project.cover)
        showStatus(binding.statusText, project.status)
        binding.openText.isVisible = project.openToCollab
        binding.titleText.text = project.title
        binding.summaryText.text = project.summary
        showTextOrHide(binding.techText, project.techStack.take(4).joinToString(" · "))
        binding.footerText.text = footer(project)

        binding.priceText.isVisible = project.sale.mode != "none"
        binding.priceText.text = holder.itemView.context.getString(
            R.string.price_tag, money(project.sale.price), saleLabel(project.sale.mode)
        )
        binding.root.setOnClickListener { onClick(project) }
    }

    // On profiles the server sends only the owner's id, so there is no name to show
    private fun footer(project: Project): String {
        val ownerName = project.owner?.name ?: ""
        val time = timeAgo(project.updatedAt)
        return if (ownerName.isEmpty()) time else "$ownerName · $time"
    }

    // Tells the list which cards changed, so only those are redrawn
    object ProjectDiff : DiffUtil.ItemCallback<Project>() {
        override fun areItemsTheSame(old: Project, new: Project) = old.id == new.id
        override fun areContentsTheSame(old: Project, new: Project) = old == new
    }
}
