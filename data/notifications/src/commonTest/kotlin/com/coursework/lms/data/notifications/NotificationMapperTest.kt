@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.data.notifications

import com.coursework.lms.data.common.mapper.BookRefMapper
import com.coursework.lms.data.common.response.BookRefResponse
import com.coursework.lms.data.notifications.mapper.NotificationMapper
import com.coursework.lms.data.notifications.response.NotificationResponse
import com.coursework.lms.domain.notifications.model.NotificationType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class NotificationMapperTest {

    private val mapper = NotificationMapper(BookRefMapper(resolveUrl = { it }))

    private fun response(type: String, book: BookRefResponse? = null) = NotificationResponse(
        id = 1,
        type = type,
        title = "A copy is waiting for you",
        message = "Reserve it before then.",
        book = book,
        read = false,
        createdAt = "2026-12-04T15:00:49.626336Z",
    )

    @Test
    fun everyKnownTypeIsMapped() {
        val types = listOf("waitlist_offer", "pickup_reminder", "reservation_expired", "return_reminder", "overdue")
            .map { mapper.map(response(it)).type }
        assertEquals(
            listOf(
                NotificationType.WaitlistOffer,
                NotificationType.PickupReminder,
                NotificationType.ReservationExpired,
                NotificationType.ReturnReminder,
                NotificationType.Overdue,
            ),
            types,
        )
    }

    @Test
    fun unknownTypeDoesNotCrash() {
        assertEquals(NotificationType.Other, mapper.map(response("something_new")).type)
    }

    @Test
    fun notificationWithoutBook() {
        assertNull(mapper.map(response("overdue", book = null)).book)
    }

    @Test
    fun timestampIsParsed() {
        assertEquals(Instant.parse("2026-12-04T15:00:49.626336Z"), mapper.map(response("overdue")).createdAt)
    }
}
