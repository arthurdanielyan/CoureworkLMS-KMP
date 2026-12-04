package com.coursework.lms.domain.reservations.usecase

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.domain.reservations.model.BookCirculation
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import com.coursework.lms.domain.reservations.model.circulationFor
import com.coursework.lms.domain.reservations.repository.ReservationsRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.datetime.LocalDate

class GetMyReservationsUseCase(
    private val repository: ReservationsRepository,
) {

    suspend operator fun invoke(page: Int, size: Int): Result<PagingResult<Reservation>> {
        return repository.getMyReservations(statuses = emptyList(), page = page, size = size)
    }
}

class GetMyWaitlistUseCase(
    private val repository: ReservationsRepository,
) {

    suspend operator fun invoke(page: Int, size: Int): Result<PagingResult<WaitlistEntry>> {
        return repository.getMyWaitlist(page = page, size = size)
    }
}

class ReserveBookUseCase(
    private val repository: ReservationsRepository,
) {

    suspend operator fun invoke(bookId: Long, returnDeadline: LocalDate): Result<Reservation> {
        return repository.reserveBook(bookId = bookId, returnDeadline = returnDeadline)
    }
}

class CancelReservationUseCase(
    private val repository: ReservationsRepository,
) {

    suspend operator fun invoke(reservationId: Long): Result<Reservation> {
        return repository.cancelReservation(reservationId)
    }
}

class JoinWaitlistUseCase(
    private val repository: ReservationsRepository,
) {

    suspend operator fun invoke(bookId: Long): Result<WaitlistEntry> {
        return repository.joinWaitlist(bookId)
    }
}

class LeaveWaitlistUseCase(
    private val repository: ReservationsRepository,
) {

    suspend operator fun invoke(bookId: Long): Result<Unit> {
        return repository.leaveWaitlist(bookId)
    }
}

class GetAllReservationsUseCase(
    private val repository: ReservationsRepository,
) {

    suspend operator fun invoke(
        statuses: List<ReservationStatus>,
        overdueOnly: Boolean,
        page: Int,
        size: Int,
    ): Result<PagingResult<Reservation>> {
        return repository.getAllReservations(statuses, overdueOnly, page, size)
    }
}

class HandOverReservationUseCase(
    private val repository: ReservationsRepository,
) {

    suspend operator fun invoke(reservationId: Long): Result<Reservation> {
        return repository.handOver(reservationId)
    }
}

class MarkReservationReturnedUseCase(
    private val repository: ReservationsRepository,
) {

    suspend operator fun invoke(reservationId: Long): Result<Reservation> {
        return repository.markReturned(reservationId)
    }
}

class GetBookCirculationUseCase(
    private val repository: ReservationsRepository,
) {

    private companion object {
        const val PageSize = 100
    }

    suspend operator fun invoke(bookId: Long): Result<BookCirculation> = runSuspendCatching {
        coroutineScope {
            val reservations = async {
                repository.getMyReservations(
                    statuses = listOf(ReservationStatus.Reserved, ReservationStatus.Borrowed),
                    page = 0,
                    size = PageSize,
                ).getOrThrow()
            }
            val waitlist = async { repository.getMyWaitlist(page = 0, size = PageSize).getOrThrow() }
            circulationFor(bookId, reservations.await().data, waitlist.await().data)
        }
    }
}
