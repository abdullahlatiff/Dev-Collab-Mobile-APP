// Loads the timeline of one project.
package com.devcollab.app.ui.workspace

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.ActivityItem
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.WorkspaceRepository
import kotlinx.coroutines.launch

class TimelineViewModel : ViewModel() {

    private val repository = WorkspaceRepository()

    private val _state = MutableLiveData<UiState<List<ActivityItem>>>()
    val state: LiveData<UiState<List<ActivityItem>>> = _state

    // Keeps showing the old list until the new one is here
    fun refresh(projectId: String) {
        if (_state.value !is UiState.Success) _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.getActivity(projectId)
        }
    }
}
