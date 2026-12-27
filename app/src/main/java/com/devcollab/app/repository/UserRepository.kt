// The People list, profiles, and changes to my own profile.
package com.devcollab.app.repository

import com.devcollab.app.database.LocalData
import com.devcollab.app.models.Paged
import com.devcollab.app.models.ProfileForm
import com.devcollab.app.models.ProfileResponse
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.models.UserCard
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class UserRepository(private val api: ApiService = ApiClient.service) {

    // kind is "developer", "designer", "creator", or null for everyone
    suspend fun getPeople(search: String, kind: String?, onlyOpen: Boolean, page: Int): UiState<Paged<UserCard>> {
        return try {
            UiState.Success(loadPeople(search, kind, onlyOpen, page))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // Only the list without filters is saved. Searching needs the server
    private suspend fun loadPeople(search: String, kind: String?, onlyOpen: Boolean, page: Int): Paged<UserCard> {
        // null means "don't send this filter"
        val searchOrNull = if (search.isEmpty()) null else search
        val available = if (onlyOpen) "true" else null
        val hasNoFilter = search.isEmpty() && kind == null && !onlyOpen
        try {
            val result = api.getPeople(searchOrNull, kind, available, page)
            if (hasNoFilter) LocalData.saveUsers("people", result.items, isFirstPage = page == 1)
            return result
        } catch (e: IOException) {
            if (!hasNoFilter || page > 1) throw e
            val saved = readSavedList(e, "users", "people", UserCard::class.java)
            return Paged(saved, total = saved.size)
        }
    }

    suspend fun getProfile(username: String): UiState<ProfileResponse> {
        return try {
            UiState.Success(
                withSavedCopy("profile:$username", ProfileResponse::class.java) { api.getProfile(username) }
            )
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // These three return me, as I am after the change
    suspend fun updateProfile(form: ProfileForm): UiState<User> {
        return try {
            UiState.Success(api.updateProfile(form).user)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // kind is "avatar" or "cover". The server uses the same word for the address and the field
    suspend fun uploadPicture(kind: String, photo: ByteArray): UiState<User> {
        return try {
            val body = photo.toRequestBody("image/jpeg".toMediaType())
            val part = MultipartBody.Part.createFormData(kind, "photo.jpg", body)
            UiState.Success(api.uploadPicture(kind, part).user)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun removePicture(kind: String): UiState<User> {
        return try {
            UiState.Success(api.removePicture(kind).user)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun setFollowing(userId: String, following: Boolean): UiState<Unit> {
        return try {
            if (following) api.follow(userId) else api.unfollow(userId)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
