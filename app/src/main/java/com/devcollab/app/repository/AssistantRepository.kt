// Sends a question to Ask AI. The Gemini key stays on the server, never in the app.
package com.devcollab.app.repository

import com.devcollab.app.models.AssistantMessage
import com.devcollab.app.models.AssistantReply
import com.devcollab.app.models.AssistantRequest
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser

class AssistantRepository(private val api: ApiService = ApiClient.service) {

    suspend fun ask(messages: List<AssistantMessage>, page: String): UiState<AssistantReply> {
        return try {
            UiState.Success(api.askAssistant(AssistantRequest(messages, page)))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
