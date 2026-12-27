// Checks the login form and logs in through AuthRepository.
// It survives screen rotation, so a running login isn't lost.
package com.devcollab.app.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val repository = AuthRepository()

    // Only this class can change _state. The Fragment can only watch state.
    private val _state = MutableLiveData<UiState<User>>()
    val state: LiveData<UiState<User>> = _state

    fun login(login: String, password: String) {
        val fieldErrors = checkForm(login, password)
        if (fieldErrors.isNotEmpty()) {
            _state.value = UiState.Error("", fieldErrors)
            return
        }

        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.login(login, password)
        }
    }

    // Returns field name -> message for everything that is wrong
    private fun checkForm(login: String, password: String): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (login.length < 3) {
            errors["login"] = "Enter your email or username"
        }
        if (password.isEmpty()) {
            errors["password"] = "Enter your password"
        }
        return errors
    }
}
