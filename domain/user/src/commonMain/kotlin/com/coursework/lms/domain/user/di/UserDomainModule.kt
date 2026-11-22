package com.coursework.lms.domain.user.di

import com.coursework.lms.domain.user.usecase.GetUserTypeUseCase
import com.coursework.lms.domain.user.usecase.RefreshUserTypeUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val userDomainModule = module {
    factoryOf(::GetUserTypeUseCase)
    factoryOf(::RefreshUserTypeUseCase)
}
