package com.coursework.featureMyAddedBooks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coursework.featureBookDetails.BookDetailsDestination
import com.coursework.featureEditBook.EditBookDestination
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.mapper.BookViewStateMapper
import com.coursework.lms.core.presentation.navigation.AppRouter
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.usecase.GetMyAddedBooks
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.mapLatest

@OptIn(ExperimentalCoroutinesApi::class)
class MyAddedBooksViewModel(
    private val appRouter: AppRouter,
    private val getMyAddedBooks: GetMyAddedBooks,
    private val bookViewStateMapper: BookViewStateMapper,
) : ViewModel(), MyAddedBooksUiCallbacks {

    private companion object {
        const val BooksPerPage = 20
    }

    private val dataLoadingState = MutableStateFlow(DataLoadingState.Loading)

    val uiState = dataLoadingState.mapLatest { dataLoadingState ->

        MyAddedBooksViewState(
            dataLoadingState = dataLoadingState,
        )
    }.stateInWhileSubscribed(viewModelScope, MyAddedBooksViewState())

    val booksPager = Pager<Book, BookViewState>(
        size = BooksPerPage,
        scope = viewModelScope,
        idOf = { it.id },
        viewStateMapper = { books, _ -> bookViewStateMapper.mapList(books) },
    ) { page, size ->
        getMyAddedBooks(GetMyAddedBooks.Params(page = page, size = size)).getOrThrow()
    }

    override fun onRefresh() {
        booksPager.invalidate()
    }

    override fun onAddBookClick() {
        appRouter.navigate(
            EditBookDestination(
                isNewBook = true,
            )
        )
    }

    override fun onBookClick(book: BookViewState) {
        appRouter.navigate(
            destination = BookDetailsDestination(
                id = book.id,
                bookTitle = book.title,
            )
        )
    }

    override fun onModifyBookClick(book: BookViewState) {
        appRouter.navigate(
            destination = EditBookDestination(
                bookId = book.id,
                bookTitle = book.title,
                isNewBook = false,
            )
        )
    }

    override fun onRemoveBookClick(book: BookViewState) {
        // TODO : Not yet implemented
    }
}