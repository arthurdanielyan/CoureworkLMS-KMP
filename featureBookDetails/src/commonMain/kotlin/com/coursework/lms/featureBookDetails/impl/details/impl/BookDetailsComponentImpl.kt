package com.coursework.lms.featureBookDetails.impl.details.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.getErrorMessage
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.presentation.viewState.toDataLoadingState
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.core.presentation.viewState.zipLoadingStates
import com.coursework.lms.core.utils.combine
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.bookDetails.usecase.DeleteMyReviewUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetBookDetailsUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetBookReviewsUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetMaxReservationDate
import com.coursework.lms.domain.bookDetails.usecase.GetReviewSummaryUseCase
import com.coursework.lms.domain.bookDetails.usecase.ReserveBookUseCase
import com.coursework.lms.domain.bookDetails.usecase.SaveMyReviewUseCase
import com.coursework.lms.domain.books.usecase.DownloadPdfUseCase
import com.coursework.lms.domain.books.usecase.SetFavouriteUseCase
import com.coursework.lms.featureBookDetails.api.BookDetailsScreenConfig
import com.coursework.lms.featureBookDetails.impl.common.mapper.BookReviewViewStateMapper
import com.coursework.lms.featureBookDetails.impl.common.mapper.RatingDistributionViewStateMapper
import com.coursework.lms.featureBookDetails.impl.common.viewState.BookReviewViewState
import com.coursework.lms.featureBookDetails.impl.common.viewState.RatingDistributionViewState
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsComponent
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsDialogState
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsScreenViewState
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsUiCallbacks
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsViewState
import com.coursework.lms.featureBookDetails.impl.details.impl.mapper.BookDetailsViewStateMapper
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

