package com.coursework.lms.domain.books.di

import com.coursework.lms.domain.books.usecase.DownloadPdfUseCase
import com.coursework.lms.domain.books.usecase.GetBooksUseCase
import com.coursework.lms.domain.books.usecase.GetMyAddedBooks
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val booksDomainModule = module {
    factoryOf(::GetBooksUseCase)
    factoryOf(::DownloadPdfUseCase)
    factoryOf(::GetMyAddedBooks)
}
