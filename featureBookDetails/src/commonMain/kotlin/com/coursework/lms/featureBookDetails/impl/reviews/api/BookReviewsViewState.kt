package com.coursework.lms.featureBookDetails.impl.reviews.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.ComposeList
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.emptyComposeList
import com.coursework.lms.featureBookDetails.impl.common.viewState.RatingDistributionViewState

@Immutable
internal data class BookReviewsViewState(
    val ratingDistribution: RatingDistributionViewState = RatingDistributionViewState(),
    val reviewFilters: ComposeList<FilterViewState> = emptyComposeList(),
    val ratingDistributionLoadingState: DataLoadingState = DataLoadingState.Loading,
    val isAdmin: Boolean = false,
    val reviewToDelete: Long? = null,
    val isRefreshing: Boolean = false,
)