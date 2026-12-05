package com.coursework.lms.featureReservations.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.viewState.StringValue

enum class ReservationsTab { Reservations, Waitlist }

@Immutable
data class ReservationsViewState(
    val selectedTab: ReservationsTab = ReservationsTab.Reservations,
    val dialog: ReservationsDialog? = null,
    val isRefreshing: Boolean = false,
)

@Immutable
sealed interface ReservationsDialog {
    data class ConfirmCancel(val reservationId: Long) : ReservationsDialog
    data class ConfirmLeave(val bookId: Long) : ReservationsDialog
}

@Immutable
data class ReservationItemViewState(
    val id: Long,
    val bookId: Long,
    val title: String,
    val coverImageUrl: String?,
    val status: StringValue,
    val detail: StringValue?,
    val isWarning: Boolean,
    val canCancel: Boolean,
)

@Immutable
data class WaitlistItemViewState(
    val bookId: Long,
    val title: String,
    val coverImageUrl: String?,
    val detail: StringValue?,
    val isOffer: Boolean,
)
