package com.coursework.lms.data.notifications

import com.coursework.lms.data.common.response.PageResponse
import com.coursework.lms.data.notifications.response.NotificationResponse
import com.coursework.lms.data.notifications.response.UnreadCountResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post

internal class NotificationsApi(
    private val httpClient: HttpClient,
) {

    suspend fun getNotifications(page: Int, size: Int): PageResponse<NotificationResponse> {
        return httpClient.get("/api/v1/notifications") {
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun getUnreadCount(): UnreadCountResponse {
        return httpClient.get("/api/v1/notifications/unread-count").body()
    }

    suspend fun markRead(notificationId: Long) {
        httpClient.post("/api/v1/notifications/$notificationId/read")
    }

    suspend fun markAllRead() {
        httpClient.post("/api/v1/notifications/read-all")
    }
}
