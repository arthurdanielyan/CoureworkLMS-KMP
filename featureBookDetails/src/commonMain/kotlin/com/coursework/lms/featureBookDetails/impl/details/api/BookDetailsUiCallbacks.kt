package com.coursework.lms.featureBookDetails.impl.details.api

import androidx.compose.runtime.Immutable

@Immutable
internal interface BookDetailsUiCallbacks {

    fun onBackClick()
    fun onDownloadPdfClick()
    fun onToReviewsClick()
    fun onCirculationActionClick(action: CirculationAction)
    fun onConfirmCirculationAction()
    fun onDismissDialog()
    fun onConfirmDate(dateMillis: Long)
    fun onRefresh()
    fun onPullToRefresh()
    fun onFavouriteClick()
    fun onRateClick(stars: Int)
    fun onEditMyReviewClick()
    fun onDeleteMyReviewClick()
    fun onReviewStarsChange(stars: Int)
    fun onReviewTextChange(text: String)
    fun onSaveReviewClick()
    fun onEditBookClick()
    fun onDeleteReviewClick(reviewId: Long)
    fun onConfirmDeleteReview()
}
