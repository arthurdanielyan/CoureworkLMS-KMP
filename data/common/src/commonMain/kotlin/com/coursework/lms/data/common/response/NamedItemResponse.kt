package com.coursework.lms.data.common.response

import com.coursework.lms.domain.common.model.NamedItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NamedItemResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
)

fun NamedItemResponse.toNamedItem(): NamedItem {
    return NamedItem(
        id = id,
        displayName = name,
    )
}
