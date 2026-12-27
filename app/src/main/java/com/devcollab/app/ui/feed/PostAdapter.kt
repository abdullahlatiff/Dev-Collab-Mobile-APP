// Fills post cards for a RecyclerView. Taps go to PostActions.
package com.devcollab.app.ui.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemPostBinding
import com.devcollab.app.models.FileInfo
import com.devcollab.app.models.Post
import com.devcollab.app.ui.downloads.showFileRows
import com.devcollab.app.ui.project.ImageAdapter
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.showCover
import com.devcollab.app.utils.showTextOrHide
import com.devcollab.app.utils.timeAgo
import com.google.android.material.button.MaterialButton

class PostAdapter(private val actions: PostActions) :
    ListAdapter<Post, PostAdapter.PostHolder>(PostDiff) {

    // null until the logged-in user is loaded
    private var myId: String? = null

    // Each card has its own row of pictures, so each holder has its own ImageAdapter
    class PostHolder(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {
        val imageAdapter = ImageAdapter()

        init {
            binding.imageList.adapter = imageAdapter
        }
    }

    init {
        // Keeps the scroll position when coming back from another screen
        stateRestorationPolicy = StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }

    // The menu has "Delete" on my own posts and "Report" on all others
    fun setMyId(id: String?) {
        myId = id
        notifyItemRangeChanged(0, itemCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostHolder {
        val inflater = LayoutInflater.from(parent.context)
        return PostHolder(ItemPostBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: PostHolder, position: Int) {
        val post = getItem(position)
        showAuthor(holder.binding, post)
        showContent(holder, post)
        showProject(holder.binding, post)
        showButtons(holder.binding, post)
    }

    private fun showAuthor(binding: ItemPostBinding, post: Post) {
        val context = binding.root.context
        val name = post.author?.name ?: context.getString(R.string.deleted_user)
        showAvatar(binding.avatar, name, post.author?.username ?: "", post.author?.avatar)
        binding.nameText.text = name
        binding.timeText.text = timeAgo(post.createdAt)
        binding.avatar.root.setOnClickListener { actions.onPersonClicked(post.author) }
        binding.nameText.setOnClickListener { actions.onPersonClicked(post.author) }

        binding.menuButton.isVisible = myId != null
        binding.menuButton.setOnClickListener { openMenu(binding.menuButton, post) }
    }

    private fun openMenu(button: MaterialButton, post: Post) {
        val isMine = post.author != null && post.author.id == myId
        val menu = PopupMenu(button.context, button)
        menu.menu.add(if (isMine) R.string.delete else R.string.report)
        menu.setOnMenuItemClickListener {
            if (isMine) actions.onDeleteClicked(post) else actions.onReportClicked(post)
            true
        }
        menu.show()
    }

    private fun showContent(holder: PostHolder, post: Post) {
        showTextOrHide(holder.binding.postText, post.text)

        // ImageAdapter works with FileInfo, so wrap each image id in one
        val images = mutableListOf<FileInfo>()
        for (imageId in post.images) {
            images.add(FileInfo(fileId = imageId))
        }
        holder.binding.imageList.isVisible = images.isNotEmpty()
        holder.imageAdapter.submitList(images)

        showFileRows(holder.binding.filesBox, post.files) { file -> actions.onFileClicked(post, file) }
    }

    // The small box for a project shared in the post
    private fun showProject(binding: ItemPostBinding, post: Post) {
        val project = post.project
        binding.projectCard.isVisible = project != null
        if (project == null) return
        showCover(binding.projectCover, project.title, project.cover)
        binding.projectTitle.text = project.title
        binding.projectSummary.text = project.summary
        binding.projectCard.setOnClickListener { actions.onProjectClicked(project) }
    }

    private fun showButtons(binding: ItemPostBinding, post: Post) {
        val context = binding.root.context

        binding.likeButton.text = post.likesCount.toString()
        binding.likeButton.setIconResource(if (post.likedByMe) R.drawable.ic_heart_filled else R.drawable.ic_heart)
        showSelected(binding.likeButton, post.likedByMe)
        // Read aloud by TalkBack, the screen reader for blind people
        binding.likeButton.contentDescription = context.getString(R.string.likes_description, post.likesCount)
        binding.likeButton.setOnClickListener { actions.onLikeClicked(post) }

        binding.commentButton.text = post.commentsCount.toString()
        binding.commentButton.contentDescription =
            context.getString(R.string.comments_description, post.commentsCount)
        binding.commentButton.setOnClickListener { actions.onCommentClicked(post) }

        binding.bookmarkButton.setIconResource(
            if (post.bookmarkedByMe) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark
        )
        showSelected(binding.bookmarkButton, post.bookmarkedByMe)
        binding.bookmarkButton.setOnClickListener { actions.onBookmarkClicked(post) }
    }

    // Orange when it is on, grey when it is off
    private fun showSelected(button: MaterialButton, isOn: Boolean) {
        val colorId = if (isOn) R.color.accent else R.color.text_muted
        val color = ContextCompat.getColorStateList(button.context, colorId)
        button.isSelected = isOn
        button.iconTint = color
        button.setTextColor(color)
    }

    object PostDiff : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(old: Post, new: Post) = old.id == new.id
        override fun areContentsTheSame(old: Post, new: Post) = old == new
    }
}
