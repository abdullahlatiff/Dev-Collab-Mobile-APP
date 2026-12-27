// Everything in a team's workspace: tasks, meetings and activity.
package com.devcollab.app.repository

import com.devcollab.app.models.ActivityItem
import com.devcollab.app.models.ActivityList
import com.devcollab.app.models.ColumnOrder
import com.devcollab.app.models.MeetingList
import com.devcollab.app.models.NewMeeting
import com.devcollab.app.models.Task
import com.devcollab.app.models.TaskForm
import com.devcollab.app.models.TaskList
import com.devcollab.app.models.UiState
import com.devcollab.app.models.WorkspaceResponse
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser
import com.google.gson.GsonBuilder
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class WorkspaceRepository(private val api: ApiService = ApiClient.service) {

    // Gson normally leaves out fields that are null. A task needs them:
    // "assignee": null means that nobody has the task
    private val gsonWithNulls = GsonBuilder().serializeNulls().create()

    suspend fun getWorkspace(projectId: String): UiState<WorkspaceResponse> {
        return try {
            UiState.Success(
                withSavedCopy("workspace:$projectId", WorkspaceResponse::class.java) { api.getWorkspace(projectId) }
            )
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun getTasks(projectId: String): UiState<List<Task>> {
        return try {
            val list = withSavedCopy("tasks:$projectId", TaskList::class.java) { api.getTasks(projectId) }
            UiState.Success(list.items)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun createTask(projectId: String, form: TaskForm): UiState<Task> {
        return try {
            UiState.Success(api.createTask(projectId, taskBody(form)).task)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun updateTask(projectId: String, taskId: String, form: TaskForm): UiState<Task> {
        return try {
            UiState.Success(api.updateTask(projectId, taskId, taskBody(form)).task)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // Also moves tasks: every id in the list ends up in this column
    suspend fun saveColumn(projectId: String, status: String, ids: List<String>): UiState<Unit> {
        return try {
            api.reorderTasks(projectId, ColumnOrder(status, ids))
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun deleteTask(projectId: String, taskId: String): UiState<Unit> {
        return try {
            api.deleteTask(projectId, taskId)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun getMeetings(projectId: String): UiState<MeetingList> {
        return try {
            UiState.Success(
                withSavedCopy("meetings:$projectId", MeetingList::class.java) { api.getMeetings(projectId) }
            )
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun createMeeting(projectId: String, meeting: NewMeeting): UiState<Unit> {
        return try {
            api.createMeeting(projectId, meeting)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun cancelMeeting(projectId: String, meetingId: String): UiState<Unit> {
        return try {
            api.cancelMeeting(projectId, meetingId)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun getActivity(projectId: String): UiState<List<ActivityItem>> {
        return try {
            val list = withSavedCopy("activity:$projectId", ActivityList::class.java) { api.getActivity(projectId) }
            UiState.Success(list.items)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    private fun taskBody(form: TaskForm): RequestBody {
        return gsonWithNulls.toJson(form).toRequestBody("application/json".toMediaType())
    }
}
