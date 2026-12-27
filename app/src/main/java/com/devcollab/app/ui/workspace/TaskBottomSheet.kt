// The panel to add, edit or delete a task. It shares both ViewModels of WorkspaceFragment.
package com.devcollab.app.ui.workspace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.SheetTaskBinding
import com.devcollab.app.models.Task
import com.devcollab.app.models.TaskForm
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.addChoice
import com.devcollab.app.utils.chosenValues
import com.devcollab.app.utils.dayAndMonth
import com.devcollab.app.utils.fillChoices
import com.devcollab.app.utils.openFullHeight
import com.devcollab.app.utils.pickDate
import com.devcollab.app.utils.showTextOrHide
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate

class TaskBottomSheet : BottomSheetDialogFragment() {

    private var _binding: SheetTaskBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TasksViewModel by viewModels({ requireParentFragment() })
    private val workspaceViewModel: WorkspaceViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        openFullHeight(this)
        val isNew = viewModel.taskId == null
        binding.headingText.setText(if (isNew) R.string.new_task else R.string.edit_task)
        binding.deleteButton.isVisible = !isNew
        showForm(viewModel.form)

        binding.dueButton.setOnClickListener { openDatePicker() }
        binding.clearDueButton.setOnClickListener { setDueDate(null) }
        binding.saveButton.setOnClickListener { onSaveClicked() }
        binding.deleteButton.setOnClickListener { askDelete() }
        viewModel.saveState.observe(viewLifecycleOwner) { state -> showSaveState(state) }
    }

    private fun showForm(form: TaskForm) {
        binding.titleInput.setText(form.title)
        binding.descriptionInput.setText(form.description)
        binding.labelInput.setText(form.label)
        fillChoices(binding.statusGroup, Task.STATUSES, listOf(form.status))
        fillChoices(binding.priorityGroup, Task.PRIORITIES, listOf(form.priority))
        showTeam(form.assignee)
        showDueButton()
    }

    // One chip for each person in the team. Someone who left the team has no chip,
    // so "Unassigned" is chosen then: the server refuses people who are not in the team
    private fun showTeam(assigneeId: String?) {
        val state = workspaceViewModel.state.value
        val members = if (state is UiState.Success) state.data.project.members else emptyList()
        val isInTeam = members.any { it.user != null && it.user.id == assigneeId }

        binding.assigneeGroup.removeAllViews()
        addChoice(binding.assigneeGroup, "", getString(R.string.unassigned), !isInTeam)
        for (member in members) {
            val person = member.user ?: continue
            addChoice(binding.assigneeGroup, person.id, person.name, person.id == assigneeId)
        }
    }

    // Copies the fields into the ViewModel, where they survive a rotation
    private fun readInputs() {
        viewModel.form = viewModel.form.copy(
            title = binding.titleInput.text.toString().trim(),
            description = binding.descriptionInput.text.toString().trim(),
            label = binding.labelInput.text.toString().trim(),
            status = chosenValues(binding.statusGroup).first(),
            priority = chosenValues(binding.priorityGroup).first(),
            // The Unassigned chip has an empty id. The server wants null for that
            assignee = chosenValues(binding.assigneeGroup).first().ifEmpty { null }
        )
    }

    private fun openDatePicker() {
        val dueDate = viewModel.form.dueDate
        val start = if (dueDate == null) LocalDate.now() else LocalDate.parse(dueDate)
        pickDate(requireContext(), start) { date -> setDueDate(date.toString()) }
    }

    private fun setDueDate(date: String?) {
        viewModel.form = viewModel.form.copy(dueDate = date)
        showDueButton()
    }

    private fun showDueButton() {
        val dueDate = viewModel.form.dueDate
        binding.dueButton.text = if (dueDate == null) getString(R.string.choose_date) else dayAndMonth(dueDate)
        binding.clearDueButton.isVisible = dueDate != null
    }

    private fun onSaveClicked() {
        readInputs()
        val hasTitle = viewModel.form.title.isNotEmpty()
        binding.titleLayout.error = if (hasTitle) null else getString(R.string.error_title)
        if (hasTitle) viewModel.saveTask()
    }

    private fun askDelete() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_task_question)
            .setMessage(viewModel.form.title)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteTask() }
            .show()
    }

    private fun showSaveState(state: UiState<Unit>?) {
        binding.saveButton.isEnabled = state !is UiState.Loading
        binding.deleteButton.isEnabled = state !is UiState.Loading
        showTextOrHide(binding.errorText, if (state is UiState.Error) state.message else "")
        if (state is UiState.Success) dismiss()
    }

    override fun onPause() {
        super.onPause()
        readInputs()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
