// Keeps the project form for all five steps, saves it and publishes the project.
// WizardFragment and the step Fragments share this ViewModel.
package com.devcollab.app.ui.wizard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.BrowseMeta
import com.devcollab.app.models.Project
import com.devcollab.app.models.ProjectForm
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.MyProjectRepository
import com.devcollab.app.repository.ProjectRepository
import com.devcollab.app.repository.ProjectUpdates
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class WizardViewModel : ViewModel() {

    private val repository = MyProjectRepository()
    private val projectRepository = ProjectRepository()

    // Success means the form can be shown. The data is the list of categories and statuses
    private val _state = MutableLiveData<UiState<BrowseMeta>>()
    val state: LiveData<UiState<BrowseMeta>> = _state

    // The open step, 1 to 5
    private val _step = MutableLiveData<Int>()
    val step: LiveData<Int> = _step

    // The project as the server knows it. null until the first save
    private val _project = MutableLiveData<Project?>()
    val project: LiveData<Project?> = _project

    // null = nothing saved yet
    private val _saveState = MutableLiveData<UiState<Project>?>()
    val saveState: LiveData<UiState<Project>?> = _saveState

    private val _isUploading = MutableLiveData(false)
    val isUploading: LiveData<Boolean> = _isUploading

    // The id of the project once the person is done
    private val _finishedId = MutableLiveData<String>()
    val finishedId: LiveData<String> = _finishedId

    // What is on the screen now, and what the server has
    var form = ProjectForm()
    private var savedForm = ProjectForm()

    // Lets only one save run at a time. Two first saves at once would make two projects
    private val saveLock = Mutex()

    // projectId is null for a new project
    fun loadOnce(projectId: String?) {
        if (_state.value == null) load(projectId)
    }

    // Also called by the Retry button
    fun load(projectId: String?) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            if (projectId != null) {
                val result = projectRepository.getProject(projectId)
                if (result is UiState.Error) {
                    _state.value = result
                    return@launch
                }
                if (result is UiState.Success) openProject(result.data.project)
            }
            _state.value = projectRepository.getBrowseMeta()
            if (_state.value is UiState.Success) _step.value = form.wizardStep
        }
    }

    private fun openProject(project: Project) {
        _project.value = project
        form = ProjectForm.from(project)
        savedForm = form
    }

    fun isDraft(): Boolean = _project.value?.isDraft ?: true

    // Goes on only when the form is saved
    fun nextStep() {
        val next = (_step.value ?: 1) + 1
        if (isDraft()) form = form.copy(wizardStep = next)
        _saveState.value = UiState.Loading
        viewModelScope.launch {
            val result = save()
            _saveState.value = result
            if (result is UiState.Success) _step.value = next
        }
    }

    fun previousStep() {
        _step.value = (_step.value ?: 1) - 1
    }

    // Called when the person leaves the screen or the app, so nothing is lost
    fun saveOnLeave() {
        if (form == savedForm) return
        _saveState.value = UiState.Loading
        viewModelScope.launch {
            _saveState.value = save()
        }
    }

    // The last button: publishes a draft, or only saves a project that is already published
    fun finish() {
        _saveState.value = UiState.Loading
        viewModelScope.launch {
            val saved = save()
            if (saved !is UiState.Success) {
                _saveState.value = saved
                return@launch
            }
            val result = if (isDraft()) repository.publish(saved.data.id) else saved
            _saveState.value = result
            if (result is UiState.Success) {
                ProjectUpdates.onProjectChanged()
                _finishedId.value = saved.data.id
            }
        }
    }

    // NonCancellable: the save finishes even if the person closes the screen meanwhile
    private suspend fun save(): UiState<Project> = withContext(NonCancellable) {
        saveLock.withLock { saveNow() }
    }

    private suspend fun saveNow(): UiState<Project> {
        val toSave = form.withoutMistakes(savedForm)
        val current = _project.value
        if (current != null && toSave == savedForm) return UiState.Success(current)

        val result = if (current == null) {
            repository.createProject(toSave)
        } else {
            repository.updateProject(current.id, toSave.changesSince(savedForm))
        }
        if (result is UiState.Success) {
            savedForm = toSave
            _project.value = result.data
            ProjectUpdates.onProjectChanged()
        }
        return result
    }

    fun setUploading(uploading: Boolean) {
        _isUploading.value = uploading
    }

    // The media step uploads by itself and then tells us the new pictures and files
    fun onMediaChanged(changed: Project) {
        _project.value = _project.value?.copy(
            cover = changed.cover, images = changed.images, files = changed.files
        )
    }
}
