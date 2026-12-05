package com.coursework.lms.featureSearchBooks.impl.booksList.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.paging.toDataLoadingState
import com.coursework.lms.core.ui.IconButton
import com.coursework.lms.core.ui.PullToRefresh
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.ui.BookList
import com.coursework.lms.featureSearchBooks.impl.booksList.api.BooksListComponent
import com.coursework.lms.featureSearchBooks.impl.booksList.api.BooksListUiCallbacks
import com.coursework.lms.featureSearchBooks.impl.booksList.api.BooksListViewState
import com.coursework.lms.core.ui.resources.ic_close
import lms.featuresearchbooks.generated.resources.ic_filters
import lms.featuresearchbooks.generated.resources.no_books_found
import lms.featuresearchbooks.generated.resources.search_books
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import com.coursework.lms.core.ui.resources.Res.drawable as CoreDrawables
import lms.featuresearchbooks.generated.resources.Res.drawable as Drawables
import lms.featuresearchbooks.generated.resources.Res.string as Strings

@Composable
internal fun BooksListScreen(
    component: BooksListComponent,
    header: @Composable () -> Unit,
) {
    val state by component.uiState.collectAsState()

    BooksListScreen(
        state = state,
        booksPager = component.booksPager,
        callbacks = component.uiCallbacks,
        header = header,
    )
}

@Composable
private fun BooksListScreen(
    state: BooksListViewState,
    booksPager: Pager<*, BookViewState>,
    callbacks: BooksListUiCallbacks,
    header: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        header()
        TextField(
            value = state.searchInput,
            onValueChange = callbacks::onSearchQueryType,
            label = stringResource(Strings.search_books),
            trailingIcon = {
                SearchFieldTrailingContent(
                    onClearQueryClick = { callbacks.onSearchQueryType("") },
                    onSearchFiltersClick = callbacks::onSearchFiltersClick
                )
            },
        )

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
                BookList(
                    booksPager = booksPager,
                    onBookClick = callbacks::onBookClick,
                    emptyListPlaceholder = {
                        NoBooksFoundView()
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchFieldTrailingContent(
    onClearQueryClick: () -> Unit,
    onSearchFiltersClick: () -> Unit,
) {
    Row(
        modifier = Modifier.padding(end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            imageVector = vectorResource(CoreDrawables.ic_close),
            onClick = onClearQueryClick,
            contentDescription = "Clear input"
        )
        IconButton(
            imageVector = vectorResource(Drawables.ic_filters),
            onClick = onSearchFiltersClick,
            contentDescription = "Search filters"
        )
    }
}

@Composable
private fun NoBooksFoundView() {
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(Strings.no_books_found),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineLarge,
        )
    }
}
