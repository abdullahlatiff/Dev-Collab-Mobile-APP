// The Meetings tab: upcoming and past meetings on Google Meet.
package com.devcollab.app.ui.workspace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentMeetingsBinding
import com.devcollab.app.models.Meeting
import com.devcollab.app.models.MeetingList
import com.devcollab.app.models.UiState
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MeetingsFragment : Fragment() {

    private var _binding: FragmentMeetingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MeetingsViewModel by viewModels()
    // requireParentFragment() is WorkspaceFragment
    private val workspaceViewModel: WorkspaceViewModel by viewModels({ requireParentFragment() })
    private val mainViewModel: MainViewModel by activityViewModels()
    private val upcomingAdapter = MeetingAdapter(false) { meeting -> askCancel(meeting) }
    private val pastAdapter = MeetingAdapter(true) { }
    private var projectId = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMeetingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        projectId = requireArguments().getString("projectId") ?: ""
        binding.upcomingList.adapter = upcomingAdapter
        binding.pastList.adapter = pastAdapter
        binding.stateView.retryButton.setOnClickListener { viewModel.refresh(projectId) }
        binding.scheduleButton.setOnClickListener {
            viewModel.startNewMeeting()
            MeetingBottomSheet().show(childFragmentManager, "meeting")
        }

        viewModel.state.observe(viewLifecycleOwner) { state -> showMeetings(state) }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
            }
        }
        viewModel.refresh(projectId)
    }

    private fun showMeetings(state: UiState<MeetingList>) {
        showState(binding.stateView, binding.content, state)
        if (state is UiState.Success) {
            upcomingAdapter.setRights(mainViewModel.user.value?.id, isOwner())
            upcomingAdapter.submitList(state.data.upcoming)
            pastAdapter.submitList(state.data.past)
            binding.emptyText.isVisible = state.data.upcoming.isEmpty()
            binding.pastHeading.isVisible = state.data.past.isNotEmpty()
            // The header above shows the next meeting, which may have changed
            workspaceViewModel.refresh(projectId)
        }
    }

    private fun isOwner(): Boolean {
        val state = workspaceViewModel.state.value
        return state is UiState.Success && state.data.isOwner
    }

    private fun askCancel(meeting: Meeting) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.cancel_meeting_question)
            .setMessage(meeting.title)
            .setNegativeButton(R.string.keep_meeting, null)
            .setPositiveButton(R.string.cancel_meeting) { _, _ -> viewModel.cancelMeeting(meeting) }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.upcomingList.adapter = null
        binding.pastList.adapter = null
        _binding = null
    }
}
