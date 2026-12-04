@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.domain.notifications.model

import com.coursework.lms.domain.common.model.BookRef
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

enum class NotificationType {
    WaitlistOffer, PickupReminder, ReservationExpired, ReturnReminder, Overdue, Other,
}

data class Notification(
    val id: Long,
    val type: NotificationType,
    val title: String,
    val message: String,
    val book: BookRef?,
    val isRead: Boolean,
    val createdAt: Instant,
)
