package com.coursework.lms.featureBookDetails.impl.details.api

import com.coursework.lms.core.decompose.AppComponentContext
import kotlinx.coroutines.flow.StateFlow

internal interface BookDetailsComponent {

    val uiState: StateFlow<BookDetailsScreenViewState>
    val dialogState: StateFlow<BookDetailsDialogState?>
    val uiCallbacks: BookDetailsUiCallbacks

    data class Params(
        val bookId: Long,
        val bookTitle: String,
    )

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            params: Params,
        ): BookDetailsComponent
    }
}
