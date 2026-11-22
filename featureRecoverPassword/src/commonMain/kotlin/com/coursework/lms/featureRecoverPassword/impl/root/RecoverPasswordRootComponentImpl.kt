package com.coursework.lms.featureRecoverPassword.impl.root

import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.decompose.appChildStack
import com.coursework.lms.featureRecoverPassword.api.RecoverPasswordRootComponent
import com.coursework.lms.featureRecoverPassword.api.RecoverPasswordScreenConfig
import com.coursework.lms.featureRecoverPassword.impl.createNewPassword.api.CreateNewPasswordComponent
import com.coursework.lms.featureRecoverPassword.impl.verifyCode.api.VerifyCodeComponent
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api.VerifyPasswordRecoveryComponent

internal class RecoverPasswordRootComponentImpl(
    appComponentContext: AppComponentContext,
    params: RecoverPasswordRootComponent.Params,
    verifyPasswordRecoveryComponentFactory: VerifyPasswordRecoveryComponent.Factory,
    verifyCodeComponentFactory: VerifyCodeComponent.Factory,
    createNewPasswordComponentFactory: CreateNewPasswordComponent.Factory,
) : RecoverPasswordRootComponent, AppComponentContext by appComponentContext {

    private val stackNavigation = StackNavigation<RecoverPasswordScreenConfig>()

    override val childStack = appChildStack(
        source = stackNavigation,
        serializer = RecoverPasswordScreenConfig.serializer(),
        initialConfiguration = RecoverPasswordScreenConfig.VerifyPasswordRecoveryConfig(
            email = params.email,
        ),
        childFactory = { config, childContext ->
            when (config) {
                is RecoverPasswordScreenConfig.VerifyPasswordRecoveryConfig ->
                    verifyPasswordRecoveryComponentFactory(
                        appComponentContext = childContext,
                        params = VerifyPasswordRecoveryComponent.Params(
                            email = config.email,
                        ),
                    )

                RecoverPasswordScreenConfig.VerifyCodeConfig -> verifyCodeComponentFactory(
                    appComponentContext = childContext,
                )

                RecoverPasswordScreenConfig.CreateNewPasswordConfig -> createNewPasswordComponentFactory(
                    appComponentContext = childContext,
                )
            }
        },
        onNavigate = { config, onComplete ->
            stackNavigation.pushNew(config, onComplete)
        },
        onPop = { onComplete ->
            stackNavigation.pop(onComplete)
        },
    )

    override fun onBackClicked() {
        stackNavigation.pop()
    }
}
