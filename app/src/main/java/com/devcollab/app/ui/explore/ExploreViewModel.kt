// Loads projects for Explore, page by page, and remembers the search and filters.
// FilterBottomSheet uses the same ViewModel, so both see the same filter.
package com.devcollab.app.ui.explore

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.BrowseMeta
import com.devcollab.app.models.Project
import com.devcollab.app.models.ProjectFilter
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.ProjectRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ExploreViewModel : ViewModel() {

    private val repository = ProjectRepository()

    private val _state = MutableLiveData<UiState<List<Project>>>()
    val state: LiveData<UiState<List<Project>>> = _state

    // How many projects match on all pages together
    private val _total = MutableLiveData(0)
    val total: LiveData<Int> = _total

    // Choices for the filter screen
    private val _meta = MutableLiveData<BrowseMeta>()
    val meta: LiveData<BrowseMeta> = _meta

    var filter = ProjectFilter()
        private set

    private val projects = mutableListOf<Project>()
    private var page = 1
    private var pageCount = 1
    private var loadJob: Job? = null

    private var loadedUpdate = -1

    // updateNumber comes from ProjectUpdates. After rotating it is still the same, so nothing loads
    fun loadIfChanged(updateNumber: Int) {
        if (updateNumber == loadedUpdate) return
        loadedUpdate = updateNumber
        loadFirstPage()
    }

    fun applyFilter(newFilter: ProjectFilter) {
        if (newFilter == filter) return
        filter = newFilter
        loadFirstPage()
    }

    // Also called by the Retry button
    fun loadFirstPage() {
        // Stops an older search, so its late answer can't replace this one
        loadJob?.cancel()
        _state.value = UiState.Loading
        loadJob = viewModelScope.launch {
            val result = repository.getProjects(filter, 1)
            if (result is UiState.Success) {
                projects.clear()
                projects.addAll(result.data.items)
                page = 1
                pageCount = result.data.pages
                _total.value = result.data.total
                _state.value = UiState.Success(projects.toList())
            } else if (result is UiState.Error) {
                _state.value = result
            }
        }
        if (_meta.value == null) loadMeta()
    }

    // Called when the list is scrolled to its end
    fun loadNextPage() {
        val isLoading = loadJob?.isActive == true
        if (isLoading || page >= pageCount) return

        loadJob = viewModelScope.launch {
            val result = repository.getProjects(filter, page + 1)
            // If this fails the list stays as it is, and scrolling tries again
            if (result is UiState.Success) {
                page++
                projects.addAll(result.data.items)
                _state.value = UiState.Success(projects.toList())
            }
        }
    }

    private fun loadMeta() {
        viewModelScope.launch {
            val result = repository.getBrowseMeta()
            if (result is UiState.Success) {
                _meta.value = result.data
            }
        }
    }
}
