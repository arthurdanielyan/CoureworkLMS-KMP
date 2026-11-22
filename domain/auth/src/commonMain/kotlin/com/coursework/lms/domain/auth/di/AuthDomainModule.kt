package com.coursework.lms.domain.auth.di

import com.coursework.lms.domain.auth.AuthEventBus
import com.coursework.lms.domain.auth.usecase.IsAuthenticatedUseCase
import com.coursework.lms.domain.auth.usecase.LoginUseCase
import com.coursework.lms.domain.auth.usecase.LogoutUseCase
import com.coursework.lms.domain.auth.usecase.ResendVerificationCodeUseCase
import com.coursework.lms.domain.auth.usecase.StartRegistrationUseCase
import com.coursework.lms.domain.auth.usecase.VerifyEmailUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val authDomainModule = module {
    singleOf(::AuthEventBus)

    factoryOf(::LoginUseCase)
    factoryOf(::StartRegistrationUseCase)
    factoryOf(::ResendVerificationCodeUseCase)
    factoryOf(::VerifyEmailUseCase)
    factoryOf(::IsAuthenticatedUseCase)
    factoryOf(::LogoutUseCase)
}
