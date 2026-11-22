package com.coursework.lms.featureMyAddedBooks.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.viewState.DataLoadingState

@Immutable
data class MyAddedBooksViewState(
    val dataLoadingState: DataLoadingState = DataLoadingState.Loading,
)
