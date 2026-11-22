package com.coursework.lms.featureBookDetails.impl.details.api

import androidx.compose.runtime.Immutable

@Immutable
internal interface BookDetailsUiCallbacks {

    fun onBackClick()
    fun onDownloadPdfClick()
    fun onToReviewsClick()
    fun onReserveClick()
    fun onDismissDialog()
    fun onConfirmDate(dateMillis: Long)
    fun onRefresh()
}