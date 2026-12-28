// The Chats tab: all my chats, a search field and the New chat button.
package com.devcollab.app.ui.chats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentChatsBinding
import com.devcollab.app.models.Conversation
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.showState

class ChatsFragment : Fragment() {

    private var _binding: FragmentChatsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ChatsViewModel by viewModels()
    private val adapter = ConversationAdapter { chat -> openChat(chat) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.chatList.adapter = adapter
        binding.stateView.retryButton.setOnClickListener { viewModel.startPolling() }
        binding.newChatButton.setOnClickListener { findNavController().navigate(R.id.newChatFragment) }
        // The whole list is already here, so searching needs no request
        binding.searchInput.doAfterTextChanged { showChats() }
        viewModel.state.observe(viewLifecycleOwner) { showChats() }
    }

    // onStart and onStop run when the screen appears and disappears
    override fun onStart() {
        super.onStart()
        viewModel.startPolling()
    }

    override fun onStop() {
        super.onStop()
        viewModel.stopPolling()
    }

    private fun showChats() {
        val state = viewModel.state.value ?: return
        showState(binding.stateView, binding.chatList, state)
        binding.emptyText.isVisible = false
        if (state is UiState.Success) {
            val found = findChats(state.data)
            adapter.submitList(found)
            binding.emptyText.isVisible = found.isEmpty()
            // No chats at all, or none that fits the search
            binding.emptyText.setText(if (state.data.isEmpty()) R.string.chats_empty else R.string.chats_none_found)
        }
    }

    // The chats whose name contains the search text. An empty text is in every name
    private fun findChats(chats: List<Conversation>): List<Conversation> {
        val search = binding.searchInput.text.toString().trim()
        val found = mutableListOf<Conversation>()
        for (chat in chats) {
            if (chatName(requireContext(), chat).contains(search, ignoreCase = true)) {
                found.add(chat)
            }
        }
        return found
    }

    private fun openChat(chat: Conversation) {
        findNavController().navigate(R.id.chatFragment, argument("chatId", chat.id))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.chatList.adapter = null
        _binding = null
    }
}
