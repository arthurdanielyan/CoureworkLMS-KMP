@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureCirculation

import com.coursework.lms.domain.common.model.BookRef
import com.coursework.lms.domain.common.model.NamedItem
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.featureCirculation.api.CirculationItemAction
import com.coursework.lms.featureCirculation.impl.mapper.CirculationItemViewStateMapper
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class CirculationItemViewStateMapperTest {

    private val mapper = CirculationItemViewStateMapper()
    private val at = Instant.parse("2026-12-06T14:50:21Z")

    private fun reservation(status: ReservationStatus, overdue: Boolean = false) = Reservation(
        id = 14,
        book = BookRef(id = 200, title = "Book", coverImageUrl = null),
        user = NamedItem(id = 11, displayName = "Second Student"),
        status = status,
        reservedAt = at,
        pickupDeadline = at,
        borrowedAt = null,
        returnDeadline = LocalDate(2026, 12, 10),
        finishedAt = null,
        isOverdue = overdue,
    )

    @Test
    fun reservedCanBeHandedOver() {
        assertEquals(CirculationItemAction.HandOver, mapper.map(reservation(ReservationStatus.Reserved)).action)
    }

    @Test
    fun borrowedCanBeReturned() {
        assertEquals(CirculationItemAction.Return, mapper.map(reservation(ReservationStatus.Borrowed)).action)
    }

    @Test
    fun finishedHasNoAction() {
        assertNull(mapper.map(reservation(ReservationStatus.Returned)).action)
        assertNull(mapper.map(reservation(ReservationStatus.Expired)).action)
    }

    @Test
    fun borrowerIsShown() {
        assertEquals("Second Student", mapper.map(reservation(ReservationStatus.Reserved)).borrower)
    }

    @Test
    fun overdueIsAWarning() {
        assertTrue(mapper.map(reservation(ReservationStatus.Borrowed, overdue = true)).isWarning)
    }
}
