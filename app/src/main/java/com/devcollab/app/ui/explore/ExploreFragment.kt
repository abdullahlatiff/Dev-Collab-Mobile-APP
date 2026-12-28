// The Explore screen: search, sort, filters and the list of projects.
package com.devcollab.app.ui.explore

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentExploreBinding
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.ProjectUpdates
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.onEndReached
import com.devcollab.app.utils.showState

class ExploreFragment : Fragment() {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExploreViewModel by viewModels()
    private val adapter = ProjectAdapter { project -> openProject(project) }

    // The word the server expects, and the text on the screen
    private val sortOptions = listOf(
        "new" to R.string.sort_newest,
        "trending" to R.string.sort_trending,
        "popular" to R.string.sort_popular,
        "updated" to R.string.sort_updated,
        "price-asc" to R.string.sort_price_low,
        "price-desc" to R.string.sort_price_high
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.projectList.adapter = adapter
        onEndReached(binding.projectList) { viewModel.loadNextPage() }
        binding.stateView.retryButton.setOnClickListener { viewModel.loadFirstPage() }

        setUpSearch()
        showSortName()
        binding.sortButton.setOnClickListener { openSortMenu() }
        binding.filterButton.setOnClickListener {
            FilterBottomSheet().show(childFragmentManager, "filters")
        }

        viewModel.state.observe(viewLifecycleOwner) { state -> showProjects(state) }
        // Runs when the screen opens, and again after one of my projects changed
        ProjectUpdates.number.observe(viewLifecycleOwner) { number -> viewModel.loadIfChanged(number) }
        viewModel.total.observe(viewLifecycleOwner) { total ->
            binding.countText.text = resources.getQuantityString(R.plurals.project_count, total, total)
        }
    }

    private fun setUpSearch() {
        // Searches when the search key on the keyboard is pressed
        binding.searchInput.setOnEditorActionListener { _, _, _ ->
            search()
            false
        }
        // Clearing the text shows everything again
        binding.searchInput.doAfterTextChanged { text ->
            if (text.isNullOrEmpty()) search()
        }
    }

    private fun search() {
        val text = binding.searchInput.text.toString().trim()
        viewModel.applyFilter(viewModel.filter.copy(search = text))
    }

    private fun openSortMenu() {
        val menu = PopupMenu(requireContext(), binding.sortButton)
        for (index in sortOptions.indices) {
            menu.menu.add(0, index, index, sortOptions[index].second)
        }
        menu.setOnMenuItemClickListener { item ->
            viewModel.applyFilter(viewModel.filter.copy(sort = sortOptions[item.itemId].first))
            showSortName()
            true
        }
        menu.show()
    }

    private fun showSortName() {
        for (option in sortOptions) {
            if (option.first == viewModel.filter.sort) {
                binding.sortButton.text = getString(R.string.sort, getString(option.second))
            }
        }
    }

    private fun showProjects(state: UiState<List<Project>>) {
        showState(binding.stateView, binding.projectList, state)
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        // Invisible, not gone: the text keeps its place, so the Sort button stays on the right
        binding.countText.isInvisible = state !is UiState.Success
        if (state is UiState.Success) {
            adapter.submitList(state.data)
        }
    }

    private fun openProject(project: Project) {
        findNavController().navigate(R.id.projectDetailFragment, argument("projectId", project.id))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Lets go of the old list view too
        binding.projectList.adapter = null
        _binding = null
    }
}
