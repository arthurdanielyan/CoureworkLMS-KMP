package com.coursework.featureMyAddedBooks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.paging.toDataLoadingState
import com.coursework.lms.core.ui.ContentWithFab
import com.coursework.lms.core.ui.IconButton
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.ui.BookList
import com.coursework.lms.core.presentation.books.ui.BookListActions
import com.coursework.featureMyAddedBooks.presentation.MyAddedBooksUiCallbacks
import com.coursework.featureMyAddedBooks.presentation.MyAddedBooksViewModel
import com.coursework.featureMyAddedBooks.presentation.MyAddedBooksViewState
import com.coursework.lms.core.ui.resources.ic_add
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import com.coursework.lms.core.ui.resources.Res.drawable as CoreDrawables

@Composable
fun MyAddedBooksScreen() {
    val viewModel = koinViewModel<MyAddedBooksViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val callbacks: MyAddedBooksUiCallbacks = viewModel

    MyAddedBooksScreen(
        state = state,
        booksPager = viewModel.booksPager,
        callbacks = callbacks
    )
}

@Composable
private fun MyAddedBooksScreen(
    state: MyAddedBooksViewState,
    booksPager: Pager<*, BookViewState>,
    callbacks: MyAddedBooksUiCallbacks
) {
    LoadingStatePresenter(
        modifier = Modifier
            .fillMaxSize(),
        dataLoadingState = booksPager.initialLoadState.toDataLoadingState(),
        onRefresh = callbacks::onRefresh,
    ) {
        MyAddedBooksContent(
            callbacks = callbacks,
            booksPager = booksPager,
        )
    }
}

@Composable
private fun MyAddedBooksContent(
    callbacks: MyAddedBooksUiCallbacks,
    booksPager: Pager<*, BookViewState>,
) {
    ContentWithFab(
        floatingActionButton = {
            IconButton(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = CircleShape
                    ),
                imageVector = vectorResource(CoreDrawables.ic_add),
                contentDescription = "Add a book",
                iconSize = 36.dp,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = callbacks::onAddBookClick,
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            BookList(
                booksPager = booksPager,
                onBookClick = callbacks::onBookClick,
                bookListActions = BookListActions(
                    onModifyClick = callbacks::onModifyBookClick,
                    onRemoveClick = callbacks::onRemoveBookClick,
                ),
                emptyListPlaceholder = {

                },
            )
        }
    }
}

@Composable
private fun NoAddedBooks() {

}
