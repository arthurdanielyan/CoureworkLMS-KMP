package com.coursework.lms.featureSignup.impl.createAccount.api

import androidx.compose.runtime.Immutable

@Immutable
internal interface CreateAccountUiCallbacks {

    fun onEmailType(value: String)
    fun onFullNameType(value: String)
    fun onPasswordType(value: String)
    fun onPasswordConfirmType(value: String)
    fun onNextClick()
    fun onLoginClick()
}