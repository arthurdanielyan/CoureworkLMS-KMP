package com.coursework.lms.data.reservations

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.common.response.toPagingResult
import com.coursework.lms.data.reservations.mapper.toQueryValue
import com.coursework.lms.data.reservations.mapper.toReservation
import com.coursework.lms.data.reservations.mapper.toWaitlistEntry
import com.coursework.lms.data.reservations.response.ReserveRequest
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import com.coursework.lms.domain.reservations.repository.ReservationsRepository
import kotlinx.datetime.LocalDate

internal class ReservationsRepositoryImpl(
    private val reservationsApi: ReservationsApi,
) : ReservationsRepository {

    override suspend fun getMyReservations(
        statuses: List<ReservationStatus>,
        page: Int,
        size: Int,
    ): Result<PagingResult<Reservation>> {
        return runSuspendCatching {
            reservationsApi.getMyReservations(statuses.map { it.toQueryValue() }, page, size)
                .toPagingResult { it.toReservation() }
        }
    }

    override suspend fun reserveBook(bookId: Long, returnDeadline: LocalDate): Result<Reservation> {
        return runSuspendCatching {
            reservationsApi.reserveBook(bookId, ReserveRequest(returnDeadline.toString())).toReservation()
        }
    }

    override suspend fun cancelReservation(reservationId: Long): Result<Reservation> {
        return runSuspendCatching {
            reservationsApi.cancelReservation(reservationId).toReservation()
        }
    }

    override suspend fun getMyWaitlist(page: Int, size: Int): Result<PagingResult<WaitlistEntry>> {
        return runSuspendCatching {
            reservationsApi.getMyWaitlist(page, size).toPagingResult { it.toWaitlistEntry() }
        }
    }

    override suspend fun joinWaitlist(bookId: Long): Result<WaitlistEntry> {
        return runSuspendCatching {
            reservationsApi.joinWaitlist(bookId).toWaitlistEntry()
        }
    }

    override suspend fun leaveWaitlist(bookId: Long): Result<Unit> {
        return runSuspendCatching {
            reservationsApi.leaveWaitlist(bookId)
        }
    }
}
