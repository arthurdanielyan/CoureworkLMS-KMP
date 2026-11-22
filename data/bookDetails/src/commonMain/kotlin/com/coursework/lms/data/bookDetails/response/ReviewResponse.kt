package com.coursework.lms.data.bookDetails.response

import com.coursework.lms.data.common.response.NamedItemResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ReviewResponse(
    @SerialName("id") val id: Long,
    @SerialName("author") val author: NamedItemResponse? = null,
    @SerialName("stars") val stars: Int,
    @SerialName("text") val text: String? = null,
    @SerialName("mine") val mine: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
)
