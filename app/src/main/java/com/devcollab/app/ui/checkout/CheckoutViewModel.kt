// Loads the project that is for sale and sends the simulated payment.
package com.devcollab.app.ui.checkout

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.CardDetails
import com.devcollab.app.models.Order
import com.devcollab.app.models.Project
import com.devcollab.app.models.ProjectResponse
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.OrderRepository
import com.devcollab.app.repository.ProjectRepository
import com.devcollab.app.repository.ProjectUpdates
import kotlinx.coroutines.launch

class CheckoutViewModel : ViewModel() {

    private val projectRepository = ProjectRepository()
    private val orderRepository = OrderRepository()

    private val _state = MutableLiveData<UiState<Project>>()
    val state: LiveData<UiState<Project>> = _state

    // null until the person taps Pay
    private val _payState = MutableLiveData<UiState<Order>?>()
    val payState: LiveData<UiState<Order>?> = _payState

    fun loadOnce(projectId: String) {
        if (_state.value == null) load(projectId)
    }

    // Also called by the Retry button
    fun load(projectId: String) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = checkForSale(projectRepository.getProject(projectId))
        }
    }

    // The project may have changed since the project page was loaded
    private fun checkForSale(result: UiState<ProjectResponse>): UiState<Project> {
        return when (result) {
            is UiState.Loading -> result
            is UiState.Error -> result
            is UiState.Success -> {
                val access = result.data.access
                if (access.isOwner) {
                    UiState.Error("You can't buy your own project")
                } else if (access.boughtCopy) {
                    UiState.Error("You already own a copy of this project")
                } else if (result.data.project.sale.mode == "none") {
                    UiState.Error("This project is not for sale")
                } else {
                    UiState.Success(result.data.project)
                }
            }
        }
    }

    fun pay(projectId: String, card: CardDetails) {
        // Ignores a second tap while the payment is on its way
        if (_payState.value is UiState.Loading) return
        _payState.value = UiState.Loading
        viewModelScope.launch {
            val result = orderRepository.pay(projectId, card)
            _payState.value = result
            // Typing mistakes change nothing. After anything else the project page loads again:
            // the files may be unlocked now, or someone else was faster
            val isTypingMistake = result is UiState.Error && result.fieldErrors.isNotEmpty()
            if (!isTypingMistake) ProjectUpdates.onProjectChanged()
        }
    }
}
