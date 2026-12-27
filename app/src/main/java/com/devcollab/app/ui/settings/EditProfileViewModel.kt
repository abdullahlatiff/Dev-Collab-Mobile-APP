// Saves my profile, my two pictures and my experience.
// It is an AndroidViewModel because reading chosen photos needs a Context.
package com.devcollab.app.ui.settings

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Experience
import com.devcollab.app.models.ProfileForm
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.repository.UserRepository
import com.devcollab.app.utils.shrinkPhoto
import kotlinx.coroutines.launch

class EditProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserRepository()

    // Success closes the screen. null = nothing sent yet
    private val _saveState = MutableLiveData<UiState<User>?>()
    val saveState: LiveData<UiState<User>?> = _saveState

    // Me with the new picture
    private val _photoState = MutableLiveData<UiState<User>?>()
    val photoState: LiveData<UiState<User>?> = _photoState

    // Sent only when the person taps Save
    private val _experience = MutableLiveData<List<Experience>>(emptyList())
    val experience: LiveData<List<Experience>> = _experience

    // The place in the list that is open in the panel. NEW = a new one
    var editedPosition = NEW

    // The fields are filled once. After that, they hold what the person typed
    var isFilled = false
        private set

    fun start(user: User) {
        isFilled = true
        _experience.value = user.experience
    }

    fun save(form: ProfileForm) {
        _saveState.value = UiState.Loading
        viewModelScope.launch {
            _saveState.value = repository.updateProfile(form)
        }
    }

    // kind is "avatar" or "cover"
    fun uploadPicture(kind: String, photo: Uri) {
        _photoState.value = UiState.Loading
        viewModelScope.launch {
            val bytes = shrinkPhoto(getApplication(), photo)
            _photoState.value = if (bytes == null) {
                UiState.Error("This photo can't be opened. Choose another one.")
            } else {
                repository.uploadPicture(kind, bytes)
            }
        }
    }

    fun removePicture(kind: String) {
        _photoState.value = UiState.Loading
        viewModelScope.launch {
            _photoState.value = repository.removePicture(kind)
        }
    }

    fun onPhotoResultShown() {
        _photoState.value = null
    }

    // The item in the panel, or null for a new one
    fun editedExperience(): Experience? {
        return _experience.value.orEmpty().getOrNull(editedPosition)
    }

    fun saveExperience(item: Experience) {
        val list = _experience.value.orEmpty().toMutableList()
        if (editedPosition == NEW) list.add(item) else list[editedPosition] = item
        _experience.value = list
    }

    fun removeExperience() {
        val list = _experience.value.orEmpty().toMutableList()
        list.removeAt(editedPosition)
        _experience.value = list
    }

    companion object {
        const val NEW = -1
        const val MAX_EXPERIENCE = 15
    }
}
