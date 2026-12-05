package com.coursework.lms.core.presentation.books.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.paging.pagedItems
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.paging.pagingAppendSlot

@Immutable
class BookListActions(
    val onModifyClick: (BookViewState) -> Unit,
    val onRemoveClick: (BookViewState) -> Unit,
)

@Composable
fun BookList(
    booksPager: Pager<*, BookViewState>,
    onBookClick: (BookViewState) -> Unit,
    bookListActions: BookListActions? = null,
    emptyListPlaceholder: @Composable () -> Unit = {},
) {
    val isEmpty = booksPager.initialLoadState == PagingLoadState.Success && booksPager.viewStates.isEmpty()
    if (isEmpty) {
        // Scrollable so a pull-to-refresh around the list still works when it's empty.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            emptyListPlaceholder()
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface
                ),
            contentPadding = PaddingValues(
                bottom = 16.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            pagedItems(
                pager = booksPager,
                key = { it.id },
            ) { book ->
                BookItem(
                    book = book,
                    onClick = {
                        onBookClick(book)
                    },
                    bookModifyActions = remember(book, bookListActions) {
                        bookListActions?.let { bookModifyActions ->
                            BookItemActions(
                                onModifyClick = {
                                    bookModifyActions.onModifyClick.invoke(book)
                                },
                                onRemoveClick = {
                                    bookModifyActions.onRemoveClick.invoke(book)
                                }
                            )
                        }
                    },
                )
            }

            pagingAppendSlot(booksPager)
        }
    }
}
