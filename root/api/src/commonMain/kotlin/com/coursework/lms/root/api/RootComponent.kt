package com.coursework.lms.root.api

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

interface RootComponent : BackHandlerOwner {

    val uiState: StateFlow<RootViewState>
    val childStack: Value<ChildStack<RootScreenConfig, Any>>

    fun onBackClicked()

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): RootComponent
    }
}
