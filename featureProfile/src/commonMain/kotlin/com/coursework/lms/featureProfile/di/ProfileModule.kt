package com.coursework.lms.featureProfile.di

import com.coursework.lms.featureProfile.api.ProfileComponent
import com.coursework.lms.featureProfile.impl.ProfileComponentImpl
import com.coursework.lms.featureProfile.impl.mapper.AccountViewStateMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val profileModule = module {
    factory<ProfileComponent.Factory> {
        ProfileComponent.Factory { appComponentContext ->
            ProfileComponentImpl(
                appComponentContext = appComponentContext,
                getAccountUseCase = get(),
                changeNameUseCase = get(),
                changePasswordUseCase = get(),
                logoutUseCase = get(),
                accountViewStateMapper = get(),
                snackbarMessageSender = get(),
            )
        }
    }

    factoryOf(::AccountViewStateMapper)
}
