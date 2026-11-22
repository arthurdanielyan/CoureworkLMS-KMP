package com.coursework.lms.featureSignup.impl.verifyEmail.api

import androidx.compose.runtime.Immutable

@Immutable
internal interface VerifyEmailUiCallbacks {

    fun onBackClick()
    fun onCodeType(value: String)
    fun onRegisterClick()
    fun onResendClick()
}