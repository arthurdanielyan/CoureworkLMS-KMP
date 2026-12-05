package com.coursework.lms.featureFavorites.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.mapper.BookViewStateMapper
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.books.model.Book
import com.arkivanov.essenty.lifecycle.doOnResume
import com.coursework.lms.domain.books.usecase.GetFavouritesUseCase
import com.coursework.lms.featureFavorites.api.FavouritesComponent
import com.coursework.lms.featureFavorites.api.FavouritesUiCallbacks
import com.coursework.lms.featureFavorites.api.FavouritesViewState
import com.coursework.lms.root.api.RootScreenConfig
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class FavouritesComponentImpl(
    appComponentContext: AppComponentContext,
    private val getFavourites: GetFavouritesUseCase,
    private val bookViewStateMapper: BookViewStateMapper,
    private val snackbarMessageSender: SnackbarMessageSender,
) : FavouritesComponent,
    FavouritesUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val BooksPerPage = 20
    }

    private val dataLoadingState = MutableStateFlow(DataLoadingState.Loading)
    private val isRefreshing = MutableStateFlow(false)
    private val refreshEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override val uiState = combine(
        dataLoadingState,
        isRefreshing,
    ) { dataLoadingState, isRefreshing ->
        FavouritesViewState(
            dataLoadingState = dataLoadingState,
            isRefreshing = isRefreshing,
        )
    }.stateInWhileSubscribed(componentScope, FavouritesViewState())

    override val uiCallbacks = this

    override val booksPager = Pager<Book, BookViewState>(
        size = BooksPerPage,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { books, _ -> bookViewStateMapper.mapList(books) },
    ) { page, size ->
        getFavourites(GetFavouritesUseCase.Params(page = page, size = size)).getOrThrow()
    }

    init {
        observeRefresh()
        var isFirstResume = true
        lifecycle.doOnResume {
            if (isFirstResume) {
                isFirstResume = false
            } else {
                booksPager.refreshLoadedPages()
            }
        }
    }

    private fun observeRefresh() {
        componentScope.launch {
            refreshEvent.collectLatest {
                val result = booksPager.refreshAndAwait()
                if (result is PagingLoadState.Error) {
                    snackbarMessageSender.sendSnackbarMessage(result.throwable.toErrorMessage())
                }
                isRefreshing.update { false }
            }
        }
    }

    override fun onRefresh() {
        booksPager.invalidate()
    }

    override fun onPullToRefresh() {
        isRefreshing.update { true }
        refreshEvent.tryEmit(Unit)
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
