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
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.ui.BookList
import com.coursework.lms.core.presentation.books.ui.BookListActions
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksComponent
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksUiCallbacks
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksViewState
import com.coursework.lms.core.ui.resources.ic_add
import org.jetbrains.compose.resources.vectorResource
import com.coursework.lms.core.ui.resources.Res.drawable as CoreDrawables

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
