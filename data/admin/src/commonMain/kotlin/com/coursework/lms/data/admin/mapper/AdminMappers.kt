@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.data.admin.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.data.admin.response.TeacherEmailResponse
import com.coursework.lms.data.admin.response.UserSummaryResponse
import com.coursework.lms.domain.admin.model.CatalogList
import com.coursework.lms.domain.admin.model.TeacherEmail
import com.coursework.lms.domain.admin.model.UserSummary
import com.coursework.lms.domain.user.model.UserType
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

internal class RoleQueryMapper : Mapper<UserType, String> {

    override fun map(from: UserType): String = from.name.lowercase()
}

internal class UserSummaryMapper(
    private val roleQueryMapper: RoleQueryMapper,
) : Mapper<UserSummaryResponse, UserSummary> {

    override fun map(from: UserSummaryResponse): UserSummary {
        return UserSummary(
            id = from.id,
            email = from.email,
            fullName = from.fullName,
            role = UserType.entries.firstOrNull { roleQueryMapper.map(it) == from.role } ?: UserType.Student,
            registeredAt = from.registeredAt?.let(Instant::parse),
        )
    }
}

internal class TeacherEmailMapper(
    private val userSummaryMapper: UserSummaryMapper,
) : Mapper<TeacherEmailResponse, TeacherEmail> {

    override fun map(from: TeacherEmailResponse): TeacherEmail {
        return TeacherEmail(
            id = from.id,
            email = from.email,
            account = from.account?.let(userSummaryMapper::map),
        )
    }
}

internal class CatalogPathMapper : Mapper<CatalogList, String> {

    override fun map(from: CatalogList): String {
        return when (from) {
            CatalogList.Categories -> "categories"
            CatalogList.Languages -> "languages"
        }
    }
}
