// Fills the comments under a post.
package com.devcollab.app.ui.postdetail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemCommentBinding
import com.devcollab.app.models.Comment
import com.devcollab.app.models.UserCard
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.timeAgo

class CommentAdapter(
    private val onPersonClick: (UserCard?) -> Unit,
    private val onDeleteClick: (Comment) -> Unit,
    private val onReportClick: (Comment) -> Unit
) : ListAdapter<Comment, CommentAdapter.CommentHolder>(CommentDiff) {

    class CommentHolder(val binding: ItemCommentBinding) : RecyclerView.ViewHolder(binding.root)

    private var myId: String? = null
    private var isMyPost = false

    // People can delete their own comments, and every comment under their own post
    fun setRights(newMyId: String?, newIsMyPost: Boolean) {
        if (newMyId == myId && newIsMyPost == isMyPost) return
        myId = newMyId
        isMyPost = newIsMyPost
        notifyItemRangeChanged(0, itemCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentHolder {
        val inflater = LayoutInflater.from(parent.context)
        return CommentHolder(ItemCommentBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: CommentHolder, position: Int) {
        val comment = getItem(position)
        val author = comment.author
        val binding = holder.binding
        val name = author?.name ?: holder.itemView.context.getString(R.string.deleted_user)

        showAvatar(binding.avatar, name, author?.username ?: "", author?.avatar)
        binding.nameText.text = name
        binding.timeText.text = timeAgo(comment.createdAt)
        binding.commentText.text = comment.text
        binding.avatar.root.setOnClickListener { onPersonClick(author) }

        binding.menuButton.isVisible = myId != null
        binding.menuButton.setOnClickListener { openMenu(binding.menuButton, comment) }
    }

    private fun openMenu(button: View, comment: Comment) {
        val isMyComment = comment.author != null && comment.author.id == myId
        val menu = PopupMenu(button.context, button)
        if (isMyComment || isMyPost) {
            menu.menu.add(R.string.delete).setOnMenuItemClickListener {
                onDeleteClick(comment)
                true
            }
        }
        if (!isMyComment) {
            menu.menu.add(R.string.report).setOnMenuItemClickListener {
                onReportClick(comment)
                true
            }
        }
        menu.show()
    }

    object CommentDiff : DiffUtil.ItemCallback<Comment>() {
        override fun areItemsTheSame(old: Comment, new: Comment) = old.id == new.id
        override fun areContentsTheSame(old: Comment, new: Comment) = old == new
    }
}
