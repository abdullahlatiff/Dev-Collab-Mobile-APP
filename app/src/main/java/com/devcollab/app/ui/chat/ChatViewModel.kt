// Loads one chat and asks for new messages every 3 seconds while the screen is visible.
package com.devcollab.app.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.ChatContent
import com.devcollab.app.models.Message
import com.devcollab.app.models.MessagePage
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    private val _state = MutableLiveData<UiState<ChatContent>>()
    val state: LiveData<UiState<ChatContent>> = _state

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    // Becomes true after leaving the group
    private val _hasLeft = MutableLiveData(false)
    val hasLeft: LiveData<Boolean> = _hasLeft

    private var pollJob: Job? = null
    private var isLoadingOlder = false

    // Called when the screen appears, and by the Retry button
    fun startPolling(chatId: String) {
        stopPolling()
        pollJob = viewModelScope.launch {
            if (_state.value !is UiState.Success) loadChat(chatId)
            while (_state.value is UiState.Success) {
                loadNewMessages(chatId)
                delay(POLL_MS)
            }
        }
    }

    // Called when the screen disappears. Loading messages marks them as read, so it must not go on
    fun stopPolling() {
        pollJob?.cancel()
    }

    // Called after sending, so my own message appears at once
    fun checkNow(chatId: String) {
        viewModelScope.launch { loadNewMessages(chatId) }
    }

    // The chat itself first, then its newest messages
    private suspend fun loadChat(chatId: String) {
        _state.value = UiState.Loading
        val chat = repository.getConversation(chatId)
        if (chat is UiState.Error) _state.value = chat
        if (chat !is UiState.Success) return

        val page = repository.getMessages(chatId, null, null)
        if (page is UiState.Success) {
            _state.value = UiState.Success(
                ChatContent(chat.data, page.data.items, page.data.readMarks, page.data.hasMore)
            )
        } else if (page is UiState.Error) {
            _state.value = page
        }
    }

    // Asks only for messages after the last one we have
    private suspend fun loadNewMessages(chatId: String) {
        var mayHaveMore = true
        while (mayHaveMore) {
            val lastId = messages().lastOrNull()?.id
            val result = repository.getMessages(chatId, lastId, null)
            // A failed check isn't shown, because the next one comes in 3 seconds
            if (result !is UiState.Success) return
            addNewMessages(result.data)
            // A full page means there can be more, so ask again right away
            mayHaveMore = lastId != null && result.data.items.size == PAGE_SIZE
        }
    }

    private fun addNewMessages(page: MessagePage) {
        val state = _state.value
        if (state !is UiState.Success) return
        val all = state.data.messages.toMutableList()
        for (message in page.items) {
            // Two checks at the same time can both bring the same message
            if (all.none { it.id == message.id }) all.add(message)
        }
        _state.value = UiState.Success(state.data.copy(messages = all, readMarks = page.readMarks))
    }

    // Called when the list is scrolled to its top
    fun loadOlderMessages(chatId: String) {
        val state = _state.value
        if (state !is UiState.Success || !state.data.hasMore || isLoadingOlder) return

        isLoadingOlder = true
        viewModelScope.launch {
            val result = repository.getMessages(chatId, null, state.data.messages.first().id)
            if (result is UiState.Success) {
                addOlderMessages(result.data)
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
            isLoadingOlder = false
        }
    }

    private fun addOlderMessages(page: MessagePage) {
        // Read the state again: new messages may have arrived in the meantime
        val state = _state.value
        if (state !is UiState.Success) return
        val all = page.items + state.data.messages
        _state.value = UiState.Success(state.data.copy(messages = all, hasMore = page.hasMore))
    }

    private fun messages(): List<Message> {
        val state = _state.value
        return if (state is UiState.Success) state.data.messages else emptyList()
    }

    fun leaveGroup(chatId: String) {
        viewModelScope.launch {
            val result = repository.leave(chatId)
            if (result is UiState.Success) {
                _hasLeft.value = true
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    companion object {
        private const val POLL_MS = 3000L
        // The server sends at most this many messages at a time
        private const val PAGE_SIZE = 50
    }
}
