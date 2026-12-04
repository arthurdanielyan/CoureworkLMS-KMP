package com.coursework.lms.featureCirculation.di

import com.coursework.lms.featureCirculation.api.CirculationComponent
import com.coursework.lms.featureCirculation.impl.CirculationComponentImpl
import com.coursework.lms.featureCirculation.impl.mapper.CirculationItemViewStateMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val circulationModule = module {
    factory<CirculationComponent.Factory> {
        CirculationComponent.Factory { appComponentContext ->
            CirculationComponentImpl(
                appComponentContext = appComponentContext,
                getAllReservationsUseCase = get(),
                handOverReservationUseCase = get(),
                markReservationReturnedUseCase = get(),
                circulationItemViewStateMapper = get(),
                snackbarMessageSender = get(),
            )
        }
    }

    factoryOf(::CirculationItemViewStateMapper)
}
