package com.coursework.lms.featureMain.impl.di

import com.coursework.lms.featureMain.api.MainComponent
import com.coursework.lms.featureMain.impl.impl.MainComponentImpl
import com.coursework.lms.featureMain.impl.mapper.BottomBarItemMapper
import com.coursework.lms.featureMain.impl.mapper.BottomBarTypeMapper
import com.coursework.lms.featureMain.impl.mapper.MainScreenConfigMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val mainModule = module {
    factory<MainComponent.Factory> {
        MainComponent.Factory { appComponentContext ->
            MainComponentImpl(
                appComponentContext = appComponentContext,
                getUserTypeUseCase = get(),
                getUnreadNotificationCountUseCase = get(),
                searchBooksRootComponentFactory = get(),
                favouritesComponentFactory = get(),
                myAddedBooksComponentFactory = get(),
                reservationsComponentFactory = get(),
                circulationComponentFactory = get(),
                manageComponentFactory = get(),
                profileComponentFactory = get(),
                bottomBarTypeMapper = get(),
                mainScreenConfigMapper = get(),
                bottomBarItemMapper = get(),
            )
        }
    }

    factoryOf(::BottomBarTypeMapper)
    factoryOf(::MainScreenConfigMapper)
    factoryOf(::BottomBarItemMapper)
}
