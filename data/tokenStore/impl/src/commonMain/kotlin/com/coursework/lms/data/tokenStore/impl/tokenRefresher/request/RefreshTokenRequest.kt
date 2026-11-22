package com.coursework.lms.data.tokenStore.impl.tokenRefresher.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class RefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String,
)
