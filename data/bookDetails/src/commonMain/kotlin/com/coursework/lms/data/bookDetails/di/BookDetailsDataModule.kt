package com.coursework.lms.data.bookDetails.di

import com.coursework.lms.data.bookDetails.BookDetailsApi
import com.coursework.lms.data.bookDetails.BookDetailsRepositoryImpl
import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import org.koin.dsl.module

val bookDetailsDataModule = module {
    factory {
        BookDetailsApi(
            httpClient = get(),
        )
    }

    single<BookDetailsRepository> {
        BookDetailsRepositoryImpl(
            bookDetailsApi = get(),
        )
    }
}
