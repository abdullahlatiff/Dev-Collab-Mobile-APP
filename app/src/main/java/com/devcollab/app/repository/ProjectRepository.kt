// Everything about projects: browsing them and opening one.
// Same pattern as AuthRepository: each function returns UiState.Success or UiState.Error.
package com.devcollab.app.repository

import com.devcollab.app.database.LocalData
import com.devcollab.app.models.BrowseMeta
import com.devcollab.app.models.Paged
import com.devcollab.app.models.Project
import com.devcollab.app.models.ProjectFilter
import com.devcollab.app.models.ProjectResponse
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser
import java.io.IOException

class ProjectRepository(private val api: ApiService = ApiClient.service) {

    suspend fun getProjects(filter: ProjectFilter, page: Int): UiState<Paged<Project>> {
        return try {
            UiState.Success(loadProjects(filter, page))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // Only the list without filters is saved. Searching needs the server
    private suspend fun loadProjects(filter: ProjectFilter, page: Int): Paged<Project> {
        val hasNoFilter = filter == ProjectFilter()
        try {
            val result = api.getProjects(filter.toQuery(page))
            if (hasNoFilter) LocalData.saveProjects("explore", result.items, isFirstPage = page == 1)
            return result
        } catch (e: IOException) {
            if (!hasNoFilter || page > 1) throw e
            val saved = readSavedList(e, "projects", "explore", Project::class.java)
            return Paged(saved, total = saved.size)
        }
    }

    suspend fun getTrending(): UiState<List<Project>> {
        return try {
            UiState.Success(api.getTrending())
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun getBrowseMeta(): UiState<BrowseMeta> {
        return try {
            UiState.Success(withSavedCopy("meta", BrowseMeta::class.java) { api.getBrowseMeta() })
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // The server counts a view each time, so call this only when a project is opened
    suspend fun getProject(id: String): UiState<ProjectResponse> {
        return try {
            UiState.Success(withSavedCopy("project:$id", ProjectResponse::class.java) { api.getProject(id) })
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
