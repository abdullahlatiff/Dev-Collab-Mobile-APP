// Fills person cards. Used by the People list and by the team on a project page.
package com.devcollab.app.ui.people

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemPersonBinding
import com.devcollab.app.models.UserCard
import com.devcollab.app.utils.label
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.showTextOrHide

class PersonAdapter(private val onClick: (UserCard) -> Unit) :
    ListAdapter<UserCard, PersonAdapter.PersonHolder>(PersonDiff) {

    class PersonHolder(val binding: ItemPersonBinding) : RecyclerView.ViewHolder(binding.root)

    init {
        // Keeps the scroll position when coming back from another screen
        stateRestorationPolicy = StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PersonHolder {
        val inflater = LayoutInflater.from(parent.context)
        return PersonHolder(ItemPersonBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: PersonHolder, position: Int) {
        val person = getItem(position)
        val binding = holder.binding

        showAvatar(binding.avatar, person.name, person.username, person.avatar)
        binding.nameText.text = person.name
        showTextOrHide(binding.usernameText, usernameLine(holder, person))
        showTextOrHide(binding.headlineText, person.headline)
        showTextOrHide(binding.skillsText, person.skills.take(4).joinToString(" · "))
        binding.root.setOnClickListener { onClick(person) }
    }

    // "@ayesha · Developer", or nothing for a deleted account
    private fun usernameLine(holder: PersonHolder, person: UserCard): String {
        if (person.username.isEmpty()) return ""
        val context = holder.itemView.context
        return context.getString(R.string.profile_username, person.username, label(person.kind))
    }

    object PersonDiff : DiffUtil.ItemCallback<UserCard>() {
        override fun areItemsTheSame(old: UserCard, new: UserCard) = old.id == new.id
        override fun areContentsTheSame(old: UserCard, new: UserCard) = old == new
    }
}
