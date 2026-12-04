@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureBookDetails

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.formatDate
import com.coursework.lms.core.presentation.viewState.formatDateTime
import com.coursework.lms.domain.reservations.model.BookCirculation
import com.coursework.lms.featureBookDetails.impl.details.api.CirculationAction
import com.coursework.lms.featureBookDetails.impl.details.impl.mapper.CirculationViewStateMapper
import kotlinx.datetime.LocalDate
import lms.featurebookdetails.generated.resources.borrowed_return_by
import lms.featurebookdetails.generated.resources.offer_until
import lms.featurebookdetails.generated.resources.overdue_was_due
import lms.featurebookdetails.generated.resources.place_in_line
import lms.featurebookdetails.generated.resources.reserved_pick_up_by
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import lms.featurebookdetails.generated.resources.Res.string as Strings

class CirculationViewStateTest {

    private val at = Instant.parse("2026-12-06T14:50:21Z")
    private val date = LocalDate(2026, 12, 10)
    private val mapper = CirculationViewStateMapper()

    private fun circulationViewState(circulation: BookCirculation, isAvailable: Boolean) =
        mapper.map(circulation, CirculationViewStateMapper.Params(isAvailable = isAvailable))

    @Test
    fun availableBookCanBeReserved() {
        val state = circulationViewState(BookCirculation.None, isAvailable = true)
        assertEquals(CirculationAction.Reserve, state.primaryAction)
        assertNull(state.secondaryAction)
        assertNull(state.text)
    }

    @Test
    fun unavailableBookOffersTheWaitlist() {
        val state = circulationViewState(BookCirculation.None, isAvailable = false)
        assertEquals(CirculationAction.JoinWaitlist, state.primaryAction)
    }

    @Test
    fun reservedCanBeCancelled() {
        val state = circulationViewState(BookCirculation.Reserved(reservationId = 7, pickupDeadline = at), isAvailable = true)
        assertNull(state.primaryAction)
        assertEquals(CirculationAction.CancelReservation(7), state.secondaryAction)
        assertEquals(StringValue.StringResource(Strings.reserved_pick_up_by, listOf(formatDateTime(at))), state.text)
    }

    @Test
    fun borrowedHasNoActions() {
        val state = circulationViewState(BookCirculation.Borrowed(date, isOverdue = false), isAvailable = true)
        assertNull(state.primaryAction)
        assertNull(state.secondaryAction)
        assertEquals(StringValue.StringResource(Strings.borrowed_return_by, listOf(formatDate(date))), state.text)
    }

    @Test
    fun overdueIsAWarning() {
        val state = circulationViewState(BookCirculation.Borrowed(date, isOverdue = true), isAvailable = false)
        assertTrue(state.isWarning)
        assertEquals(StringValue.StringResource(Strings.overdue_was_due, listOf(formatDate(date))), state.text)
    }

    @Test
    fun waitingCanLeave() {
        val state = circulationViewState(BookCirculation.Waiting(position = 2), isAvailable = false)
        assertNull(state.primaryAction)
        assertEquals(CirculationAction.LeaveWaitlist, state.secondaryAction)
        assertEquals(StringValue.StringResource(Strings.place_in_line, listOf(2)), state.text)
    }

    @Test
    fun offerCanBeReservedEvenWithoutFreeCopies() {
        val state = circulationViewState(BookCirculation.Offered(expiresAt = at), isAvailable = false)
        assertEquals(CirculationAction.Reserve, state.primaryAction)
        assertEquals(CirculationAction.LeaveWaitlist, state.secondaryAction)
        assertEquals(StringValue.StringResource(Strings.offer_until, listOf(formatDateTime(at))), state.text)
    }
}
