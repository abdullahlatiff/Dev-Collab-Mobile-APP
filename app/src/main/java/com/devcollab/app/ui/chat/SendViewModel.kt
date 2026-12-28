// Keeps the files chosen for the next message, and sends it.
// It is an AndroidViewModel because reading files needs a Context.
package com.devcollab.app.ui.chat

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.UiState
import com.devcollab.app.network.UriRequestBody
import com.devcollab.app.repository.ChatRepository
import com.devcollab.app.utils.isChatFile
import com.devcollab.app.utils.readFileInfo
import com.devcollab.app.utils.shrinkPhoto
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

// A file chosen for the message
data class Attachment(val uri: Uri, val name: String, val isPhoto: Boolean)

class SendViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ChatRepository()
    private val resolver = application.contentResolver

    private val _attachments = MutableLiveData<List<Attachment>>(emptyList())
    val attachments: LiveData<List<Attachment>> = _attachments

    // null when nothing is being sent
    private val _state = MutableLiveData<UiState<Unit>?>()
    val state: LiveData<UiState<Unit>?> = _state

    // The text that is on its way
    var sentText = ""
        private set

    fun addFiles(files: List<Uri>) {
        val all = _attachments.value.orEmpty().toMutableList()
        for (file in files) {
            val (name, size) = readFileInfo(resolver, file)
            val isPhoto = resolver.getType(file)?.startsWith("image/") == true
            if (all.size == MAX_FILES) {
                _state.value = UiState.Error("Up to $MAX_FILES files per message")
                break
            } else if (!isPhoto && !isChatFile(name)) {
                _state.value = UiState.Error("$name can't be sent. Use pictures, PDF, Office, text or zip files.")
            } else if (!isPhoto && size > MAX_FILE_SIZE) {
                // Photos are made smaller before sending, so their size doesn't matter
                _state.value = UiState.Error("$name is larger than 10 MB")
            } else {
                all.add(Attachment(file, name, isPhoto))
            }
        }
        _attachments.value = all
    }

    fun removeFile(attachment: Attachment) {
        _attachments.value = _attachments.value.orEmpty() - attachment
    }

    fun send(chatId: String, text: String) {
        val files = _attachments.value.orEmpty()
        if (text.isEmpty() && files.isEmpty()) return
        // Ignores a second tap while the first is on its way
        if (_state.value is UiState.Loading) return

        sentText = text
        _state.value = UiState.Loading
        viewModelScope.launch {
            val result = if (files.isEmpty()) repository.sendText(chatId, text) else sendFiles(chatId, text, files)
            // After an error the files stay, so the person can try again
            if (result is UiState.Success) _attachments.value = emptyList()
            _state.value = result
        }
    }

    private suspend fun sendFiles(chatId: String, text: String, files: List<Attachment>): UiState<Unit> {
        val parts = mutableListOf<MultipartBody.Part>()
        for (file in files) {
            val part = createPart(file) ?: return UiState.Error("${file.name} can't be opened")
            parts.add(part)
        }
        return repository.sendFiles(chatId, text, parts)
    }

    // Returns null if a photo can't be read
    private suspend fun createPart(file: Attachment): MultipartBody.Part? {
        if (file.isPhoto) {
            val bytes = shrinkPhoto(getApplication(), file.uri) ?: return null
            val body = bytes.toRequestBody("image/jpeg".toMediaType())
            return MultipartBody.Part.createFormData("files", "photo.jpg", body)
        }
        // "octet-stream" means "some file". The server looks at the end of the name instead
        val body = UriRequestBody(resolver, file.uri, "application/octet-stream".toMediaType())
        return MultipartBody.Part.createFormData("files", file.name, body)
    }

    fun onResultShown() {
        _state.value = null
    }

    companion object {
        // The server's limits for one message
        private const val MAX_FILES = 4
        private const val MAX_FILE_SIZE = 10 * 1024 * 1024L
    }
}
