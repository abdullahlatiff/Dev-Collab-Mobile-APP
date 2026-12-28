// One Admin list: reports, users, projects, orders or the audit log.
// The argument "list" says which one. Every action is confirmed first.
package com.devcollab.app.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.DialogAdminNoteBinding
import com.devcollab.app.databinding.FragmentAdminListBinding
import com.devcollab.app.models.UiState
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.utils.onEndReached
import com.devcollab.app.utils.openWebLink
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AdminListFragment : Fragment(), AdminAdapter.Listener {

    private var _binding: FragmentAdminListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminListViewModel by viewModels()
    private val mainViewModel: MainViewModel by activityViewModels()
    private val adapter = AdminAdapter(this)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val list = requireArguments().getString("list") ?: ""
        // Each list shows only the filters it has
        binding.searchLayout.isVisible = list == "users" || list == "projects"
        binding.removedSwitch.isVisible = list == "projects"
        binding.statusGroup.isVisible = list == "reports"

        binding.rowList.adapter = adapter
        onEndReached(binding.rowList) { viewModel.loadNextPage() }
        binding.stateView.retryButton.setOnClickListener { viewModel.loadFirstPage() }

        viewModel.state.observe(viewLifecycleOwner) { state -> showRows(state) }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
                // The number of open reports may have changed
                mainViewModel.refreshBadges()
            }
        }
        viewModel.open(list)
    }

    // Runs after Android has put back the filters, so restoring them doesn't count as a new search
    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        binding.searchInput.setOnEditorActionListener { _, _, _ ->
            applyFilter()
            false
        }
        binding.searchInput.doAfterTextChanged { text ->
            if (text.isNullOrEmpty()) applyFilter()
        }
        binding.removedSwitch.setOnCheckedChangeListener { _, _ -> applyFilter() }
        binding.statusGroup.setOnCheckedStateChangeListener { _, _ -> applyFilter() }
    }

    private fun applyFilter() {
        val status = when (binding.statusGroup.checkedChipId) {
            R.id.resolvedChip -> "resolved"
            R.id.dismissedChip -> "dismissed"
            else -> "open"
        }
        val search = binding.searchInput.text.toString().trim()
        viewModel.applyFilter(search, status, binding.removedSwitch.isChecked)
    }

    private fun showRows(state: UiState<List<AdminRow>>) {
        showState(binding.stateView, binding.rowList, state)
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        if (state is UiState.Success) adapter.submitList(state.data)
    }

    override fun onRowClick(row: AdminRow) {
        if (row.link.isNotEmpty()) openWebLink(this, row.link)
    }

    // The menu behind the three dots
    override fun onMoreClick(row: AdminRow, button: View) {
        if (row.id == mainViewModel.user.value?.id) {
            showMessage(requireContext(), getString(R.string.admin_not_yourself))
            return
        }
        val menu = PopupMenu(requireContext(), button)
        for (action in row.actions) {
            // ordinal is the action's place in the enum
            menu.menu.add(0, action.ordinal, 0, action.textId)
        }
        menu.setOnMenuItemClickListener { item ->
            confirm(row, AdminAction.entries[item.itemId])
            true
        }
        menu.show()
    }

    private fun confirm(row: AdminRow, action: AdminAction) {
        val dialog = DialogAdminNoteBinding.inflate(layoutInflater)
        // A restored project gets no note. The owner reads the note of a removed one
        dialog.noteLayout.isVisible = action != AdminAction.RESTORE_PROJECT
        if (action == AdminAction.REMOVE_PROJECT) dialog.noteLayout.helperText = getString(R.string.admin_note_owner)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.admin_question, getString(action.textId)))
            .setMessage(row.title)
            .setView(dialog.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(action.textId) { _, _ ->
                viewModel.runAction(row, action, dialog.noteInput.text.toString().trim())
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rowList.adapter = null
        _binding = null
    }
}
