// Loads notifications page by page, marks them as read and deletes them.
package com.devcollab.app.ui.notifications

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.AppNotification
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.NotificationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class NotificationsViewModel : ViewModel() {

    private val repository = NotificationRepository()

    private val _state = MutableLiveData<UiState<List<AppNotification>>>()
    val state: LiveData<UiState<List<AppNotification>>> = _state

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private val items = mutableListOf<AppNotification>()
    private var onlyUnread = false
    private var page = 1
    private var pageCount = 1
    private var loadJob: Job? = null

    init {
        loadFirstPage()
    }

    fun showOnlyUnread(newOnlyUnread: Boolean) {
        if (newOnlyUnread == onlyUnread) return
        onlyUnread = newOnlyUnread
        loadFirstPage()
    }

    // Also called by the Retry button
    fun loadFirstPage() {
        items.clear()
        _state.value = UiState.Loading
        load(1)
    }

    // Called when the list is scrolled to its end
    fun loadNextPage() {
        val isLoading = loadJob?.isActive == true
        if (!isLoading && page < pageCount) load(page + 1)
    }

    private fun load(newPage: Int) {
        // Stops an older request, so its late answer can't mix with this one
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = repository.getNotifications(onlyUnread, newPage)
            if (result is UiState.Success) {
                page = newPage
                pageCount = result.data.pages
                addNew(result.data.items)
                showItems()
            } else if (result is UiState.Error && _state.value !is UiState.Success) {
                _state.value = result
            }
        }
    }

    // The pages move when something is added or deleted, so an item can arrive twice
    private fun addNew(newItems: List<AppNotification>) {
        for (item in newItems) {
            if (items.none { it.id == item.id }) items.add(item)
        }
    }

    fun markRead(notification: AppNotification) {
        if (notification.read) return
        viewModelScope.launch {
            val result = repository.markRead(notification.id)
            if (result is UiState.Success) {
                val position = items.indexOfFirst { it.id == notification.id }
                if (position >= 0) items[position] = notification.copy(read = true)
                showItems()
                // It is gone from the list of unread ones, so the pages have moved (see delete)
                if (onlyUnread && page < pageCount) load(page)
            }
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            val result = repository.markAllRead()
            if (result is UiState.Success) {
                loadFirstPage()
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    fun delete(notification: AppNotification) {
        viewModelScope.launch {
            val result = repository.delete(notification.id)
            if (result is UiState.Success) {
                items.removeAll { it.id == notification.id }
                showItems()
                // The first item of the next page has moved to this page, so get this page again
                if (page < pageCount) load(page)
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    private fun showItems() {
        _state.value = UiState.Success(items.toList())
    }

    fun onMessageShown() {
        _message.value = null
    }
}
