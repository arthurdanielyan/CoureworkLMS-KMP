package com.coursework.lms.core.paging

import androidx.compose.runtime.Immutable

@Immutable
sealed interface PagingLoadState {

    data object Loading : PagingLoadState

    data object Success : PagingLoadState

    data class Error(
        val throwable: Throwable,
    ) : PagingLoadState
}
