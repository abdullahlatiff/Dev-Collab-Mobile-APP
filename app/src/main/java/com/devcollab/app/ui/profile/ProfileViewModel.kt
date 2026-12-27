// Loads one person's profile for ProfileFragment, and follows or unfollows them.
package com.devcollab.app.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.ProfileResponse
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val repository = UserRepository()

    private val _state = MutableLiveData<UiState<ProfileResponse>>()
    val state: LiveData<UiState<ProfileResponse>> = _state

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message
    private var followJob: Job? = null

    // Remembers the open tab while another screen is on top
    var selectedTab = 0

    // Does nothing if the profile is already here, for example after rotating the phone
    fun loadOnce(username: String) {
        if (_state.value == null) load(username)
    }

    // Also called by the Retry button
    fun load(username: String) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.getProfile(username)
        }
    }

    fun toggleFollow() {
        val state = _state.value
        // Ignores a second tap while the first is on its way
        if (state !is UiState.Success || followJob?.isActive == true) return
        val profile = state.data
        val follow = !profile.isFollowing

        followJob = viewModelScope.launch {
            val result = repository.setFollowing(profile.user.id, follow)
            if (result is UiState.Success) {
                // The server's answer has no new number, so count it here
                val followers = profile.user.followersCount + (if (follow) 1 else -1)
                val user = profile.user.copy(followersCount = followers)
                _state.value = UiState.Success(profile.copy(user = user, isFollowing = follow))
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
