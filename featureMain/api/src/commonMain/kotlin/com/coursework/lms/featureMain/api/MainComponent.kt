package com.coursework.lms.featureMain.api

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

interface MainComponent {

    val uiState: StateFlow<MainViewState>
    val uiCallbacks: MainUiCallbacks
    val childStack: Value<ChildStack<MainScreenConfig, Any>>

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): MainComponent
    }
}
