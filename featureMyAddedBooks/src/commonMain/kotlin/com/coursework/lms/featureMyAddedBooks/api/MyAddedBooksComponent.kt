package com.coursework.lms.featureMyAddedBooks.api

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.books.BookViewState
import kotlinx.coroutines.flow.StateFlow

interface MyAddedBooksComponent {

    val uiState: StateFlow<MyAddedBooksViewState>
    val uiCallbacks: MyAddedBooksUiCallbacks
    val booksPager: Pager<*, BookViewState>

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): MyAddedBooksComponent
    }
}
