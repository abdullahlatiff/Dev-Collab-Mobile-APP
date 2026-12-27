// Decides where the app starts: is someone still logged in?
package com.devcollab.app.ui.splash

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.AuthRepository
import kotlinx.coroutines.launch

class SplashViewModel : ViewModel() {

    private val repository = AuthRepository()

    // Success(true) = logged in, Success(false) = not logged in
    private val _state = MutableLiveData<UiState<Boolean>>()
    val state: LiveData<UiState<Boolean>> = _state

    init {
        checkSession()
    }

    // Also called by the "Try again" button
    fun checkSession() {
        if (!repository.hasSavedSession()) {
            _state.value = UiState.Success(false)
            return
        }

        _state.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.getMe()
            if (result is UiState.Success) {
                _state.value = UiState.Success(true)
            } else if (result is UiState.Error && repository.hasSavedSession()) {
                _state.value = result
            }
            // Otherwise it was a 401: UnauthorizedInterceptor cleared the cookie
            // and is already opening the login screen
        }
    }
}
