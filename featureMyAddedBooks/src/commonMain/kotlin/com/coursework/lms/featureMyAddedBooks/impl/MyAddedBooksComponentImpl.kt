package com.coursework.lms.featureMyAddedBooks.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.mapper.BookViewStateMapper
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.usecase.GetMyAddedBooks
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksComponent
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksUiCallbacks
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksViewState
import com.coursework.lms.root.api.RootScreenConfig
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.mapLatest

@OptIn(ExperimentalCoroutinesApi::class)
internal class MyAddedBooksComponentImpl(
    appComponentContext: AppComponentContext,
    private val getMyAddedBooks: GetMyAddedBooks,
    private val bookViewStateMapper: BookViewStateMapper,
) : MyAddedBooksComponent,
    MyAddedBooksUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val BooksPerPage = 20
    }

    private val dataLoadingState = MutableStateFlow(DataLoadingState.Loading)

    override val uiState = dataLoadingState.mapLatest { dataLoadingState ->

        MyAddedBooksViewState(
            dataLoadingState = dataLoadingState,
        )
    }.stateInWhileSubscribed(componentScope, MyAddedBooksViewState())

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

    override fun onAddBookClick() {
        appRouter.navigate(
            RootScreenConfig.EditBookConfig(
                isNewBook = true,
            )
        )
    }

    override fun onBookClick(book: BookViewState) {
        appRouter.navigate(
            RootScreenConfig.BookDetailsConfig(
                bookId = book.id,
                bookTitle = book.title,
            )
        )
    }

    override fun onModifyBookClick(book: BookViewState) {
        appRouter.navigate(
            RootScreenConfig.EditBookConfig(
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
