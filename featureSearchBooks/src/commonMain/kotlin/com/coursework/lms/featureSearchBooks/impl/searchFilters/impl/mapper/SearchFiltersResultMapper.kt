package com.coursework.lms.featureSearchBooks.impl.searchFilters.impl.mapper

import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersViewState
import com.coursework.lms.core.utils.Mapper

internal class SearchFiltersResultMapper : Mapper<SearchFiltersViewState, SearchFilters> {

    override fun map(from: SearchFiltersViewState): SearchFilters {
        return SearchFilters(
            author = from.authorInput.takeIf { it.isNotBlank() },
            publicationYear = from.publicationYearInput.toIntOrNull(),
            selectedCategoryIds = mapFilterViewStates(from.topCategories),
            selectedLanguageIds = mapFilterViewStates(from.topLanguages),
            selectedAvailabilityIds = mapFilterViewStates(from.availabilities),
            selectedTeacherIds = mapFilterViewStates(from.topTeachers),
        )
    }

    private fun mapFilterViewStates(filters: List<FilterViewState>): List<Int> {
        return filters.filter { it.isSelected }.map { it.id }
    }
}