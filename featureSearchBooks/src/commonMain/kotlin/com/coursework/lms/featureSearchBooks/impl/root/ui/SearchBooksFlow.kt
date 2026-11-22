package com.coursework.lms.featureSearchBooks.impl.root.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.coursework.lms.core.decompose.rememberAppStackAnimation
import com.coursework.lms.featureSearchBooks.api.SearchBooksRootComponent
import com.coursework.lms.featureSearchBooks.impl.booksList.api.BooksListComponent
import com.coursework.lms.featureSearchBooks.impl.booksList.ui.BooksListScreen
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersComponent
import com.coursework.lms.featureSearchBooks.impl.searchFilters.ui.SearchFiltersScreen

@Composable
fun SearchBooksFlow(
    component: SearchBooksRootComponent,
    header: @Composable () -> Unit = {},
) {
    val stack by component.childStack.subscribeAsState()

    Children(
        modifier = Modifier.fillMaxSize(),
        stack = stack,
        animation = rememberAppStackAnimation(
            stack = stack,
            backHandler = component.backHandler,
            onBack = component::onBackClicked,
        ),
    ) {
        when (val child = it.instance) {
            is BooksListComponent -> BooksListScreen(child, header)
            is SearchFiltersComponent -> SearchFiltersScreen(child)
        }
    }
}
