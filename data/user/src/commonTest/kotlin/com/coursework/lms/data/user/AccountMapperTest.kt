package com.coursework.lms.data.user

import com.coursework.lms.data.user.mapper.AccountMapper
import com.coursework.lms.data.user.mapper.UserTypeMapper
import com.coursework.lms.data.user.response.AccountResponse
import com.coursework.lms.domain.user.model.UserType
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountMapperTest {

    private val mapper = AccountMapper(UserTypeMapper())

    @Test
    fun accountIsMapped() {
        val account = mapper.map(
            AccountResponse(
                id = 10,
                email = "lms.test.student@polytechnic.am",
                fullName = "Test Student",
                role = "teacher",
            )
        )
        assertEquals(10L, account.id)
        assertEquals("Test Student", account.fullName)
        assertEquals("lms.test.student@polytechnic.am", account.email)
        assertEquals(UserType.Teacher, account.role)
    }
}
