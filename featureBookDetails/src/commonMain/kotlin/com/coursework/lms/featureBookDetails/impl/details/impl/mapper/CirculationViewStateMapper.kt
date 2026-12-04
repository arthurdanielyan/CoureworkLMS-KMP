@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureBookDetails.impl.details.impl.mapper

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.formatDate
import com.coursework.lms.core.presentation.viewState.formatDateTime
import com.coursework.lms.domain.reservations.model.BookCirculation
import com.coursework.lms.featureBookDetails.impl.details.api.CirculationAction
import com.coursework.lms.featureBookDetails.impl.details.api.CirculationViewState
import lms.featurebookdetails.generated.resources.borrowed_return_by
import lms.featurebookdetails.generated.resources.offer_until
import lms.featurebookdetails.generated.resources.overdue_was_due
import lms.featurebookdetails.generated.resources.place_in_line
import lms.featurebookdetails.generated.resources.reserved_pick_up_by
import kotlin.time.ExperimentalTime
import lms.featurebookdetails.generated.resources.Res.string as Strings

internal fun circulationViewState(circulation: BookCirculation, isAvailable: Boolean): CirculationViewState {
    return when (circulation) {
        BookCirculation.None -> CirculationViewState(
            primaryAction = if (isAvailable) CirculationAction.Reserve else CirculationAction.JoinWaitlist,
        )

        is BookCirculation.Reserved -> CirculationViewState(
            text = circulation.pickupDeadline?.let {
                StringValue.StringResource(Strings.reserved_pick_up_by, listOf(formatDateTime(it)))
            },
            secondaryAction = CirculationAction.CancelReservation(circulation.reservationId),
        )

        is BookCirculation.Borrowed -> CirculationViewState(
            text = StringValue.StringResource(
                if (circulation.isOverdue) Strings.overdue_was_due else Strings.borrowed_return_by,
                listOf(formatDate(circulation.returnDeadline)),
            ),
            isWarning = circulation.isOverdue,
        )

        is BookCirculation.Waiting -> CirculationViewState(
            text = StringValue.StringResource(Strings.place_in_line, listOf(circulation.position)),
            secondaryAction = CirculationAction.LeaveWaitlist,
        )

        is BookCirculation.Offered -> CirculationViewState(
            text = StringValue.StringResource(Strings.offer_until, listOf(formatDateTime(circulation.expiresAt))),
            primaryAction = CirculationAction.Reserve,
            secondaryAction = CirculationAction.LeaveWaitlist,
        )
    }
}
