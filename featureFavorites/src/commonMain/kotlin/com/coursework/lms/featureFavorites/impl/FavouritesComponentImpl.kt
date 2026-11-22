package com.coursework.lms.featureFavorites.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.mapper.BookViewStateMapper
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.usecase.GetMyAddedBooks
import com.coursework.lms.featureFavorites.api.FavouritesComponent
import com.coursework.lms.featureFavorites.api.FavouritesUiCallbacks
import com.coursework.lms.featureFavorites.api.FavouritesViewState
import com.coursework.lms.root.api.RootScreenConfig
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.mapLatest

@OptIn(ExperimentalCoroutinesApi::class)
internal class FavouritesComponentImpl(
    appComponentContext: AppComponentContext,
    private val getMyAddedBooks: GetMyAddedBooks,
    private val bookViewStateMapper: BookViewStateMapper,
) : FavouritesComponent,
    FavouritesUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val BooksPerPage = 20
    }

    private val dataLoadingState = MutableStateFlow(DataLoadingState.Loading)

    override val uiState = dataLoadingState.mapLatest { dataLoadingState ->

        FavouritesViewState(
            dataLoadingState = dataLoadingState,
        )
    }.stateInWhileSubscribed(componentScope, FavouritesViewState())

    override val uiCallbacks = this

    override val booksPager = Pager<Book, BookViewState>(
        size = BooksPerPage,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { books, _ -> bookViewStateMapper.mapList(books) },
    ) { page, size ->
        getMyAddedBooks(GetMyAddedBooks.Params(page = page, size = size)).getOrThrow()
    }

    override fun onRefresh() {
        booksPager.invalidate()
    }

    override fun onBookClick(book: BookViewState) {
        appRouter.navigate(
            RootScreenConfig.BookDetailsConfig(
                bookId = book.id,
                bookTitle = book.title,
            )
        )
    }
}
