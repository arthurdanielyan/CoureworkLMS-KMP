@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureBookDetails.impl.details.impl.mapper

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.formatDate
import com.coursework.lms.core.presentation.viewState.formatDateTime
import com.coursework.lms.core.utils.ParameterizedMapper
import com.coursework.lms.domain.reservations.model.BookCirculation
import com.coursework.lms.featureBookDetails.impl.details.api.CirculationAction
import com.coursework.lms.featureBookDetails.impl.details.api.CirculationViewState
import com.coursework.lms.featureBookDetails.impl.details.impl.mapper.CirculationViewStateMapper.Params
import lms.featurebookdetails.generated.resources.borrowed_return_by
import lms.featurebookdetails.generated.resources.offer_until
import lms.featurebookdetails.generated.resources.overdue_was_due
import lms.featurebookdetails.generated.resources.place_in_line
import lms.featurebookdetails.generated.resources.reserved_pick_up_by
import kotlin.time.ExperimentalTime
import lms.featurebookdetails.generated.resources.Res.string as Strings

internal class CirculationViewStateMapper : ParameterizedMapper<BookCirculation, Params, CirculationViewState> {

    data class Params(
        val isAvailable: Boolean,
    )

    override fun map(from: BookCirculation, params: Params): CirculationViewState {
        return when (from) {
            BookCirculation.None -> CirculationViewState(
                primaryAction = if (params.isAvailable) CirculationAction.Reserve else CirculationAction.JoinWaitlist,
            )

            is BookCirculation.Reserved -> CirculationViewState(
                text = from.pickupDeadline?.let {
                    StringValue.StringResource(Strings.reserved_pick_up_by, listOf(formatDateTime(it)))
                },
                secondaryAction = CirculationAction.CancelReservation(from.reservationId),
            )

            is BookCirculation.Borrowed -> CirculationViewState(
                text = StringValue.StringResource(
                    if (from.isOverdue) Strings.overdue_was_due else Strings.borrowed_return_by,
                    listOf(formatDate(from.returnDeadline)),
                ),
                isWarning = from.isOverdue,
            )

            is BookCirculation.Waiting -> CirculationViewState(
                text = StringValue.StringResource(Strings.place_in_line, listOf(from.position)),
                secondaryAction = CirculationAction.LeaveWaitlist,
            )

            is BookCirculation.Offered -> CirculationViewState(
                text = StringValue.StringResource(Strings.offer_until, listOf(formatDateTime(from.expiresAt))),
                primaryAction = CirculationAction.Reserve,
                secondaryAction = CirculationAction.LeaveWaitlist,
            )
        }
    }
}
