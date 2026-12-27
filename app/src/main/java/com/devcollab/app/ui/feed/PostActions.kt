// What happens when something on a post card is tapped.
// The feed, profiles and the post page share it, so posts behave the same everywhere.
package com.devcollab.app.ui.feed

import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.models.FileInfo
import com.devcollab.app.models.Post
import com.devcollab.app.models.Project
import com.devcollab.app.models.UserCard
import com.devcollab.app.ui.downloads.DownloadViewModel
import com.devcollab.app.ui.report.openReport
import com.devcollab.app.utils.argument
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PostActions(private val fragment: Fragment, private val viewModel: PostsViewModel) {

    private val downloadViewModel: DownloadViewModel by fragment.activityViewModels()

    fun onLikeClicked(post: Post) {
        viewModel.toggleLike(post)
    }

    fun onBookmarkClicked(post: Post) {
        viewModel.toggleBookmark(post)
    }

    fun onCommentClicked(post: Post) {
        val navController = fragment.findNavController()
        // Already on the post page
        if (navController.currentDestination?.id == R.id.postDetailFragment) return
        viewModel.openedPostId = post.id
        navController.navigate(R.id.postDetailFragment, argument("postId", post.id))
    }

    fun onPersonClicked(person: UserCard?) {
        // Deleted accounts have no profile
        if (person == null || person.username.isEmpty()) return
        fragment.findNavController().navigate(R.id.profileFragment, argument("username", person.username))
    }

    fun onProjectClicked(project: Project) {
        fragment.findNavController().navigate(R.id.projectDetailFragment, argument("projectId", project.id))
    }

    fun onFileClicked(post: Post, file: FileInfo) {
        downloadViewModel.onFileClicked("feed/posts/${post.id}/files", file)
    }

    fun onReportClicked(post: Post) {
        openReport(fragment, "post", post.id)
    }

    // Asks first, because a deleted post can't be brought back
    fun onDeleteClicked(post: Post) {
        MaterialAlertDialogBuilder(fragment.requireContext())
            .setTitle(R.string.delete_post_question)
            .setMessage(R.string.delete_post_warning)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deletePost(post) }
            .show()
    }
}
