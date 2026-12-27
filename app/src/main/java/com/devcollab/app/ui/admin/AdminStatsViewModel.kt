// Loads the numbers for the Overview tab, and remembers which Admin tab is open.
package com.devcollab.app.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.AdminStats
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.AdminRepository
import kotlinx.coroutines.launch

class AdminStatsViewModel : ViewModel() {

    private val repository = AdminRepository()

    private val _state = MutableLiveData<UiState<AdminStats>>()
    val state: LiveData<UiState<AdminStats>> = _state

    var tab = 0

    // Also called by the Retry button
    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.getStats()
        }
    }
}
