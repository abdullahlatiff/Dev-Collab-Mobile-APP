// Sends the report from ReportBottomSheet.
package com.devcollab.app.ui.report

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.NewReport
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.ReportRepository
import kotlinx.coroutines.launch

class ReportViewModel : ViewModel() {

    private val repository = ReportRepository()

    private val _state = MutableLiveData<UiState<Unit>>()
    val state: LiveData<UiState<Unit>> = _state

    fun send(report: NewReport) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.send(report)
        }
    }
}
