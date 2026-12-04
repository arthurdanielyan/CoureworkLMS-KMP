package com.coursework.lms.data.user.di

import com.coursework.lms.data.user.UserApi
import com.coursework.lms.data.user.UserRepositoryImpl
import com.coursework.lms.data.user.mapper.AccountMapper
import com.coursework.lms.data.user.mapper.UserTypeMapper
import com.coursework.lms.domain.user.repository.UserRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val userDataModule = module {
    factory {
        UserApi(
            httpClient = get(),
        )
    }

    factoryOf(::UserTypeMapper)
    factoryOf(::AccountMapper)

    single<UserRepository> {
        UserRepositoryImpl(
            userApi = get(),
            userTypeMapper = get(),
            accountMapper = get(),
            tokenStore = get(),
        )
    }
}
