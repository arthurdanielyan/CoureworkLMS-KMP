@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.domain.reservations.model

import kotlinx.datetime.LocalDate
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

sealed interface BookCirculation {

    data object None : BookCirculation

    data class Reserved(val reservationId: Long, val pickupDeadline: Instant?) : BookCirculation

    data class Borrowed(val returnDeadline: LocalDate, val isOverdue: Boolean) : BookCirculation

    data class Waiting(val position: Int) : BookCirculation

    data class Offered(val expiresAt: Instant) : BookCirculation
}

fun circulationFor(
    bookId: Long,
    reservations: List<Reservation>,
    waitlist: List<WaitlistEntry>,
): BookCirculation {
    val reservation = reservations.firstOrNull { it.book.id == bookId && it.status.isActive }
    if (reservation != null) {
        return when (reservation.status) {
            ReservationStatus.Borrowed -> BookCirculation.Borrowed(
                returnDeadline = reservation.returnDeadline,
                isOverdue = reservation.isOverdue,
            )
            else -> BookCirculation.Reserved(
                reservationId = reservation.id,
                pickupDeadline = reservation.pickupDeadline,
            )
        }
    }
    val entry = waitlist.firstOrNull { it.book.id == bookId } ?: return BookCirculation.None
    entry.offerExpiresAt?.let { return BookCirculation.Offered(expiresAt = it) }
    return entry.position?.let { BookCirculation.Waiting(position = it) } ?: BookCirculation.None
}
