package com.coursework.lms.featureSearchBooks.impl.booksList.api

import androidx.compose.runtime.Immutable

@Immutable
internal data class BooksListViewState(
    val searchInput: String = "",
    val showAddBookButton: Boolean = false,
    val isRefreshing: Boolean = false,
)
