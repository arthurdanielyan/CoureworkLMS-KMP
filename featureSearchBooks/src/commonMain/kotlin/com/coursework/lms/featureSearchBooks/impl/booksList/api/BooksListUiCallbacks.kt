package com.coursework.lms.featureSearchBooks.impl.booksList.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.books.BookViewState

@Immutable
internal interface BooksListUiCallbacks {

    fun onSearchQueryType(query: String)
    fun onBookClick(book: BookViewState)
    fun onSearchFiltersClick()
    fun onAddBookClick()
    fun onRefresh()
    fun onPullToRefresh()
}