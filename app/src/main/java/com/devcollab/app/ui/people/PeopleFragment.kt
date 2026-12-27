// The People screen: search, type of person, and the list.
package com.devcollab.app.ui.people

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentPeopleBinding
import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserCard
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.onEndReached
import com.devcollab.app.utils.showState

class PeopleFragment : Fragment() {

    private var _binding: FragmentPeopleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PeopleViewModel by viewModels()
    private val adapter = PersonAdapter { person -> openProfile(person) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPeopleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.peopleList.adapter = adapter
        onEndReached(binding.peopleList) { viewModel.loadNextPage() }
        binding.stateView.retryButton.setOnClickListener { viewModel.loadFirstPage() }
        viewModel.state.observe(viewLifecycleOwner) { state -> showPeople(state) }
    }

    // Runs after Android has put back the typed text and chosen chips, so that
    // restoring them doesn't count as a new search
    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        binding.searchInput.setOnEditorActionListener { _, _, _ ->
            applyFilter()
            false
        }
        binding.searchInput.doAfterTextChanged { text ->
            if (text.isNullOrEmpty()) applyFilter()
        }
        binding.kindGroup.setOnCheckedStateChangeListener { _, _ -> applyFilter() }
        binding.openSwitch.setOnCheckedChangeListener { _, _ -> applyFilter() }
    }

    private fun applyFilter() {
        val search = binding.searchInput.text.toString().trim()
        viewModel.applyFilter(search, selectedKind(), binding.openSwitch.isChecked)
    }

    // null means everyone
    private fun selectedKind(): String? {
        return when (binding.kindGroup.checkedChipId) {
            R.id.developersChip -> "developer"
            R.id.designersChip -> "designer"
            R.id.creatorsChip -> "creator"
            else -> null
        }
    }

    private fun showPeople(state: UiState<List<UserCard>>) {
        showState(binding.stateView, binding.peopleList, state)
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        if (state is UiState.Success) {
            adapter.submitList(state.data)
        }
    }

    private fun openProfile(person: UserCard) {
        findNavController().navigate(R.id.profileFragment, argument("username", person.username))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.peopleList.adapter = null
        _binding = null
    }
}
