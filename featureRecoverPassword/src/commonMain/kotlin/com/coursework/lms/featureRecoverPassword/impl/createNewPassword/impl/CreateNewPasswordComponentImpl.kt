package com.coursework.lms.featureRecoverPassword.impl.createNewPassword.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.featureRecoverPassword.impl.createNewPassword.api.CreateNewPasswordComponent
import com.coursework.lms.featureRecoverPassword.impl.createNewPassword.api.CreateNewPasswordUiCallbacks
import com.coursework.lms.featureRecoverPassword.impl.createNewPassword.api.CreateNewPasswordViewState
import com.coursework.lms.root.api.RootScreenConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

internal class CreateNewPasswordComponentImpl(
    appComponentContext: AppComponentContext,
) : CreateNewPasswordComponent,
    CreateNewPasswordUiCallbacks,
    AppComponentContext by appComponentContext {

    private val passwordInput = MutableStateFlow("")
    private val passwordConfirmInput = MutableStateFlow("")

    override val uiState = combine(
        passwordInput,
        passwordConfirmInput,
    ) { passwordInput, passwordConfirmInput ->
        CreateNewPasswordViewState(
            passwordInput = passwordInput,
            passwordConfirmInput = passwordConfirmInput,
        )
    }.stateInWhileSubscribed(componentScope, CreateNewPasswordViewState())

    override val uiCallbacks = this

    override fun onPasswordType(value: String) {
        passwordInput.update { value }
    }

    override fun onPasswordConfirmType(value: String) {
        passwordConfirmInput.update { value }
    }

    override fun onBackClick() {
        appRouter.pop()
    }

    override fun onNextClick() {
        // TODO: integrate with reset password use case once available
        appRouter.navigate(RootScreenConfig.LoginConfig())
    }
}
