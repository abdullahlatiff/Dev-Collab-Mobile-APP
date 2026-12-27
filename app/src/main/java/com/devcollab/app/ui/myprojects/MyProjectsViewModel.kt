// Loads my projects, one tab at a time, and handles the trash.
package com.devcollab.app.ui.myprojects

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.MyProjectRepository
import com.devcollab.app.repository.ProjectUpdates
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MyProjectsViewModel : ViewModel() {

    private val repository = MyProjectRepository()

    private val _state = MutableLiveData<UiState<List<Project>>>()
    val state: LiveData<UiState<List<Project>>> = _state

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    var tab = "published"
        private set
    private var loadJob: Job? = null

    fun openTab(newTab: String) {
        tab = newTab
        _state.value = UiState.Loading
        load()
    }

    // Keeps showing the old list until the new one is here
    fun refresh() {
        if (_state.value !is UiState.Success) _state.value = UiState.Loading
        load()
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.value = repository.getMyProjects(tab)
        }
    }

    fun restore(project: Project) {
        viewModelScope.launch {
            showResult(repository.restore(project.id))
        }
    }

    fun deleteForever(project: Project) {
        viewModelScope.launch {
            showResult(repository.deleteForever(project.id))
        }
    }

    private fun showResult(result: UiState<Unit>) {
        if (result is UiState.Success) {
            // The Fragment watches ProjectUpdates and calls refresh()
            ProjectUpdates.onProjectChanged()
        } else if (result is UiState.Error) {
            _message.value = result.message
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
