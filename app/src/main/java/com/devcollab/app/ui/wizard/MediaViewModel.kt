// Uploads and removes the cover, screenshots and files of a project (step 3).
// It is an AndroidViewModel because reading chosen files needs a Context.
package com.devcollab.app.ui.wizard

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.FileInfo
import com.devcollab.app.models.MediaResponse
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.network.UriRequestBody
import com.devcollab.app.repository.MyProjectRepository
import com.devcollab.app.repository.ProjectUpdates
import com.devcollab.app.utils.projectFileType
import com.devcollab.app.utils.readFileInfo
import com.devcollab.app.utils.shrinkPhoto
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType

class MediaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MyProjectRepository()

    private val _project = MutableLiveData<Project>()
    val project: LiveData<Project> = _project

    private val _isUploading = MutableLiveData(false)
    val isUploading: LiveData<Boolean> = _isUploading

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    fun open(project: Project) {
        if (_project.value == null) _project.value = project
    }

    fun uploadCover(photo: Uri) {
        val current = _project.value ?: return
        _isUploading.value = true
        viewModelScope.launch {
            val bytes = shrinkPhoto(getApplication(), photo)
            if (bytes == null) {
                _message.value = PHOTO_ERROR
            } else {
                val media = readResult(repository.uploadCover(current.id, bytes))
                if (media != null) show(current.copy(cover = media.cover))
            }
            _isUploading.value = false
        }
    }

    // One at a time, so photos that worked stay when a later one fails
    fun uploadScreenshots(photos: List<Uri>) {
        _isUploading.value = true
        viewModelScope.launch {
            for (photo in photos) {
                val current = _project.value ?: break
                val bytes = shrinkPhoto(getApplication(), photo)
                if (bytes == null) {
                    _message.value = PHOTO_ERROR
                    break
                }
                val media = readResult(repository.uploadScreenshot(current.id, bytes)) ?: break
                show(current.copy(images = media.images))
            }
            _isUploading.value = false
        }
    }

    fun uploadFiles(files: List<Uri>) {
        _isUploading.value = true
        viewModelScope.launch {
            for (file in files) {
                if (!uploadFile(file)) break
            }
            _isUploading.value = false
        }
    }

    // Returns false when something went wrong
    private suspend fun uploadFile(file: Uri): Boolean {
        val current = _project.value ?: return false
        val resolver = getApplication<Application>().contentResolver
        val (name, size) = readFileInfo(resolver, file)

        val type = projectFileType(name)
        if (type == null) {
            _message.value = "$name can't be added. Use zip, tar, rar, pdf, txt, md or pictures."
            return false
        }
        if (size > MAX_FILE_SIZE) {
            _message.value = "$name is larger than 25 MB"
            return false
        }
        val body = UriRequestBody(resolver, file, type.toMediaType())
        val media = readResult(repository.uploadFile(current.id, name, body)) ?: return false
        show(current.copy(files = media.files))
        return true
    }

    fun removeScreenshot(image: FileInfo) {
        val current = _project.value ?: return
        viewModelScope.launch {
            val media = readResult(repository.removeScreenshot(current.id, image.fileId ?: ""))
            if (media != null) show(current.copy(images = media.images))
        }
    }

    fun removeFile(file: FileInfo) {
        val current = _project.value ?: return
        viewModelScope.launch {
            val media = readResult(repository.removeFile(current.id, file.fileId ?: ""))
            if (media != null) show(current.copy(files = media.files))
        }
    }

    // Returns the server's answer, or shows the error and returns null
    private fun readResult(result: UiState<MediaResponse>): MediaResponse? {
        if (result is UiState.Error) _message.value = result.message
        return if (result is UiState.Success) result.data else null
    }

    private fun show(project: Project) {
        _project.value = project
        ProjectUpdates.onProjectChanged()
    }

    fun onMessageShown() {
        _message.value = null
    }

    companion object {
        private const val PHOTO_ERROR = "This photo can't be opened. Choose another one."
        private const val MAX_FILE_SIZE = 25L * 1024 * 1024
    }
}
