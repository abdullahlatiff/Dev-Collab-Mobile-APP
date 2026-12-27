// Loads the chat list, and loads it again every 8 seconds while the screen is visible.
package com.devcollab.app.ui.chats

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Conversation
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatsViewModel : ViewModel() {

    private val repository = ChatRepository()

    private val _state = MutableLiveData<UiState<List<Conversation>>>()
    val state: LiveData<UiState<List<Conversation>>> = _state

    private var pollJob: Job? = null

    // Called when the screen appears, and by the Retry button
    fun startPolling() {
        stopPolling()
        if (_state.value !is UiState.Success) _state.value = UiState.Loading
        pollJob = viewModelScope.launch {
            load()
            // Stops after a failed first load, because then the Retry button is there
            while (_state.value is UiState.Success) {
                delay(POLL_MS)
                load()
            }
        }
    }

    // Called when the screen disappears, to save battery and data
    fun stopPolling() {
        pollJob?.cancel()
    }

    private suspend fun load() {
        val result = repository.getConversations()
        // A failed refresh keeps the old list on the screen
        if (result is UiState.Success || _state.value !is UiState.Success) {
            _state.value = result
        }
    }

    companion object {
        private const val POLL_MS = 8000L
    }
}
