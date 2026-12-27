// Loads one project for ProjectDetailFragment, moves it to the trash,
// and handles asking to join and leaving the team.
package com.devcollab.app.ui.project

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.ProjectResponse
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.JoinRequestRepository
import com.devcollab.app.repository.MyProjectRepository
import com.devcollab.app.repository.ProjectRepository
import com.devcollab.app.repository.ProjectUpdates
import kotlinx.coroutines.launch

class ProjectDetailViewModel : ViewModel() {

    private val repository = ProjectRepository()
    private val myRepository = MyProjectRepository()
    private val joinRepository = JoinRequestRepository()

    private val _state = MutableLiveData<UiState<ProjectResponse>>()
    val state: LiveData<UiState<ProjectResponse>> = _state

    // Becomes true when the project is in the trash
    private val _isDeleted = MutableLiveData(false)
    val isDeleted: LiveData<Boolean> = _isDeleted

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    // Success closes the join panel. null = nothing sent yet
    private val _joinState = MutableLiveData<UiState<Unit>?>()
    val joinState: LiveData<UiState<Unit>?> = _joinState

    private var loadedUpdate = -1

    // updateNumber comes from ProjectUpdates. The project is loaded again only when that
    // number changed, not after rotating: the server counts a view for every load.
    fun loadIfChanged(projectId: String, updateNumber: Int) {
        if (updateNumber == loadedUpdate) return
        loadedUpdate = updateNumber
        load(projectId)
    }

    // Also called by the Retry button
    fun load(projectId: String) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.getProject(projectId)
        }
    }

    fun moveToTrash(projectId: String) {
        viewModelScope.launch {
            val result = myRepository.moveToTrash(projectId)
            if (result is UiState.Success) {
                _isDeleted.value = true
                ProjectUpdates.onProjectChanged()
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    fun startJoinRequest() {
        _joinState.value = null
    }

    fun sendJoinRequest(role: String, message: String) {
        val state = _state.value
        if (state !is UiState.Success) return
        _joinState.value = UiState.Loading
        viewModelScope.launch {
            val result = joinRepository.send(state.data.project.id, role, message)
            if (result is UiState.Success) {
                showPendingRequest(result.data.id)
                _joinState.value = UiState.Success(Unit)
            } else if (result is UiState.Error) {
                _joinState.value = result
            }
        }
    }

    fun cancelJoinRequest() {
        val state = _state.value
        if (state !is UiState.Success) return
        val requestId = state.data.access.pendingRequestId ?: return
        viewModelScope.launch {
            val result = joinRepository.answer(requestId, "cancel")
            if (result is UiState.Success) {
                showPendingRequest(null)
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    // Changes only the button. Loading the page again would count another view
    private fun showPendingRequest(requestId: String?) {
        val state = _state.value
        if (state !is UiState.Success) return
        val access = state.data.access.copy(pendingRequestId = requestId)
        _state.value = UiState.Success(state.data.copy(access = access))
    }

    fun leaveTeam(projectId: String, myId: String) {
        viewModelScope.launch {
            val result = joinRepository.leaveTeam(projectId, myId)
            if (result is UiState.Success) {
                // This page and My projects load again
                ProjectUpdates.onProjectChanged()
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
