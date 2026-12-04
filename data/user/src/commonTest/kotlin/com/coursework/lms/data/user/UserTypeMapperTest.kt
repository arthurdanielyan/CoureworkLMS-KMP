package com.coursework.lms.data.user

import com.coursework.lms.data.user.mapper.UserTypeMapper
import com.coursework.lms.domain.user.model.UserType
import kotlin.test.Test
import kotlin.test.assertEquals

class UserTypeMapperTest {

    private val mapper = UserTypeMapper()

    @Test
    fun everyRoleIsMapped() {
        assertEquals(UserType.Student, mapper.map("student"))
        assertEquals(UserType.Teacher, mapper.map("teacher"))
        assertEquals(UserType.Admin, mapper.map("admin"))
    }

    @Test
    fun unknownRoleGetsTheLeastAccess() {
        assertEquals(UserType.Student, mapper.map("librarian"))
    }
}
