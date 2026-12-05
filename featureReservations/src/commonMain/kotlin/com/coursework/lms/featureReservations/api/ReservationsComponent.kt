package com.coursework.lms.featureReservations.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import kotlinx.coroutines.flow.StateFlow

interface ReservationsComponent {

    val uiState: StateFlow<ReservationsViewState>
    val uiCallbacks: ReservationsUiCallbacks
    val reservationsPager: Pager<*, ReservationItemViewState>
    val waitlistPager: Pager<*, WaitlistItemViewState>

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): ReservationsComponent
    }
}

@Immutable
interface ReservationsUiCallbacks {

    fun onTabSelect(tab: ReservationsTab)
    fun onRefresh()
    fun onPullToRefresh()
    fun onBookClick(bookId: Long, title: String)
    fun onCancelReservationClick(reservationId: Long)
    fun onLeaveWaitlistClick(bookId: Long)
    fun onConfirmDialog()
    fun onDismissDialog()
}
