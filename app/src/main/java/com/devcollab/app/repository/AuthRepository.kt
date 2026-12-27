// All login-related work. ViewModels call this class and never touch Retrofit themselves.
// Each function returns UiState.Success or UiState.Error, so nothing is thrown at the screen.
package com.devcollab.app.repository

import com.devcollab.app.database.LocalData
import com.devcollab.app.models.AccountDeletion
import com.devcollab.app.models.LoginRequest
import com.devcollab.app.models.PasswordChange
import com.devcollab.app.models.RegisterRequest
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.models.UserResponse
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser

class AuthRepository(private val api: ApiService = ApiClient.service) {

    // The cookie in the answer is saved by SavedCookieJar automatically
    suspend fun login(login: String, password: String): UiState<User> {
        return try {
            val response = api.login(LoginRequest(login, password))
            startSavedData(response)
            UiState.Success(response.user)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun register(request: RegisterRequest): UiState<User> {
        return try {
            val response = api.register(request)
            startSavedData(response)
            UiState.Success(response.user)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // Removes the data of the last person, and remembers who is logged in now
    private suspend fun startSavedData(response: UserResponse) {
        LocalData.clear()
        LocalData.savePage("me", response)
    }

    // Asks the server who is logged in. Offline: the person who was logged in last time
    suspend fun getMe(): UiState<User> {
        return try {
            val response = withSavedCopy("me", UserResponse::class.java) { api.getMe() }
            UiState.Success(response.user)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // The server logs out every other device and sends this phone a new cookie
    suspend fun changePassword(currentPassword: String, newPassword: String): UiState<Unit> {
        return try {
            api.changePassword(PasswordChange(currentPassword, newPassword))
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun deleteAccount(password: String, confirm: String): UiState<Unit> {
        return try {
            api.deleteAccount(AccountDeletion(password, confirm))
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // Always deletes the saved cookie and data, even if the server can't be reached
    suspend fun logout() {
        try {
            api.logout()
        } catch (e: Exception) {
            // Nothing to show: the person is logged out on this phone anyway
        }
        ApiClient.cookieJar.clear()
        LocalData.clear()
    }

    fun hasSavedSession(): Boolean {
        return ApiClient.cookieJar.hasCookie()
    }
}
