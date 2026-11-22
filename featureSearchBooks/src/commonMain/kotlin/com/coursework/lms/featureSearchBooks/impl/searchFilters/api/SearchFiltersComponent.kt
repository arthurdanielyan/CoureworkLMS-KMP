package com.coursework.lms.featureSearchBooks.impl.searchFilters.api

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.domain.books.model.SearchFilters
import kotlinx.coroutines.flow.StateFlow

internal interface SearchFiltersComponent {

    val uiState: StateFlow<SearchFiltersViewState>
    val uiCallbacks: SearchFiltersUiCallbacks

    data class Params(
        val initialFilters: SearchFilters,
    )

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            params: Params,
            onApply: (SearchFilters) -> Unit,
        ): SearchFiltersComponent
    }
}
