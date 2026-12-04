@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.domain.reservations

import com.coursework.lms.domain.common.model.BookRef
import com.coursework.lms.domain.reservations.model.BookCirculation
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import com.coursework.lms.domain.reservations.model.circulationFor
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class BookCirculationTest {

    private val now = Instant.parse("2026-11-16T10:00:00Z")
    private val pickupBy = Instant.parse("2026-11-18T10:00:00Z")
    private val returnBy = LocalDate(2026, 11, 29)

    private fun reservation(bookId: Long, status: ReservationStatus, overdue: Boolean = false) = Reservation(
        id = bookId * 10,
        book = BookRef(id = bookId, title = "Book $bookId", coverImageUrl = null),
        status = status,
        reservedAt = now,
        pickupDeadline = if (status == ReservationStatus.Reserved) pickupBy else null,
        borrowedAt = null,
        returnDeadline = returnBy,
        finishedAt = null,
        isOverdue = overdue,
    )

    private fun entry(bookId: Long, position: Int?, offerExpiresAt: Instant? = null) = WaitlistEntry(
        book = BookRef(id = bookId, title = "Book $bookId", coverImageUrl = null),
        position = position,
        offerExpiresAt = offerExpiresAt,
        addedAt = now,
    )

    @Test
    fun nothingForThisBook() {
        val state = circulationFor(1, listOf(reservation(2, ReservationStatus.Reserved)), listOf(entry(3, 1)))
        assertEquals(BookCirculation.None, state)
    }

    @Test
    fun reservedCopyAwaitingPickup() {
        val state = circulationFor(1, listOf(reservation(1, ReservationStatus.Reserved)), emptyList())
        assertEquals(BookCirculation.Reserved(reservationId = 10, pickupDeadline = pickupBy), state)
    }

    @Test
    fun borrowedCopyCarriesOverdue() {
        val state = circulationFor(1, listOf(reservation(1, ReservationStatus.Borrowed, overdue = true)), emptyList())
        assertEquals(BookCirculation.Borrowed(returnDeadline = returnBy, isOverdue = true), state)
    }

    @Test
    fun finishedReservationsAreIgnored() {
        val state = circulationFor(1, listOf(reservation(1, ReservationStatus.Returned)), emptyList())
        assertEquals(BookCirculation.None, state)
    }

    @Test
    fun placeInLine() {
        assertEquals(BookCirculation.Waiting(position = 2), circulationFor(1, emptyList(), listOf(entry(1, 2))))
    }

    @Test
    fun heldOfferWinsOverPosition() {
        val expires = Instant.parse("2026-11-17T10:00:00Z")
        val state = circulationFor(1, emptyList(), listOf(entry(1, position = null, offerExpiresAt = expires)))
        assertEquals(BookCirculation.Offered(expiresAt = expires), state)
    }
}
