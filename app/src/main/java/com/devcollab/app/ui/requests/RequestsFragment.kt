// The Requests screen: people who want to join my projects, invites for me, and what I sent.
package com.devcollab.app.ui.requests

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentRequestsBinding
import com.devcollab.app.models.JoinRequest
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserCard
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.google.android.material.tabs.TabLayout

class RequestsFragment : Fragment(), RequestAdapter.Listener {

    private var _binding: FragmentRequestsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RequestsViewModel by viewModels()
    private val adapter = RequestAdapter(this)

    // The server's names for the two tabs, in the order of the layout
    private val boxes = listOf("incoming", "outgoing")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRequestsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.requestList.adapter = adapter
        binding.stateView.retryButton.setOnClickListener { viewModel.load() }
        setUpTabs()

        viewModel.state.observe(viewLifecycleOwner) { state -> showRequests(state) }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
            }
        }
        viewModel.loadOnce()
    }

    private fun setUpTabs() {
        // Coming back: select the tab that was open, before listening for taps
        binding.tabs.selectTab(binding.tabs.getTabAt(boxes.indexOf(viewModel.box)))
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = viewModel.openBox(boxes[tab.position])
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) = viewModel.load()
        })
    }

    private fun showRequests(state: UiState<List<JoinRequest>>) {
        showState(binding.stateView, binding.requestList, state)
        val isIncoming = viewModel.box == "incoming"
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        binding.emptyText.setText(if (isIncoming) R.string.requests_empty_in else R.string.requests_empty_out)
        if (state is UiState.Success) {
            adapter.isIncoming = isIncoming
            adapter.submitList(state.data)
        }
    }

    // The adapter calls these when something on a card is tapped
    override fun onAnswer(request: JoinRequest, action: String) = viewModel.answer(request, action)

    override fun onPersonClick(person: UserCard?) {
        // Deleted accounts have no profile
        if (person == null || person.username.isEmpty()) return
        findNavController().navigate(R.id.profileFragment, argument("username", person.username))
    }

    override fun onProjectClick(project: Project) {
        findNavController().navigate(R.id.projectDetailFragment, argument("projectId", project.id))
    }

    override fun onWorkspaceClick(project: Project) {
        findNavController().navigate(R.id.workspaceFragment, argument("projectId", project.id))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.requestList.adapter = null
        _binding = null
    }
}
