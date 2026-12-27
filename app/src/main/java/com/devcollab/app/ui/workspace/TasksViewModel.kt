// Keeps the tasks of one project and saves every change.
// The board, the list and the task panel share it, so they always show the same tasks.
package com.devcollab.app.ui.workspace

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Task
import com.devcollab.app.models.TaskForm
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.WorkspaceRepository
import kotlinx.coroutines.launch

class TasksViewModel : ViewModel() {

    private val repository = WorkspaceRepository()

    private val _state = MutableLiveData<UiState<List<Task>>>()
    val state: LiveData<UiState<List<Task>>> = _state

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    // Success closes the task panel. null = nothing sent yet
    private val _saveState = MutableLiveData<UiState<Unit>?>()
    val saveState: LiveData<UiState<Unit>?> = _saveState

    // What is in the task panel. taskId is null for a new task
    var form = TaskForm()
    var taskId: String? = null
        private set

    private var projectId = ""
    private var allTasks = listOf<Task>()
    // Shows only this person's tasks, or everyone's when it is null
    private var onlyUserId: String? = null

    fun refresh(id: String) {
        projectId = id
        if (_state.value !is UiState.Success) _state.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.getTasks(projectId)
            if (result is UiState.Success) showTasks(result.data) else _state.value = result
        }
    }

    fun showOnly(userId: String?) {
        onlyUserId = userId
        if (_state.value is UiState.Success) showTasks(allTasks)
    }

    // Remembers all tasks, but shows only the wanted ones
    private fun showTasks(tasks: List<Task>) {
        allTasks = tasks.sortedBy { it.order }
        val visible = allTasks.filter { onlyUserId == null || it.assignee?.id == onlyUserId }
        _state.value = UiState.Success(visible)
    }

    fun totalCount(): Int = allTasks.size
    fun doneCount(): Int = allTasks.count { it.status == "done" }

    // Puts a task at the end of another column. The screen changes first, then the server
    fun move(task: Task, newStatus: String) {
        val column = allTasks.filter { it.status == newStatus && it.id != task.id }
        val ids = column.map { it.id } + task.id

        // The server numbers the column 0, 1, 2, ... so the moved task gets the last number
        val moved = task.copy(status = newStatus, order = column.size)
        val others = allTasks.filter { it.id != task.id }
        showTasks(others + moved)

        viewModelScope.launch {
            val result = repository.saveColumn(projectId, newStatus, ids)
            if (result is UiState.Error) {
                _message.value = result.message
                // Shows what the server really has
                refresh(projectId)
            }
        }
    }

    // Prepares the task panel
    fun startNewTask(status: String) {
        taskId = null
        form = TaskForm(status = status)
        _saveState.value = null
    }

    fun startEditing(task: Task) {
        taskId = task.id
        form = TaskForm.from(task)
        _saveState.value = null
    }

    fun saveTask() {
        val id = taskId
        _saveState.value = UiState.Loading
        viewModelScope.launch {
            val result = if (id == null) {
                repository.createTask(projectId, form)
            } else {
                repository.updateTask(projectId, id, form)
            }
            if (result is UiState.Success) {
                showTasks(allTasks.filter { it.id != result.data.id } + result.data)
                _saveState.value = UiState.Success(Unit)
            } else if (result is UiState.Error) {
                _saveState.value = result
            }
        }
    }

    fun deleteTask() {
        val id = taskId ?: return
        _saveState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.deleteTask(projectId, id)
            if (result is UiState.Success) showTasks(allTasks.filter { it.id != id })
            _saveState.value = result
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
