package com.coursework.lms.data.admin

import com.coursework.lms.data.admin.mapper.CatalogPathMapper
import com.coursework.lms.data.admin.mapper.RoleQueryMapper
import com.coursework.lms.data.admin.mapper.TeacherEmailMapper
import com.coursework.lms.data.admin.mapper.UserSummaryMapper
import com.coursework.lms.data.admin.response.TeacherEmailResponse
import com.coursework.lms.data.admin.response.UserSummaryResponse
import com.coursework.lms.domain.admin.model.CatalogList
import com.coursework.lms.domain.user.model.UserType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AdminMappersTest {

    private val userMapper = UserSummaryMapper(RoleQueryMapper())
    private val teacherEmailMapper = TeacherEmailMapper(userMapper)

    private fun user(role: String) = UserSummaryResponse(
        id = 2,
        email = "anna.petrosyan@polytechnic.am",
        fullName = "Anna Petrosyan",
        role = role,
        registeredAt = "2026-04-08T11:57:48Z",
    )

    @Test
    fun rolesAreMapped() {
        assertEquals(UserType.Student, userMapper.map(user("student")).role)
        assertEquals(UserType.Teacher, userMapper.map(user("teacher")).role)
        assertEquals(UserType.Admin, userMapper.map(user("admin")).role)
    }

    @Test
    fun roleIsSentInLowercase() {
        assertEquals("teacher", RoleQueryMapper().map(UserType.Teacher))
    }

    @Test
    fun teacherEmailWithoutAccount() {
        val email = teacherEmailMapper.map(TeacherEmailResponse(id = 3, email = "a@polytechnic.am", account = null))
        assertNull(email.account)
        assertEquals("a@polytechnic.am", email.email)
    }

    @Test
    fun teacherEmailWithAccount() {
        val email = teacherEmailMapper.map(TeacherEmailResponse(id = 3, email = "a@polytechnic.am", account = user("teacher")))
        assertEquals("Anna Petrosyan", email.account?.fullName)
    }

    @Test
    fun catalogPaths() {
        assertEquals("categories", CatalogPathMapper().map(CatalogList.Categories))
        assertEquals("languages", CatalogPathMapper().map(CatalogList.Languages))
    }
}
