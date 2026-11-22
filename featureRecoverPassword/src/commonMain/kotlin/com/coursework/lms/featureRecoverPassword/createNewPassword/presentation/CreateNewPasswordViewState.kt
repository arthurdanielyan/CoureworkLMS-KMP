package com.coursework.lms.featureRecoverPassword.createNewPassword.presentation

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.password.PasswordRulesState
import com.coursework.lms.core.presentation.password.passwordsMismatch
import com.coursework.lms.core.presentation.password.validatePasswordRules

@Immutable
data class CreateNewPasswordViewState(
    val passwordInput: String = "",
    val passwordConfirmInput: String = "",
) {

    val passwordRulesState: PasswordRulesState
        get() = validatePasswordRules(passwordInput)

    val isPasswordError: Boolean = passwordRulesState.isPasswordError

    val passwordsMatchError: Boolean = passwordsMismatch(passwordInput, passwordConfirmInput)

    val isNextButtonEnabled = passwordInput.isNotEmpty()
            && passwordConfirmInput.isNotEmpty()
            && isPasswordError.not()
            && passwordsMatchError.not()
}