internal class BookDetailsComponentImpl(
    appComponentContext: AppComponentContext,
    private val params: BookDetailsComponent.Params,
    private val getBookDetailsUseCase: GetBookDetailsUseCase,
    private val downloadPdfUseCase: DownloadPdfUseCase,
    private val getMaxReservationDate: GetMaxReservationDate,
    private val reserveBookUseCase: ReserveBookUseCase,
    private val bookDetailsViewStateMapper: BookDetailsViewStateMapper,
    private val getReviewSummaryUseCase: GetReviewSummaryUseCase,
    private val ratingDistributionViewStateMapper: RatingDistributionViewStateMapper,
    private val getBookReviewsUseCase: GetBookReviewsUseCase,
    private val bookReviewViewStateMapper: BookReviewViewStateMapper,
    private val setFavouriteUseCase: SetFavouriteUseCase,
    private val saveMyReviewUseCase: SaveMyReviewUseCase,
    private val deleteMyReviewUseCase: DeleteMyReviewUseCase,
    private val snackbarMessageSender: SnackbarMessageSender,
) : BookDetailsComponent,
    BookDetailsUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val TopReviewCount = 3
    }

    private var bookDetails: BookDetails? = null
    private var myReviewText: String? = null
    private var favouriteJob: Job? = null
    private var reviewJob: Job? = null

    private val detailsLoadingState = MutableStateFlow(DataLoadingState.Loading)
    private val reviewsLoadingState = MutableStateFlow(DataLoadingState.Loading)

    private val dataLoadingState = zipLoadingStates(
        detailsLoadingState,
        reviewsLoadingState,
    )
    private val bookDetailsState = MutableStateFlow<BookDetailsViewState?>(null)
    private val isReserveButtonLoading = MutableStateFlow(false)
    private val ratingDistribution = MutableStateFlow(RatingDistributionViewState())
    private val topReviews = MutableStateFlow<List<BookReviewViewState>>(emptyList())
    private val showToAllReviewsButton = MutableStateFlow(false)
    private val myReview = MutableStateFlow<BookReviewViewState?>(null)

    private val refreshEvent = MutableSharedFlow<Unit>(
        replay = 1
    )

    private val _dialogState = MutableStateFlow<BookDetailsDialogState?>(null)
    override val dialogState = _dialogState.asStateFlow()

    override val uiState = combine(
        dataLoadingState,
        bookDetailsState,
        isReserveButtonLoading,
        ratingDistribution,
        topReviews,
        showToAllReviewsButton,
        myReview,
    ) { dataLoadingState,
        bookDetails,
        isReserveButtonLoading,
        ratingDistribution,
        topReviews,
        showToAllReviewsButton,
        myReview ->

        BookDetailsScreenViewState(
            screenTitleWhileLoading = params.bookTitle,
            dataLoadingState = dataLoadingState,
            bookDetails = bookDetails?.copy(
                isReserveButtonLoading = isReserveButtonLoading,
            ),
            ratingDistribution = ratingDistribution,
            topReviews = topReviews.toComposeList(),
            showToAllReviewsButton = showToAllReviewsButton,
            myReview = myReview,
        )
    }.stateInWhileSubscribed(componentScope, BookDetailsScreenViewState())

    override val uiCallbacks = this

    init {
        observeRefresh()
        onRefresh()
    }

    private fun observeRefresh() {
        componentScope.launch {
            refreshEvent.collectLatest {
                detailsLoadingState.update { DataLoadingState.Loading }
                reviewsLoadingState.update { DataLoadingState.Loading }
                coroutineScope {
                    val details = async { getBookDetailsUseCase(params.bookId) }
                    val reviews = async { loadReviews() }
                    details.await()
                        .onSuccess { result ->
                            bookDetails = result
                            bookDetailsState.update { bookDetailsViewStateMapper.map(result) }
                            detailsLoadingState.update { DataLoadingState.Success }
                        }
                        .onFailure { throwable ->
                            detailsLoadingState.update { throwable.toDataLoadingState() }
                        }
                    reviews.await()
                        .onSuccess { reviewsLoadingState.update { DataLoadingState.Success } }
                        .onFailure { throwable ->
                            reviewsLoadingState.update { throwable.toDataLoadingState() }
                        }
                }
            }
        }
    }

    private suspend fun loadReviews(): Result<Unit> = runSuspendCatching {
        coroutineScope {
            val summaryRequest = async { getReviewSummaryUseCase(params.bookId).getOrThrow() }
            val topRequest = async {
                getBookReviewsUseCase(
                    GetBookReviewsUseCase.Params(
                        bookId = params.bookId,
                        page = 0,
                        size = TopReviewCount,
                    )
                ).getOrThrow()
            }
            val summary = summaryRequest.await()
            val top = topRequest.await()

            ratingDistribution.update { ratingDistributionViewStateMapper.map(summary) }
            myReviewText = summary.myReview?.text
            myReview.update { summary.myReview?.let(bookReviewViewStateMapper::map) }
            bookDetailsState.update { it?.copy(rating = summary.average) }
            topReviews.update { bookReviewViewStateMapper.mapList(top.data.filterNot { it.isMine }) }
            showToAllReviewsButton.update { !top.isEndReached }
        }
    }

    override fun onBackClick() {
        appRouter.pop()
    }

    override fun onDownloadPdfClick() {
        bookDetails?.let {
            downloadPdfUseCase(it)
        }
    }

    override fun onToReviewsClick() {
        appRouter.navigate(BookDetailsScreenConfig.ReviewsConfig)
    }

    override fun onFavouriteClick() {
        val current = bookDetailsState.value ?: return
        if (favouriteJob?.isActive == true) return
        val isFavourite = !current.isFavourite
        bookDetailsState.update { it?.copy(isFavourite = isFavourite) }
        favouriteJob = componentScope.launch {
            setFavouriteUseCase(bookId = params.bookId, isFavourite = isFavourite)
                .onFailure { throwable ->
                    bookDetailsState.update { it?.copy(isFavourite = !isFavourite) }
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
        }
    }

    override fun onRateClick(stars: Int) {
        _dialogState.update { BookDetailsDialogState.ReviewSheet(stars = stars, text = "") }
    }

    override fun onEditMyReviewClick() {
        val review = myReview.value ?: return
        _dialogState.update {
            BookDetailsDialogState.ReviewSheet(stars = review.stars, text = myReviewText.orEmpty())
        }
    }

    override fun onDeleteMyReviewClick() {
        if (reviewJob?.isActive == true) return
        reviewJob = componentScope.launch {
            deleteMyReviewUseCase(params.bookId)
                .onSuccess { reloadReviewsQuietly() }
                .onFailure { throwable ->
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
        }
    }

    override fun onReviewStarsChange(stars: Int) {
        updateReviewSheet { it.copy(stars = stars) }
    }

    override fun onReviewTextChange(text: String) {
        updateReviewSheet { it.copy(text = text) }
    }

    override fun onSaveReviewClick() {
        val sheet = _dialogState.value as? BookDetailsDialogState.ReviewSheet ?: return
        if (!sheet.canSave) return
        updateReviewSheet { it.copy(isSaving = true) }
        reviewJob = componentScope.launch {
            saveMyReviewUseCase(bookId = params.bookId, stars = sheet.stars, text = sheet.text)
                .onSuccess {
                    _dialogState.update { null }
                    reloadReviewsQuietly()
                }
                .onFailure { throwable ->
                    updateReviewSheet { it.copy(isSaving = false) }
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
        }
    }

    private suspend fun reloadReviewsQuietly() {
        loadReviews().onFailure { throwable ->
            snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
        }
    }

    private fun updateReviewSheet(
        transform: (BookDetailsDialogState.ReviewSheet) -> BookDetailsDialogState.ReviewSheet,
    ) {
        _dialogState.update { state ->
            if (state is BookDetailsDialogState.ReviewSheet) transform(state) else state
        }
    }

    @OptIn(ExperimentalTime::class)
    override fun onReserveClick() {
        componentScope.launch {
            getMaxReservationDate(
                bookId = params.bookId
            ).onSuccess { maxDate ->
                _dialogState.update {
                    BookDetailsDialogState.ReturnDatePickerDialog(
                        maxDateMillis = maxDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
                    )
                }
            }.onFailure { throwable ->
                _dialogState.update {
                    BookDetailsDialogState.MessageDialog(
                        message = getErrorMessage(throwable)
                    )
                }
            }
        }
    }

    override fun onDismissDialog() {
        val sheet = _dialogState.value as? BookDetailsDialogState.ReviewSheet
        if (sheet?.isSaving == true) return
        _dialogState.update { null }
    }

    @OptIn(ExperimentalTime::class)
    override fun onConfirmDate(dateMillis: Long) {
        componentScope.launch {
            val returnDate = Instant.fromEpochMilliseconds(dateMillis)
                .toLocalDateTime(TimeZone.UTC).date
            reserveBookUseCase(
                bookId = params.bookId,
                returnDate = returnDate
            ).onSuccess { reservationResult ->
                _dialogState.update {
                    BookDetailsDialogState.MessageDialog(
                        message = StringValue.RawString(reservationResult.displayMessage),
                    )
                }
            }.onFailure { throwable ->
                _dialogState.update {
                    BookDetailsDialogState.MessageDialog(
                        message = getErrorMessage(throwable)
                    )
                }
            }
        }
    }

    override fun onRefresh() {
        refreshEvent.tryEmit(Unit)
    }
}
