package com.coursework.featureBookDetails.reviewsScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coursework.featureBookDetails.BookDetailsDestination
import com.coursework.featureBookDetails.common.viewState.BookReviewViewState
import com.coursework.featureBookDetails.common.viewState.RatingDistributionViewState
import com.coursework.featureBookDetails.detailsScreen.mapper.BookReviewViewStateMapper
import com.coursework.featureBookDetails.detailsScreen.mapper.RatingDistributionViewStateMapper
import com.coursework.featureBookDetails.reviewsScreen.viewState.BookReviewsViewState
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.navigation.AppRouter
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.presentation.viewState.toDataLoadingState
import com.coursework.lms.core.ui.resources.ic_star
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.domain.bookDetails.usecase.GetBookRatingDistribution
import com.coursework.lms.domain.bookDetails.usecase.GetBookReviewsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featurebookdetails.generated.resources.all
import lms.featurebookdetails.generated.resources.critical
import lms.featurebookdetails.generated.resources.positive
import com.coursework.lms.core.ui.resources.Res.drawable as CoreDrawables
import lms.featurebookdetails.generated.resources.Res.string as Strings

internal class BookReviewsViewModel(
    private val destination: BookDetailsDestination,
    private val appRouter: AppRouter,
    private val getBookReviewsUseCase: GetBookReviewsUseCase,
    private val bookReviewViewStateMapper: BookReviewViewStateMapper,
    private val getBookRatingDistribution: GetBookRatingDistribution,
    private val ratingDistributionViewStateMapper: RatingDistributionViewStateMapper,
) : ViewModel(), BookReviewsUiCallbacks {

    private companion object {
        const val ReviewsPerPage = 20

        const val FILTER_ALL_ID = 1
        const val FILTER_POSITIVE_ID = 2
        const val FILTER_CRITICAL_ID = 3
        const val FILTER_FIVE_ID = 4
        const val FILTER_FOUR_ID = 5
        const val FILTER_THREE_ID = 6
        const val FILTER_TWO_ID = 7
        const val FILTER_ONE_ID = 8
    }

    private val refreshEvent = MutableSharedFlow<Unit>(
        replay = 1,
    )

    private val ratingDistribution = MutableStateFlow(RatingDistributionViewState())
    private val reviewFilters = MutableStateFlow(getReviewFilters())
    private val ratingDistributionLoadingState = MutableStateFlow(DataLoadingState.Loading)

    val reviewsPager = Pager<BookReview, BookReviewViewState>(
        size = ReviewsPerPage,
        scope = viewModelScope,
        idOf = { it.id },
        viewStateMapper = { reviews, _ -> bookReviewViewStateMapper.mapList(reviews) },
    ) { page, size ->
        getBookReviewsUseCase(
            GetBookReviewsUseCase.Params(
                bookId = destination.id,
                filterId = reviewFilters.value.first { it.isSelected }.id,
                page = page,
                size = size,
            )
        ).getOrThrow()
    }

    val uiState = combine(
        ratingDistribution,
        reviewFilters,
        ratingDistributionLoadingState,
    ) { ratingDistribution, reviewFilters, dataLoadingState ->
        BookReviewsViewState(
            ratingDistribution = ratingDistribution,
            reviewFilters = reviewFilters.toComposeList(),
            ratingDistributionLoadingState = dataLoadingState,
        )
    }.stateInWhileSubscribed(viewModelScope, BookReviewsViewState())

    init {
        getRatingDistribution()
        refreshEvent.tryEmit(Unit)
    }

    private fun getReviewFilters(): List<FilterViewState> {
        return buildList {
            add(
                FilterViewState(
                    id = FILTER_ALL_ID,
                    displayName = StringValue.StringResource(Strings.all),
                    isSelected = true,
                )
            )
            add(
                FilterViewState(
                    id = FILTER_POSITIVE_ID,
                    displayName = StringValue.StringResource(Strings.positive),
                    isSelected = false,
                )
            )
            add(
                FilterViewState(
                    id = FILTER_CRITICAL_ID,
                    displayName = StringValue.StringResource(Strings.critical),
                    isSelected = false,
                )
            )
            (5 downTo 1).forEach { star ->
                add(
                    FilterViewState(
                        id = star.getStarFilterId(),
                        displayName = StringValue.RawString(star.toString()),
                        isSelected = false,
                        leadingIconResId = CoreDrawables.ic_star,
                    )
                )
            }
        }
    }

    private fun Int.getStarFilterId(): Int {
        return when (this) {
            1 -> FILTER_ONE_ID
            2 -> FILTER_TWO_ID
            3 -> FILTER_THREE_ID
            4 -> FILTER_FOUR_ID
            else -> FILTER_FIVE_ID
        }
    }

    private fun getRatingDistribution() {
        viewModelScope.launch {
            refreshEvent.collectLatest {
                getBookRatingDistribution(destination.id)
                    .onSuccess { result ->
                        ratingDistribution.update {
                            ratingDistributionViewStateMapper.map(result)
                        }
                        ratingDistributionLoadingState.update { DataLoadingState.Success }
                    }
                    .onFailure { throwable ->
                        ratingDistributionLoadingState.update { throwable.toDataLoadingState() }
                    }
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
}
