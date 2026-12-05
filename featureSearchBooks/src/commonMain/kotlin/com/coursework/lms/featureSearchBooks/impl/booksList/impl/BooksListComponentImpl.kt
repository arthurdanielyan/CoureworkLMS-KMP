package com.coursework.lms.featureSearchBooks.impl.booksList.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.mapper.BookViewStateMapper
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.books.usecase.GetBooksUseCase
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.domain.user.usecase.GetUserTypeUseCase
import com.coursework.lms.featureSearchBooks.api.SearchBooksScreenConfig
import com.coursework.lms.featureSearchBooks.impl.booksList.api.BooksListComponent
import com.coursework.lms.featureSearchBooks.impl.booksList.api.BooksListUiCallbacks
import com.coursework.lms.featureSearchBooks.impl.booksList.api.BooksListViewState
import com.coursework.lms.root.api.RootScreenConfig
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
internal class BooksListComponentImpl(
    appComponentContext: AppComponentContext,
    private val searchFilters: StateFlow<SearchFilters>,
    private val getBooksUseCase: GetBooksUseCase,
    private val bookViewStateMapper: BookViewStateMapper,
    private val getUserTypeUseCase: GetUserTypeUseCase,
    private val snackbarMessageSender: SnackbarMessageSender,
) : BooksListComponent,
    BooksListUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        private const val SearchQueryDebounce = 300L
        private const val BooksPerPage = 20
    }

    private val searchQuery = MutableStateFlow("")
    private val showAddBookButton = MutableStateFlow(false)
    private val isRefreshing = MutableStateFlow(false)
    private val refreshEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private var appliedQuery = ""
    private var appliedFilters = searchFilters.value

    override val booksPager = Pager<Book, BookViewState>(
        size = BooksPerPage,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { books, _ -> bookViewStateMapper.mapList(books) },
    ) { page, size ->
        getBooksUseCase(
            GetBooksUseCase.Params(
                query = appliedQuery,
                filters = appliedFilters,
                page = page,
                size = size,
            )
        ).getOrThrow()
    }

    override val uiState = combine(
        searchQuery,
        showAddBookButton,
        isRefreshing,
    ) { searchQuery, showAddBookButton, isRefreshing ->

        BooksListViewState(
            searchInput = searchQuery,
            showAddBookButton = showAddBookButton,
            isRefreshing = isRefreshing,
        )
    }.stateInWhileSubscribed(componentScope, BooksListViewState())

    override val uiCallbacks = this

    init {
        getUserType()
        observeSearchParams()
        observeRefresh()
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

    override fun onPullToRefresh() {
        isRefreshing.update { true }
        refreshEvent.tryEmit(Unit)
    }

    private fun observeSearchParams() {
        componentScope.launch {
            combine(
                searchQuery.debounce(SearchQueryDebounce),
                searchFilters,
                ::Pair,
            ).filter { (query, filters) ->
                query != appliedQuery || filters != appliedFilters
            }.collect { (query, filters) ->
                appliedQuery = query
                appliedFilters = filters
                booksPager.invalidate()
            }
        }
    }

    private fun getUserType() {
        componentScope.launch {
            showAddBookButton.update {
                getUserTypeUseCase() != UserType.Student
            }
        }
    }

    override fun onSearchQueryType(query: String) {
        searchQuery.update { query }
    }

    override fun onBookClick(book: BookViewState) {
        appRouter.navigate(
            RootScreenConfig.BookDetailsConfig(
                bookId = book.id,
                bookTitle = book.title,
            )
        )
    }

    override fun onSearchFiltersClick() {
        appRouter.navigate(SearchBooksScreenConfig.SearchFiltersConfig)
    }

    override fun onAddBookClick() {
        appRouter.navigate(
            RootScreenConfig.EditBookConfig(
                isNewBook = true,
            )
        )
    }

    override fun onRefresh() {
        booksPager.invalidate()
    }
}
