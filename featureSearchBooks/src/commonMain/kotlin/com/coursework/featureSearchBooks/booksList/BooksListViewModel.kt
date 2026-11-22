package com.coursework.featureSearchBooks.booksList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coursework.featureBookDetails.BookDetailsDestination
import com.coursework.featureEditBook.EditBookDestination
import com.coursework.featureSearchBooks.booksList.viewState.BooksListViewState
import com.coursework.featureSearchBooks.searchFilters.SearchFiltersDestination
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.mapper.BookViewStateMapper
import com.coursework.lms.core.presentation.navigation.AppRouter
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.books.usecase.GetBooksUseCase
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.domain.user.usecase.GetUserTypeUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
internal class BooksListViewModel(
    private val appRouter: AppRouter,
    private val getBooksUseCase: GetBooksUseCase,
    private val bookViewStateMapper: BookViewStateMapper,
    private val getUserTypeUseCase: GetUserTypeUseCase,
) : ViewModel(), BooksListUiCallbacks {

    private companion object {
        private const val SearchQueryDebounce = 300L
        private const val BooksPerPage = 20
    }

    private val searchQuery = MutableStateFlow("")
    private val showAddBookButton = MutableStateFlow(false)

    private val searchFilters = MutableStateFlow(SearchFilters())

    private var appliedQuery = ""
    private var appliedFilters = SearchFilters()

    val booksPager = Pager<Book, BookViewState>(
        size = BooksPerPage,
        scope = viewModelScope,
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

    val uiState = combine(
        searchQuery,
        showAddBookButton,
    ) { searchQuery, showAddBookButton ->

        BooksListViewState(
            searchInput = searchQuery,
            showAddBookButton = showAddBookButton,
        )
    }.stateInWhileSubscribed(viewModelScope, BooksListViewState())

    init {
        getUserType()
        observeSearchParams()
    }

    private fun observeSearchParams() {
        viewModelScope.launch {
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
        viewModelScope.launch {
            showAddBookButton.update {
                getUserTypeUseCase() == UserType.Teacher
            }
        }
    }

    override fun onGetFilterResult(filters: SearchFilters) {
        this.searchFilters.update {
            filters
        }
    }

    override fun onSearchQueryType(query: String) {
        searchQuery.update { query }
    }

    override fun onBookClick(book: BookViewState) {
        appRouter.navigate(
            BookDetailsDestination(
                id = book.id,
                bookTitle = book.title,
            )
        )
    }

    override fun onSearchFiltersClick() {
        appRouter.navigate(SearchFiltersDestination)
    }

    override fun onAddBookClick() {
        appRouter.navigate(
            EditBookDestination(
                isNewBook = true,
            )
        )
    }

    override fun onRefresh() {
        booksPager.invalidate()
    }
}