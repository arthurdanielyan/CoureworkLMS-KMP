package com.coursework.lms.featureRecoverPassword.di

import com.coursework.lms.featureRecoverPassword.api.RecoverPasswordRootComponent
import com.coursework.lms.featureRecoverPassword.impl.createNewPassword.api.CreateNewPasswordComponent
import com.coursework.lms.featureRecoverPassword.impl.createNewPassword.impl.CreateNewPasswordComponentImpl
import com.coursework.lms.featureRecoverPassword.impl.root.RecoverPasswordRootComponentImpl
import com.coursework.lms.featureRecoverPassword.impl.verifyCode.api.VerifyCodeComponent
import com.coursework.lms.featureRecoverPassword.impl.verifyCode.impl.VerifyCodeComponentImpl
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api.VerifyPasswordRecoveryComponent
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.impl.VerifyPasswordRecoveryComponentImpl
import org.koin.dsl.module

val recoverPasswordModule = module {
    factory<RecoverPasswordRootComponent.Factory> {
        RecoverPasswordRootComponent.Factory { appComponentContext, params ->
            RecoverPasswordRootComponentImpl(
                appComponentContext = appComponentContext,
                params = params,
                verifyPasswordRecoveryComponentFactory = get(),
                verifyCodeComponentFactory = get(),
                createNewPasswordComponentFactory = get(),
            )
        }
    }

    factory<VerifyPasswordRecoveryComponent.Factory> {
        VerifyPasswordRecoveryComponent.Factory { appComponentContext, params ->
            VerifyPasswordRecoveryComponentImpl(
                appComponentContext = appComponentContext,
                params = params,
            )
        }
    }

    factory<VerifyCodeComponent.Factory> {
        VerifyCodeComponent.Factory { appComponentContext ->
            VerifyCodeComponentImpl(
                appComponentContext = appComponentContext,
            )
        }
    }

    factory<CreateNewPasswordComponent.Factory> {
        CreateNewPasswordComponent.Factory { appComponentContext ->
            CreateNewPasswordComponentImpl(
                appComponentContext = appComponentContext,
            )
        }
    }
}
