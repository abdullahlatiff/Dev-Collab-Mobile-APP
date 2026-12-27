// The List tab: all tasks below each other, with a tick box for done.
package com.devcollab.app.ui.workspace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.devcollab.app.databinding.FragmentTaskListBinding
import com.devcollab.app.models.Task
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.showState

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!
    // requireParentFragment() is WorkspaceFragment
    private val viewModel: TasksViewModel by viewModels({ requireParentFragment() })

    private val adapter = TaskRowAdapter(
        onClick = { task -> openTask(task) },
        onDoneClick = { task -> onDoneClicked(task) }
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.taskList.adapter = adapter
        binding.stateView.retryButton.setOnClickListener {
            viewModel.refresh(requireArguments().getString("projectId") ?: "")
        }
        viewModel.state.observe(viewLifecycleOwner) { state -> showTasks(state) }
    }

    private fun showTasks(state: UiState<List<Task>>) {
        showState(binding.stateView, binding.taskList, state)
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        if (state is UiState.Success) {
            // The same order as the board columns: To do first, Done last
            adapter.submitList(state.data.sortedBy { Task.STATUSES.indexOf(it.status) })
        }
    }

    private fun onDoneClicked(task: Task) {
        viewModel.move(task, if (task.status == "done") "todo" else "done")
    }

    private fun openTask(task: Task) {
        viewModel.startEditing(task)
        TaskBottomSheet().show(parentFragmentManager, "task")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.taskList.adapter = null
        _binding = null
    }
}
