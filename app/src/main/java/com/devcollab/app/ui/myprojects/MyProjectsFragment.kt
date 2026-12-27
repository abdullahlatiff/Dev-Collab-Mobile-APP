// The Projects tab: everything I own, build or bought, in five tabs.
package com.devcollab.app.ui.myprojects

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentMyProjectsBinding
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.ProjectUpdates
import com.devcollab.app.ui.explore.ProjectAdapter
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout

class MyProjectsFragment : Fragment() {

    private var _binding: FragmentMyProjectsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MyProjectsViewModel by viewModels()
    private val adapter = ProjectAdapter { project -> onProjectClicked(project) }

    // The server's names for the tabs, in the order of the layout
    private val tabNames = listOf("published", "drafts", "collaborating", "purchased", "trash")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyProjectsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.projectList.adapter = adapter
        binding.stateView.retryButton.setOnClickListener { viewModel.refresh() }
        setUpTabs()

        viewModel.state.observe(viewLifecycleOwner) { state -> showProjects(state) }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
            }
        }
        // Runs when the screen opens, and again each time one of my projects changes
        ProjectUpdates.number.observe(viewLifecycleOwner) { viewModel.refresh() }
    }

    private fun setUpTabs() {
        // Coming back: select the tab that was open, before listening for taps
        val index = tabNames.indexOf(viewModel.tab)
        binding.tabs.selectTab(binding.tabs.getTabAt(index))
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = viewModel.openTab(tabNames[tab.position])
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) = viewModel.refresh()
        })
    }

    private fun showProjects(state: UiState<List<Project>>) {
        showState(binding.stateView, binding.projectList, state)
        binding.trashText.isVisible = viewModel.tab == "trash"
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        binding.emptyText.setText(
            when (viewModel.tab) {
                "drafts" -> R.string.my_empty_drafts
                "collaborating" -> R.string.my_empty_collaborating
                "purchased" -> R.string.my_empty_purchased
                "trash" -> R.string.my_empty_trash
                else -> R.string.my_empty_published
            }
        )
        if (state is UiState.Success) {
            adapter.submitList(state.data)
        }
    }

    private fun onProjectClicked(project: Project) {
        when (viewModel.tab) {
            "drafts" -> findNavController().navigate(R.id.wizardFragment, argument("projectId", project.id))
            "trash" -> openTrashDialog(project)
            else -> findNavController().navigate(R.id.projectDetailFragment, argument("projectId", project.id))
        }
    }

    private fun openTrashDialog(project: Project) {
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(project.title)
            .setNeutralButton(R.string.cancel, null)
            .setNegativeButton(R.string.delete_forever) { _, _ -> askDeleteForever(project) }
        if (project.removedByAdmin) {
            dialog.setMessage(R.string.removed_by_admin)
        } else {
            dialog.setPositiveButton(R.string.restore) { _, _ -> viewModel.restore(project) }
        }
        dialog.show()
    }

    // Asks a second time, because this can't be undone
    private fun askDeleteForever(project: Project) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_forever_question)
            .setMessage(R.string.delete_forever_warning)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete_forever) { _, _ -> viewModel.deleteForever(project) }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.projectList.adapter = null
        _binding = null
    }
}
