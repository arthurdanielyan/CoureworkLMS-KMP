package com.coursework.lms.featureRecoverPassword.impl.verifyCode.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.featureRecoverPassword.api.RecoverPasswordScreenConfig
import com.coursework.lms.featureRecoverPassword.impl.verifyCode.api.VerifyCodeComponent
import com.coursework.lms.featureRecoverPassword.impl.verifyCode.api.VerifyCodeUiCallbacks
import com.coursework.lms.featureRecoverPassword.impl.verifyCode.api.VerifyCodeViewState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class VerifyCodeComponentImpl(
    appComponentContext: AppComponentContext,
) : VerifyCodeComponent,
    VerifyCodeUiCallbacks,
    AppComponentContext by appComponentContext {

    private val _uiState = MutableStateFlow(VerifyCodeViewState())
    override val uiState = _uiState.asStateFlow()

    override val uiCallbacks = this

    override fun onBackClick() {
        appRouter.pop()
    }

    override fun onCodeType(value: String) {
        _uiState.update {
            it.copy(codeInput = value)
        }
    }

    override fun onNextClick() {
        appRouter.navigate(RecoverPasswordScreenConfig.CreateNewPasswordConfig)
    }
}
