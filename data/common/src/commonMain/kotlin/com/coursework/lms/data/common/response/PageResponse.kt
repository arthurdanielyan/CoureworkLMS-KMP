package com.coursework.lms.data.common.response

import com.coursework.lms.core.paging.PagingResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PageResponse<T>(
    @SerialName("content") val content: List<T>,
    @SerialName("page") val page: PageMetadata,
)

@Serializable
data class PageMetadata(
    @SerialName("number") val number: Int,
    @SerialName("size") val size: Int,
    @SerialName("total_elements") val totalElements: Long,
    @SerialName("total_pages") val totalPages: Int,
)

fun <T, R> PageResponse<T>.toPagingResult(map: (T) -> R): PagingResult<R> {
    return PagingResult(
        data = content.map(map),
        isEndReached = page.number + 1 >= page.totalPages,
    )
}
