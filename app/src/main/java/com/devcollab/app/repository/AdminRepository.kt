// Everything on the Admin screens. The server checks again that the person is an admin.
package com.devcollab.app.repository

import com.devcollab.app.models.AdminNote
import com.devcollab.app.models.AdminOrder
import com.devcollab.app.models.AdminStats
import com.devcollab.app.models.AdminUser
import com.devcollab.app.models.AuditEntry
import com.devcollab.app.models.Paged
import com.devcollab.app.models.Project
import com.devcollab.app.models.RefundRequest
import com.devcollab.app.models.Report
import com.devcollab.app.models.ReportAnswer
import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserChange
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser

class AdminRepository(private val api: ApiService = ApiClient.service) {

    suspend fun getStats(): UiState<AdminStats> {
        return try {
            UiState.Success(api.getAdminStats())
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun getUsers(search: String, page: Int): UiState<Paged<AdminUser>> {
        return try {
            UiState.Success(api.getAdminUsers(search, page))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun getProjects(search: String, onlyRemoved: Boolean, page: Int): UiState<Paged<Project>> {
        return try {
            UiState.Success(api.getAdminProjects(search, if (onlyRemoved) "true" else null, page))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun getOrders(page: Int): UiState<Paged<AdminOrder>> {
        return try {
            UiState.Success(api.getAdminOrders(page))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // status is "open", "resolved" or "dismissed"
    suspend fun getReports(status: String, page: Int): UiState<Paged<Report>> {
        return try {
            UiState.Success(api.getReports(status, page))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun getAuditLog(page: Int): UiState<Paged<AuditEntry>> {
        return try {
            UiState.Success(api.getAuditLog(page))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun changeUser(id: String, change: UserChange): UiState<Unit> {
        return try {
            UiState.Success(api.changeUser(id, change))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun removeProject(id: String, note: String): UiState<Unit> {
        return try {
            UiState.Success(api.removeProjectAsAdmin(id, AdminNote(note)))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun restoreProject(id: String): UiState<Unit> {
        return try {
            UiState.Success(api.restoreProjectAsAdmin(id))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun refund(orderId: String, reason: String): UiState<Unit> {
        return try {
            UiState.Success(api.refundAsAdmin(orderId, RefundRequest(reason)))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun answerReport(id: String, answer: ReportAnswer): UiState<Unit> {
        return try {
            UiState.Success(api.answerReport(id, answer))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
