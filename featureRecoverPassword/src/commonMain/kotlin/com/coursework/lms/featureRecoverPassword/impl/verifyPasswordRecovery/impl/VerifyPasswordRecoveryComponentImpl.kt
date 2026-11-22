package com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.resources.invalid_email_message
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.featureRecoverPassword.api.RecoverPasswordScreenConfig
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api.VerifyPasswordRecoveryComponent
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api.VerifyPasswordRecoveryUiCallbacks
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api.VerifyPasswordRecoveryViewState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings

internal class VerifyPasswordRecoveryComponentImpl(
    appComponentContext: AppComponentContext,
    params: VerifyPasswordRecoveryComponent.Params,
) : VerifyPasswordRecoveryComponent,
    VerifyPasswordRecoveryUiCallbacks,
    AppComponentContext by appComponentContext {

    private val initialTimeRemaining = MutableStateFlow(2*60*1000)
    private val emailInput = MutableStateFlow(params.email)

    override val uiState = combine(
        initialTimeRemaining,
        emailInput
    ) { timeRemaining, emailInput ->

        val emailMessageError = StringValue.StringResource(CoreStrings.invalid_email_message)
            .takeIf { emailInput.isNotBlank() && isEmailValid(emailInput).not() }

        VerifyPasswordRecoveryViewState(
            initialTimeRemaining = timeRemaining,
            emailInput = emailInput,
            emailMessageError = emailMessageError,
        )
    }.stateInWhileSubscribed(componentScope, VerifyPasswordRecoveryViewState())

    override val uiCallbacks = this

    private fun isEmailValid(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        return email.matches(emailRegex.toRegex())
    }

    override fun onCodeInput(value: String) {
        emailInput.update { value }
    }

    override fun onNextClick() {
        appRouter.navigate(RecoverPasswordScreenConfig.VerifyCodeConfig)
    }

    override fun onBackClick() {
        appRouter.pop()
    }
}
