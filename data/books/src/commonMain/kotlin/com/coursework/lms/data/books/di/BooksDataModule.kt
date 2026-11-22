package com.coursework.lms.data.books.di

import com.coursework.lms.data.books.BooksApi
import com.coursework.lms.data.books.BooksRepositoryImpl
import com.coursework.lms.domain.books.repository.BooksRepository
import org.koin.core.module.Module
import org.koin.dsl.module

internal expect val downloaderModule: Module

val booksDataModule = module {
    includes(downloaderModule)

    factory {
        BooksApi(
            httpClient = get(),
        )
    }

    single<BooksRepository> {
        BooksRepositoryImpl(
            booksApi = get(),
            downloader = get(),
        )
    }
}
