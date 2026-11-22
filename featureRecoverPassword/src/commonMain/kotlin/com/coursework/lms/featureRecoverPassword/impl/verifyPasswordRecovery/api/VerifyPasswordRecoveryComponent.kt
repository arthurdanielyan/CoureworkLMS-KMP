package com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api

import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

internal interface VerifyPasswordRecoveryComponent {

    val uiState: StateFlow<VerifyPasswordRecoveryViewState>
    val uiCallbacks: VerifyPasswordRecoveryUiCallbacks

    data class Params(
        val email: String,
    )

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            params: Params,
        ): VerifyPasswordRecoveryComponent
    }
}
