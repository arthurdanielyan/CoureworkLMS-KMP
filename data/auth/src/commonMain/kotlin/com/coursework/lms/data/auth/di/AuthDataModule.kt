package com.coursework.lms.data.auth.di

import com.coursework.lms.data.auth.AuthApi
import com.coursework.lms.data.auth.AuthRepositoryImpl
import com.coursework.lms.domain.auth.repository.AuthRepository
import com.coursework.lms.network.NO_AUTH_CLIENT
import org.koin.core.qualifier.named
import org.koin.dsl.module

val authDataModule = module {
    factory {
        AuthApi(
            httpClient = get(named(NO_AUTH_CLIENT)),
        )
    }

    single<AuthRepository> {
        AuthRepositoryImpl(
            authApi = get(),
            tokenStore = get(),
            authTokenCache = get(),
        )
    }
}
