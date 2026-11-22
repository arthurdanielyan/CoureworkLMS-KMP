package com.coursework.lms.featureSearchBooks.impl.searchFilters.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.filters.FilterViewState

@Immutable
internal interface SearchFiltersUiCallbacks {

    fun onBackClick()
    fun onAuthorType(value: String)
    fun onPublicationYearType(value: String)
    fun onSelectCategory(categoryFilter: FilterViewState)
    fun onShowAllCategoriesClick()
    fun onSelectLanguage(languageFilter: FilterViewState)
    fun onShowAllLanguagesClick()
    fun onSelectAvailability(availabilityFilter: FilterViewState)
    fun onSelectTeacher(availabilityFilter: FilterViewState)
    fun onShowAllTeachersClick()
}