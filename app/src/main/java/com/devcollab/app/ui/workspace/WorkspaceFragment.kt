// The workspace of a team: a header and four tabs (Board, List, Meetings, Activity).
// Each tab is a small Fragment inside this one.
package com.devcollab.app.ui.workspace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentWorkspaceBinding
import com.devcollab.app.models.Meeting
import com.devcollab.app.models.UiState
import com.devcollab.app.models.WorkspaceResponse
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.dateTime
import com.devcollab.app.utils.openLink
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.google.android.material.tabs.TabLayout

class WorkspaceFragment : Fragment() {

    private var _binding: FragmentWorkspaceBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WorkspaceViewModel by viewModels()
    private val tasksViewModel: TasksViewModel by viewModels()
    // The Activity's ViewModel knows who is logged in
    private val mainViewModel: MainViewModel by activityViewModels()
    private var projectId = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWorkspaceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        projectId = requireArguments().getString("projectId") ?: ""
        binding.stateView.retryButton.setOnClickListener { refresh() }
        binding.projectButton.setOnClickListener {
            findNavController().navigate(R.id.projectDetailFragment, argument("projectId", projectId))
        }
        setUpTabs()
        setUpTaskBar()

        viewModel.state.observe(viewLifecycleOwner) { state -> showWorkspace(state) }
        tasksViewModel.state.observe(viewLifecycleOwner) { showProgress() }
        tasksViewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                tasksViewModel.onMessageShown()
            }
        }
    }

    // Runs each time the screen appears, so changes by teammates show up
    override fun onStart() {
        super.onStart()
        refresh()
    }

    private fun refresh() {
        viewModel.refresh(projectId)
        tasksViewModel.refresh(projectId)
    }

    private fun setUpTabs() {
        binding.tabs.selectTab(binding.tabs.getTabAt(viewModel.tab))
        showTab(viewModel.tab)
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = showTab(tab.position)
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) = refresh()
        })
    }

    private fun showTab(position: Int) {
        viewModel.tab = position
        // My tasks and Add task belong to the board and the list
        binding.taskBar.isVisible = position < 2

        // After rotating, the right tab is already there
        val tag = "tab$position"
        if (childFragmentManager.findFragmentByTag(tag) == null) {
            childFragmentManager.beginTransaction()
                .replace(R.id.tabContainer, createTab(position), tag)
                .commit()
        }
    }

    private fun createTab(position: Int): Fragment {
        val tab = when (position) {
            0 -> BoardFragment()
            1 -> TaskListFragment()
            2 -> MeetingsFragment()
            else -> TimelineFragment()
        }
        tab.arguments = argument("projectId", projectId)
        return tab
    }

    private fun setUpTaskBar() {
        binding.myTasksChip.setOnCheckedChangeListener { _, isChecked ->
            val myId = mainViewModel.user.value?.id ?: ""
            tasksViewModel.showOnly(if (isChecked) myId else null)
        }
        binding.addTaskButton.setOnClickListener {
            tasksViewModel.startNewTask("todo")
            TaskBottomSheet().show(childFragmentManager, "task")
        }
    }

    private fun showWorkspace(state: UiState<WorkspaceResponse>) {
        showState(binding.stateView, binding.content, state)
        if (state is UiState.Success) {
            binding.titleText.text = state.data.project.title
            showProgress()
            showNextMeeting(state.data.nextMeeting)
            binding.chatButton.setOnClickListener {
                findNavController().navigate(R.id.chatFragment, argument("chatId", state.data.chatId))
            }
        }
    }

    // "3 of 10 tasks done · 4 in the team"
    private fun showProgress() {
        val state = viewModel.state.value
        if (state !is UiState.Success) return
        val done = tasksViewModel.doneCount()
        val total = tasksViewModel.totalCount()
        val teamSize = state.data.project.members.size
        binding.progressText.text = getString(R.string.workspace_progress, done, total, teamSize)
        binding.progressIndicator.max = total
        binding.progressIndicator.progress = done
        binding.progressIndicator.isVisible = total > 0
    }

    private fun showNextMeeting(meeting: Meeting?) {
        binding.meetingCard.isVisible = meeting != null
        if (meeting != null) {
            binding.meetingTitle.text = getString(R.string.next_meeting, meeting.title)
            binding.meetingTime.text = dateTime(meeting.startsAt)
            binding.joinMeetingButton.setOnClickListener { openLink(requireContext(), meeting.meetUrl) }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
