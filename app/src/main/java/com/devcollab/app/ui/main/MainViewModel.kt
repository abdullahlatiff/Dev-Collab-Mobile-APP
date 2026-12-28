// Keeps the logged-in user and the badge numbers for MainActivity, copies the data to SQLite, and logs out.
package com.devcollab.app.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Badges
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.repository.AuthRepository
import com.devcollab.app.repository.NotificationRepository
import com.devcollab.app.repository.SyncRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val repository = AuthRepository()
    private val notificationRepository = NotificationRepository()
    private val syncRepository = SyncRepository()

    // null until the server or the saved copy has answered
    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    // Becomes true once the session is gone
    private val _loggedOut = MutableLiveData(false)
    val loggedOut: LiveData<Boolean> = _loggedOut

    // How many new notifications, chats and requests there are
    private val _badges = MutableLiveData(Badges())
    val badges: LiveData<Badges> = _badges
    private var pollJob: Job? = null
    private var syncJob: Job? = null
    private var needsSync = true

    fun loadUser() {
        viewModelScope.launch {
            val result = repository.getMe()
            if (result is UiState.Success) {
                _user.value = result.data
            }
        }
    }

    // Called after I changed my profile or a picture
    fun setUser(user: User) {
        _user.value = user
    }

    // Asks for the numbers every 15 seconds while the app is on the screen
    fun startPolling() {
        stopPolling()
        pollJob = viewModelScope.launch {
            while (true) {
                loadBadges()
                delay(POLL_MS)
            }
        }
    }

    fun stopPolling() {
        pollJob?.cancel()
    }

    // For right after something was read
    fun refreshBadges() {
        viewModelScope.launch { loadBadges() }
    }

    private suspend fun loadBadges() {
        val result = notificationRepository.getBadges()
        // After an error the old numbers stay
        if (result is UiState.Success) _badges.value = result.data
    }

    // Copies the data when the app opens, and again each time the connection comes back
    fun onConnectionChanged(isOffline: Boolean) {
        // Works offline too, because the user is saved
        loadUser()
        if (isOffline) {
            needsSync = true
        } else if (needsSync) {
            needsSync = false
            syncJob?.cancel()
            syncJob = viewModelScope.launch {
                // The open screen loads first. The copies for offline use can wait
                delay(SYNC_WAIT_MS)
                syncRepository.copyFromServer()
            }
        }
    }

    fun logout() {
        // Otherwise a badge request without a cookie could still go out, or data be saved after clearing
        stopPolling()
        syncJob?.cancel()
        viewModelScope.launch {
            repository.logout()
            _loggedOut.value = true
        }
    }

    companion object {
        private const val POLL_MS = 15000L
        private const val SYNC_WAIT_MS = 5000L
    }
}
