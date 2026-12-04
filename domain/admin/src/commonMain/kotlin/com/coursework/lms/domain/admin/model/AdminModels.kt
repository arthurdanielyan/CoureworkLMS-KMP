@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.domain.admin.model

import com.coursework.lms.domain.user.model.UserType
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

data class UserSummary(
    val id: Long,
    val email: String,
    val fullName: String,
    val role: UserType,
    val registeredAt: Instant?,
)

data class TeacherEmail(
    val id: Long,
    val email: String,
    val account: UserSummary?,
)

enum class CatalogList { Categories, Languages }
