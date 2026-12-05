package com.coursework.lms.featureBookDetails.impl.reviews.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.featureBookDetails.impl.reviews.api.BookReviewsComponent
import com.coursework.lms.featureBookDetails.impl.reviews.api.BookReviewsUiCallbacks
import com.coursework.lms.featureBookDetails.impl.common.viewState.BookReviewViewState
import com.coursework.lms.featureBookDetails.impl.common.viewState.RatingDistributionViewState
import com.coursework.lms.featureBookDetails.impl.common.mapper.BookReviewViewStateMapper
import com.coursework.lms.featureBookDetails.impl.common.mapper.RatingDistributionViewStateMapper
import com.coursework.lms.featureBookDetails.impl.reviews.api.BookReviewsViewState
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.presentation.viewState.toDataLoadingState
import com.coursework.lms.core.ui.resources.ic_star
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.domain.bookDetails.usecase.DeleteReviewUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetBookReviewsUseCase
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.domain.user.usecase.GetUserTypeUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetReviewSummaryUseCase
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.utils.combine
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featurebookdetails.generated.resources.all
import lms.featurebookdetails.generated.resources.critical
import lms.featurebookdetails.generated.resources.positive
import com.coursework.lms.core.ui.resources.Res.drawable as CoreDrawables
import lms.featurebookdetails.generated.resources.Res.string as Strings

internal class BookReviewsComponentImpl(
    appComponentContext: AppComponentContext,
    private val params: BookReviewsComponent.Params,
    private val getBookReviewsUseCase: GetBookReviewsUseCase,
    private val bookReviewViewStateMapper: BookReviewViewStateMapper,
    private val getReviewSummaryUseCase: GetReviewSummaryUseCase,
    private val ratingDistributionViewStateMapper: RatingDistributionViewStateMapper,
    private val reviewFilterStarsMapper: ReviewFilterStarsMapper,
    private val deleteReviewUseCase: DeleteReviewUseCase,
    private val getUserTypeUseCase: GetUserTypeUseCase,
    private val snackbarMessageSender: SnackbarMessageSender,
) : BookReviewsComponent,
    BookReviewsUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val ReviewsPerPage = 20
    }

    private val refreshEvent = MutableSharedFlow<Unit>(
        replay = 1,
    )

    private val ratingDistribution = MutableStateFlow(RatingDistributionViewState())
    private val reviewFilters = MutableStateFlow(getReviewFilters())
    private val ratingDistributionLoadingState = MutableStateFlow(DataLoadingState.Loading)

    override val reviewsPager = Pager<BookReview, BookReviewViewState>(
        size = ReviewsPerPage,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { reviews, _ -> bookReviewViewStateMapper.mapList(reviews) },
    ) { page, size ->
        getBookReviewsUseCase(
            GetBookReviewsUseCase.Params(
                bookId = params.bookId,
                stars = reviewFilterStarsMapper.map(reviewFilters.value.first { it.isSelected }.id),
                page = page,
                size = size,
            )
        ).getOrThrow()
    }

    private val isAdmin = MutableStateFlow(false)
    private val reviewToDelete = MutableStateFlow<Long?>(null)
    private val isRefreshing = MutableStateFlow(false)

    override val uiState = combine(
        ratingDistribution,
        reviewFilters,
        ratingDistributionLoadingState,
        isAdmin,
        reviewToDelete,
        isRefreshing,
    ) { ratingDistribution, reviewFilters, dataLoadingState, isAdmin, reviewToDelete, isRefreshing ->
        BookReviewsViewState(
            ratingDistribution = ratingDistribution,
            reviewFilters = reviewFilters.toComposeList(),
            ratingDistributionLoadingState = dataLoadingState,
            isAdmin = isAdmin,
            reviewToDelete = reviewToDelete,
            isRefreshing = isRefreshing,
        )
    }.stateInWhileSubscribed(componentScope, BookReviewsViewState())

    override val uiCallbacks = this

    override fun onDeleteReviewClick(reviewId: Long) {
        reviewToDelete.update { reviewId }
    }

    override fun onDismissDialog() {
        reviewToDelete.update { null }
    }

    override fun onConfirmDeleteReview() {
        val reviewId = reviewToDelete.value ?: return
        reviewToDelete.update { null }
        componentScope.launch {
            deleteReviewUseCase(reviewId)
                .onSuccess {
                    reviewsPager.remove(reviewId)
                    refreshEvent.tryEmit(Unit)
                }
                .onFailure { throwable ->
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
        }
    }

    init {
        componentScope.launch { isAdmin.update { getUserTypeUseCase() == UserType.Admin } }
        getRatingDistribution()
        refreshEvent.tryEmit(Unit)
    }

    private fun getReviewFilters(): List<FilterViewState> {
        return buildList {
            add(
                FilterViewState(
                    id = ReviewFilterIds.ALL,
                    displayName = StringValue.StringResource(Strings.all),
                    isSelected = true,
                )
            )
            add(
                FilterViewState(
                    id = ReviewFilterIds.POSITIVE,
                    displayName = StringValue.StringResource(Strings.positive),
                    isSelected = false,
                )
            )
            add(
                FilterViewState(
                    id = ReviewFilterIds.CRITICAL,
                    displayName = StringValue.StringResource(Strings.critical),
                    isSelected = false,
                )
            )
            (5 downTo 1).forEach { star ->
                add(
                    FilterViewState(
                        id = ReviewFilterIds.forStars(star),
                        displayName = StringValue.RawString(star.toString()),
                        isSelected = false,
                        leadingIconResId = CoreDrawables.ic_star,
                    )
                )
            }
        }
    }

    private fun getRatingDistribution() {
        componentScope.launch {
            refreshEvent.collectLatest {
                // A pull also reloads the list and keeps the current content on screen if it fails.
                val isPull = isRefreshing.value
                coroutineScope {
                    val listRefresh = if (isPull) async { reviewsPager.refreshAndAwait() } else null
                    val summaryFailure = getReviewSummaryUseCase(params.bookId)
                        .onSuccess { result ->
                            ratingDistribution.update {
                                ratingDistributionViewStateMapper.map(result)
                            }
                            ratingDistributionLoadingState.update { DataLoadingState.Success }
                        }
                        .onFailure { throwable ->
                            if (!isPull) ratingDistributionLoadingState.update { throwable.toDataLoadingState() }
                        }
                        .exceptionOrNull()
                    val listFailure = (listRefresh?.await() as? PagingLoadState.Error)?.throwable
                    if (isPull) {
                        (summaryFailure ?: listFailure)?.let {
                            snackbarMessageSender.sendSnackbarMessage(it.toErrorMessage())
                        }
                    }
                }
                isRefreshing.update { false }
            }
        }
    }


    override fun onSelectReviewFilter(filter: FilterViewState) {
        reviewFilters.update {
            it.map { reviewFilter ->
                reviewFilter.copy(isSelected = reviewFilter.id == filter.id)
            }
        }
        reviewsPager.invalidate()
    }

    override fun onBackClick() {
        appRouter.pop()
    }

    override fun onRefresh() {
        refreshEvent.tryEmit(Unit)
        reviewsPager.invalidate()
    }

    override fun onPullToRefresh() {
        isRefreshing.update { true }
        refreshEvent.tryEmit(Unit)
    }
}
