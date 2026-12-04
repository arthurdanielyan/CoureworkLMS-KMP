package com.coursework.lms.data.reservations

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.common.response.toPagingResult
import com.coursework.lms.data.reservations.mapper.ReservationMapper
import com.coursework.lms.data.reservations.mapper.ReservationStatusQueryMapper
import com.coursework.lms.data.reservations.mapper.WaitlistEntryMapper
import com.coursework.lms.data.reservations.response.ReserveRequest
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import com.coursework.lms.domain.reservations.repository.ReservationsRepository
import kotlinx.datetime.LocalDate

internal class ReservationsRepositoryImpl(
    private val reservationsApi: ReservationsApi,
    private val reservationMapper: ReservationMapper,
    private val waitlistEntryMapper: WaitlistEntryMapper,
    private val statusQueryMapper: ReservationStatusQueryMapper,
) : ReservationsRepository {

    override suspend fun getMyReservations(
        statuses: List<ReservationStatus>,
        page: Int,
        size: Int,
    ): Result<PagingResult<Reservation>> {
        return runSuspendCatching {
            reservationsApi.getMyReservations(statusQueryMapper.mapList(statuses), page, size)
                .toPagingResult(reservationMapper)
        }
    }

    override suspend fun reserveBook(bookId: Long, returnDeadline: LocalDate): Result<Reservation> {
        return runSuspendCatching {
            reservationMapper.map(reservationsApi.reserveBook(bookId, ReserveRequest(returnDeadline.toString())))
        }
    }

    override suspend fun cancelReservation(reservationId: Long): Result<Reservation> {
        return runSuspendCatching {
            reservationMapper.map(reservationsApi.cancelReservation(reservationId))
        }
    }

    override suspend fun getMyWaitlist(page: Int, size: Int): Result<PagingResult<WaitlistEntry>> {
        return runSuspendCatching {
            reservationsApi.getMyWaitlist(page, size).toPagingResult(waitlistEntryMapper)
        }
    }

    override suspend fun joinWaitlist(bookId: Long): Result<WaitlistEntry> {
        return runSuspendCatching {
            waitlistEntryMapper.map(reservationsApi.joinWaitlist(bookId))
        }
    }

    override suspend fun leaveWaitlist(bookId: Long): Result<Unit> {
        return runSuspendCatching {
            reservationsApi.leaveWaitlist(bookId)
        }
    }

    override suspend fun getAllReservations(
        statuses: List<ReservationStatus>,
        overdueOnly: Boolean,
        page: Int,
        size: Int,
    ): Result<PagingResult<Reservation>> {
        return runSuspendCatching {
            reservationsApi.getAllReservations(statusQueryMapper.mapList(statuses), overdueOnly, page, size)
                .toPagingResult(reservationMapper)
        }
    }

    override suspend fun handOver(reservationId: Long): Result<Reservation> {
        return runSuspendCatching { reservationMapper.map(reservationsApi.handOver(reservationId)) }
    }

    override suspend fun markReturned(reservationId: Long): Result<Reservation> {
        return runSuspendCatching { reservationMapper.map(reservationsApi.markReturned(reservationId)) }
    }
}
