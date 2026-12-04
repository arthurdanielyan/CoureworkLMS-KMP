package com.coursework.lms.data.books.di

import com.coursework.lms.data.books.BooksApi
import com.coursework.lms.data.books.BooksRepositoryImpl
import com.coursework.lms.data.books.mapper.BookMapper
import com.coursework.lms.data.books.mapper.BooksQueryMapper
import com.coursework.lms.domain.books.repository.BooksRepository
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

internal expect val downloaderModule: Module

val booksDataModule = module {
    includes(downloaderModule)

    factory {
        BooksApi(
            httpClient = get(),
        )
    }

    factory { BookMapper() }
    factoryOf(::BooksQueryMapper)

    single<BooksRepository> {
        BooksRepositoryImpl(
            booksApi = get(),
            downloader = get(),
            bookMapper = get(),
            booksQueryMapper = get(),
        )
    }
}
