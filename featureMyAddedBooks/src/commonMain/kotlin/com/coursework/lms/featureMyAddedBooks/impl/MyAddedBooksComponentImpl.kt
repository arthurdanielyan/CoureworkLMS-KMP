package com.coursework.lms.featureMyAddedBooks.impl

import com.arkivanov.essenty.lifecycle.doOnResume
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.mapper.BookViewStateMapper
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.usecase.DeleteBookUseCase
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.books.usecase.GetBooksUseCase
import com.coursework.lms.domain.books.usecase.GetMyBooksUseCase
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.domain.user.usecase.GetUserTypeUseCase
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksComponent
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksUiCallbacks
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksViewState
import com.coursework.lms.root.api.RootScreenConfig
import com.coursework.lms.core.paging.PagingLoadState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featuremyaddedbooks.generated.resources.book_deleted
import lms.featuremyaddedbooks.generated.resources.Res.string as Strings

internal class MyAddedBooksComponentImpl(
    appComponentContext: AppComponentContext,
    private val getMyBooks: GetMyBooksUseCase,
    private val getBooksUseCase: GetBooksUseCase,
    private val getUserTypeUseCase: GetUserTypeUseCase,
    private val deleteBookUseCase: DeleteBookUseCase,
    private val bookViewStateMapper: BookViewStateMapper,
    private val snackbarMessageSender: SnackbarMessageSender,
) : MyAddedBooksComponent,
    MyAddedBooksUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val BooksPerPage = 20
    }

    private val _uiState = MutableStateFlow(MyAddedBooksViewState())
    override val uiState = _uiState.asStateFlow()

    override val uiCallbacks = this

    override val booksPager = Pager<Book, BookViewState>(
        size = BooksPerPage,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { books, _ -> bookViewStateMapper.mapList(books) },
    ) { page, size ->
        if (getUserTypeUseCase() == UserType.Admin) {
            getBooksUseCase(
                GetBooksUseCase.Params(
                    query = "",
                    filters = SearchFilters(includeUniversityBooks = true),
                    page = page,
                    size = size,
                )
            ).getOrThrow()
        } else {
            getMyBooks(GetMyBooksUseCase.Params(page = page, size = size)).getOrThrow()
        }
    }

    private val refreshEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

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
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    override fun onPullToRefresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        refreshEvent.tryEmit(Unit)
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
        _uiState.update { it.copy(bookToDelete = book) }
    }

    override fun onDismissDeleteClick() {
        _uiState.update { it.copy(bookToDelete = null) }
    }

    override fun onConfirmDeleteClick() {
        val book = _uiState.value.bookToDelete ?: return
        _uiState.update { it.copy(bookToDelete = null) }
        componentScope.launch {
            deleteBookUseCase(book.id)
                .onSuccess {
                    booksPager.remove(book.id)
                    snackbarMessageSender.sendSnackbarMessage(StringValue.StringResource(Strings.book_deleted))
                }
                .onFailure { throwable ->
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
        }
    }
}
