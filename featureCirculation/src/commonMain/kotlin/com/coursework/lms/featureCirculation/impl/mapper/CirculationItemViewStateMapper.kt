@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureCirculation.impl.mapper

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.formatDate
import com.coursework.lms.core.presentation.viewState.formatDateTime
import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.featureCirculation.api.CirculationItemAction
import com.coursework.lms.featureCirculation.api.CirculationItemViewState
import lms.featurecirculation.generated.resources.borrowed
import lms.featurecirculation.generated.resources.cancelled
import lms.featurecirculation.generated.resources.expired
import lms.featurecirculation.generated.resources.overdue_was_due
import lms.featurecirculation.generated.resources.pick_up_by
import lms.featurecirculation.generated.resources.reserved
import lms.featurecirculation.generated.resources.return_by
import lms.featurecirculation.generated.resources.returned
import kotlin.time.ExperimentalTime
import lms.featurecirculation.generated.resources.Res.string as Strings

internal class CirculationItemViewStateMapper : Mapper<Reservation, CirculationItemViewState> {

    override fun map(from: Reservation): CirculationItemViewState {
        return CirculationItemViewState(
            id = from.id,
            bookId = from.book.id,
            title = from.book.title,
            coverImageUrl = from.book.coverImageUrl,
            borrower = from.user?.displayName,
            status = StringValue.StringResource(
                when (from.status) {
                    ReservationStatus.Reserved -> Strings.reserved
                    ReservationStatus.Borrowed -> Strings.borrowed
                    ReservationStatus.Returned -> Strings.returned
                    ReservationStatus.Cancelled -> Strings.cancelled
                    ReservationStatus.Expired -> Strings.expired
                }
            ),
            detail = when (from.status) {
                ReservationStatus.Reserved -> from.pickupDeadline?.let {
                    StringValue.StringResource(Strings.pick_up_by, listOf(formatDateTime(it)))
                }
                ReservationStatus.Borrowed -> StringValue.StringResource(
                    if (from.isOverdue) Strings.overdue_was_due else Strings.return_by,
                    listOf(formatDate(from.returnDeadline)),
                )
                else -> from.finishedAt?.let { StringValue.RawString(formatDateTime(it)) }
            },
            isWarning = from.isOverdue,
            action = when (from.status) {
                ReservationStatus.Reserved -> CirculationItemAction.HandOver
                ReservationStatus.Borrowed -> CirculationItemAction.Return
                else -> null
            },
        )
    }
}
