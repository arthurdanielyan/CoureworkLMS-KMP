package com.coursework.lms.data.reservations.di

import com.coursework.lms.data.reservations.ReservationsApi
import com.coursework.lms.data.reservations.ReservationsRepositoryImpl
import com.coursework.lms.data.reservations.mapper.ReservationMapper
import com.coursework.lms.data.reservations.mapper.ReservationStatusQueryMapper
import com.coursework.lms.data.reservations.mapper.WaitlistEntryMapper
import com.coursework.lms.domain.reservations.repository.ReservationsRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val reservationsDataModule = module {
    factory {
        ReservationsApi(
            httpClient = get(),
        )
    }

    factoryOf(::ReservationStatusQueryMapper)
    factoryOf(::ReservationMapper)
    factoryOf(::WaitlistEntryMapper)

    single<ReservationsRepository> {
        ReservationsRepositoryImpl(
            reservationsApi = get(),
            reservationMapper = get(),
            waitlistEntryMapper = get(),
            statusQueryMapper = get(),
        )
    }
}
