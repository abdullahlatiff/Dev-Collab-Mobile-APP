// Checks the sign-up form and creates the account through AuthRepository.
// Same pattern as LoginViewModel.
package com.devcollab.app.ui.register

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.RegisterRequest
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.repository.AuthRepository
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _state = MutableLiveData<UiState<User>>()
    val state: LiveData<UiState<User>> = _state

    fun register(request: RegisterRequest) {
        val fieldErrors = checkForm(request)
        if (fieldErrors.isNotEmpty()) {
            _state.value = UiState.Error("", fieldErrors)
            return
        }

        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.register(request)
        }
    }

    // The same rules as the server, so most mistakes show without a network call
    private fun checkForm(request: RegisterRequest): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (request.name.length < 2) {
            errors["name"] = "Name is too short"
        }
        if (!request.username.matches(Regex("[A-Za-z0-9_]{3,20}"))) {
            errors["username"] = "Use 3-20 letters, numbers or _"
        }
        if (!request.email.contains("@")) {
            errors["email"] = "Enter a valid email"
        }
        val passwordError = checkPassword(request.password)
        if (passwordError != null) {
            errors["password"] = passwordError
        }
        return errors
    }

    // Returns null when the password is fine
    private fun checkPassword(password: String): String? {
        if (password.length < 8) return "Password must be at least 8 characters"
        if (!password.contains(Regex("[A-Za-z]"))) return "Password needs at least one letter"
        if (!password.contains(Regex("[0-9]"))) return "Password needs at least one number"
        return null
    }
}
