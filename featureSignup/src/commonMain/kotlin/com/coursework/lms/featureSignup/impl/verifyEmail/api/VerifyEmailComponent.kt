package com.coursework.lms.featureSignup.impl.verifyEmail.api

import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

internal interface VerifyEmailComponent {

    val uiState: StateFlow<VerifyEmailViewState>
    val uiCallbacks: VerifyEmailUiCallbacks

    data class Params(
        val email: String,
    )

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            params: Params,
        ): VerifyEmailComponent
    }
}
