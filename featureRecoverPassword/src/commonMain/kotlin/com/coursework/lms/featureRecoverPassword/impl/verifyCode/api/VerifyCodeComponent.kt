package com.coursework.lms.featureRecoverPassword.impl.verifyCode.api

import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

internal interface VerifyCodeComponent {

    val uiState: StateFlow<VerifyCodeViewState>
    val uiCallbacks: VerifyCodeUiCallbacks

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
        ): VerifyCodeComponent
    }
}
