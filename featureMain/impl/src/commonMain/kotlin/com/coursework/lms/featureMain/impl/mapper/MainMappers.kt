package com.coursework.lms.featureMain.impl.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.core.utils.ParameterizedMapper
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.featureMain.api.BottomBarItemViewState
import com.coursework.lms.featureMain.api.BottomBarType
import com.coursework.lms.featureMain.api.MainScreenConfig

internal class BottomBarTypeMapper : Mapper<UserType, BottomBarType> {

    override fun map(from: UserType): BottomBarType {
        return when (from) {
            UserType.Student -> BottomBarType.Student
            UserType.Teacher -> BottomBarType.Teacher
            UserType.Admin -> BottomBarType.Admin
        }
    }
}

internal class MainScreenConfigMapper : Mapper<BottomBarItemViewState, MainScreenConfig> {

    override fun map(from: BottomBarItemViewState): MainScreenConfig {
        return when (from) {
            BottomBarItemViewState.Search -> MainScreenConfig.SearchConfig
            BottomBarItemViewState.Favourites -> MainScreenConfig.FavouritesConfig
            BottomBarItemViewState.Reservations -> MainScreenConfig.ReservationsConfig
            BottomBarItemViewState.MyBooks,
            BottomBarItemViewState.UniversityBooks -> MainScreenConfig.MyAddedBooksConfig
            BottomBarItemViewState.Circulation -> MainScreenConfig.CirculationConfig
            BottomBarItemViewState.Manage -> MainScreenConfig.ManageConfig
            BottomBarItemViewState.Profile -> MainScreenConfig.ProfileConfig
        }
    }
}

internal class BottomBarItemMapper : ParameterizedMapper<MainScreenConfig, BottomBarType, BottomBarItemViewState> {

    override fun map(from: MainScreenConfig, params: BottomBarType): BottomBarItemViewState {
        return when (from) {
            MainScreenConfig.SearchConfig -> BottomBarItemViewState.Search
            MainScreenConfig.FavouritesConfig -> BottomBarItemViewState.Favourites
            MainScreenConfig.ReservationsConfig -> BottomBarItemViewState.Reservations
            MainScreenConfig.MyAddedBooksConfig -> if (params == BottomBarType.Admin) {
                BottomBarItemViewState.UniversityBooks
            } else {
                BottomBarItemViewState.MyBooks
            }
            MainScreenConfig.CirculationConfig -> BottomBarItemViewState.Circulation
            MainScreenConfig.ManageConfig -> BottomBarItemViewState.Manage
            MainScreenConfig.ProfileConfig -> BottomBarItemViewState.Profile
        }
    }
}
