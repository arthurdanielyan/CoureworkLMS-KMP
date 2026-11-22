package com.coursework.lms.featureSearchBooks.impl.root

import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.decompose.appChildStack
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.featureSearchBooks.api.SearchBooksRootComponent
import com.coursework.lms.featureSearchBooks.api.SearchBooksScreenConfig
import com.coursework.lms.featureSearchBooks.impl.booksList.api.BooksListComponent
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class SearchBooksRootComponentImpl(
    appComponentContext: AppComponentContext,
    booksListComponentFactory: BooksListComponent.Factory,
    searchFiltersComponentFactory: SearchFiltersComponent.Factory,
) : SearchBooksRootComponent, AppComponentContext by appComponentContext {

    private val searchFilters = MutableStateFlow(SearchFilters())

    private val stackNavigation = StackNavigation<SearchBooksScreenConfig>()

    override val childStack = appChildStack(
        source = stackNavigation,
        serializer = SearchBooksScreenConfig.serializer(),
        initialConfiguration = SearchBooksScreenConfig.BooksListConfig,
        childFactory = { config, childContext ->
            when (config) {
                SearchBooksScreenConfig.BooksListConfig -> booksListComponentFactory(
                    appComponentContext = childContext,
                    searchFilters = searchFilters.asStateFlow(),
                )

                SearchBooksScreenConfig.SearchFiltersConfig -> searchFiltersComponentFactory(
                    appComponentContext = childContext,
                    params = SearchFiltersComponent.Params(
                        initialFilters = searchFilters.value,
                    ),
                    onApply = { filters -> searchFilters.value = filters },
                )
            }
        },
        onNavigate = { config, onComplete ->
            stackNavigation.pushNew(config, onComplete)
        },
        onPop = { onComplete ->
            stackNavigation.pop(onComplete)
        },
    )

    override fun onBackClicked() {
        stackNavigation.pop()
    }
}
