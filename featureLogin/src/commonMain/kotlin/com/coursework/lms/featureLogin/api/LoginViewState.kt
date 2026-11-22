package com.coursework.lms.featureLogin.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.viewState.StringValue

@Immutable
data class LoginViewState(
    val emailInput: String = "",
    val passwordInput: String = "",
    val emailErrorMessage: StringValue? = null,
    val isLoading: Boolean = false,
) {

    val isEmailInputError = emailErrorMessage != null

    val isLoginButtonEnabled = emailInput.isNotBlank()
            && passwordInput.isNotEmpty()
            && isEmailInputError.not()
}