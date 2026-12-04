@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.data.reservations

import com.coursework.lms.data.common.response.BookRefResponse
import com.coursework.lms.data.common.mapper.BookRefMapper
import com.coursework.lms.data.common.mapper.NamedItemMapper
import com.coursework.lms.data.common.response.NamedItemResponse
import com.coursework.lms.data.reservations.mapper.ReservationMapper
import com.coursework.lms.data.reservations.mapper.ReservationStatusQueryMapper
import com.coursework.lms.data.reservations.mapper.WaitlistEntryMapper
import com.coursework.lms.data.reservations.response.ReservationResponse
import com.coursework.lms.data.reservations.response.WaitlistEntryResponse
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.network.absoluteUrl
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class ReservationMapperTest {

    private val resolve: (String) -> String = { absoluteUrl(it, "http://h:8080") }

    private fun ReservationResponse.toReservation(resolveUrl: (String) -> String) =
        ReservationMapper(BookRefMapper(resolveUrl), ReservationStatusQueryMapper(), NamedItemMapper()).map(this)

    private fun WaitlistEntryResponse.toWaitlistEntry(resolveUrl: (String) -> String) =
        WaitlistEntryMapper(BookRefMapper(resolveUrl)).map(this)
    private val book = BookRefResponse(id = 200, title = "Book", coverImageUrl = "/api/v1/files/5")

    private fun reservation(status: String, pickup: String? = "2026-12-06T14:50:21.813490Z") = ReservationResponse(
        id = 14,
        book = book,
        status = status,
        reservedAt = "2026-12-04T14:50:21.813490Z",
        pickupDeadline = pickup,
        borrowedAt = null,
        finishedAt = null,
        returnDeadline = "2026-12-10",
        overdue = false,
    )

    @Test
    fun reservedWithMicrosecondTimestamps() {
        val mapped = reservation("reserved").toReservation(resolve)
        assertEquals(ReservationStatus.Reserved, mapped.status)
        assertEquals(Instant.parse("2026-12-06T14:50:21.813490Z"), mapped.pickupDeadline)
        assertEquals(LocalDate(2026, 12, 10), mapped.returnDeadline)
    }

    @Test
    fun everyStatusIsKnown() {
        val statuses = listOf("reserved", "borrowed", "returned", "cancelled", "expired")
            .map { reservation(it).toReservation(resolve).status }
        assertEquals(ReservationStatus.entries.toList(), statuses)
    }

    @Test
    fun borrowedHasNoPickupDeadline() {
        assertNull(reservation("borrowed", pickup = null).toReservation(resolve).pickupDeadline)
    }

    @Test
    fun borrowerIsMapped() {
        val mapped = reservation("reserved").copy(user = NamedItemResponse(11, "Second Student")).toReservation(resolve)
        assertEquals("Second Student", mapped.user?.displayName)
    }

    @Test
    fun ownReservationHasNoBorrower() {
        assertNull(reservation("reserved").toReservation(resolve).user)
    }

    @Test
    fun bookCoverIsAbsolute() {
        assertEquals("http://h:8080/api/v1/files/5", reservation("reserved").toReservation(resolve).book.coverImageUrl)
    }

    @Test
    fun waitlistOffer() {
        val entry = WaitlistEntryResponse(
            book = book,
            addedAt = "2026-12-04T14:50:29.149967Z",
            position = null,
            offerExpiresAt = "2026-12-05T14:50:29Z",
        ).toWaitlistEntry(resolve)
        assertNull(entry.position)
        assertEquals(Instant.parse("2026-12-05T14:50:29Z"), entry.offerExpiresAt)
    }
}
