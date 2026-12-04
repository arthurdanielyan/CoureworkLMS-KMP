package com.coursework.lms.featureMain.api

import com.coursework.lms.core.decompose.ScreenConfig
import kotlinx.serialization.Serializable

@Serializable
sealed interface MainScreenConfig : ScreenConfig {

    @Serializable
    data object SearchConfig : MainScreenConfig

    @Serializable
    data object FavouritesConfig : MainScreenConfig

    @Serializable
    data object ReservationsConfig : MainScreenConfig

    @Serializable
    data object MyAddedBooksConfig : MainScreenConfig

    @Serializable
    data object CirculationConfig : MainScreenConfig

    @Serializable
    data object ManageConfig : MainScreenConfig

    @Serializable
    data object ProfileConfig : MainScreenConfig
}
