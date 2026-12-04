package com.coursework.lms.data.bookDetails.di

import com.coursework.lms.data.bookDetails.BookDetailsApi
import com.coursework.lms.data.bookDetails.BookDetailsRepositoryImpl
import com.coursework.lms.data.bookDetails.mapper.BookDetailsMapper
import com.coursework.lms.data.bookDetails.mapper.BookReviewMapper
import com.coursework.lms.data.bookDetails.mapper.ReviewSummaryMapper
import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val bookDetailsDataModule = module {
    factory {
        BookDetailsApi(
            httpClient = get(),
        )
    }

    factory { BookDetailsMapper(namedItemMapper = get()) }
    factoryOf(::BookReviewMapper)
    factoryOf(::ReviewSummaryMapper)

    single<BookDetailsRepository> {
        BookDetailsRepositoryImpl(
            bookDetailsApi = get(),
            namedItemMapper = get(),
            bookDetailsMapper = get(),
            bookReviewMapper = get(),
            reviewSummaryMapper = get(),
        )
    }
}
