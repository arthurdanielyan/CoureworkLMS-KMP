package com.coursework.lms.featureRecoverPassword.impl.createNewPassword.api

import androidx.compose.runtime.Immutable

@Immutable
internal interface CreateNewPasswordUiCallbacks {

    fun onPasswordType(value: String)
    fun onPasswordConfirmType(value: String)
    fun onBackClick()
    fun onNextClick()
}