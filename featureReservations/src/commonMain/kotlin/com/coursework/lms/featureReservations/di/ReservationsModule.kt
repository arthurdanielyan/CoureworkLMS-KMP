package com.coursework.lms.featureReservations.di

import com.coursework.lms.featureReservations.api.ReservationsComponent
import com.coursework.lms.featureReservations.impl.ReservationsComponentImpl
import org.koin.dsl.module

val reservationsModule = module {
    factory<ReservationsComponent.Factory> {
        ReservationsComponent.Factory { appComponentContext ->
            ReservationsComponentImpl(
                appComponentContext = appComponentContext,
                getMyReservationsUseCase = get(),
                getMyWaitlistUseCase = get(),
                cancelReservationUseCase = get(),
                leaveWaitlistUseCase = get(),
                snackbarMessageSender = get(),
            )
        }
    }
}
