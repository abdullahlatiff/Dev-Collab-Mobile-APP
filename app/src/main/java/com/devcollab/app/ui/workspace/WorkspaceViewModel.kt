// Loads the workspace header: the project, its team and the next meeting.
package com.devcollab.app.ui.workspace

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.UiState
import com.devcollab.app.models.WorkspaceResponse
import com.devcollab.app.repository.WorkspaceRepository
import kotlinx.coroutines.launch

class WorkspaceViewModel : ViewModel() {

    private val repository = WorkspaceRepository()

    private val _state = MutableLiveData<UiState<WorkspaceResponse>>()
    val state: LiveData<UiState<WorkspaceResponse>> = _state

    // The open tab, 0 to 3. Kept here so it survives a rotation
    var tab = 0

    // Keeps showing the old header until the new one is here
    fun refresh(projectId: String) {
        if (_state.value !is UiState.Success) _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.getWorkspace(projectId)
        }
    }
}
