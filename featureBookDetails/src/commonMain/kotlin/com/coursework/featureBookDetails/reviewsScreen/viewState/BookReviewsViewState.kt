package com.coursework.featureBookDetails.reviewsScreen.viewState

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.ComposeList
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.emptyComposeList
import com.coursework.featureBookDetails.common.viewState.RatingDistributionViewState

@Immutable
internal data class BookReviewsViewState(
    val ratingDistribution: RatingDistributionViewState = RatingDistributionViewState(),
    val reviewFilters: ComposeList<FilterViewState> = emptyComposeList(),
    val ratingDistributionLoadingState: DataLoadingState = DataLoadingState.Loading,
)