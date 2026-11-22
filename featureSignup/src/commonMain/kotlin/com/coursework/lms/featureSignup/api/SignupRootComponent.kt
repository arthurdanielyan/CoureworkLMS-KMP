package com.coursework.lms.featureSignup.api

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import com.coursework.lms.core.decompose.AppComponentContext

interface SignupRootComponent : BackHandlerOwner {

    val childStack: Value<ChildStack<SignupScreenConfig, Any>>

    fun onBackClicked()

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): SignupRootComponent
    }
}
