// The Home screen: the feed with the tabs For you, Following and Saved.
package com.devcollab.app.ui.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentFeedBinding
import com.devcollab.app.models.Post
import com.devcollab.app.models.UiState
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.utils.onEndReached
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.google.android.material.tabs.TabLayout

class FeedFragment : Fragment() {

    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PostsViewModel by viewModels()

    // MainActivity's ViewModel: it knows who is logged in
    private val mainViewModel: MainViewModel by activityViewModels()
    private lateinit var adapter: PostAdapter

    // The server's names for the tabs, in the order of the layout
    private val tabNames = listOf("for-you", "following", "saved")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = PostAdapter(PostActions(this, viewModel))
        binding.postList.adapter = adapter
        // Without this the whole card blinks when its heart changes
        binding.postList.itemAnimator = null
        onEndReached(binding.postList) { viewModel.loadNextPage() }
        binding.stateView.retryButton.setOnClickListener { viewModel.load() }
        binding.newPostButton.setOnClickListener { findNavController().navigate(R.id.newPostFragment) }

        setUpTabs()
        listenForChanges()

        mainViewModel.user.observe(viewLifecycleOwner) { user -> adapter.setMyId(user?.id) }
        viewModel.state.observe(viewLifecycleOwner) { state -> showPosts(state) }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
            }
        }
    }

    private fun setUpTabs() {
        if (viewModel.tab == null) {
            viewModel.openTab(tabNames[0])
        } else {
            // Coming back: select the tab that was open, before listening for taps
            val index = tabNames.indexOf(viewModel.tab)
            binding.tabs.selectTab(binding.tabs.getTabAt(index))
        }
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = viewModel.openTab(tabNames[tab.position])
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            // Tapping the open tab again refreshes it
            override fun onTabReselected(tab: TabLayout.Tab) = viewModel.openTab(tabNames[tab.position])
        })
    }

    // Other screens tell this one what changed
    private fun listenForChanges() {
        setFragmentResultListener("post-added") { _, result ->
            // A new post isn't bookmarked, so it doesn't belong in Saved
            if (viewModel.tab != "saved") {
                viewModel.addNewPost(result.getString("postId") ?: "")
            }
        }
        setFragmentResultListener("post-deleted") { _, result ->
            viewModel.removePost(result.getString("postId") ?: "")
        }
        viewModel.refreshOpenedPost()
    }

    private fun showPosts(state: UiState<List<Post>>) {
        showState(binding.stateView, binding.postList, state)
        if (state is UiState.Success) {
            val wasFirst = adapter.currentList.firstOrNull()?.id
            adapter.submitList(state.data) {
                // Scroll up when a new post was added at the top
                val isFirst = state.data.firstOrNull()?.id
                if (wasFirst != null && wasFirst != isFirst) _binding?.postList?.scrollToPosition(0)
            }
        }
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        binding.emptyText.setText(
            when (viewModel.tab) {
                "saved" -> R.string.feed_empty_saved
                "following" -> R.string.feed_empty_following
                else -> R.string.feed_empty
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.postList.adapter = null
        _binding = null
    }
}
