package com.coursework.lms.featureBookDetails.impl.details.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.viewState.ComposeList
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.emptyComposeList
import com.coursework.lms.featureBookDetails.impl.common.viewState.BookReviewViewState
import com.coursework.lms.featureBookDetails.impl.common.viewState.RatingDistributionViewState

@Immutable
internal data class BookDetailsScreenViewState(
    val screenTitleWhileLoading: String = "",
    val dataLoadingState: DataLoadingState = DataLoadingState.Loading,
    val bookDetails: BookDetailsViewState? = null,
    val circulation: CirculationViewState = CirculationViewState(),
    val ratingDistribution: RatingDistributionViewState = RatingDistributionViewState(),
    val topReviews: ComposeList<BookReviewViewState> = emptyComposeList(),
    val showToAllReviewsButton: Boolean = false,
    val myReview: BookReviewViewState? = null,
    val isRefreshing: Boolean = false,
)

@Immutable
internal data class BookDetailsViewState(
    val id: Long,
    val title: String,
    val subtitle: String?,
    val description: String,
    val authors: ComposeList<String>,
    val publisher: String?,
    val publicationYear: Int?,
    val edition: String?,
    val categories: ComposeList<String>,
    val hasPdfVersion: Boolean,
    val pdfUrl: String?,
    val coverImageUrl: String?,
    val totalCopies: Int,
    val copiesAvailable: Int,
    val language: String?,
    val owner: String?,
    val isFavourite: Boolean,
    val isAvailable: Boolean,
    val maxLoanDays: Int,
    val rating: Float?,
    val isAdmin: Boolean = false,
)

@Immutable
internal sealed interface BookDetailsDialogState {

    data class ReturnDatePickerDialog(
        val maxDateMillis: Long = Long.MAX_VALUE,
        val inConfirmButtonLoading: Boolean = false
    ) : BookDetailsDialogState

    data class MessageDialog(
        val message: StringValue
    ) : BookDetailsDialogState

    data class ConfirmCirculationAction(
        val action: CirculationAction,
    ) : BookDetailsDialogState

    data class ConfirmDeleteReview(
        val reviewId: Long,
    ) : BookDetailsDialogState

    data class ReviewSheet(
        val stars: Int,
        val text: String,
        val isSaving: Boolean = false,
    ) : BookDetailsDialogState {
        val canSave = stars in 1..5 && !isSaving
    }
}
