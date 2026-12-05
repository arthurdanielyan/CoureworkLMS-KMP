package com.coursework.lms.featureFavorites.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.viewState.DataLoadingState

@Immutable
data class FavouritesViewState(
    val dataLoadingState: DataLoadingState = DataLoadingState.Loading,
    val isRefreshing: Boolean = false,
)
