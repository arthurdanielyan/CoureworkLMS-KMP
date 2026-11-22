package com.coursework.lms.data.bookDetails.response

import kotlinx.serialization.Serializable

@Serializable
data class ReserveBookResponse(
    val bookId: Long?,
    val isSuccess: Boolean?,
    val displayMessage: String?
)