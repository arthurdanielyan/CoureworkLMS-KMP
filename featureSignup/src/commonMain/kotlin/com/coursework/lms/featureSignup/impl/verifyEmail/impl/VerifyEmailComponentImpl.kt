package com.coursework.lms.featureSignup.impl.verifyEmail.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.domain.auth.usecase.ResendVerificationCodeUseCase
import com.coursework.lms.domain.auth.usecase.VerifyEmailUseCase
import com.coursework.lms.featureSignup.impl.verifyEmail.api.VerifyEmailComponent
import com.coursework.lms.featureSignup.impl.verifyEmail.api.VerifyEmailUiCallbacks
import com.coursework.lms.featureSignup.impl.verifyEmail.api.VerifyEmailViewState
import com.coursework.lms.root.api.RootScreenConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featuresignup.generated.resources.code_resent
import lms.featuresignup.generated.resources.Res.string as Strings

internal class VerifyEmailComponentImpl(
    appComponentContext: AppComponentContext,
    params: VerifyEmailComponent.Params,
    private val verifyEmailUseCase: VerifyEmailUseCase,
    private val resendVerificationCodeUseCase: ResendVerificationCodeUseCase,
    private val snackbarMessageSender: SnackbarMessageSender,
) : VerifyEmailComponent,
    VerifyEmailUiCallbacks,
    AppComponentContext by appComponentContext {

    private val email = params.email

    private val _uiState = MutableStateFlow(VerifyEmailViewState())
    override val uiState = _uiState.asStateFlow()

    override val uiCallbacks = this

    override fun onBackClick() {
        appRouter.pop()
    }

    override fun onCodeType(value: String) {
        val code = value.filter { it.isDigit() }.take(VerifyEmailViewState.CODE_LENGTH)
        _uiState.update {
            it.copy(
                codeInput = code
            )
        }
    }

    override fun onRegisterClick() {
        if (_uiState.value.isBusy) return
        componentScope.launch {
            _uiState.update { it.copy(isRegistering = true) }
            verifyEmailUseCase(
                email = email,
                code = _uiState.value.codeInput,
            ).onSuccess {
                appRouter.navigate(RootScreenConfig.MainConfig)
            }.onFailure { error ->
                snackbarMessageSender.sendSnackbarMessage(error.toErrorMessage())
            }
            _uiState.update { it.copy(isRegistering = false) }
        }
    }

    override fun onResendClick() {
        if (_uiState.value.isBusy) return
        componentScope.launch {
            _uiState.update { it.copy(isResending = true) }
            resendVerificationCodeUseCase(email)
                .onSuccess {
                    snackbarMessageSender.sendSnackbarMessage(StringValue.StringResource(Strings.code_resent))
                }
                .onFailure { error ->
                    snackbarMessageSender.sendSnackbarMessage(error.toErrorMessage())
                }
            _uiState.update { it.copy(isResending = false) }
        }
    }
}
