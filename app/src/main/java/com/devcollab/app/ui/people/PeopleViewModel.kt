// Loads people page by page. Same pattern as ExploreViewModel, with simpler filters.
package com.devcollab.app.ui.people

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserCard
import com.devcollab.app.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class PeopleViewModel : ViewModel() {

    private val repository = UserRepository()

    private val _state = MutableLiveData<UiState<List<UserCard>>>()
    val state: LiveData<UiState<List<UserCard>>> = _state

    private var search = ""
    // null = everyone
    private var kind: String? = null
    private var onlyOpen = false

    private val people = mutableListOf<UserCard>()
    private var page = 1
    private var pageCount = 1
    private var loadJob: Job? = null

    init {
        loadFirstPage()
    }

    fun applyFilter(newSearch: String, newKind: String?, newOnlyOpen: Boolean) {
        if (newSearch == search && newKind == kind && newOnlyOpen == onlyOpen) return
        search = newSearch
        kind = newKind
        onlyOpen = newOnlyOpen
        loadFirstPage()
    }

    // Also called by the Retry button
    fun loadFirstPage() {
        // Stops an older search, so its late answer can't replace this one
        loadJob?.cancel()
        _state.value = UiState.Loading
        loadJob = viewModelScope.launch {
            val result = repository.getPeople(search, kind, onlyOpen, 1)
            if (result is UiState.Success) {
                people.clear()
                people.addAll(result.data.items)
                page = 1
                pageCount = result.data.pages
                _state.value = UiState.Success(people.toList())
            } else if (result is UiState.Error) {
                _state.value = result
            }
        }
    }

    // Called when the list is scrolled to its end
    fun loadNextPage() {
        val isLoading = loadJob?.isActive == true
        if (isLoading || page >= pageCount) return

        loadJob = viewModelScope.launch {
            val result = repository.getPeople(search, kind, onlyOpen, page + 1)
            if (result is UiState.Success) {
                page++
                people.addAll(result.data.items)
                _state.value = UiState.Success(people.toList())
            }
        }
    }
}
