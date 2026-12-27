// The Notifications screen. Tapping one opens what it is about.
package com.devcollab.app.ui.notifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentNotificationsBinding
import com.devcollab.app.models.AppNotification
import com.devcollab.app.models.UiState
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.utils.onEndReached
import com.devcollab.app.utils.openWebLink
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState

class NotificationsFragment : Fragment() {

    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NotificationsViewModel by viewModels()
    private val mainViewModel: MainViewModel by activityViewModels()
    private val adapter = NotificationAdapter(
        onClick = { notification -> open(notification) },
        onDeleteClick = { notification -> viewModel.delete(notification) }
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.notificationList.adapter = adapter
        onEndReached(binding.notificationList) { viewModel.loadNextPage() }
        binding.stateView.retryButton.setOnClickListener { viewModel.loadFirstPage() }
        binding.readAllButton.setOnClickListener { viewModel.markAllRead() }

        viewModel.state.observe(viewLifecycleOwner) { state -> showNotifications(state) }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
            }
        }
    }

    // Runs after Android has put back the chosen chip
    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        binding.unreadChip.setOnCheckedChangeListener { _, isChecked -> viewModel.showOnlyUnread(isChecked) }
    }

    private fun showNotifications(state: UiState<List<AppNotification>>) {
        showState(binding.stateView, binding.notificationList, state)
        binding.emptyText.isVisible = state is UiState.Success && state.data.isEmpty()
        if (state is UiState.Success) {
            adapter.submitList(state.data)
            // The dot on the bell may have to go
            mainViewModel.refreshBadges()
        }
    }

    private fun open(notification: AppNotification) {
        viewModel.markRead(notification)
        // Some notifications are only a text
        if (notification.link.isNotEmpty()) openWebLink(this, notification.link)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.notificationList.adapter = null
        _binding = null
    }
}
