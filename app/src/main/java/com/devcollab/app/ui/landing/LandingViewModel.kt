// Loads the trending projects for the landing screen.
package com.devcollab.app.ui.landing

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.ProjectRepository
import kotlinx.coroutines.launch

class LandingViewModel : ViewModel() {

    private val repository = ProjectRepository()

    // Stays empty if loading fails: the list is only an extra on this screen
    private val _trending = MutableLiveData<List<Project>>(emptyList())
    val trending: LiveData<List<Project>> = _trending

    init {
        viewModelScope.launch {
            val result = repository.getTrending()
            if (result is UiState.Success) {
                _trending.value = result.data
            }
        }
    }
}
