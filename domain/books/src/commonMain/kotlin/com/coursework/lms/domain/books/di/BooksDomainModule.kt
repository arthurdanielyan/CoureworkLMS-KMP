package com.coursework.lms.domain.books.di

import com.coursework.lms.domain.books.usecase.DeleteBookUseCase
import com.coursework.lms.domain.books.usecase.DownloadPdfUseCase
import com.coursework.lms.domain.books.usecase.OpenDownloadedFileUseCase
import com.coursework.lms.domain.books.usecase.SaveBookUseCase
import com.coursework.lms.domain.books.usecase.SearchAuthorsUseCase
import com.coursework.lms.domain.books.usecase.GetBooksUseCase
import com.coursework.lms.domain.books.usecase.GetFavouritesUseCase
import com.coursework.lms.domain.books.usecase.GetMyBooksUseCase
import com.coursework.lms.domain.books.usecase.SetFavouriteUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val booksDomainModule = module {
    factoryOf(::GetBooksUseCase)
    factoryOf(::DownloadPdfUseCase)
    factoryOf(::OpenDownloadedFileUseCase)
    factoryOf(::GetMyBooksUseCase)
    factoryOf(::GetFavouritesUseCase)
    factoryOf(::SetFavouriteUseCase)
    factoryOf(::SaveBookUseCase)
    factoryOf(::DeleteBookUseCase)
    factoryOf(::SearchAuthorsUseCase)
}
