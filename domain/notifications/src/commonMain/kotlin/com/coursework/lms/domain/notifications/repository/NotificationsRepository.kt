package com.coursework.lms.domain.notifications.repository

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.notifications.model.Notification

interface NotificationsRepository {

    suspend fun getNotifications(page: Int, size: Int): Result<PagingResult<Notification>>

    suspend fun getUnreadCount(): Result<Long>

    suspend fun markRead(notificationId: Long): Result<Unit>

    suspend fun markAllRead(): Result<Unit>
}
