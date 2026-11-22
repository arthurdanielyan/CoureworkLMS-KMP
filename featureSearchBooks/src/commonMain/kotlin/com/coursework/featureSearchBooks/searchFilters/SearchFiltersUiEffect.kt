package com.coursework.featureSearchBooks.searchFilters

import com.coursework.lms.domain.books.model.SearchFilters

internal sealed interface SearchFiltersUiEffect {

    data class SetResult(
        val filters: SearchFilters
    ) : SearchFiltersUiEffect
}