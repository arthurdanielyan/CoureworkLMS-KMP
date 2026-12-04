@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureReservations

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.formatDate
import com.coursework.lms.core.presentation.viewState.formatDateTime
import com.coursework.lms.domain.common.model.BookRef
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import com.coursework.lms.featureReservations.impl.mapper.ReservationViewStateMapper
import com.coursework.lms.featureReservations.impl.mapper.WaitlistItemViewStateMapper
import kotlinx.datetime.LocalDate
import lms.featurereservations.generated.resources.offer_until
import lms.featurereservations.generated.resources.overdue_was_due
import lms.featurereservations.generated.resources.pick_up_by
import lms.featurereservations.generated.resources.place_in_line
import lms.featurereservations.generated.resources.return_by
import lms.featurereservations.generated.resources.status_returned
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import lms.featurereservations.generated.resources.Res.string as Strings

class ReservationViewStateMapperTest {

    private val book = BookRef(id = 200, title = "Book", coverImageUrl = null)
    private val pickup = Instant.parse("2026-12-06T14:50:21Z")
    private val returnBy = LocalDate(2026, 12, 10)
    private val reservationMapper = ReservationViewStateMapper()
    private val waitlistMapper = WaitlistItemViewStateMapper()

    private fun Reservation.toViewState() = reservationMapper.map(this)
    private fun WaitlistEntry.toViewState() = waitlistMapper.map(this)

    private fun reservation(status: ReservationStatus, overdue: Boolean = false) = Reservation(
        id = 14,
        book = book,
        status = status,
        reservedAt = pickup,
        pickupDeadline = if (status == ReservationStatus.Reserved) pickup else null,
        borrowedAt = null,
        returnDeadline = returnBy,
        finishedAt = if (status.isActive) null else pickup,
        isOverdue = overdue,
    )

    @Test
    fun reservedCanBeCancelledAndShowsPickupDeadline() {
        val state = reservation(ReservationStatus.Reserved).toViewState()
        assertTrue(state.canCancel)
        assertEquals(StringValue.StringResource(Strings.pick_up_by, listOf(formatDateTime(pickup))), state.detail)
    }

    @Test
    fun borrowedShowsReturnDate() {
        val state = reservation(ReservationStatus.Borrowed).toViewState()
        assertFalse(state.canCancel)
        assertFalse(state.isWarning)
        assertEquals(StringValue.StringResource(Strings.return_by, listOf(formatDate(returnBy))), state.detail)
    }

    @Test
    fun overdueIsAWarning() {
        val state = reservation(ReservationStatus.Borrowed, overdue = true).toViewState()
        assertTrue(state.isWarning)
        assertEquals(StringValue.StringResource(Strings.overdue_was_due, listOf(formatDate(returnBy))), state.detail)
    }

    @Test
    fun finishedShowsWhenItEnded() {
        val state = reservation(ReservationStatus.Returned).toViewState()
        assertEquals(StringValue.StringResource(Strings.status_returned), state.status)
        assertEquals(StringValue.RawString(formatDateTime(pickup)), state.detail)
    }

    @Test
    fun waitingShowsPlaceInLine() {
        val state = WaitlistEntry(book = book, position = 3, offerExpiresAt = null, addedAt = pickup).toViewState()
        assertFalse(state.isOffer)
        assertEquals(StringValue.StringResource(Strings.place_in_line, listOf(3)), state.detail)
    }

    @Test
    fun offerShowsDeadline() {
        val state = WaitlistEntry(book = book, position = null, offerExpiresAt = pickup, addedAt = pickup).toViewState()
        assertTrue(state.isOffer)
        assertEquals(StringValue.StringResource(Strings.offer_until, listOf(formatDateTime(pickup))), state.detail)
    }

    @Test
    fun entryWithNeitherHasNoDetail() {
        assertNull(WaitlistEntry(book = book, position = null, offerExpiresAt = null, addedAt = pickup).toViewState().detail)
    }
}
