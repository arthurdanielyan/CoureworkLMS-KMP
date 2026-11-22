package com.coursework.lms.featureBookDetails.impl.common.viewState

import androidx.compose.runtime.Immutable

@Immutable
internal data class BookReviewViewState(
    val id: Long = -1,
    val username: String = "",
    val rating: Int = 0,
    val review: String = "",
)