package com.coursework.lms.featureBookDetails.impl.details.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.viewState.StringValue

@Immutable
internal sealed interface CirculationAction {
    data object Reserve : CirculationAction
    data object JoinWaitlist : CirculationAction
    data object LeaveWaitlist : CirculationAction
    data class CancelReservation(val reservationId: Long) : CirculationAction
}

@Immutable
internal data class CirculationViewState(
    val text: StringValue? = null,
    val isWarning: Boolean = false,
    val primaryAction: CirculationAction? = null,
    val secondaryAction: CirculationAction? = null,
    val isActionLoading: Boolean = false,
)
