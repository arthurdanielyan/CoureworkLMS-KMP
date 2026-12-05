package com.coursework.lms.featureFavorites.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.books.BookViewState

@Immutable
interface FavouritesUiCallbacks {

    fun onRefresh()
    fun onPullToRefresh()
    fun onBookClick(book: BookViewState)
}