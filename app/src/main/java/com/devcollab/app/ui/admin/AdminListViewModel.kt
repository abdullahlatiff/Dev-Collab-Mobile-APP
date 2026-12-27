// Loads one of the five Admin lists page by page, and does what the admin chose.
package com.devcollab.app.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.ReportAnswer
import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserChange
import com.devcollab.app.repository.AdminRepository
import com.devcollab.app.repository.ProjectUpdates
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// The rows of one page, and how many pages there are
data class AdminPage(val rows: List<AdminRow>, val pageCount: Int)

class AdminListViewModel : ViewModel() {

    private val repository = AdminRepository()

    private val _state = MutableLiveData<UiState<List<AdminRow>>>()
    val state: LiveData<UiState<List<AdminRow>>> = _state

    // A short text to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    // "reports", "users", "projects", "orders" or "audit"
    private var list = ""
    private var search = ""
    // "open", "resolved" or "dismissed"
    private var reportStatus = "open"
    private var onlyRemoved = false

    private val rows = mutableListOf<AdminRow>()
    private var page = 1
    private var pageCount = 1
    private var loadJob: Job? = null

    fun open(name: String) {
        if (list == name) return
        list = name
        loadFirstPage()
    }

    fun applyFilter(newSearch: String, newStatus: String, newOnlyRemoved: Boolean) {
        if (newSearch == search && newStatus == reportStatus && newOnlyRemoved == onlyRemoved) return
        search = newSearch
        reportStatus = newStatus
        onlyRemoved = newOnlyRemoved
        loadFirstPage()
    }

    // Also called by the Retry button
    fun loadFirstPage() {
        // Stops an older search, so its late answer can't replace this one
        loadJob?.cancel()
        _state.value = UiState.Loading
        loadJob = viewModelScope.launch {
            val result = loadPage(1)
            if (result is UiState.Success) {
                rows.clear()
                page = 1
                showMore(result.data)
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
            val result = loadPage(page + 1)
            if (result is UiState.Success) {
                page++
                showMore(result.data)
            }
        }
    }

    private fun showMore(newPage: AdminPage) {
        rows.addAll(newPage.rows)
        pageCount = newPage.pageCount
        _state.value = UiState.Success(rows.toList())
    }

    private suspend fun loadPage(number: Int): UiState<AdminPage> {
        return when (list) {
            "reports" -> toRows(repository.getReports(reportStatus, number)) { reportRow(it) }
            "users" -> toRows(repository.getUsers(search, number)) { userRow(it) }
            "projects" -> toRows(repository.getProjects(search, onlyRemoved, number)) { projectRow(it) }
            "orders" -> toRows(repository.getOrders(number)) { orderRow(it) }
            else -> toRows(repository.getAuditLog(number)) { auditRow(it) }
        }
    }

    // note is what the admin wrote. It can be empty
    fun runAction(row: AdminRow, action: AdminAction, note: String) {
        viewModelScope.launch {
            val result = when (action) {
                AdminAction.BAN -> repository.changeUser(row.id, UserChange(isBanned = true, note = note))
                AdminAction.UNBAN -> repository.changeUser(row.id, UserChange(isBanned = false, note = note))
                AdminAction.MAKE_ADMIN -> repository.changeUser(row.id, UserChange(role = "admin", note = note))
                AdminAction.REMOVE_ADMIN -> repository.changeUser(row.id, UserChange(role = "user", note = note))
                AdminAction.REMOVE_PROJECT -> repository.removeProject(row.id, note)
                AdminAction.RESTORE_PROJECT -> repository.restoreProject(row.id)
                AdminAction.REFUND -> repository.refund(row.id, note.ifEmpty { "Refunded by admin" })
                AdminAction.REPORT_DISMISS -> repository.answerReport(row.id, ReportAnswer("dismissed", "none", note))
                AdminAction.REPORT_RESOLVE -> repository.answerReport(row.id, ReportAnswer("resolved", "none", note))
                AdminAction.REPORT_HIDE -> repository.answerReport(row.id, ReportAnswer("resolved", "hide", note))
                AdminAction.REPORT_REMOVE -> repository.answerReport(row.id, ReportAnswer("resolved", "remove", note))
                AdminAction.REPORT_BAN -> repository.answerReport(row.id, ReportAnswer("resolved", "ban", note))
            }
            if (result is UiState.Error) {
                _message.value = result.message
            } else {
                _message.value = "Done"
                ProjectUpdates.onProjectChanged()
                loadFirstPage()
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
