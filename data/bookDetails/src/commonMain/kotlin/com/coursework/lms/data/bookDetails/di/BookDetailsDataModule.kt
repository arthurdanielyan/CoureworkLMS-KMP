package com.coursework.lms.data.bookDetails.di

import com.coursework.lms.data.bookDetails.DummyBookDetailsRepository
import com.coursework.lms.data.bookDetails.mapper.NamedItemResponseMapper
import com.coursework.lms.data.bookDetails.mapper.ReserveBookResponseMapper
import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val bookDetailsDataModule = module {
    single<BookDetailsRepository> {
        DummyBookDetailsRepository(
            namedItemResponseMapper = get(),
            reserveBookResponseMapper = get(),
        )
    }

    factoryOf(::NamedItemResponseMapper)
    factoryOf(::ReserveBookResponseMapper)
}
