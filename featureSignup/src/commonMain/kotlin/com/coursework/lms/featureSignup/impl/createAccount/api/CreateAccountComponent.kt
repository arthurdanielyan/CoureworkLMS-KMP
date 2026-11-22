package com.coursework.lms.featureSignup.impl.createAccount.api

import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

internal interface CreateAccountComponent {

    val uiState: StateFlow<CreateAccountViewState>
    val uiCallbacks: CreateAccountUiCallbacks

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): CreateAccountComponent
    }
}
