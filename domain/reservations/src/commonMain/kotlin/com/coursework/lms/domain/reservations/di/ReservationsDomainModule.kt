package com.coursework.lms.domain.reservations.di

import com.coursework.lms.domain.reservations.usecase.CancelReservationUseCase
import com.coursework.lms.domain.reservations.usecase.GetAllReservationsUseCase
import com.coursework.lms.domain.reservations.usecase.HandOverReservationUseCase
import com.coursework.lms.domain.reservations.usecase.MarkReservationReturnedUseCase
import com.coursework.lms.domain.reservations.usecase.GetBookCirculationUseCase
import com.coursework.lms.domain.reservations.usecase.GetMyReservationsUseCase
import com.coursework.lms.domain.reservations.usecase.GetMyWaitlistUseCase
import com.coursework.lms.domain.reservations.usecase.JoinWaitlistUseCase
import com.coursework.lms.domain.reservations.usecase.LeaveWaitlistUseCase
import com.coursework.lms.domain.reservations.usecase.ReserveBookUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val reservationsDomainModule = module {
    factoryOf(::GetMyReservationsUseCase)
    factoryOf(::GetMyWaitlistUseCase)
    factoryOf(::ReserveBookUseCase)
    factoryOf(::CancelReservationUseCase)
    factoryOf(::JoinWaitlistUseCase)
    factoryOf(::LeaveWaitlistUseCase)
    factoryOf(::GetBookCirculationUseCase)
    factoryOf(::GetAllReservationsUseCase)
    factoryOf(::HandOverReservationUseCase)
    factoryOf(::MarkReservationReturnedUseCase)
}
