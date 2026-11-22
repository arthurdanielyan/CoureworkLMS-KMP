package com.coursework.lms.featureLogin.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.resources.invalid_email_message
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.auth.usecase.LoginUseCase
import com.coursework.lms.featureLogin.api.LoginComponent
import com.coursework.lms.featureLogin.api.LoginUiCallbacks
import com.coursework.lms.featureLogin.api.LoginViewState
import com.coursework.lms.root.api.RootScreenConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featurelogin.generated.resources.session_expired
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings
import lms.featurelogin.generated.resources.Res.string as Strings

internal class LoginComponentImpl(
    appComponentContext: AppComponentContext,
    params: LoginComponent.Params,
    private val loginUseCase: LoginUseCase,
    private val snackbarMessageSender: SnackbarMessageSender,
) : LoginComponent,
    LoginUiCallbacks,
    AppComponentContext by appComponentContext {

    private val emailInput = MutableStateFlow("")
    private val passwordInput = MutableStateFlow("")
    private val isLoading = MutableStateFlow(false)

    override val uiState = combine(
        emailInput,
        passwordInput,
        isLoading,
    ) { emailInput, passwordInput, isLoading ->

        val emailMessageError = StringValue.StringResource(CoreStrings.invalid_email_message)
            .takeIf { emailInput.isNotBlank() && isEmailValid(emailInput).not() }

        LoginViewState(
            emailInput = emailInput,
            passwordInput = passwordInput,
            emailErrorMessage = emailMessageError,
            isLoading = isLoading,
        )
    }.stateInWhileSubscribed(componentScope, LoginViewState())

    override val uiCallbacks = this

    init {
        if (params.isSessionExpired) {
            snackbarMessageSender.sendSnackbarMessage(StringValue.StringResource(Strings.session_expired))
        }
    }

    private fun isEmailValid(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        return email.trim().matches(emailRegex.toRegex())
    }

    override fun onEmailType(value: String) {
        emailInput.update { value }
    }

    override fun onPasswordType(value: String) {
        passwordInput.update { value }
    }

    override fun onLoginClick() {
        if (isLoading.value) return
        componentScope.launch {
            isLoading.value = true
            loginUseCase(
                email = emailInput.value.trim(),
                password = passwordInput.value,
            ).onSuccess {
                appRouter.navigate(RootScreenConfig.MainConfig)
            }.onFailure { error ->
                snackbarMessageSender.sendSnackbarMessage(error.toErrorMessage())
            }
            isLoading.value = false
        }
    }

    override fun onSignUpClick() {
        appRouter.navigate(RootScreenConfig.SignupConfig)
    }

    override fun onLoginAsStudentClick() {
        // For Testing
        // TODO: Not yet implemented
    }

    override fun onLoginAsTeacherClick() {
        // For Testing
        appRouter.navigate(RootScreenConfig.MainConfig)
    }

    override fun onForgotPasswordClick() {
        appRouter.navigate(
            RootScreenConfig.RecoverPasswordConfig(
                email = emailInput.value
            )
        )
    }
}
