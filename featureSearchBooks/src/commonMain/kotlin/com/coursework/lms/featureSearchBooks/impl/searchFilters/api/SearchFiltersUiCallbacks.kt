package com.coursework.lms.featureSearchBooks.impl.searchFilters.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.filters.FilterViewState

@Immutable
internal interface SearchFiltersUiCallbacks {

    fun onBackClick()
    fun onAuthorType(value: String)
    fun onPublicationYearType(value: String)
    fun onSelectCategory(categoryFilter: FilterViewState)
    fun onSelectLanguage(languageFilter: FilterViewState)
    fun onSelectAvailability(availabilityFilter: FilterViewState)
    fun onSelectOwner(ownerFilter: FilterViewState)
}