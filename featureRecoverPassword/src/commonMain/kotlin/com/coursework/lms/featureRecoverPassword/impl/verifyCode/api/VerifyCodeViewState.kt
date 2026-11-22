package com.coursework.lms.featureRecoverPassword.impl.verifyCode.api

import androidx.compose.runtime.Immutable

@Immutable
internal data class VerifyCodeViewState(
    val codeInput: String = "",
) {
    val isNextButtonEnabled: Boolean = codeInput.isNotBlank()
}


