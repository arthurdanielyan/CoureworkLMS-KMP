package com.coursework.lms.domain.bookDetails.di

import com.coursework.lms.domain.bookDetails.usecase.DeleteMyReviewUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetBookDetailsUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetBookReviewsUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetCategories
import com.coursework.lms.domain.bookDetails.usecase.GetLanguages
import com.coursework.lms.domain.bookDetails.usecase.GetMaxReservationDate
import com.coursework.lms.domain.bookDetails.usecase.GetOwners
import com.coursework.lms.domain.bookDetails.usecase.GetReviewSummaryUseCase
import com.coursework.lms.domain.bookDetails.usecase.ReserveBookUseCase
import com.coursework.lms.domain.bookDetails.usecase.SaveMyReviewUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val bookDetailsDomainModule = module {
    factoryOf(::GetBookDetailsUseCase)
    factoryOf(::GetCategories)
    factoryOf(::GetLanguages)
    factoryOf(::GetOwners)
    factoryOf(::ReserveBookUseCase)
    factoryOf(::GetMaxReservationDate)
    factoryOf(::GetBookReviewsUseCase)
    factoryOf(::GetReviewSummaryUseCase)
    factoryOf(::SaveMyReviewUseCase)
    factoryOf(::DeleteMyReviewUseCase)
}
