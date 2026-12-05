package com.coursework.lms.featureCirculation.impl

import com.arkivanov.essenty.lifecycle.doOnResume
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.usecase.GetAllReservationsUseCase
import com.coursework.lms.domain.reservations.usecase.HandOverReservationUseCase
import com.coursework.lms.domain.reservations.usecase.MarkReservationReturnedUseCase
import com.coursework.lms.featureCirculation.api.CirculationComponent
import com.coursework.lms.featureCirculation.api.CirculationFilter
import com.coursework.lms.featureCirculation.api.CirculationItemAction
import com.coursework.lms.featureCirculation.api.CirculationItemViewState
import com.coursework.lms.featureCirculation.api.CirculationUiCallbacks
import com.coursework.lms.featureCirculation.api.CirculationViewState
import com.coursework.lms.featureCirculation.impl.mapper.CirculationItemViewStateMapper
import com.coursework.lms.root.api.RootScreenConfig
import com.coursework.lms.core.paging.PagingLoadState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featurecirculation.generated.resources.handed_over
import lms.featurecirculation.generated.resources.marked_returned
import lms.featurecirculation.generated.resources.Res.string as Strings

internal class CirculationComponentImpl(
    appComponentContext: AppComponentContext,
    private val getAllReservationsUseCase: GetAllReservationsUseCase,
    private val handOverReservationUseCase: HandOverReservationUseCase,
    private val markReservationReturnedUseCase: MarkReservationReturnedUseCase,
    private val circulationItemViewStateMapper: CirculationItemViewStateMapper,
    private val snackbarMessageSender: SnackbarMessageSender,
) : CirculationComponent,
    CirculationUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val PageSize = 20
    }

    private val _uiState = MutableStateFlow(CirculationViewState())
    override val uiState = _uiState.asStateFlow()

    override val uiCallbacks = this

    override val reservationsPager = Pager<Reservation, CirculationItemViewState>(
        size = PageSize,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { items, _ -> circulationItemViewStateMapper.mapList(items) },
    ) { page, size ->
        val filter = _uiState.value.selectedFilter
        getAllReservationsUseCase(
            statuses = when (filter) {
                CirculationFilter.All -> emptyList()
                CirculationFilter.Reserved -> listOf(ReservationStatus.Reserved)
                CirculationFilter.Borrowed, CirculationFilter.Overdue -> listOf(ReservationStatus.Borrowed)
            },
            overdueOnly = filter == CirculationFilter.Overdue,
            page = page,
            size = size,
        ).getOrThrow()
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
            }
        }
    }

    private fun observeRefresh() {
        componentScope.launch {
            refreshEvent.collectLatest {
                val result = reservationsPager.refreshAndAwait()
                if (result is PagingLoadState.Error) {
                    snackbarMessageSender.sendSnackbarMessage(result.throwable.toErrorMessage())
                }
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    override fun onPullToRefresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        refreshEvent.tryEmit(Unit)
    }

    override fun onFilterSelect(filter: CirculationFilter) {
        if (_uiState.value.selectedFilter == filter) return
        _uiState.update { it.copy(selectedFilter = filter) }
        reservationsPager.invalidate()
    }

    override fun onRefresh() {
        reservationsPager.invalidate()
    }

    override fun onBookClick(item: CirculationItemViewState) {
        appRouter.navigate(RootScreenConfig.BookDetailsConfig(bookId = item.bookId, bookTitle = item.title))
    }

    override fun onActionClick(item: CirculationItemViewState) {
        val action = item.action ?: return
        if (_uiState.value.busyReservationId != null) return
        _uiState.update { it.copy(busyReservationId = item.id) }
        componentScope.launch {
            val result = when (action) {
                CirculationItemAction.HandOver -> handOverReservationUseCase(item.id)
                CirculationItemAction.Return -> markReservationReturnedUseCase(item.id)
            }
            result
                .onSuccess {
                    snackbarMessageSender.sendSnackbarMessage(
                        StringValue.StringResource(
                            if (action == CirculationItemAction.HandOver) Strings.handed_over else Strings.marked_returned
                        )
                    )
                    reservationsPager.refreshLoadedPages()
                }
                .onFailure { throwable ->
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
            _uiState.update { it.copy(busyReservationId = null) }
        }
    }
}
