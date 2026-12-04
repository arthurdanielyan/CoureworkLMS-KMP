package com.coursework.lms.domain.reservations.repository

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import kotlinx.datetime.LocalDate

interface ReservationsRepository {

    suspend fun getMyReservations(
        statuses: List<ReservationStatus>,
        page: Int,
        size: Int,
    ): Result<PagingResult<Reservation>>

    suspend fun reserveBook(bookId: Long, returnDeadline: LocalDate): Result<Reservation>

    suspend fun cancelReservation(reservationId: Long): Result<Reservation>

    suspend fun getMyWaitlist(page: Int, size: Int): Result<PagingResult<WaitlistEntry>>

    suspend fun joinWaitlist(bookId: Long): Result<WaitlistEntry>

    suspend fun leaveWaitlist(bookId: Long): Result<Unit>

    suspend fun getAllReservations(
        statuses: List<ReservationStatus>,
        overdueOnly: Boolean,
        page: Int,
        size: Int,
    ): Result<PagingResult<Reservation>>

    suspend fun handOver(reservationId: Long): Result<Reservation>

    suspend fun markReturned(reservationId: Long): Result<Reservation>
}
