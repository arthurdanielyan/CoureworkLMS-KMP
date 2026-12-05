@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureBookDetails.impl.details.impl

import com.arkivanov.essenty.lifecycle.doOnResume
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.formatDateTime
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
import com.coursework.lms.domain.bookDetails.usecase.DeleteReviewUseCase
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.domain.user.usecase.GetUserTypeUseCase
import com.coursework.lms.featureBookDetails.impl.details.api.CirculationViewState
import com.coursework.lms.root.api.RootScreenConfig
import com.coursework.lms.domain.bookDetails.usecase.GetBookDetailsUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetBookReviewsUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetReviewSummaryUseCase
import com.coursework.lms.domain.bookDetails.usecase.SaveMyReviewUseCase
import com.coursework.lms.domain.books.usecase.DownloadPdfUseCase
import com.coursework.lms.domain.books.usecase.OpenDownloadedFileUseCase
import com.coursework.lms.core.presentation.snackbar.SnackbarAction
import lms.featurebookdetails.generated.resources.cant_open_pdf
import lms.featurebookdetails.generated.resources.open
import com.coursework.lms.domain.books.usecase.SetFavouriteUseCase
import com.coursework.lms.domain.reservations.model.BookCirculation
import com.coursework.lms.domain.reservations.usecase.CancelReservationUseCase
import com.coursework.lms.domain.reservations.usecase.GetBookCirculationUseCase
import com.coursework.lms.domain.reservations.usecase.JoinWaitlistUseCase
import com.coursework.lms.domain.reservations.usecase.LeaveWaitlistUseCase
import com.coursework.lms.domain.reservations.usecase.ReserveBookUseCase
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
import com.coursework.lms.featureBookDetails.impl.details.api.CirculationAction
import com.coursework.lms.featureBookDetails.impl.details.impl.mapper.BookDetailsViewStateMapper
import com.coursework.lms.featureBookDetails.impl.details.impl.mapper.CirculationViewStateMapper
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import lms.featurebookdetails.generated.resources.pdf_downloaded
import lms.featurebookdetails.generated.resources.pdf_downloading
import lms.featurebookdetails.generated.resources.reserved_message
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import lms.featurebookdetails.generated.resources.Res.string as Strings

