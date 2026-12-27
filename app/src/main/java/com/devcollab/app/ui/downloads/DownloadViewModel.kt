// Downloads files of projects, chats and posts. All screens share it through MainActivity,
// so a download goes on when the person opens another screen.
// It is an AndroidViewModel because writing files needs a Context.
package com.devcollab.app.ui.downloads

import android.app.Application
import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.devcollab.app.R
import com.devcollab.app.models.FileInfo
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.DownloadRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DownloadViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DownloadRepository()
    private val resolver: ContentResolver = application.contentResolver

    // The name of the tapped file. MainActivity then asks where to save it
    private val _nameToSave = MutableLiveData<String?>()
    val nameToSave: LiveData<String?> = _nameToSave

    // A short text to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private var address = ""
    private var name = ""

    // folder is the part before the file id, such as "projects/64f.../files"
    fun onFileClicked(folder: String, file: FileInfo) {
        // A locked file has no id
        val fileId = file.fileId ?: return
        address = "$folder/$fileId"
        name = file.name
        _nameToSave.value = file.name
    }

    fun onPlaceAsked() {
        _nameToSave.value = null
    }

    // place is the new, still empty file. It is null if the person pressed Back
    fun save(place: Uri?) {
        if (place == null) return
        // Copies, because another file can be tapped while this one is downloading
        val fileAddress = address
        val fileName = name
        _message.value = getApplication<Application>().getString(R.string.downloading, fileName)
        viewModelScope.launch {
            val result = repository.download(fileAddress) { resolver.openOutputStream(place) }
            if (result is UiState.Success) {
                _message.value = getApplication<Application>().getString(R.string.download_saved, fileName)
            } else if (result is UiState.Error) {
                deleteUnfinished(place)
                _message.value = result.message
            }
        }
    }

    // A half file is useless
    private suspend fun deleteUnfinished(place: Uri) {
        withContext(Dispatchers.IO) {
            try {
                DocumentsContract.deleteDocument(resolver, place)
            } catch (e: Exception) {
                // Some storage apps don't allow deleting. Then the empty file stays
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
