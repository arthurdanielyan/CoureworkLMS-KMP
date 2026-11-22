package com.coursework.featureFavorites.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.books.ui.BookList
import com.coursework.lms.core.presentation.paging.toDataLoadingState
import com.coursework.featureFavorites.presentation.FavouritesUiCallbacks
import com.coursework.featureFavorites.presentation.FavouritesViewModel
import com.coursework.featureFavorites.presentation.FavouritesViewState
import lms.featurefavorites.generated.resources.no_favourites
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import lms.featurefavorites.generated.resources.Res.string as Strings

@Composable
fun FavouritesScreen() {
    val viewModel = koinViewModel<FavouritesViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val callbacks: FavouritesUiCallbacks = viewModel

    FavouritesScreen(
        state = state,
        booksPager = viewModel.booksPager,
        callbacks = callbacks
    )
}

@Composable
private fun FavouritesScreen(
    state: FavouritesViewState,
    booksPager: Pager<*, BookViewState>,
    callbacks: FavouritesUiCallbacks
) {
    LoadingStatePresenter(
        modifier = Modifier
            .fillMaxSize(),
        dataLoadingState = booksPager.initialLoadState.toDataLoadingState(),
        onRefresh = callbacks::onRefresh,
    ) {
        FavouritesContent(
            callbacks = callbacks,
            booksPager = booksPager,
        )
    }
}

@Composable
private fun FavouritesContent(
    callbacks: FavouritesUiCallbacks,
    booksPager: Pager<*, BookViewState>,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookList(
            booksPager = booksPager,
            onBookClick = callbacks::onBookClick,
            emptyListPlaceholder = {
                NoFavorites()
            },
        )
    }

}

@Composable
private fun NoFavorites() {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Text(
            text = stringResource(Strings.no_favourites),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
