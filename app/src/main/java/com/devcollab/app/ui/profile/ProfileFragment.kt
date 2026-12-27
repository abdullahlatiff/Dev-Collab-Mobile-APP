// A person's profile, with the tabs Projects, Posts and Experience. My own has an Edit button.
// The Posts tab uses the same ViewModel, adapter and actions as the feed.
package com.devcollab.app.ui.profile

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
import com.devcollab.app.databinding.FragmentProfileBinding
import com.devcollab.app.models.Links
import com.devcollab.app.models.Post
import com.devcollab.app.models.ProfileResponse
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.ui.chats.StartChatViewModel
import com.devcollab.app.ui.chats.openStartedChat
import com.devcollab.app.ui.explore.ProjectAdapter
import com.devcollab.app.ui.feed.PostActions
import com.devcollab.app.ui.feed.PostAdapter
import com.devcollab.app.ui.feed.PostsViewModel
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.ui.report.openReport
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.label
import com.devcollab.app.utils.openLink
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.showChips
import com.devcollab.app.utils.showCover
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.devcollab.app.utils.showTextOrHide
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayout

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private val postsViewModel: PostsViewModel by viewModels()
    private val startChatViewModel: StartChatViewModel by viewModels()
    private val mainViewModel: MainViewModel by activityViewModels()
    private val projectAdapter = ProjectAdapter { project -> openProject(project) }
    private val experienceAdapter = ExperienceAdapter()
    private lateinit var postAdapter: PostAdapter
    private var username = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        username = requireArguments().getString("username") ?: ""
        binding.projectList.adapter = projectAdapter
        binding.experienceList.adapter = experienceAdapter
        binding.stateView.retryButton.setOnClickListener { viewModel.load(username) }
        binding.editButton.setOnClickListener { findNavController().navigate(R.id.editProfileFragment) }
        // Sent by EditProfileFragment
        setFragmentResultListener("profile-changed") { _, _ -> viewModel.load(username) }
        setUpPosts()
        setUpTabs()

        viewModel.state.observe(viewLifecycleOwner) { state -> showPage(state) }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
            }
        }
        openStartedChat(this, startChatViewModel)
        viewModel.loadOnce(username)
    }

    private fun setUpPosts() {
        postAdapter = PostAdapter(PostActions(this, postsViewModel))
        binding.postList.adapter = postAdapter
        binding.postList.itemAnimator = null
        binding.postsStateView.retryButton.setOnClickListener { postsViewModel.load() }
        binding.loadMoreButton.setOnClickListener { postsViewModel.loadNextPage() }
        setFragmentResultListener("post-deleted") { _, result ->
            postsViewModel.removePost(result.getString("postId") ?: "")
        }
        postsViewModel.refreshOpenedPost()

        mainViewModel.user.observe(viewLifecycleOwner) { user -> postAdapter.setMyId(user?.id) }
        postsViewModel.state.observe(viewLifecycleOwner) { state -> showPosts(state) }
        postsViewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                postsViewModel.onMessageShown()
            }
        }
    }

    private fun showPosts(state: UiState<List<Post>>) {
        showState(binding.postsStateView, binding.postList, state)
        binding.noPostsText.isVisible = state is UiState.Success && state.data.isEmpty()
        binding.loadMoreButton.isVisible = state is UiState.Success && postsViewModel.hasMore()
        if (state is UiState.Success) {
            postAdapter.submitList(state.data)
        }
    }

    private fun setUpTabs() {
        binding.tabs.selectTab(binding.tabs.getTabAt(viewModel.selectedTab))
        showTab(viewModel.selectedTab)
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = showTab(tab.position)
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    // 0 is Projects, 1 is Posts, 2 is Experience
    private fun showTab(position: Int) {
        viewModel.selectedTab = position
        binding.projectsTab.isVisible = position == 0
        binding.postsTab.isVisible = position == 1
        binding.experienceTab.isVisible = position == 2
        // Posts are loaded only when someone wants to see them
        if (position == 1) postsViewModel.openAuthor(username)
    }

    private fun showPage(state: UiState<ProfileResponse>) {
        showState(binding.stateView, binding.content, state)
        if (state is UiState.Success) {
            showUser(state.data.user)
            showLinks(state.data.user.links)
            showButtons(state.data)

            projectAdapter.submitList(state.data.projects)
            binding.noProjectsText.isVisible = state.data.projects.isEmpty()
            experienceAdapter.submitList(state.data.user.experience)
            binding.noExperienceText.isVisible = state.data.user.experience.isEmpty()
        }
    }

    // Nobody can follow, write to or report themselves
    private fun showButtons(profile: ProfileResponse) {
        val userId = profile.user.id
        binding.editButton.isVisible = profile.isMe
        binding.otherPersonButtons.isVisible = !profile.isMe
        binding.followButton.setText(if (profile.isFollowing) R.string.unfollow else R.string.follow)
        binding.followButton.setOnClickListener { viewModel.toggleFollow() }
        binding.messageButton.setOnClickListener { startChatViewModel.openDirect(userId) }
        binding.reportButton.setOnClickListener { openReport(this, "user", userId) }
    }

    private fun showUser(user: User) {
        showCover(binding.coverImage, user.username, user.cover)
        showAvatar(binding.avatar, user.name, user.username, user.avatar)
        binding.nameText.text = user.name
        binding.usernameText.text = getString(R.string.profile_username, user.username, label(user.kind))
        showTextOrHide(binding.headlineText, user.headline)
        showTextOrHide(binding.locationText, user.location)
        showTextOrHide(binding.bioText, user.bio)
        binding.followersText.text =
            getString(R.string.profile_followers, user.followersCount, user.followingCount)
        binding.availabilityText.setText(if (user.availability == "open") R.string.available else R.string.busy)
        showChips(binding.skillsHeading, binding.skillsGroup, user.skills)
    }

    private fun showLinks(links: Links) {
        binding.linksGroup.removeAllViews()
        addLink("GitHub", links.github)
        addLink("LinkedIn", links.linkedin)
        addLink("Website", links.website)
        addLink("X", links.twitter)
    }

    // A chip that opens the address in the browser
    private fun addLink(name: String, url: String) {
        if (url.isEmpty()) return
        val chip = Chip(requireContext())
        chip.text = name
        chip.setOnClickListener { openLink(requireContext(), url) }
        binding.linksGroup.addView(chip)
    }

    private fun openProject(project: Project) {
        findNavController().navigate(R.id.projectDetailFragment, argument("projectId", project.id))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.projectList.adapter = null
        binding.experienceList.adapter = null
        binding.postList.adapter = null
        _binding = null
    }
}
