package com.coursework.lms.data.books.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class BookSummaryResponse(
    @SerialName("id") val id: Long,
    @SerialName("title") val title: String,
    @SerialName("subtitle") val subtitle: String? = null,
    @SerialName("authors") val authors: List<String> = emptyList(),
    @SerialName("publisher") val publisher: String? = null,
    @SerialName("has_pdf") val hasPdf: Boolean = false,
    @SerialName("rating") val rating: Double? = null,
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
    @SerialName("available") val available: Boolean = false,
    @SerialName("favourite") val favourite: Boolean = false,
)
