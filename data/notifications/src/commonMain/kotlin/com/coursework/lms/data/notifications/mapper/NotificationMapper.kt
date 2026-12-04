@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.data.notifications.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.data.common.mapper.BookRefMapper
import com.coursework.lms.data.notifications.response.NotificationResponse
import com.coursework.lms.domain.notifications.model.Notification
import com.coursework.lms.domain.notifications.model.NotificationType
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

internal class NotificationMapper(
    private val bookRefMapper: BookRefMapper,
) : Mapper<NotificationResponse, Notification> {

    override fun map(from: NotificationResponse): Notification {
        return Notification(
            id = from.id,
            type = when (from.type) {
                "waitlist_offer" -> NotificationType.WaitlistOffer
                "pickup_reminder" -> NotificationType.PickupReminder
                "reservation_expired" -> NotificationType.ReservationExpired
                "return_reminder" -> NotificationType.ReturnReminder
                "overdue" -> NotificationType.Overdue
                else -> NotificationType.Other
            },
            title = from.title,
            message = from.message,
            book = from.book?.let(bookRefMapper::map),
            isRead = from.read,
            createdAt = Instant.parse(from.createdAt),
        )
    }
}
