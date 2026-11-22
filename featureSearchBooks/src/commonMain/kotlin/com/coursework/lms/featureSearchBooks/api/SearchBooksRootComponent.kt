package com.coursework.lms.featureSearchBooks.api

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import com.coursework.lms.core.decompose.AppComponentContext

interface SearchBooksRootComponent : BackHandlerOwner {

    val childStack: Value<ChildStack<SearchBooksScreenConfig, Any>>

    fun onBackClicked()

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): SearchBooksRootComponent
    }
}
