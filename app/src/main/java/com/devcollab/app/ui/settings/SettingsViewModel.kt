// Changes the password and deletes the account.
package com.devcollab.app.ui.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.AuthRepository
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {

    private val repository = AuthRepository()

    // null when nothing is being sent
    private val _passwordState = MutableLiveData<UiState<Unit>?>()
    val passwordState: LiveData<UiState<Unit>?> = _passwordState

    private val _deleteState = MutableLiveData<UiState<Unit>?>()
    val deleteState: LiveData<UiState<Unit>?> = _deleteState

    fun changePassword(currentPassword: String, newPassword: String) {
        _passwordState.value = UiState.Loading
        viewModelScope.launch {
            _passwordState.value = repository.changePassword(currentPassword, newPassword)
        }
    }

    fun deleteAccount(password: String, confirm: String) {
        // Ignores a second tap while the first is on its way
        if (_deleteState.value is UiState.Loading) return
        _deleteState.value = UiState.Loading
        viewModelScope.launch {
            _deleteState.value = repository.deleteAccount(password, confirm)
        }
    }

    fun onPasswordResultShown() {
        _passwordState.value = null
    }

    fun onDeleteResultShown() {
        _deleteState.value = null
    }
}
