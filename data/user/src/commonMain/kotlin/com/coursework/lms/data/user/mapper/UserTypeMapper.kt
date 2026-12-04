package com.coursework.lms.data.user.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.user.model.UserType

internal class UserTypeMapper : Mapper<String, UserType> {

    override fun map(from: String): UserType {
        return when (from) {
            "teacher" -> UserType.Teacher
            "admin" -> UserType.Admin
            else -> UserType.Student
        }
    }
}
