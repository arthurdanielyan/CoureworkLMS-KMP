package com.coursework.lms.core.presentation.paging

import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.toDataLoadingState

fun PagingLoadState.toDataLoadingState(): DataLoadingState {
    return when (this) {
        PagingLoadState.Loading -> DataLoadingState.Loading
        PagingLoadState.Success -> DataLoadingState.Success
        is PagingLoadState.Error -> throwable.toDataLoadingState()
    }
}
