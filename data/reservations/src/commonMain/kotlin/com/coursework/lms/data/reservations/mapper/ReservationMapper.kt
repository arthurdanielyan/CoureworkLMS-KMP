@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.data.reservations.mapper

import com.coursework.lms.data.common.response.toBookRef
import com.coursework.lms.data.reservations.response.ReservationResponse
import com.coursework.lms.data.reservations.response.WaitlistEntryResponse
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import com.coursework.lms.network.absoluteUrl
import kotlinx.datetime.LocalDate
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

internal fun ReservationResponse.toReservation(
    resolveUrl: (String) -> String = { absoluteUrl(it) },
): Reservation {
    return Reservation(
        id = id,
        book = book.toBookRef(resolveUrl),
        status = status.toReservationStatus(),
        reservedAt = Instant.parse(reservedAt),
        pickupDeadline = pickupDeadline?.let(Instant::parse),
        borrowedAt = borrowedAt?.let(Instant::parse),
        returnDeadline = LocalDate.parse(returnDeadline),
        finishedAt = finishedAt?.let(Instant::parse),
        isOverdue = overdue,
    )
}

internal fun WaitlistEntryResponse.toWaitlistEntry(
    resolveUrl: (String) -> String = { absoluteUrl(it) },
): WaitlistEntry {
    return WaitlistEntry(
        book = book.toBookRef(resolveUrl),
        position = position,
        offerExpiresAt = offerExpiresAt?.let(Instant::parse),
        addedAt = Instant.parse(addedAt),
    )
}

internal fun ReservationStatus.toQueryValue(): String = name.lowercase()

private fun String.toReservationStatus(): ReservationStatus {
    return ReservationStatus.entries.first { it.toQueryValue() == this }
}
