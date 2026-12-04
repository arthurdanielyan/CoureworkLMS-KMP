package com.coursework.lms.data.admin.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class UserSummaryResponse(
    @SerialName("id") val id: Long,
    @SerialName("email") val email: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("role") val role: String,
    @SerialName("registered_at") val registeredAt: String? = null,
)

@Serializable
internal data class TeacherEmailResponse(
    @SerialName("id") val id: Long,
    @SerialName("email") val email: String,
    @SerialName("account") val account: UserSummaryResponse? = null,
)

@Serializable
internal data class ChangeRoleRequest(
    @SerialName("role") val role: String,
)

@Serializable
internal data class AddTeacherEmailRequest(
    @SerialName("email") val email: String,
)

@Serializable
internal data class CatalogItemRequest(
    @SerialName("name") val name: String,
)
