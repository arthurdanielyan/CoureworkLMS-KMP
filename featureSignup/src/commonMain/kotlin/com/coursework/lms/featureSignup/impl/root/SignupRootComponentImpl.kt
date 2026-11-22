package com.coursework.lms.featureSignup.impl.root

import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.decompose.appChildStack
import com.coursework.lms.featureSignup.api.SignupRootComponent
import com.coursework.lms.featureSignup.api.SignupScreenConfig
import com.coursework.lms.featureSignup.impl.createAccount.api.CreateAccountComponent
import com.coursework.lms.featureSignup.impl.verifyEmail.api.VerifyEmailComponent

internal class SignupRootComponentImpl(
    appComponentContext: AppComponentContext,
    createAccountComponentFactory: CreateAccountComponent.Factory,
    verifyEmailComponentFactory: VerifyEmailComponent.Factory,
) : SignupRootComponent, AppComponentContext by appComponentContext {

    private val stackNavigation = StackNavigation<SignupScreenConfig>()

    override val childStack = appChildStack(
        source = stackNavigation,
        serializer = SignupScreenConfig.serializer(),
        initialConfiguration = SignupScreenConfig.CreateAccountConfig,
        childFactory = { config, childContext ->
            when (config) {
                SignupScreenConfig.CreateAccountConfig -> createAccountComponentFactory(
                    appComponentContext = childContext,
                )

                is SignupScreenConfig.VerifyEmailConfig -> verifyEmailComponentFactory(
                    appComponentContext = childContext,
                    params = VerifyEmailComponent.Params(
                        email = config.email,
                    ),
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
