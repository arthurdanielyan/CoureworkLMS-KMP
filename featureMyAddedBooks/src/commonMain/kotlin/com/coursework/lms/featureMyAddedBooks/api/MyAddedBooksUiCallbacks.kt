package com.coursework.lms.featureMyAddedBooks.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.books.BookViewState

@Immutable
interface MyAddedBooksUiCallbacks {

    fun onRefresh()
    fun onPullToRefresh()
    fun onAddBookClick()
    fun onBookClick(book: BookViewState)
    fun onModifyBookClick(book: BookViewState)
    fun onRemoveBookClick(book: BookViewState)
    fun onConfirmDeleteClick()
    fun onDismissDeleteClick()
}
