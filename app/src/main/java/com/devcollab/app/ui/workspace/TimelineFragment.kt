// The Activity tab: what the team did, newest first.
package com.devcollab.app.ui.workspace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.devcollab.app.databinding.FragmentTimelineBinding
import com.devcollab.app.models.ActivityItem
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.showState

class TimelineFragment : Fragment() {

    private var _binding: FragmentTimelineBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TimelineViewModel by viewModels()
    private val adapter = TimelineAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTimelineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val projectId = requireArguments().getString("projectId") ?: ""
        binding.activityList.adapter = adapter
        binding.stateView.retryButton.setOnClickListener { viewModel.refresh(projectId) }
        viewModel.state.observe(viewLifecycleOwner) { state -> showActivity(state) }
        viewModel.refresh(projectId)
    }

    private fun showActivity(state: UiState<List<ActivityItem>>) {
        showState(binding.stateView, binding.activityList, state)
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        if (state is UiState.Success) {
            adapter.submitList(state.data)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.activityList.adapter = null
        _binding = null
    }
}
