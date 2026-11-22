package com.coursework.lms.featureLogin.di

import com.coursework.lms.featureLogin.api.LoginComponent
import com.coursework.lms.featureLogin.impl.LoginComponentImpl
import org.koin.dsl.module

val loginModule = module {
    factory<LoginComponent.Factory> {
        LoginComponent.Factory { appComponentContext, params ->
            LoginComponentImpl(
                appComponentContext = appComponentContext,
                params = params,
                loginUseCase = get(),
                snackbarMessageSender = get(),
            )
        }
    }
}
