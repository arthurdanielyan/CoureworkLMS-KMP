package com.coursework.lms.data.common.response

import com.coursework.lms.domain.common.model.BookRef
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookRefResponse(
    @SerialName("id") val id: Long,
    @SerialName("title") val title: String,
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
)

fun BookRefResponse.toBookRef(resolveUrl: (String) -> String): BookRef {
    return BookRef(
        id = id,
        title = title,
        coverImageUrl = coverImageUrl?.let(resolveUrl),
    )
}
