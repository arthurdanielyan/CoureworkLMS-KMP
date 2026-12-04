@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.domain.reservations.model

import com.coursework.lms.domain.common.model.BookRef
import com.coursework.lms.domain.common.model.NamedItem
import kotlinx.datetime.LocalDate
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

enum class ReservationStatus {
    Reserved, Borrowed, Returned, Cancelled, Expired;

    val isActive: Boolean
        get() = this == Reserved || this == Borrowed
}

data class Reservation(
    val id: Long,
    val book: BookRef,
    val user: NamedItem? = null,
    val status: ReservationStatus,
    val reservedAt: Instant,
    val pickupDeadline: Instant?,
    val borrowedAt: Instant?,
    val returnDeadline: LocalDate,
    val finishedAt: Instant?,
    val isOverdue: Boolean,
)

data class WaitlistEntry(
    val book: BookRef,
    val position: Int?,
    val offerExpiresAt: Instant?,
    val addedAt: Instant,
)
