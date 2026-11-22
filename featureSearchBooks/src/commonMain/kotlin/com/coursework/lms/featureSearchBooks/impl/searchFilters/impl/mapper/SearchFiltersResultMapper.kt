package com.coursework.lms.featureSearchBooks.impl.searchFilters.impl.mapper

import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersViewState

internal object SearchFilterIds {
    const val AVAILABLE = 1
    const val UNAVAILABLE = 2
    const val UNIVERSITY_OWNER = 0
}

internal class SearchFiltersResultMapper : Mapper<SearchFiltersViewState, SearchFilters> {

    override fun map(from: SearchFiltersViewState): SearchFilters {
        val availabilityIds = selectedIds(from.availabilities)
        val ownerIds = selectedIds(from.topOwners)
        return SearchFilters(
            author = from.authorInput.takeIf { it.isNotBlank() },
            publicationYear = from.publicationYearInput.toIntOrNull(),
            selectedCategoryIds = selectedIds(from.topCategories),
            selectedLanguageIds = selectedIds(from.topLanguages),
            isAvailable = when {
                SearchFilterIds.AVAILABLE in availabilityIds && SearchFilterIds.UNAVAILABLE in availabilityIds -> null
                SearchFilterIds.AVAILABLE in availabilityIds -> true
                SearchFilterIds.UNAVAILABLE in availabilityIds -> false
                else -> null
            },
            selectedOwnerIds = ownerIds - SearchFilterIds.UNIVERSITY_OWNER,
            includeUniversityBooks = SearchFilterIds.UNIVERSITY_OWNER in ownerIds,
        )
    }

    private fun selectedIds(filters: List<FilterViewState>): List<Int> {
        return filters.filter { it.isSelected }.map { it.id }
    }
}
