package com.coursework.lms.featureEditBook.api

import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

interface EditBookComponent {

    val uiState: StateFlow<EditBookViewState>
    val uiCallbacks: EditBookUiCallbacks

    data class Params(
        val bookId: Long?,
        val bookTitle: String?,
        val isNewBook: Boolean,
    )

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            params: Params,
        ): EditBookComponent
    }
}
