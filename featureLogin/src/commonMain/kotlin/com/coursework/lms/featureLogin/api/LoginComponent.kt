package com.coursework.lms.featureLogin.api

import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

interface LoginComponent {

    val uiState: StateFlow<LoginViewState>
    val uiCallbacks: LoginUiCallbacks

    data class Params(
        val isSessionExpired: Boolean,
    )

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            params: Params,
        ): LoginComponent
    }
}
