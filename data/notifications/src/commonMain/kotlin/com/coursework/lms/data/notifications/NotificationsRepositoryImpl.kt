package com.coursework.lms.data.notifications

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.common.response.toPagingResult
import com.coursework.lms.data.notifications.mapper.NotificationMapper
import com.coursework.lms.domain.notifications.model.Notification
import com.coursework.lms.domain.notifications.repository.NotificationsRepository

internal class NotificationsRepositoryImpl(
    private val notificationsApi: NotificationsApi,
    private val notificationMapper: NotificationMapper,
) : NotificationsRepository {

    override suspend fun getNotifications(page: Int, size: Int): Result<PagingResult<Notification>> {
        return runSuspendCatching {
            notificationsApi.getNotifications(page, size).toPagingResult(notificationMapper::map)
        }
    }

    override suspend fun getUnreadCount(): Result<Long> {
        return runSuspendCatching { notificationsApi.getUnreadCount().count }
    }

    override suspend fun markRead(notificationId: Long): Result<Unit> {
        return runSuspendCatching { notificationsApi.markRead(notificationId) }
    }

    override suspend fun markAllRead(): Result<Unit> {
        return runSuspendCatching { notificationsApi.markAllRead() }
    }
}
