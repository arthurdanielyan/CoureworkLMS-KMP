@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureManage

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.domain.admin.model.TeacherEmail
import com.coursework.lms.domain.admin.model.UserSummary
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.featureManage.impl.mapper.TeacherEmailItemViewStateMapper
import com.coursework.lms.featureManage.impl.mapper.UserItemViewStateMapper
import lms.featuremanage.generated.resources.not_registered
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime
import lms.featuremanage.generated.resources.Res.string as Strings

class ManageViewStateMappersTest {

    private val user = UserSummary(
        id = 2,
        email = "anna@polytechnic.am",
        fullName = "Anna Petrosyan",
        role = UserType.Teacher,
        registeredAt = null,
    )

    @Test
    fun userKeepsRoleForTheSelector() {
        val state = UserItemViewStateMapper().map(user, UserItemViewStateMapper.Params(currentUserId = 18))
        assertEquals(UserType.Teacher, state.role)
        assertEquals("Anna Petrosyan", state.name)
        assertEquals("anna@polytechnic.am", state.email)
        assertEquals(false, state.isSelf)
    }

    @Test
    fun ownAccountIsMarked() {
        assertEquals(true, UserItemViewStateMapper().map(user, UserItemViewStateMapper.Params(currentUserId = 2)).isSelf)
    }

    @Test
    fun unregisteredTeacherEmail() {
        val state = TeacherEmailItemViewStateMapper().map(TeacherEmail(id = 3, email = "a@polytechnic.am", account = null))
        assertEquals(StringValue.StringResource(Strings.not_registered), state.account)
    }

    @Test
    fun registeredTeacherEmailShowsTheName() {
        val state = TeacherEmailItemViewStateMapper().map(TeacherEmail(id = 3, email = "a@polytechnic.am", account = user))
        assertEquals(StringValue.RawString("Anna Petrosyan"), state.account)
    }
}
