package com.coursework.lms.featureRecoverPassword.impl.verifyCode.api

import androidx.compose.runtime.Immutable

@Immutable
internal interface VerifyCodeUiCallbacks {

    fun onBackClick()
    fun onCodeType(value: String)
    fun onNextClick()
}


