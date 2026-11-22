package com.coursework.lms.featureSearchBooks.impl.booksList.api

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.domain.books.model.SearchFilters
import kotlinx.coroutines.flow.StateFlow

internal interface BooksListComponent {

    val uiState: StateFlow<BooksListViewState>
    val uiCallbacks: BooksListUiCallbacks
    val booksPager: Pager<*, BookViewState>

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            searchFilters: StateFlow<SearchFilters>,
        ): BooksListComponent
    }
}
