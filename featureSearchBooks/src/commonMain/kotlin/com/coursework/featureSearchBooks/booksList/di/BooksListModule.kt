package com.coursework.featureSearchBooks.booksList.di

import com.coursework.featureSearchBooks.booksList.BooksListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val booksListModule = module {
    viewModelOf(::BooksListViewModel)
}
