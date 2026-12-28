// The post page: one post, its comments, and a field to write a comment.
package com.devcollab.app.ui.postdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import com.devcollab.app.databinding.FragmentPostDetailBinding
import com.devcollab.app.models.Comment
import com.devcollab.app.models.Post
import com.devcollab.app.models.UiState
import com.devcollab.app.ui.feed.PostActions
import com.devcollab.app.ui.feed.PostAdapter
import com.devcollab.app.ui.feed.PostsViewModel
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.ui.report.openReport
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState

class PostDetailFragment : Fragment() {

    private var _binding: FragmentPostDetailBinding? = null
    private val binding get() = _binding!!
    private val postsViewModel: PostsViewModel by viewModels()
    private val commentsViewModel: CommentsViewModel by viewModels()
    private val mainViewModel: MainViewModel by activityViewModels()
    private lateinit var postAdapter: PostAdapter
    private lateinit var commentAdapter: CommentAdapter
    private var postId = ""

    // true after I sent a comment, until the list shows it
    private var mustScrollDown = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPostDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        postId = requireArguments().getString("postId") ?: ""
        setUpList()
        binding.sendButton.setOnClickListener {
            commentsViewModel.send(postId, binding.commentInput.text.toString().trim())
        }
        binding.stateView.retryButton.setOnClickListener {
            postsViewModel.load()
            commentsViewModel.load(postId)
        }

        mainViewModel.user.observe(viewLifecycleOwner) { showPage() }
        postsViewModel.state.observe(viewLifecycleOwner) { showPage() }
        commentsViewModel.state.observe(viewLifecycleOwner) { state ->
            showPage()
            // The number of comments on the post has changed too
            if (state is UiState.Success) postsViewModel.refreshPost(postId)
        }
        commentsViewModel.sendState.observe(viewLifecycleOwner) { state -> showSendState(state) }
        showErrorMessages()

        postsViewModel.openPost(postId)
        commentsViewModel.loadOnce(postId)
    }

    private fun setUpList() {
        val actions = PostActions(this, postsViewModel)
        postAdapter = PostAdapter(actions)
        commentAdapter = CommentAdapter(
            onPersonClick = { person -> actions.onPersonClicked(person) },
            onDeleteClick = { comment -> commentsViewModel.delete(comment) },
            onReportClick = { comment -> openReport(this, "comment", comment.id) }
        )
        // ConcatAdapter puts two adapters in one list: first the post, then the comments
        binding.list.adapter = ConcatAdapter(postAdapter, commentAdapter)
        binding.list.itemAnimator = null
    }

    // The page needs both the post and the comments, so it waits for both
    private fun showPage() {
        val postState = postsViewModel.state.value ?: UiState.Loading
        val commentState = commentsViewModel.state.value ?: UiState.Loading
        val pageState = if (postState is UiState.Success) commentState else postState

        showState(binding.stateView, binding.list, pageState)
        binding.commentBar.isVisible = pageState is UiState.Success
        if (postState is UiState.Success) showPost(postState.data)
        if (commentState is UiState.Success) showComments(commentState.data)
    }

    private fun showPost(posts: List<Post>) {
        if (posts.isEmpty()) {
            // The person deleted the post: tell the previous screen and go back
            setFragmentResult("post-deleted", argument("postId", postId))
            findNavController().popBackStack()
            return
        }
        val myId = mainViewModel.user.value?.id
        val authorId = posts[0].author?.id
        postAdapter.setMyId(myId)
        postAdapter.submitList(posts)
        commentAdapter.setRights(myId, authorId != null && authorId == myId)
    }

    private fun showComments(comments: List<Comment>) {
        // The second part runs when the new comments are in the list
        commentAdapter.submitList(comments) {
            // The post is number 0, so the last comment has the number comments.size
            if (mustScrollDown) _binding?.list?.scrollToPosition(comments.size)
            mustScrollDown = false
        }
    }

    private fun showSendState(state: UiState<Comment>?) {
        binding.sendButton.isEnabled = state !is UiState.Loading
        if (state is UiState.Success) {
            removeSentText()
            mustScrollDown = true
            commentsViewModel.onSendResultShown()
        } else if (state is UiState.Error) {
            showMessage(requireContext(), state.message)
            commentsViewModel.onSendResultShown()
        }
    }

    // Keeps what the person typed while the comment was on its way
    private fun removeSentText() {
        val typed = binding.commentInput.text.toString().trimStart()
        val rest = typed.removePrefix(commentsViewModel.sentText).trimStart()
        binding.commentInput.setText(rest)
        binding.commentInput.setSelection(rest.length)
    }

    private fun showErrorMessages() {
        postsViewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                postsViewModel.onMessageShown()
            }
        }
        commentsViewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                commentsViewModel.onMessageShown()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.list.adapter = null
        _binding = null
    }
}
