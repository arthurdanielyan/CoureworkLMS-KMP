package com.coursework.lms.featureRecoverPassword.api

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import com.coursework.lms.core.decompose.AppComponentContext

interface RecoverPasswordRootComponent : BackHandlerOwner {

    val childStack: Value<ChildStack<RecoverPasswordScreenConfig, Any>>

    fun onBackClicked()

    data class Params(
        val email: String,
    )

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            params: Params,
        ): RecoverPasswordRootComponent
    }
}
