package com.coursework.featureSearchBooks.booksList

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.domain.books.model.SearchFilters

@Immutable
internal interface BooksListUiCallbacks {

    fun onGetFilterResult(filters: SearchFilters)
    fun onSearchQueryType(query: String)
    fun onBookClick(book: BookViewState)
    fun onSearchFiltersClick()
    fun onAddBookClick()
    fun onRefresh()
}