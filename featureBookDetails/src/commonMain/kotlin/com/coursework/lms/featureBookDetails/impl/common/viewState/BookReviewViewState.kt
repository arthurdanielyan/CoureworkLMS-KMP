package com.coursework.lms.featureBookDetails.impl.common.viewState

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.viewState.StringValue

@Immutable
internal data class BookReviewViewState(
    val id: Long,
    val authorName: StringValue,
    val stars: Int,
    val text: String?,
    val isMine: Boolean,
)
