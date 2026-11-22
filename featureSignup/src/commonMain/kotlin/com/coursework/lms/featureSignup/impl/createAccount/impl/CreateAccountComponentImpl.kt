package com.coursework.lms.featureSignup.impl.createAccount.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.resources.invalid_email_message
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.auth.usecase.StartRegistrationUseCase
import com.coursework.lms.featureSignup.api.SignupScreenConfig
import com.coursework.lms.featureSignup.impl.createAccount.api.CreateAccountComponent
import com.coursework.lms.featureSignup.impl.createAccount.api.CreateAccountUiCallbacks
import com.coursework.lms.featureSignup.impl.createAccount.api.CreateAccountViewState
import com.coursework.lms.root.api.RootScreenConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings

internal class CreateAccountComponentImpl(
    appComponentContext: AppComponentContext,
    private val startRegistrationUseCase: StartRegistrationUseCase,
    private val snackbarMessageSender: SnackbarMessageSender,
) : CreateAccountComponent,
    CreateAccountUiCallbacks,
    AppComponentContext by appComponentContext {

    private val emailInput = MutableStateFlow("")
    private val fullNameInput = MutableStateFlow("")
    private val passwordInput = MutableStateFlow("")
    private val passwordConfirmInput = MutableStateFlow("")
    private val isLoading = MutableStateFlow(false)

    override val uiState = combine(
        emailInput,
        fullNameInput,
        passwordInput,
        passwordConfirmInput,
        isLoading,
    ) { emailInput, fullNameInput, passwordInput, passwordConfirmInput, isLoading ->

        val emailMessageError = StringValue.StringResource(CoreStrings.invalid_email_message)
            .takeIf { emailInput.isNotBlank() && isEmailValid(emailInput).not() }

        CreateAccountViewState(
            emailInput = emailInput,
            emailErrorMessage = emailMessageError,
            fullNameInput = fullNameInput,
            passwordInput = passwordInput,
            passwordConfirmInput = passwordConfirmInput,
            isLoading = isLoading,
        )
    }.stateInWhileSubscribed(componentScope, CreateAccountViewState())

    override val uiCallbacks = this

    private fun isEmailValid(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        return email.trim().matches(emailRegex.toRegex())
    }

    override fun onEmailType(value: String) {
        emailInput.update { value }
    }

    override fun onFullNameType(value: String) {
        fullNameInput.update { value }
    }

    override fun onPasswordType(value: String) {
        passwordInput.update { value }
    }

    override fun onPasswordConfirmType(value: String) {
        passwordConfirmInput.update { value }
    }

    override fun onNextClick() {
        if (isLoading.value) return
        val email = emailInput.value.trim()
        componentScope.launch {
            isLoading.value = true
            startRegistrationUseCase(
                email = email,
                fullName = fullNameInput.value.trim(),
                password = passwordInput.value,
            ).onSuccess {
                appRouter.navigate(SignupScreenConfig.VerifyEmailConfig(email = email))
            }.onFailure { error ->
                snackbarMessageSender.sendSnackbarMessage(error.toErrorMessage())
            }
            isLoading.value = false
        }
    }

    override fun onLoginClick() {
        appRouter.navigate(RootScreenConfig.LoginConfig())
    }
}
