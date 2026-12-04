@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureNotifications

import com.coursework.lms.core.presentation.viewState.formatDateTime
import com.coursework.lms.domain.common.model.BookRef
import com.coursework.lms.domain.notifications.model.Notification
import com.coursework.lms.domain.notifications.model.NotificationType
import com.coursework.lms.featureNotifications.impl.mapper.NotificationViewStateMapper
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class NotificationViewStateMapperTest {

    private val createdAt = Instant.parse("2026-12-04T15:00:49Z")
    private val mapper = NotificationViewStateMapper()

    private fun Notification.toViewState() = mapper.map(this)

    private fun notification(isRead: Boolean, book: BookRef? = null) = Notification(
        id = 1,
        type = NotificationType.WaitlistOffer,
        title = "A copy is waiting",
        message = "Reserve it before then.",
        book = book,
        isRead = isRead,
        createdAt = createdAt,
    )

    @Test
    fun unreadIsHighlighted() {
        assertTrue(notification(isRead = false).toViewState().isUnread)
        assertFalse(notification(isRead = true).toViewState().isUnread)
    }

    @Test
    fun timeIsFormatted() {
        assertEquals(formatDateTime(createdAt), notification(isRead = true).toViewState().time)
    }

    @Test
    fun bookIsKeptForNavigation() {
        val state = notification(isRead = true, book = BookRef(id = 200, title = "Book", coverImageUrl = null)).toViewState()
        assertEquals(200L, state.bookId)
        assertEquals("Book", state.bookTitle)
    }

    @Test
    fun noBookMeansNoNavigation() {
        assertNull(notification(isRead = true).toViewState().bookId)
    }
}
