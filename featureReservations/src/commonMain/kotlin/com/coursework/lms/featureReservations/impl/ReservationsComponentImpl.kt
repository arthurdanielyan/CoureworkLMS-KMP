package com.coursework.lms.featureReservations.impl

import com.arkivanov.essenty.lifecycle.doOnResume
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import com.coursework.lms.domain.reservations.usecase.CancelReservationUseCase
import com.coursework.lms.domain.reservations.usecase.GetMyReservationsUseCase
import com.coursework.lms.domain.reservations.usecase.GetMyWaitlistUseCase
import com.coursework.lms.domain.reservations.usecase.LeaveWaitlistUseCase
import com.coursework.lms.featureReservations.api.ReservationItemViewState
import com.coursework.lms.featureReservations.api.ReservationsComponent
import com.coursework.lms.featureReservations.api.ReservationsDialog
import com.coursework.lms.featureReservations.api.ReservationsTab
import com.coursework.lms.featureReservations.api.ReservationsUiCallbacks
import com.coursework.lms.featureReservations.api.ReservationsViewState
import com.coursework.lms.featureReservations.api.WaitlistItemViewState
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.featureReservations.impl.mapper.ReservationViewStateMapper
import com.coursework.lms.featureReservations.impl.mapper.WaitlistItemViewStateMapper
import com.coursework.lms.root.api.RootScreenConfig
import com.coursework.lms.core.paging.PagingLoadState
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ReservationsComponentImpl(
    appComponentContext: AppComponentContext,
    private val getMyReservationsUseCase: GetMyReservationsUseCase,
    private val getMyWaitlistUseCase: GetMyWaitlistUseCase,
    private val cancelReservationUseCase: CancelReservationUseCase,
    private val leaveWaitlistUseCase: LeaveWaitlistUseCase,
    private val snackbarMessageSender: SnackbarMessageSender,
    private val reservationViewStateMapper: ReservationViewStateMapper,
    private val waitlistItemViewStateMapper: WaitlistItemViewStateMapper,
) : ReservationsComponent,
    ReservationsUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val PageSize = 20
    }

    private val _uiState = MutableStateFlow(ReservationsViewState())
    override val uiState = _uiState.asStateFlow()

    override val uiCallbacks = this

    override val reservationsPager = Pager<Reservation, ReservationItemViewState>(
        size = PageSize,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { items, _ -> reservationViewStateMapper.mapList(items) },
    ) { page, size ->
        getMyReservationsUseCase(page = page, size = size).getOrThrow()
    }

    override val waitlistPager = Pager<WaitlistEntry, WaitlistItemViewState>(
        size = PageSize,
        scope = componentScope,
        idOf = { it.book.id },
        viewStateMapper = { items, _ -> waitlistItemViewStateMapper.mapList(items) },
    ) { page, size ->
        getMyWaitlistUseCase(page = page, size = size).getOrThrow()
    }

    private val refreshEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    init {
        observeRefresh()
        var isFirstResume = true
        lifecycle.doOnResume {
            if (isFirstResume) {
                isFirstResume = false
            } else {
                reservationsPager.refreshLoadedPages()
                waitlistPager.refreshLoadedPages()
            }
        }
    }

    private fun observeRefresh() {
        componentScope.launch {
            refreshEvent.collectLatest {
                val results = coroutineScope {
                    listOf(
                        async { reservationsPager.refreshAndAwait() },
                        async { waitlistPager.refreshAndAwait() },
                    ).awaitAll()
                }
                results.filterIsInstance<PagingLoadState.Error>().firstOrNull()?.let { error ->
                    snackbarMessageSender.sendSnackbarMessage(error.throwable.toErrorMessage())
                }
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    override fun onPullToRefresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        refreshEvent.tryEmit(Unit)
    }

    override fun onTabSelect(tab: ReservationsTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    override fun onRefresh() {
        when (_uiState.value.selectedTab) {
            ReservationsTab.Reservations -> reservationsPager.refresh()
            ReservationsTab.Waitlist -> waitlistPager.refresh()
        }
    }

    override fun onBookClick(bookId: Long, title: String) {
        appRouter.navigate(RootScreenConfig.BookDetailsConfig(bookId = bookId, bookTitle = title))
    }

    override fun onCancelReservationClick(reservationId: Long) {
        _uiState.update { it.copy(dialog = ReservationsDialog.ConfirmCancel(reservationId)) }
    }

    override fun onLeaveWaitlistClick(bookId: Long) {
        _uiState.update { it.copy(dialog = ReservationsDialog.ConfirmLeave(bookId)) }
    }

    override fun onDismissDialog() {
        _uiState.update { it.copy(dialog = null) }
    }

    override fun onConfirmDialog() {
        val dialog = _uiState.value.dialog ?: return
        _uiState.update { it.copy(dialog = null) }
        componentScope.launch {
            when (dialog) {
                is ReservationsDialog.ConfirmCancel -> cancelReservationUseCase(dialog.reservationId)
                    .onSuccess {
                        reservationsPager.refreshLoadedPages()
                        waitlistPager.refreshLoadedPages()
                    }
                is ReservationsDialog.ConfirmLeave -> leaveWaitlistUseCase(dialog.bookId)
                    .onSuccess { waitlistPager.refreshLoadedPages() }
            }.onFailure { throwable ->
                snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
            }
        }
    }
}
