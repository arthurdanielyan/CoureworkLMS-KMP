package com.coursework.lms.featureMain.impl.di

import com.coursework.lms.featureMain.api.MainComponent
import com.coursework.lms.featureMain.impl.impl.MainComponentImpl
import org.koin.dsl.module

val mainModule = module {
    factory<MainComponent.Factory> {
        MainComponent.Factory { appComponentContext ->
            MainComponentImpl(
                appComponentContext = appComponentContext,
                getUserTypeUseCase = get(),
                logoutUseCase = get(),
                getUnreadNotificationCountUseCase = get(),
                searchBooksRootComponentFactory = get(),
                favouritesComponentFactory = get(),
                myAddedBooksComponentFactory = get(),
                reservationsComponentFactory = get(),
            )
        }
    }
}
