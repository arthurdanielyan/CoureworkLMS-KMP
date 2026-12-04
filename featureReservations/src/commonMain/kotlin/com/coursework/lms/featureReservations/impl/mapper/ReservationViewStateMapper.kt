@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureReservations.impl.mapper

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.formatDate
import com.coursework.lms.core.presentation.viewState.formatDateTime
import com.coursework.lms.domain.reservations.model.Reservation
import com.coursework.lms.domain.reservations.model.ReservationStatus
import com.coursework.lms.domain.reservations.model.WaitlistEntry
import com.coursework.lms.featureReservations.api.ReservationItemViewState
import com.coursework.lms.featureReservations.api.WaitlistItemViewState
import lms.featurereservations.generated.resources.offer_until
import lms.featurereservations.generated.resources.overdue_was_due
import lms.featurereservations.generated.resources.pick_up_by
import lms.featurereservations.generated.resources.place_in_line
import lms.featurereservations.generated.resources.return_by
import lms.featurereservations.generated.resources.status_borrowed
import lms.featurereservations.generated.resources.status_cancelled
import lms.featurereservations.generated.resources.status_expired
import lms.featurereservations.generated.resources.status_reserved
import lms.featurereservations.generated.resources.status_returned
import kotlin.time.ExperimentalTime
import lms.featurereservations.generated.resources.Res.string as Strings

internal fun Reservation.toViewState(): ReservationItemViewState {
    return ReservationItemViewState(
        id = id,
        bookId = book.id,
        title = book.title,
        coverImageUrl = book.coverImageUrl,
        status = StringValue.StringResource(
            when (status) {
                ReservationStatus.Reserved -> Strings.status_reserved
                ReservationStatus.Borrowed -> Strings.status_borrowed
                ReservationStatus.Returned -> Strings.status_returned
                ReservationStatus.Cancelled -> Strings.status_cancelled
                ReservationStatus.Expired -> Strings.status_expired
            }
        ),
        detail = when (status) {
            ReservationStatus.Reserved -> pickupDeadline?.let {
                StringValue.StringResource(Strings.pick_up_by, listOf(formatDateTime(it)))
            }
            ReservationStatus.Borrowed -> StringValue.StringResource(
                if (isOverdue) Strings.overdue_was_due else Strings.return_by,
                listOf(formatDate(returnDeadline)),
            )
            else -> finishedAt?.let { StringValue.RawString(formatDateTime(it)) }
        },
        isWarning = isOverdue,
        canCancel = status == ReservationStatus.Reserved,
    )
}

internal fun WaitlistEntry.toViewState(): WaitlistItemViewState {
    val offer = offerExpiresAt
    val position = position
    return WaitlistItemViewState(
        bookId = book.id,
        title = book.title,
        coverImageUrl = book.coverImageUrl,
        detail = when {
            offer != null -> StringValue.StringResource(Strings.offer_until, listOf(formatDateTime(offer)))
            position != null -> StringValue.StringResource(Strings.place_in_line, listOf(position))
            else -> null
        },
        isOffer = offer != null,
    )
}
