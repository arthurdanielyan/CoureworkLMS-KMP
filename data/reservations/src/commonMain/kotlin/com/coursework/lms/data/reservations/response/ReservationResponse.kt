package com.coursework.lms.data.reservations.response

import com.coursework.lms.data.common.response.BookRefResponse
import com.coursework.lms.data.common.response.NamedItemResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ReservationResponse(
    @SerialName("id") val id: Long,
    @SerialName("book") val book: BookRefResponse,
    @SerialName("user") val user: NamedItemResponse? = null,
    @SerialName("status") val status: String,
    @SerialName("reserved_at") val reservedAt: String,
    @SerialName("pickup_deadline") val pickupDeadline: String? = null,
    @SerialName("borrowed_at") val borrowedAt: String? = null,
    @SerialName("finished_at") val finishedAt: String? = null,
    @SerialName("return_deadline") val returnDeadline: String,
    @SerialName("overdue") val overdue: Boolean = false,
)

@Serializable
internal data class WaitlistEntryResponse(
    @SerialName("book") val book: BookRefResponse,
    @SerialName("added_at") val addedAt: String,
    @SerialName("position") val position: Int? = null,
    @SerialName("offer_expires_at") val offerExpiresAt: String? = null,
)

@Serializable
internal data class ReserveRequest(
    @SerialName("return_deadline") val returnDeadline: String,
)
