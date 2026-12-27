// Sends reports to the admins.
package com.devcollab.app.repository

import com.devcollab.app.models.NewReport
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser

class ReportRepository(private val api: ApiService = ApiClient.service) {

    // Reporting the same thing twice is fine: the server keeps only one open report
    suspend fun send(report: NewReport): UiState<Unit> {
        return try {
            api.sendReport(report)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
