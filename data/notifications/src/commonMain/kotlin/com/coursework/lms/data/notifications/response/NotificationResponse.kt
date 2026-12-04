package com.coursework.lms.data.notifications.response

import com.coursework.lms.data.common.response.BookRefResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class NotificationResponse(
    @SerialName("id") val id: Long,
    @SerialName("type") val type: String,
    @SerialName("title") val title: String,
    @SerialName("message") val message: String = "",
    @SerialName("book") val book: BookRefResponse? = null,
    @SerialName("read") val read: Boolean = false,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
internal data class UnreadCountResponse(
    @SerialName("count") val count: Long,
)
