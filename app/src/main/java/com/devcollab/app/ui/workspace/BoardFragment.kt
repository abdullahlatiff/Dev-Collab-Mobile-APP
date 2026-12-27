// The Board tab: four columns side by side, one for each status.
package com.devcollab.app.ui.workspace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentBoardBinding
import com.devcollab.app.databinding.ViewBoardColumnBinding
import com.devcollab.app.models.Task
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.label
import com.devcollab.app.utils.showState

class BoardFragment : Fragment() {

    private var _binding: FragmentBoardBinding? = null
    private val binding get() = _binding!!
    // requireParentFragment() is WorkspaceFragment
    private val viewModel: TasksViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBoardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.stateView.retryButton.setOnClickListener {
            viewModel.refresh(requireArguments().getString("projectId") ?: "")
        }
        setUpColumn(binding.todoColumn, "todo")
        setUpColumn(binding.progressColumn, "in-progress")
        setUpColumn(binding.reviewColumn, "review")
        setUpColumn(binding.doneColumn, "done")
        viewModel.state.observe(viewLifecycleOwner) { state ->
            showState(binding.stateView, binding.columns, state)
        }
    }

    // Each column has its own adapter and shows only the tasks with its status
    private fun setUpColumn(column: ViewBoardColumnBinding, status: String) {
        val adapter = TaskCardAdapter(
            onClick = { task -> openTask(task) },
            onMove = { task, newStatus -> viewModel.move(task, newStatus) }
        )
        column.taskList.adapter = adapter
        column.addButton.setOnClickListener {
            viewModel.startNewTask(status)
            openPanel()
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            if (state is UiState.Success) {
                val tasks = state.data.filter { it.status == status }
                column.nameText.text = getString(R.string.column_title, label(status), tasks.size)
                column.emptyText.isVisible = tasks.isEmpty()
                adapter.submitList(tasks)
            }
        }
    }

    private fun openTask(task: Task) {
        viewModel.startEditing(task)
        openPanel()
    }

    // Opened by WorkspaceFragment's manager, so the panel finds the same TasksViewModel
    private fun openPanel() {
        TaskBottomSheet().show(parentFragmentManager, "task")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
