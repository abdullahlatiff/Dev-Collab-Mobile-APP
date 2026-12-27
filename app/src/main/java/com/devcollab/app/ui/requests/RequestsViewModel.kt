// Loads join requests and invites, and sends the answers.
package com.devcollab.app.ui.requests

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.JoinRequest
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.JoinRequestRepository
import com.devcollab.app.repository.ProjectUpdates
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class RequestsViewModel : ViewModel() {

    private val repository = JoinRequestRepository()

    private val _state = MutableLiveData<UiState<List<JoinRequest>>>()
    val state: LiveData<UiState<List<JoinRequest>>> = _state

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    // "incoming" or "outgoing"
    var box = "incoming"
        private set
    private var loadJob: Job? = null
    private var isAnswering = false

    fun loadOnce() {
        if (_state.value == null) load()
    }

    fun openBox(newBox: String) {
        box = newBox
        load()
    }

    // Also called by the Retry button
    fun load() {
        _state.value = UiState.Loading
        // Stops the other tab's request, so its late answer can't replace this list
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.value = repository.getRequests(box)
        }
    }

    // action is "accept", "reject" or "cancel"
    fun answer(request: JoinRequest, action: String) {
        // Ignores a second tap while the first is on its way
        if (isAnswering) return
        isAnswering = true
        viewModelScope.launch {
            val result = repository.answer(request.id, action)
            if (result is UiState.Success) {
                replace(result.data)
                ProjectUpdates.onProjectChanged()
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
            isAnswering = false
        }
    }

    // Puts the answered request in the place of the old one
    private fun replace(answered: JoinRequest) {
        val state = _state.value
        if (state !is UiState.Success) return
        val newList = mutableListOf<JoinRequest>()
        for (request in state.data) {
            newList.add(if (request.id == answered.id) answered else request)
        }
        _state.value = UiState.Success(newList)
    }

    fun onMessageShown() {
        _message.value = null
    }
}
