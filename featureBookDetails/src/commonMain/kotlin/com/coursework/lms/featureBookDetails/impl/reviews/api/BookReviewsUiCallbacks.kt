package com.coursework.lms.featureBookDetails.impl.reviews.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.filters.FilterViewState

@Immutable
internal interface BookReviewsUiCallbacks {

    fun onSelectReviewFilter(filter: FilterViewState)
    fun onBackClick()
    fun onRefresh()
    fun onPullToRefresh()
    fun onDeleteReviewClick(reviewId: Long)
    fun onConfirmDeleteReview()
    fun onDismissDialog()
}