@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureNotifications.impl.mapper

import com.coursework.lms.core.presentation.viewState.formatDateTime
import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.notifications.model.Notification
import com.coursework.lms.featureNotifications.api.NotificationItemViewState
import kotlin.time.ExperimentalTime

internal class NotificationViewStateMapper : Mapper<Notification, NotificationItemViewState> {

    override fun map(from: Notification): NotificationItemViewState {
        return NotificationItemViewState(
            id = from.id,
            title = from.title,
            message = from.message,
            time = formatDateTime(from.createdAt),
            isUnread = !from.isRead,
            bookId = from.book?.id,
            bookTitle = from.book?.title,
        )
    }
}
