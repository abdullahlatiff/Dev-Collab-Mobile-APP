// Keeps the chosen photos and sends the new post.
// It is an AndroidViewModel because reading photos needs a Context.
package com.devcollab.app.ui.newpost

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Post
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.PostRepository
import com.devcollab.app.utils.shrinkPhoto
import kotlinx.coroutines.launch

class NewPostViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PostRepository()

    private val _photos = MutableLiveData<List<Uri>>(emptyList())
    val photos: LiveData<List<Uri>> = _photos

    // Has no value until "Post" is tapped
    private val _state = MutableLiveData<UiState<Post>>()
    val state: LiveData<UiState<Post>> = _state

    fun addPhotos(newPhotos: List<Uri>) {
        val all = _photos.value.orEmpty() + newPhotos
        // distinct() drops a photo that was chosen twice
        _photos.value = all.distinct().take(MAX_PHOTOS)
    }

    fun removePhoto(photo: Uri) {
        _photos.value = _photos.value.orEmpty() - photo
    }

    fun send(text: String) {
        val photos = _photos.value.orEmpty()
        if (text.isEmpty() && photos.isEmpty()) {
            _state.value = UiState.Error("Write something or add a photo")
            return
        }

        _state.value = UiState.Loading
        viewModelScope.launch {
            val smallPhotos = mutableListOf<ByteArray>()
            for (photo in photos) {
                val bytes = shrinkPhoto(getApplication(), photo)
                if (bytes == null) {
                    _state.value = UiState.Error("One of the photos can't be opened. Remove it and try again.")
                    return@launch
                }
                smallPhotos.add(bytes)
            }
            _state.value = repository.createPost(text, smallPhotos)
        }
    }

    companion object {
        // The server accepts up to 4 pictures in a post
        const val MAX_PHOTOS = 4
    }
}
