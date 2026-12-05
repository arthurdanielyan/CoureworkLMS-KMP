package com.coursework.lms.featureBookDetails.impl.reviews.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.paging.pagedItems
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.filters.FilterChipRow
import com.coursework.lms.core.presentation.paging.pagingAppendSlot
import com.coursework.lms.core.presentation.paging.toDataLoadingState
import com.coursework.lms.core.ui.topBar.TopBarWithBackButton
import com.coursework.lms.core.ui.extensions.plus
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.featureBookDetails.impl.common.ui.RatingDistributionBlock
import com.coursework.lms.featureBookDetails.impl.common.ui.ReviewItem
import com.coursework.lms.featureBookDetails.impl.common.viewState.BookReviewViewState
import com.coursework.lms.featureBookDetails.impl.reviews.api.BookReviewsComponent
import com.coursework.lms.featureBookDetails.impl.reviews.api.BookReviewsUiCallbacks
import com.coursework.lms.featureBookDetails.impl.reviews.api.BookReviewsViewState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import com.coursework.lms.core.ui.PullToRefresh
import com.coursework.lms.core.ui.TextButton
import lms.featurebookdetails.generated.resources.delete
import lms.featurebookdetails.generated.resources.delete_review_question
import lms.featurebookdetails.generated.resources.keep
import lms.featurebookdetails.generated.resources.no_reviews_for_filter
import lms.featurebookdetails.generated.resources.rating_reviews
import org.jetbrains.compose.resources.stringResource
import lms.featurebookdetails.generated.resources.Res.string as Strings

@Composable
internal fun BookReviewsScreen(
    component: BookReviewsComponent,
) {
    val state by component.uiState.collectAsState()
    val reviewsPager = component.reviewsPager
    val callbacks: BookReviewsUiCallbacks = component.uiCallbacks

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        TopBarWithBackButton(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(Strings.rating_reviews),
            onBackClick = callbacks::onBackClick
        )
        LoadingStatePresenter(
            modifier = Modifier.fillMaxSize(),
            dataLoadingState = state.ratingDistributionLoadingState,
            onRefresh = callbacks::onRefresh
        ) {
            PullToRefresh(
                modifier = Modifier.fillMaxSize(),
                isRefreshing = state.isRefreshing,
                onRefresh = callbacks::onPullToRefresh,
            ) {
                BookReviewsContent(
                    state = state,
                    reviewsPager = reviewsPager,
                    callbacks = callbacks,
                )
            }
        }
    }

    if (state.reviewToDelete != null) {
        AlertDialog(
            onDismissRequest = callbacks::onDismissDialog,
            text = { Text(text = stringResource(Strings.delete_review_question)) },
            confirmButton = {
                TextButton(
                    text = stringResource(Strings.delete),
                    onClick = callbacks::onConfirmDeleteReview,
                )
            },
            dismissButton = {
                TextButton(
                    text = stringResource(Strings.keep),
                    onClick = callbacks::onDismissDialog,
                )
            },
        )
    }
}

@Composable
private fun BookReviewsContent(
    state: BookReviewsViewState,
    reviewsPager: Pager<*, BookReviewViewState>,
    callbacks: BookReviewsUiCallbacks,
) {
    val initialLoadingState = reviewsPager.initialLoadState.toDataLoadingState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = WindowInsets.navigationBars.asPaddingValues() +
                PaddingValues(
                    top = 16.dp,
                    bottom = 8.dp
                ),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item("rating_distribution_block") {
            RatingDistributionBlock(
                modifier = Modifier.padding(horizontal = 16.dp),
                ratingDistribution = state.ratingDistribution,
                showTitle = false,
            )
        }
        if(initialLoadingState.isError.not()) {
            item("review_filters") {
                FilterChipRow(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    filters = state.reviewFilters,
                    onFilterSelect = callbacks::onSelectReviewFilter,
                )
            }
        }
        if (initialLoadingState == DataLoadingState.Success && reviewsPager.viewStates.isEmpty()) {
            item("reviews_empty") {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    text = stringResource(Strings.no_reviews_for_filter),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        } else if (initialLoadingState == DataLoadingState.Success) {
            reviewList(
                reviewsPager = reviewsPager,
                onDeleteClick = if (state.isAdmin) callbacks::onDeleteReviewClick else null,
            )
            pagingAppendSlot(reviewsPager)
        } else {
            item("reviews_loading_state") {
                LoadingStatePresenter(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillParentMaxHeight(),
                    dataLoadingState = initialLoadingState,
                    onRefresh = reviewsPager::retry
                ){}
            }
        }
    }
}

private fun LazyListScope.reviewList(
    reviewsPager: Pager<*, BookReviewViewState>,
    onDeleteClick: ((Long) -> Unit)?,
) {
    pagedItems(
        pager = reviewsPager,
        key = { it.id },
    ) { review ->
        ReviewItem(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            review = review,
            onDeleteClick = onDeleteClick,
        )
    }
}
