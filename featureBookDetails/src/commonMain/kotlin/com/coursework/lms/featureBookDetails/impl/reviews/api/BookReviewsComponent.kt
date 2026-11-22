package com.coursework.lms.featureBookDetails.impl.reviews.api

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.featureBookDetails.impl.common.viewState.BookReviewViewState
import kotlinx.coroutines.flow.StateFlow

internal interface BookReviewsComponent {

    val uiState: StateFlow<BookReviewsViewState>
    val uiCallbacks: BookReviewsUiCallbacks
    val reviewsPager: Pager<*, BookReviewViewState>

    data class Params(
        val bookId: Long,
    )

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext,
            params: Params,
        ): BookReviewsComponent
    }
}
