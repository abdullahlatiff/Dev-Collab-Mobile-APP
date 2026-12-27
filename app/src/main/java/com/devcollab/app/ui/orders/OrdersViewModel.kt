// Loads my purchases or sales, and asks for refunds.
package com.devcollab.app.ui.orders

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Order
import com.devcollab.app.models.OrderList
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.OrderRepository
import com.devcollab.app.repository.ProjectUpdates
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class OrdersViewModel : ViewModel() {

    private val repository = OrderRepository()

    private val _state = MutableLiveData<UiState<OrderList>>()
    val state: LiveData<UiState<OrderList>> = _state

    // A short text to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    // "purchases" or "sales"
    var tab = "purchases"
        private set
    private var loadJob: Job? = null
    private var isRefunding = false

    // firstTab is the tab to start with. After rotating, the open tab stays
    fun loadOnce(firstTab: String) {
        if (_state.value == null) openTab(firstTab)
    }

    fun openTab(newTab: String) {
        tab = newTab
        load()
    }

    // Also called by the Retry button
    fun load() {
        _state.value = UiState.Loading
        // Stops the other tab's request, so its late answer can't replace this list
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.value = repository.getOrders(if (tab == "sales") "seller" else "buyer")
        }
    }

    fun refund(order: Order, reason: String) {
        // Ignores a second tap while the first is on its way
        if (isRefunding) return
        isRefunding = true
        viewModelScope.launch {
            val result = repository.refund(order.id, reason)
            if (result is UiState.Success) {
                _message.value = "Refund done (simulated)"
                // The totals changed too, so load everything again
                load()
                ProjectUpdates.onProjectChanged()
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
            isRefunding = false
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
