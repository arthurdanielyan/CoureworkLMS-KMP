package com.coursework.lms.data.bookDetails.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ReviewRequest(
    @SerialName("stars") val stars: Int,
    @SerialName("text") val text: String?,
)
