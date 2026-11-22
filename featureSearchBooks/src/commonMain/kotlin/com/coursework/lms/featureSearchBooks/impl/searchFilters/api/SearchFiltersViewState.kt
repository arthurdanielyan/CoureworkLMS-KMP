package com.coursework.lms.featureSearchBooks.impl.searchFilters.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.ComposeList
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.emptyComposeList

@Immutable
internal data class SearchFiltersViewState(
    val authorInput: String = "",
    val publicationYearInput: String = "",
    val topCategories: ComposeList<FilterViewState> = emptyComposeList(),
    val topLanguages: ComposeList<FilterViewState> = emptyComposeList(),
    val availabilities: ComposeList<FilterViewState> = emptyComposeList(),
    val topOwners: ComposeList<FilterViewState> = emptyComposeList(),
    val dataLoadingState: DataLoadingState = DataLoadingState.Loading,
)
