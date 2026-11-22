package com.coursework.lms.featureBookDetails.api

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import com.coursework.lms.core.decompose.AppComponentContext

interface BookDetailsRootComponent : BackHandlerOwner {

    val childStack: Value<ChildStack<BookDetailsScreenConfig, Any>>

    fun onBackClicked()

    data class Params(
        val bookId: Long,
        val bookTitle: String,
    )

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            params: Params,
        ): BookDetailsRootComponent
    }
}
