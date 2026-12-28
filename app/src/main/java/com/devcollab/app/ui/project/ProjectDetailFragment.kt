// The project page. ProjectButtons decides which buttons show.
package com.devcollab.app.ui.project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentProjectDetailBinding
import com.devcollab.app.models.Project
import com.devcollab.app.models.ProjectResponse
import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserCard
import com.devcollab.app.repository.ProjectUpdates
import com.devcollab.app.ui.chats.StartChatViewModel
import com.devcollab.app.ui.chats.openStartedChat
import com.devcollab.app.ui.downloads.DownloadViewModel
import com.devcollab.app.ui.downloads.showFileRows
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.ui.people.PersonAdapter
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.money
import com.devcollab.app.utils.openLink
import com.devcollab.app.utils.saleLabel
import com.devcollab.app.utils.showChips
import com.devcollab.app.utils.showCover
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.devcollab.app.utils.showStatus
import com.devcollab.app.utils.timeAgo
import io.noties.markwon.Markwon

class ProjectDetailFragment : Fragment() {

    private var _binding: FragmentProjectDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProjectDetailViewModel by viewModels()
    private val imageAdapter = ImageAdapter()
    private val startChatViewModel: StartChatViewModel by viewModels()
    private val mainViewModel: MainViewModel by activityViewModels()
    private val downloadViewModel: DownloadViewModel by activityViewModels()
    private lateinit var buttons: ProjectButtons
    private var projectId = ""
    private val teamAdapter = PersonAdapter { person -> openProfile(person) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProjectDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        projectId = requireArguments().getString("projectId") ?: ""
        binding.imageList.adapter = imageAdapter
        binding.teamList.adapter = teamAdapter
        binding.stateView.retryButton.setOnClickListener { viewModel.load(projectId) }

        viewModel.state.observe(viewLifecycleOwner) { state -> showPage(state) }
        // Runs when the page opens, and again after one of my projects or requests changed
        ProjectUpdates.number.observe(viewLifecycleOwner) { number -> viewModel.loadIfChanged(projectId, number) }
        buttons = ProjectButtons(this, binding, viewModel, projectId)
        buttons.setUp()
        openStartedChat(this, startChatViewModel)
        showMessages()
    }

    private fun showMessages() {
        viewModel.isDeleted.observe(viewLifecycleOwner) { isDeleted ->
            if (isDeleted) findNavController().popBackStack()
        }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
            }
        }
    }

    // The Activity's ViewModel knows who is logged in
    fun leaveTeam() {
        val myId = mainViewModel.user.value?.id ?: return
        viewModel.leaveTeam(projectId, myId)
    }

    fun messageOwner(owner: UserCard) = startChatViewModel.openDirect(owner.id)

    private fun showPage(state: UiState<ProjectResponse>) {
        showState(binding.stateView, binding.content, state)
        if (state is UiState.Success) {
            val project = state.data.project
            buttons.show(project, state.data.access)
            showHeader(project)
            showSale(project)
            showDetails(project)
            showFiles(project, state.data.access.canDownload)
            showTeam(project)
        }
    }

    private fun showHeader(project: Project) {
        showCover(binding.coverImage, project.title, project.cover)
        showStatus(binding.statusText, project.status)
        binding.categoryText.text = project.category
        binding.openText.isVisible = project.openToCollab
        binding.titleText.text = project.title
        binding.summaryText.text = project.summary
        binding.viewsText.text = resources.getQuantityString(
            R.plurals.project_views, project.views, project.views, timeAgo(project.updatedAt)
        )
        binding.progressText.text = getString(R.string.project_progress, project.progress)
        binding.progressIndicator.progress = project.progress
    }

    private fun showSale(project: Project) {
        val sale = project.sale
        binding.saleCard.isVisible = sale.mode != "none"
        binding.priceText.text = getString(R.string.price_tag, money(sale.price), saleLabel(sale.mode))
        if (sale.mode == "transfer") {
            binding.saleText.setText(R.string.sale_transfer)
        } else {
            binding.saleText.setText(R.string.sale_copy)
        }
    }

    private fun showDetails(project: Project) {
        // The description is Markdown. Markwon turns it into headings, lists and bold text
        Markwon.create(requireContext()).setMarkdown(binding.descriptionText, project.description)

        binding.repoButton.isVisible = project.repoUrl.isNotEmpty()
        binding.repoButton.setOnClickListener { openLink(requireContext(), project.repoUrl) }
        binding.demoButton.isVisible = project.demoUrl.isNotEmpty()
        binding.demoButton.setOnClickListener { openLink(requireContext(), project.demoUrl) }

        binding.imagesHeading.isVisible = project.images.isNotEmpty()
        binding.imageList.isVisible = project.images.isNotEmpty()
        imageAdapter.submitList(project.images)

        showChips(binding.techHeading, binding.techGroup, project.techStack)
        showChips(binding.rolesHeading, binding.rolesGroup, project.rolesNeeded)
        showChips(binding.tagsHeading, binding.tagsGroup, project.tags)
    }

    // Without access the server sends no file ids, so the rows can't be tapped
    private fun showFiles(project: Project, canDownload: Boolean) {
        binding.filesHeading.isVisible = project.files.isNotEmpty()
        binding.filesHeading.setText(if (canDownload) R.string.files else R.string.files_locked)
        showFileRows(binding.filesBox, project.files) { file ->
            downloadViewModel.onFileClicked("projects/$projectId/files", file)
        }
    }

    private fun showTeam(project: Project) {
        val people = mutableListOf<UserCard>()
        for (member in project.members) {
            val person = member.user ?: UserCard(name = getString(R.string.deleted_user))
            // In a team the person's job matters more than their headline
            people.add(person.copy(headline = member.title, skills = emptyList()))
        }
        teamAdapter.submitList(people)
    }

    private fun openProfile(person: UserCard) {
        // Deleted accounts have no profile
        if (person.username.isEmpty()) return
        findNavController().navigate(R.id.profileFragment, argument("username", person.username))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.imageList.adapter = null
        binding.teamList.adapter = null
        _binding = null
    }
}
