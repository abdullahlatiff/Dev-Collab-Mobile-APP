// One open chat: who it is with, the messages, and the bar to write.
package com.devcollab.app.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentChatBinding
import com.devcollab.app.models.ChatContent
import com.devcollab.app.models.UiState
import com.devcollab.app.ui.downloads.DownloadViewModel
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.utils.onTopReached
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showState
import com.google.android.material.chip.Chip

class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ChatViewModel by viewModels()
    private val sendViewModel: SendViewModel by viewModels()
    // The Activity's ViewModel knows who is logged in
    private val mainViewModel: MainViewModel by activityViewModels()
    private val downloadViewModel: DownloadViewModel by activityViewModels()
    private val adapter = MessageAdapter { file ->
        downloadViewModel.onFileClicked("chat/conversations/$chatId/files", file)
    }
    private lateinit var header: ChatHeader
    private var chatId = ""
    // The newest message on the screen
    private var lastShownId = ""

    // "*/*" shows all kinds of files, pictures too
    private val filePicker = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { files ->
        sendViewModel.addFiles(files)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        chatId = requireArguments().getString("chatId") ?: ""
        header = ChatHeader(this, binding) { viewModel.leaveGroup(chatId) }
        adapter.chatId = chatId
        binding.messageList.adapter = adapter
        binding.messageList.itemAnimator = null
        onTopReached(binding.messageList) { viewModel.loadOlderMessages(chatId) }

        binding.stateView.retryButton.setOnClickListener { viewModel.startPolling(chatId) }
        binding.attachButton.setOnClickListener { filePicker.launch(arrayOf("*/*")) }
        binding.sendButton.setOnClickListener {
            sendViewModel.send(chatId, binding.messageInput.text.toString().trim())
        }
        observeChat()
    }

    private fun observeChat() {
        viewModel.state.observe(viewLifecycleOwner) { showChat() }
        mainViewModel.user.observe(viewLifecycleOwner) { showChat() }
        viewModel.hasLeft.observe(viewLifecycleOwner) { hasLeft ->
            if (hasLeft) findNavController().popBackStack()
        }
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                viewModel.onMessageShown()
            }
        }
        sendViewModel.attachments.observe(viewLifecycleOwner) { files -> showAttachments(files) }
        sendViewModel.state.observe(viewLifecycleOwner) { state -> showSendState(state) }
    }

    // New messages are only loaded while the chat is on the screen
    override fun onStart() {
        super.onStart()
        viewModel.startPolling(chatId)
    }

    override fun onStop() {
        super.onStop()
        viewModel.stopPolling()
    }

    private fun showChat() {
        val state = viewModel.state.value ?: return
        val myId = mainViewModel.user.value?.id ?: return
        showState(binding.stateView, binding.content, state)
        if (state is UiState.Success) {
            header.show(state.data.conversation, myId)
            showMessages(state.data, myId)
        }
    }

    private fun showMessages(content: ChatContent, myId: String) {
        val rows = buildChatRows(content, myId)
        binding.emptyText.isVisible = rows.isEmpty()
        if (rows.isEmpty()) return

        val last = rows.last()
        val isNew = last.message.id != lastShownId
        // 1 means "down". Someone who is reading older messages is not pulled away
        val isAtBottom = !binding.messageList.canScrollVertically(1)
        val mustScroll = isNew && (isAtBottom || last.isMine)
        lastShownId = last.message.id
        // Reading a message changes the number at Chats in the bottom bar
        if (isNew) mainViewModel.refreshBadges()

        // The second part runs when the new rows are in the list
        adapter.submitList(rows) {
            if (mustScroll) _binding?.messageList?.scrollToPosition(rows.size - 1)
        }
    }

    private fun showAttachments(files: List<Attachment>) {
        binding.attachmentsGroup.isVisible = files.isNotEmpty()
        binding.attachmentsGroup.removeAllViews()
        for (file in files) {
            val chip = Chip(requireContext())
            chip.text = file.name
            chip.isCloseIconVisible = true
            chip.setOnCloseIconClickListener { sendViewModel.removeFile(file) }
            binding.attachmentsGroup.addView(chip)
        }
    }

    private fun showSendState(state: UiState<Unit>?) {
        val isSending = state is UiState.Loading
        binding.sendButton.isEnabled = !isSending
        binding.attachButton.isEnabled = !isSending
        // Files can't be taken out of a message that is on its way
        binding.sendProgress.isVisible = isSending
        if (state is UiState.Success) {
            removeSentText()
            viewModel.checkNow(chatId)
            sendViewModel.onResultShown()
        } else if (state is UiState.Error) {
            showMessage(requireContext(), state.message)
            sendViewModel.onResultShown()
        }
    }

    // Empties the field, but keeps what was typed while the message was on its way
    private fun removeSentText() {
        val typed = binding.messageInput.text.toString().trimStart()
        val rest = typed.removePrefix(sendViewModel.sentText).trimStart()
        binding.messageInput.setText(rest)
        binding.messageInput.setSelection(rest.length)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.messageList.adapter = null
        _binding = null
    }
}