internal class BookDetailsComponentImpl(
    appComponentContext: AppComponentContext,
    private val params: BookDetailsComponent.Params,
    private val getBookDetailsUseCase: GetBookDetailsUseCase,
    private val downloadPdfUseCase: DownloadPdfUseCase,
    private val openDownloadedFileUseCase: OpenDownloadedFileUseCase,
    private val bookDetailsViewStateMapper: BookDetailsViewStateMapper,
    private val getReviewSummaryUseCase: GetReviewSummaryUseCase,
    private val ratingDistributionViewStateMapper: RatingDistributionViewStateMapper,
    private val getBookReviewsUseCase: GetBookReviewsUseCase,
    private val bookReviewViewStateMapper: BookReviewViewStateMapper,
    private val setFavouriteUseCase: SetFavouriteUseCase,
    private val saveMyReviewUseCase: SaveMyReviewUseCase,
    private val deleteMyReviewUseCase: DeleteMyReviewUseCase,
    private val getBookCirculationUseCase: GetBookCirculationUseCase,
    private val reserveBookUseCase: ReserveBookUseCase,
    private val cancelReservationUseCase: CancelReservationUseCase,
    private val joinWaitlistUseCase: JoinWaitlistUseCase,
    private val leaveWaitlistUseCase: LeaveWaitlistUseCase,
    private val circulationViewStateMapper: CirculationViewStateMapper,
    private val deleteReviewUseCase: DeleteReviewUseCase,
    private val getUserTypeUseCase: GetUserTypeUseCase,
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
    private var downloadJob: Job? = null
    private var reviewJob: Job? = null
    private var circulationJob: Job? = null

    private val detailsLoadingState = MutableStateFlow(DataLoadingState.Loading)
    private val reviewsLoadingState = MutableStateFlow(DataLoadingState.Loading)

    private val dataLoadingState = zipLoadingStates(
        detailsLoadingState,
        reviewsLoadingState,
    )
    private val bookDetailsState = MutableStateFlow<BookDetailsViewState?>(null)
    private val circulation = MutableStateFlow<BookCirculation>(BookCirculation.None)
    private val isCirculationActionLoading = MutableStateFlow(false)
    private val ratingDistribution = MutableStateFlow(RatingDistributionViewState())
    private val topReviews = MutableStateFlow<List<BookReviewViewState>>(emptyList())
    private val showToAllReviewsButton = MutableStateFlow(false)
    private val myReview = MutableStateFlow<BookReviewViewState?>(null)

    private val circulationState = combine(
        circulation,
        bookDetailsState,
        isCirculationActionLoading,
    ) { circulation, bookDetails, isLoading ->
        if (bookDetails?.isAdmin == true) return@combine CirculationViewState()
        circulationViewStateMapper.map(
            circulation,
            CirculationViewStateMapper.Params(isAvailable = bookDetails?.isAvailable == true),
        ).copy(isActionLoading = isLoading)
    }

    private val refreshEvent = MutableSharedFlow<Unit>(
        replay = 1
    )
    private val isRefreshing = MutableStateFlow(false)

    private val _dialogState = MutableStateFlow<BookDetailsDialogState?>(null)
    override val dialogState = _dialogState.asStateFlow()

    override val uiState = combine(
        dataLoadingState,
        bookDetailsState,
        circulationState,
        ratingDistribution,
        topReviews,
        showToAllReviewsButton,
        myReview,
        isRefreshing,
    ) { dataLoadingState,
        bookDetails,
        circulationState,
        ratingDistribution,
        topReviews,
        showToAllReviewsButton,
        myReview,
        isRefreshing ->

        BookDetailsScreenViewState(
            isRefreshing = isRefreshing,
            screenTitleWhileLoading = params.bookTitle,
            dataLoadingState = dataLoadingState,
            bookDetails = bookDetails,
            circulation = circulationState,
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
        var isFirstResume = true
        lifecycle.doOnResume {
            if (isFirstResume) {
                isFirstResume = false
            } else {
                componentScope.launch {
                    loadReviews()
                    reloadAfterCirculationChange()
                }
            }
        }
    }

    private fun observeRefresh() {
        componentScope.launch {
            refreshEvent.collectLatest {
                // A pull keeps the current content on screen; any other refresh shows the loader.
                val isPull = isRefreshing.value
                if (!isPull) {
                    detailsLoadingState.update { DataLoadingState.Loading }
                    reviewsLoadingState.update { DataLoadingState.Loading }
                }
                coroutineScope {
                    val details = async { getBookDetailsUseCase(params.bookId) }
                    val reviews = async { loadReviews() }
                    val circulationRequest = async { loadCirculation() }
                    details.await()
                        .onSuccess { result ->
                            showDetails(result)
                            detailsLoadingState.update { DataLoadingState.Success }
                        }
                        .onFailure { throwable ->
                            if (isPull) {
                                snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                            } else {
                                detailsLoadingState.update { throwable.toDataLoadingState() }
                            }
                        }
                    reviews.await()
                        .onSuccess { reviewsLoadingState.update { DataLoadingState.Success } }
                        .onFailure { throwable ->
                            if (!isPull) reviewsLoadingState.update { throwable.toDataLoadingState() }
                        }
                    circulationRequest.await()
                }
                isRefreshing.update { false }
            }
        }
    }

    private suspend fun showDetails(result: BookDetails) {
        bookDetails = result
        val isAdmin = getUserTypeUseCase() == UserType.Admin
        bookDetailsState.update { current ->
            bookDetailsViewStateMapper.map(result).copy(
                rating = current?.rating ?: result.rating,
                isAdmin = isAdmin,
            )
        }
    }

    private suspend fun loadCirculation() {
        getBookCirculationUseCase(params.bookId).onSuccess { result ->
            circulation.update { result }
        }
    }

    private suspend fun reloadAfterCirculationChange() {
        coroutineScope {
            val details = async { getBookDetailsUseCase(params.bookId) }
            val circulationRequest = async { loadCirculation() }
            details.await().onSuccess { showDetails(it) }
            circulationRequest.await()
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
        val book = bookDetails ?: return
        if (downloadJob?.isActive == true) return
        downloadJob = componentScope.launch {
            snackbarMessageSender.sendSnackbarMessage(
                StringValue.StringResource(Strings.pdf_downloading, listOf(book.title))
            )
            downloadPdfUseCase(book)
                .onSuccess { file ->
                    snackbarMessageSender.sendSnackbarMessage(
                        message = StringValue.StringResource(Strings.pdf_downloaded, listOf(book.title)),
                        action = SnackbarAction(label = StringValue.StringResource(Strings.open)) {
                            openDownloadedFileUseCase(file).onFailure {
                                snackbarMessageSender.sendSnackbarMessage(StringValue.StringResource(Strings.cant_open_pdf))
                            }
                        },
                    )
                }
                .onFailure { throwable ->
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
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

    override fun onCirculationActionClick(action: CirculationAction) {
        when (action) {
            CirculationAction.Reserve -> showReturnDatePicker()
            CirculationAction.JoinWaitlist -> runCirculationAction(action)
            CirculationAction.LeaveWaitlist,
            is CirculationAction.CancelReservation -> _dialogState.update {
                BookDetailsDialogState.ConfirmCirculationAction(action)
            }
        }
    }

    override fun onConfirmCirculationAction() {
        val dialog = _dialogState.value as? BookDetailsDialogState.ConfirmCirculationAction ?: return
        _dialogState.update { null }
        runCirculationAction(dialog.action)
    }

    private fun runCirculationAction(action: CirculationAction) {
        if (circulationJob?.isActive == true) return
        circulationJob = componentScope.launch {
            isCirculationActionLoading.update { true }
            val result = when (action) {
                CirculationAction.JoinWaitlist -> joinWaitlistUseCase(params.bookId).map { }
                CirculationAction.LeaveWaitlist -> leaveWaitlistUseCase(params.bookId)
                is CirculationAction.CancelReservation -> cancelReservationUseCase(action.reservationId).map { }
                CirculationAction.Reserve -> Result.success(Unit)
            }
            result
                .onSuccess { reloadAfterCirculationChange() }
                .onFailure { throwable ->
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                    loadCirculation()
                }
            isCirculationActionLoading.update { false }
        }
    }

    private fun showReturnDatePicker() {
        val maxLoanDays = bookDetails?.maxLoanDays ?: return
        val maxDate = Clock.System.todayIn(TimeZone.currentSystemDefault()).plus(DatePeriod(days = maxLoanDays))
        _dialogState.update {
            BookDetailsDialogState.ReturnDatePickerDialog(
                maxDateMillis = maxDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
            )
        }
    }

    override fun onConfirmDate(dateMillis: Long) {
        if (circulationJob?.isActive == true) return
        val returnDate = Instant.fromEpochMilliseconds(dateMillis).toLocalDateTime(TimeZone.UTC).date
        _dialogState.update { null }
        circulationJob = componentScope.launch {
            isCirculationActionLoading.update { true }
            reserveBookUseCase(bookId = params.bookId, returnDeadline = returnDate)
                .onSuccess { reservation ->
                    reservation.pickupDeadline?.let { pickupDeadline ->
                        _dialogState.update {
                            BookDetailsDialogState.MessageDialog(
                                message = StringValue.StringResource(
                                    Strings.reserved_message,
                                    listOf(formatDateTime(pickupDeadline)),
                                ),
                            )
                        }
                    }
                    reloadAfterCirculationChange()
                }
                .onFailure { throwable ->
                    _dialogState.update { BookDetailsDialogState.MessageDialog(throwable.toErrorMessage()) }
                    loadCirculation()
                }
            isCirculationActionLoading.update { false }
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

    override fun onEditBookClick() {
        val book = bookDetails ?: return
        appRouter.navigate(
            RootScreenConfig.EditBookConfig(
                bookId = book.id,
                bookTitle = book.title,
                isNewBook = false,
            )
        )
    }

    override fun onDeleteReviewClick(reviewId: Long) {
        _dialogState.update { BookDetailsDialogState.ConfirmDeleteReview(reviewId) }
    }

    override fun onConfirmDeleteReview() {
        val dialog = _dialogState.value as? BookDetailsDialogState.ConfirmDeleteReview ?: return
        _dialogState.update { null }
        if (reviewJob?.isActive == true) return
        reviewJob = componentScope.launch {
            deleteReviewUseCase(dialog.reviewId)
                .onSuccess { reloadReviewsQuietly() }
                .onFailure { throwable ->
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

    override fun onDismissDialog() {
        val sheet = _dialogState.value as? BookDetailsDialogState.ReviewSheet
        if (sheet?.isSaving == true) return
        _dialogState.update { null }
    }

    override fun onRefresh() {
        refreshEvent.tryEmit(Unit)
    }

    override fun onPullToRefresh() {
        isRefreshing.update { true }
        refreshEvent.tryEmit(Unit)
    }
}
