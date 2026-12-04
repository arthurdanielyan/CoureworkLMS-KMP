package com.coursework.lms.domain.notifications.usecase

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.notifications.model.Notification
import com.coursework.lms.domain.notifications.repository.NotificationsRepository

class GetNotificationsUseCase(
    private val repository: NotificationsRepository,
) {

    suspend operator fun invoke(page: Int, size: Int): Result<PagingResult<Notification>> {
        return repository.getNotifications(page = page, size = size)
    }
}

class GetUnreadNotificationCountUseCase(
    private val repository: NotificationsRepository,
) {

    suspend operator fun invoke(): Result<Long> {
        return repository.getUnreadCount()
    }
}

class MarkNotificationReadUseCase(
    private val repository: NotificationsRepository,
) {

    suspend operator fun invoke(notificationId: Long): Result<Unit> {
        return repository.markRead(notificationId)
    }
}

class MarkAllNotificationsReadUseCase(
    private val repository: NotificationsRepository,
) {

    suspend operator fun invoke(): Result<Unit> {
        return repository.markAllRead()
    }
}
