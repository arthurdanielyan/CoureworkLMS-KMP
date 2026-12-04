package com.coursework.lms.root.impl.di

import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.ui.snackbar.SnackbarMessageReceiver
import com.coursework.lms.root.api.RootComponent
import com.coursework.lms.root.impl.RootComponentImpl
import com.coursework.lms.root.impl.snackbar.SnackbarMessageHandler
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.binds
import org.koin.dsl.module

val rootModule = module {
    factory<RootComponent.Factory> {
        RootComponent.Factory { appComponentContext ->
            RootComponentImpl(
                appComponentContext = appComponentContext,
                isAuthenticatedUseCase = get(),
                refreshUserTypeUseCase = get(),
                logoutUseCase = get(),
                authEventBus = get(),
                loginComponentFactory = get(),
                signupRootComponentFactory = get(),
                recoverPasswordRootComponentFactory = get(),
                mainComponentFactory = get(),
                bookDetailsRootComponentFactory = get(),
                editBookComponentFactory = get(),
                notificationsComponentFactory = get(),
            )
        }
    }

    singleOf(::SnackbarMessageHandler) binds
            arrayOf(SnackbarMessageSender::class, SnackbarMessageReceiver::class)
}
