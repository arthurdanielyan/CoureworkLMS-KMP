@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.data.reservations.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.data.common.mapper.BookRefMapper
import com.coursework.lms.data.common.mapper.NamedItemMapper
import com.coursework.lms.data.reservations.response.ReservationResponse
import com.coursework.lms.data.reservations.response.WaitlistEntryResponse
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import kotlinx.datetime.LocalDate
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

internal class ReservationStatusQueryMapper : Mapper<ReservationStatus, String> {

    override fun map(from: ReservationStatus): String = from.name.lowercase()
}

internal class ReservationMapper(
    private val bookRefMapper: BookRefMapper,
    private val statusQueryMapper: ReservationStatusQueryMapper,
    private val namedItemMapper: NamedItemMapper,
) : Mapper<ReservationResponse, Reservation> {

    override fun map(from: ReservationResponse): Reservation {
        return Reservation(
            id = from.id,
            book = bookRefMapper.map(from.book),
            user = from.user?.let(namedItemMapper::map),
            status = ReservationStatus.entries.first { statusQueryMapper.map(it) == from.status },
            reservedAt = Instant.parse(from.reservedAt),
            pickupDeadline = from.pickupDeadline?.let(Instant::parse),
            borrowedAt = from.borrowedAt?.let(Instant::parse),
            returnDeadline = LocalDate.parse(from.returnDeadline),
            finishedAt = from.finishedAt?.let(Instant::parse),
            isOverdue = from.overdue,
        )
    }
}

internal class WaitlistEntryMapper(
    private val bookRefMapper: BookRefMapper,
) : Mapper<WaitlistEntryResponse, WaitlistEntry> {

    override fun map(from: WaitlistEntryResponse): WaitlistEntry {
        return WaitlistEntry(
            book = bookRefMapper.map(from.book),
            position = from.position,
            offerExpiresAt = from.offerExpiresAt?.let(Instant::parse),
            addedAt = Instant.parse(from.addedAt),
        )
    }
}
