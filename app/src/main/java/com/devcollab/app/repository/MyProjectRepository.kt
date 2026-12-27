// Everything the owner does with their projects: make, edit, upload, publish and delete.
// ProjectRepository is for looking at projects, this one is for changing them.
package com.devcollab.app.repository

import com.devcollab.app.database.LocalData
import com.devcollab.app.models.MediaResponse
import com.devcollab.app.models.Project
import com.devcollab.app.models.ProjectChanges
import com.devcollab.app.models.ProjectForm
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class MyProjectRepository(private val api: ApiService = ApiClient.service) {

    // tab is "published", "drafts", "collaborating", "purchased" or "trash"
    suspend fun getMyProjects(tab: String): UiState<List<Project>> {
        return try {
            UiState.Success(loadMyProjects(tab))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // From the server, or the saved list when offline
    private suspend fun loadMyProjects(tab: String): List<Project> {
        try {
            val projects = api.getMyProjects(tab).items
            LocalData.saveProjects("mine:$tab", projects, isFirstPage = true)
            return projects
        } catch (e: IOException) {
            return readSavedList(e, "projects", "mine:$tab", Project::class.java)
        }
    }

    // A new project always starts as a draft
    suspend fun createProject(form: ProjectForm): UiState<Project> {
        return try {
            UiState.Success(api.createProject(form).project)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun updateProject(id: String, changes: ProjectChanges): UiState<Project> {
        return try {
            UiState.Success(api.updateProject(id, changes).project)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun publish(id: String): UiState<Project> {
        return try {
            UiState.Success(api.publishProject(id).project)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun moveToTrash(id: String): UiState<Unit> {
        return try {
            api.deleteProject(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun restore(id: String): UiState<Unit> {
        return try {
            api.restoreProject(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun deleteForever(id: String): UiState<Unit> {
        return try {
            api.deleteProjectForever(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun uploadCover(id: String, photo: ByteArray): UiState<MediaResponse> {
        return try {
            UiState.Success(api.uploadCover(id, photoPart("cover", photo)))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun uploadScreenshot(id: String, photo: ByteArray): UiState<MediaResponse> {
        return try {
            UiState.Success(api.uploadScreenshot(id, photoPart("images", photo)))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun uploadFile(id: String, name: String, content: RequestBody): UiState<MediaResponse> {
        return try {
            val part = MultipartBody.Part.createFormData("files", name, content)
            UiState.Success(api.uploadProjectFile(id, part))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun removeScreenshot(id: String, fileId: String): UiState<MediaResponse> {
        return try {
            UiState.Success(api.removeScreenshot(id, fileId))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun removeFile(id: String, fileId: String): UiState<MediaResponse> {
        return try {
            UiState.Success(api.removeProjectFile(id, fileId))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // The server expects exactly these field names: "cover", "images" and "files"
    private fun photoPart(fieldName: String, photo: ByteArray): MultipartBody.Part {
        val body = photo.toRequestBody("image/jpeg".toMediaType())
        return MultipartBody.Part.createFormData(fieldName, "photo.jpg", body)
    }
}
