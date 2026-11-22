package com.coursework.lms.domain.bookDetails.di

import com.coursework.lms.domain.bookDetails.usecase.GetBookDetailsUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetBookRatingDistribution
import com.coursework.lms.domain.bookDetails.usecase.GetBookReviewsUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetCategories
import com.coursework.lms.domain.bookDetails.usecase.GetLanguages
import com.coursework.lms.domain.bookDetails.usecase.GetMaxReservationDate
import com.coursework.lms.domain.bookDetails.usecase.GetTeachers
import com.coursework.lms.domain.bookDetails.usecase.ReserveBookUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val bookDetailsDomainModule = module {
    factoryOf(::GetBookDetailsUseCase)
    factoryOf(::GetCategories)
    factoryOf(::GetLanguages)
    factoryOf(::GetTeachers)
    factoryOf(::ReserveBookUseCase)
    factoryOf(::GetMaxReservationDate)
    factoryOf(::GetBookReviewsUseCase)
    factoryOf(::GetBookRatingDistribution)
}
