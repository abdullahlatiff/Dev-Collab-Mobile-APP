// Loads, plans and cancels the meetings of one project.
package com.devcollab.app.ui.workspace

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Meeting
import com.devcollab.app.models.MeetingForm
import com.devcollab.app.models.MeetingList
import com.devcollab.app.models.NewMeeting
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.WorkspaceRepository
import kotlinx.coroutines.launch

class MeetingsViewModel : ViewModel() {

    private val repository = WorkspaceRepository()

    private val _state = MutableLiveData<UiState<MeetingList>>()
    val state: LiveData<UiState<MeetingList>> = _state

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    // Success closes the meeting panel. null = nothing sent yet
    private val _saveState = MutableLiveData<UiState<Unit>?>()
    val saveState: LiveData<UiState<Unit>?> = _saveState

    // What is in the meeting panel
    var form = MeetingForm()
    private var projectId = ""

    // Keeps showing the old list until the new one is here
    fun refresh(id: String) {
        projectId = id
        if (_state.value !is UiState.Success) _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.getMeetings(projectId)
        }
    }

    fun startNewMeeting() {
        form = MeetingForm()
        _saveState.value = null
    }

    // startsAt is the chosen time in UTC
    fun saveMeeting(startsAt: String) {
        val meeting = NewMeeting(form.title, form.agenda, startsAt, form.durationMins, form.meetUrl)
        _saveState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.createMeeting(projectId, meeting)
            _saveState.value = result
            if (result is UiState.Success) refresh(projectId)
        }
    }

    fun cancelMeeting(meeting: Meeting) {
        viewModelScope.launch {
            val result = repository.cancelMeeting(projectId, meeting.id)
            if (result is UiState.Success) {
                refresh(projectId)
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
