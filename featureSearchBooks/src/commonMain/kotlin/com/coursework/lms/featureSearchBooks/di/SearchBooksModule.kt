package com.coursework.lms.featureSearchBooks.di

import com.coursework.lms.featureSearchBooks.api.SearchBooksRootComponent
import com.coursework.lms.featureSearchBooks.impl.booksList.api.BooksListComponent
import com.coursework.lms.featureSearchBooks.impl.booksList.impl.BooksListComponentImpl
import com.coursework.lms.featureSearchBooks.impl.root.SearchBooksRootComponentImpl
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersComponent
import com.coursework.lms.featureSearchBooks.impl.searchFilters.impl.SearchFiltersComponentImpl
import com.coursework.lms.featureSearchBooks.impl.searchFilters.impl.mapper.SearchFiltersResultMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val searchBooksModule = module {
    factory<SearchBooksRootComponent.Factory> {
        SearchBooksRootComponent.Factory { appComponentContext ->
            SearchBooksRootComponentImpl(
                appComponentContext = appComponentContext,
                booksListComponentFactory = get(),
                searchFiltersComponentFactory = get(),
            )
        }
    }

    factory<BooksListComponent.Factory> {
        BooksListComponent.Factory { appComponentContext, searchFilters ->
            BooksListComponentImpl(
                appComponentContext = appComponentContext,
                searchFilters = searchFilters,
                getBooksUseCase = get(),
                bookViewStateMapper = get(),
                getUserTypeUseCase = get(),
                snackbarMessageSender = get(),
            )
        }
    }

    factory<SearchFiltersComponent.Factory> {
        SearchFiltersComponent.Factory { appComponentContext, params, onApply ->
            SearchFiltersComponentImpl(
                appComponentContext = appComponentContext,
                params = params,
                onApply = onApply,
                getCategories = get(),
                getLanguages = get(),
                getOwners = get(),
                filterViewStateMapper = get(),
                searchFiltersResultMapper = get(),
            )
        }
    }

    factoryOf(::SearchFiltersResultMapper)
}
