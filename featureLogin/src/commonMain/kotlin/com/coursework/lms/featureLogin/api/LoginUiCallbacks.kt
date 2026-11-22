package com.coursework.lms.featureLogin.api

import androidx.compose.runtime.Immutable

@Immutable
interface LoginUiCallbacks {

    fun onEmailType(value: String)
    fun onPasswordType(value: String)
    fun onLoginClick()
    fun onSignUpClick()
    fun onLoginAsStudentClick()
    fun onLoginAsTeacherClick()
    fun onForgotPasswordClick()
}