package com.coursework.lms.featureMyAddedBooks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.paging.toDataLoadingState
import com.coursework.lms.core.ui.ContentWithFab
import com.coursework.lms.core.ui.IconButton
import com.coursework.lms.core.ui.PullToRefresh
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.ui.BookList
import com.coursework.lms.core.presentation.books.ui.BookListActions
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksComponent
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksUiCallbacks
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksViewState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import com.coursework.lms.core.ui.TextButton
import com.coursework.lms.core.ui.resources.ic_add
import lms.featuremyaddedbooks.generated.resources.delete
import lms.featuremyaddedbooks.generated.resources.delete_book_question
import lms.featuremyaddedbooks.generated.resources.keep
import lms.featuremyaddedbooks.generated.resources.no_added_books
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import com.coursework.lms.core.ui.resources.Res.drawable as CoreDrawables
import lms.featuremyaddedbooks.generated.resources.Res.string as Strings

@Composable
fun MyAddedBooksScreen(
    component: MyAddedBooksComponent,
) {
    val state by component.uiState.collectAsState()

    MyAddedBooksScreen(
        state = state,
        booksPager = component.booksPager,
        callbacks = component.uiCallbacks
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
        PullToRefresh(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = state.isRefreshing,
            onRefresh = callbacks::onPullToRefresh,
        ) {
            MyAddedBooksContent(
                callbacks = callbacks,
                booksPager = booksPager,
            )
        }
    }

    state.bookToDelete?.let { book ->
        AlertDialog(
            onDismissRequest = callbacks::onDismissDeleteClick,
            text = { Text(text = stringResource(Strings.delete_book_question, book.title)) },
            confirmButton = {
                TextButton(text = stringResource(Strings.delete), onClick = callbacks::onConfirmDeleteClick)
            },
            dismissButton = {
                TextButton(text = stringResource(Strings.keep), onClick = callbacks::onDismissDeleteClick)
            },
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
                    NoAddedBooks()
                },
            )
        }
    }
}

@Composable
private fun NoAddedBooks() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(Strings.no_added_books),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
