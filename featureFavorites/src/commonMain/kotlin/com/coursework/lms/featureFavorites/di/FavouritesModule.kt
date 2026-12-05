package com.coursework.lms.featureFavorites.di

import com.coursework.lms.featureFavorites.api.FavouritesComponent
import com.coursework.lms.featureFavorites.impl.FavouritesComponentImpl
import org.koin.dsl.module

val favouritesModule = module {
    factory<FavouritesComponent.Factory> {
        FavouritesComponent.Factory { appComponentContext ->
            FavouritesComponentImpl(
                appComponentContext = appComponentContext,
                getFavourites = get(),
                bookViewStateMapper = get(),
                snackbarMessageSender = get(),
            )
        }
    }
}
