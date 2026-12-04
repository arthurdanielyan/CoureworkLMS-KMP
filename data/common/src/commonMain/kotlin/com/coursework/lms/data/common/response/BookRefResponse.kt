package com.coursework.lms.data.common.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookRefResponse(
    @SerialName("id") val id: Long,
    @SerialName("title") val title: String,
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
)
