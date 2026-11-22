package com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api

import androidx.compose.runtime.Immutable

@Immutable
internal interface VerifyPasswordRecoveryUiCallbacks {

    fun onCodeInput(value: String)
    fun onNextClick()
    fun onBackClick()
}