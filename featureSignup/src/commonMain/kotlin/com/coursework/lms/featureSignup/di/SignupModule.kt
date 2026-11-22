package com.coursework.lms.featureSignup.di

import com.coursework.lms.featureSignup.api.SignupRootComponent
import com.coursework.lms.featureSignup.impl.createAccount.api.CreateAccountComponent
import com.coursework.lms.featureSignup.impl.createAccount.impl.CreateAccountComponentImpl
import com.coursework.lms.featureSignup.impl.root.SignupRootComponentImpl
import com.coursework.lms.featureSignup.impl.verifyEmail.api.VerifyEmailComponent
import com.coursework.lms.featureSignup.impl.verifyEmail.impl.VerifyEmailComponentImpl
import org.koin.dsl.module

val signupModule = module {
    factory<SignupRootComponent.Factory> {
        SignupRootComponent.Factory { appComponentContext ->
            SignupRootComponentImpl(
                appComponentContext = appComponentContext,
                createAccountComponentFactory = get(),
                verifyEmailComponentFactory = get(),
            )
        }
    }

    factory<CreateAccountComponent.Factory> {
        CreateAccountComponent.Factory { appComponentContext ->
            CreateAccountComponentImpl(
                appComponentContext = appComponentContext,
                startRegistrationUseCase = get(),
                snackbarMessageSender = get(),
            )
        }
    }

    factory<VerifyEmailComponent.Factory> {
        VerifyEmailComponent.Factory { appComponentContext, params ->
            VerifyEmailComponentImpl(
                appComponentContext = appComponentContext,
                params = params,
                verifyEmailUseCase = get(),
                resendVerificationCodeUseCase = get(),
                snackbarMessageSender = get(),
            )
        }
    }
}
