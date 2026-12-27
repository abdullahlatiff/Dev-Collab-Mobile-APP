// Everything about joining and leaving teams.
package com.devcollab.app.repository

import com.devcollab.app.models.JoinRequest
import com.devcollab.app.models.JoinRequestAnswer
import com.devcollab.app.models.JoinRequestList
import com.devcollab.app.models.NewJoinRequest
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser

class JoinRequestRepository(private val api: ApiService = ApiClient.service) {

    // box is "incoming" (sent to me) or "outgoing" (sent by me)
    suspend fun getRequests(box: String): UiState<List<JoinRequest>> {
        return try {
            val list = withSavedCopy("requests:$box", JoinRequestList::class.java) { api.getJoinRequests(box) }
            UiState.Success(list.items)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun send(projectId: String, role: String, message: String): UiState<JoinRequest> {
        return try {
            UiState.Success(api.sendJoinRequest(NewJoinRequest(projectId, role, message)).request)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // action is "accept", "reject" or "cancel"
    suspend fun answer(requestId: String, action: String): UiState<JoinRequest> {
        return try {
            UiState.Success(api.answerJoinRequest(requestId, JoinRequestAnswer(action)).request)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun leaveTeam(projectId: String, myId: String): UiState<Unit> {
        return try {
            api.removeMember(projectId, myId)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
