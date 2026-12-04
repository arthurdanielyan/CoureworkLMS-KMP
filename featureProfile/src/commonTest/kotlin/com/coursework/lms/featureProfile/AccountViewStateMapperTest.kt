package com.coursework.lms.featureProfile

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.domain.user.model.Account
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.featureProfile.impl.mapper.AccountViewStateMapper
import lms.featureprofile.generated.resources.role_admin
import lms.featureprofile.generated.resources.role_student
import lms.featureprofile.generated.resources.role_teacher
import kotlin.test.Test
import kotlin.test.assertEquals
import lms.featureprofile.generated.resources.Res.string as Strings

class AccountViewStateMapperTest {

    private val mapper = AccountViewStateMapper()

    private fun account(role: UserType) = Account(id = 10, email = "a@polytechnic.am", fullName = "Test Student", role = role)

    @Test
    fun nameAndEmailAreShown() {
        val state = mapper.map(account(UserType.Student))
        assertEquals("Test Student", state.name)
        assertEquals("a@polytechnic.am", state.email)
    }

    @Test
    fun everyRoleHasALabel() {
        assertEquals(StringValue.StringResource(Strings.role_student), mapper.map(account(UserType.Student)).role)
        assertEquals(StringValue.StringResource(Strings.role_teacher), mapper.map(account(UserType.Teacher)).role)
        assertEquals(StringValue.StringResource(Strings.role_admin), mapper.map(account(UserType.Admin)).role)
    }
}
