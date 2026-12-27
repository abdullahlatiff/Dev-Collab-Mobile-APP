// Everything about chats: the list, starting one, reading and writing messages.
package com.devcollab.app.repository

import com.devcollab.app.database.LocalData
import com.devcollab.app.models.Conversation
import com.devcollab.app.models.ConversationResponse
import com.devcollab.app.models.MessagePage
import com.devcollab.app.models.NewDirectChat
import com.devcollab.app.models.NewGroup
import com.devcollab.app.models.NewMessage
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ChatRepository(private val api: ApiService = ApiClient.service) {

    suspend fun getConversations(): UiState<List<Conversation>> {
        return try {
            UiState.Success(loadConversations())
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // From the server, or the saved list when offline
    private suspend fun loadConversations(): List<Conversation> {
        try {
            val chats = api.getConversations().items
            LocalData.saveChats(chats)
            return chats
        } catch (e: IOException) {
            return readSavedList(e, "chats", "chats", Conversation::class.java)
        }
    }

    suspend fun getConversation(id: String): UiState<Conversation> {
        return try {
            val response = withSavedCopy("chat:$id", ConversationResponse::class.java) { api.getConversation(id) }
            UiState.Success(response.conversation)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // Opens the chat with this person. The server makes a new one only if there is none yet
    suspend fun openDirect(userId: String): UiState<Conversation> {
        return try {
            UiState.Success(api.openDirectChat(NewDirectChat(userId)).conversation)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun createGroup(title: String, memberIds: List<String>): UiState<Conversation> {
        return try {
            UiState.Success(api.createGroup(NewGroup(title, memberIds)).conversation)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun leave(id: String): UiState<Unit> {
        return try {
            api.leaveChat(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // after: only messages newer than this one. before: only older ones. Both null: the newest 50
    suspend fun getMessages(id: String, after: String?, before: String?): UiState<MessagePage> {
        return try {
            UiState.Success(loadMessages(id, after, before))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // From the server, or the newest saved messages when offline
    private suspend fun loadMessages(id: String, after: String?, before: String?): MessagePage {
        try {
            val page = api.getMessages(id, after, before)
            LocalData.saveMessages(id, page.items)
            return page
        } catch (e: IOException) {
            if (after != null || before != null) throw e
            return MessagePage(LocalData.readMessages(id))
        }
    }

    suspend fun sendText(id: String, text: String): UiState<Unit> {
        return try {
            api.sendMessage(id, NewMessage(text))
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // Every part has the field name "files", as the server expects
    suspend fun sendFiles(id: String, text: String, files: List<MultipartBody.Part>): UiState<Unit> {
        return try {
            api.sendMessageWithFiles(id, text.toRequestBody("text/plain".toMediaType()), files)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
