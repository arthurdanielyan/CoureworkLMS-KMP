package com.coursework.lms.data.reservations.di

import com.coursework.lms.data.reservations.ReservationsApi
import com.coursework.lms.data.reservations.ReservationsRepositoryImpl
import com.coursework.lms.domain.reservations.repository.ReservationsRepository
import org.koin.dsl.module

val reservationsDataModule = module {
    factory {
        ReservationsApi(
            httpClient = get(),
        )
    }

    single<ReservationsRepository> {
        ReservationsRepositoryImpl(
            reservationsApi = get(),
        )
    }
}
