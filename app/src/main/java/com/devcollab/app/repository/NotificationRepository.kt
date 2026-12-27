// Everything about notifications, and the numbers for the badges.
package com.devcollab.app.repository

import com.devcollab.app.database.LocalData
import com.devcollab.app.models.AppNotification
import com.devcollab.app.models.Badges
import com.devcollab.app.models.Paged
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser
import java.io.IOException

class NotificationRepository(private val api: ApiService = ApiClient.service) {

    suspend fun getNotifications(onlyUnread: Boolean, page: Int): UiState<Paged<AppNotification>> {
        return try {
            UiState.Success(loadNotifications(onlyUnread, page))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // From the server, or the saved list when offline
    private suspend fun loadNotifications(onlyUnread: Boolean, page: Int): Paged<AppNotification> {
        // null means "don't send this filter"
        val unread = if (onlyUnread) "true" else null
        val listName = if (onlyUnread) "notifications:unread" else "notifications:all"
        try {
            val result = api.getNotifications(unread, page)
            LocalData.saveNotifications(listName, result.items, isFirstPage = page == 1)
            return result
        } catch (e: IOException) {
            if (page > 1) throw e
            val saved = readSavedList(e, "notifications", listName, AppNotification::class.java)
            return Paged(saved, total = saved.size)
        }
    }

    suspend fun getBadges(): UiState<Badges> {
        return try {
            UiState.Success(api.getBadges())
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun markRead(id: String): UiState<Unit> {
        return try {
            api.markNotificationRead(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun markAllRead(): UiState<Unit> {
        return try {
            api.markAllNotificationsRead()
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun delete(id: String): UiState<Unit> {
        return try {
            api.deleteNotification(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
