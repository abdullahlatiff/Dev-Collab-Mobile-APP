// New chat: tap a person to write to them, or switch on "Group" and choose several.
// The people come from the same ViewModel and adapter as the People screen.
package com.devcollab.app.ui.chats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentNewChatBinding
import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserCard
import com.devcollab.app.ui.people.PeopleViewModel
import com.devcollab.app.ui.people.PersonAdapter
import com.devcollab.app.utils.onEndReached
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.google.android.material.chip.Chip

class NewChatFragment : Fragment() {

    private var _binding: FragmentNewChatBinding? = null
    private val binding get() = _binding!!
    private val peopleViewModel: PeopleViewModel by viewModels()
    private val startChatViewModel: StartChatViewModel by viewModels()
    private val adapter = PersonAdapter { person -> onPersonClicked(person) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNewChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.peopleList.adapter = adapter
        onEndReached(binding.peopleList) { peopleViewModel.loadNextPage() }
        binding.stateView.retryButton.setOnClickListener { peopleViewModel.loadFirstPage() }
        binding.createButton.setOnClickListener { onCreateClicked() }

        peopleViewModel.state.observe(viewLifecycleOwner) { state -> showPeople(state) }
        startChatViewModel.members.observe(viewLifecycleOwner) { members -> showMembers(members) }
        openStartedChat(this, startChatViewModel)
    }

    // Runs after Android has put back the typed text and the switch
    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        binding.groupBox.isVisible = binding.groupSwitch.isChecked
        binding.groupSwitch.setOnCheckedChangeListener { _, isChecked -> binding.groupBox.isVisible = isChecked }
        binding.searchInput.setOnEditorActionListener { _, _, _ ->
            search()
            false
        }
        binding.searchInput.doAfterTextChanged { text ->
            if (text.isNullOrEmpty()) search()
        }
    }

    private fun search() {
        peopleViewModel.applyFilter(binding.searchInput.text.toString().trim(), null, false)
    }

    private fun onPersonClicked(person: UserCard) {
        if (binding.groupSwitch.isChecked) {
            startChatViewModel.addOrRemove(person)
        } else {
            startChatViewModel.openDirect(person.id)
        }
    }

    private fun onCreateClicked() {
        val title = binding.titleInput.text.toString().trim()
        val members = startChatViewModel.members.value.orEmpty()
        binding.titleLayout.error = if (title.length < 2) getString(R.string.error_group_name) else null
        if (title.length < 2) return
        if (members.isEmpty()) {
            showMessage(requireContext(), getString(R.string.error_group_members))
            return
        }
        startChatViewModel.createGroup(title)
    }

    private fun showPeople(state: UiState<List<UserCard>>) {
        showState(binding.stateView, binding.peopleList, state)
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        if (state is UiState.Success) {
            adapter.submitList(state.data)
        }
    }

    // One chip for each chosen person. The cross takes them out again
    private fun showMembers(members: List<UserCard>) {
        binding.membersGroup.removeAllViews()
        for (person in members) {
            val chip = Chip(requireContext())
            chip.text = person.name
            chip.isCloseIconVisible = true
            chip.setOnCloseIconClickListener { startChatViewModel.addOrRemove(person) }
            binding.membersGroup.addView(chip)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.peopleList.adapter = null
        _binding = null
    }
}
