package com.coursework.lms.featureRecoverPassword.impl.createNewPassword.api

import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

internal interface CreateNewPasswordComponent {

    val uiState: StateFlow<CreateNewPasswordViewState>
    val uiCallbacks: CreateNewPasswordUiCallbacks

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
        ): CreateNewPasswordComponent
    }
}
