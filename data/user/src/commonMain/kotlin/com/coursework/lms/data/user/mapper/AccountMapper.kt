package com.coursework.lms.data.user.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.data.user.response.AccountResponse
import com.coursework.lms.domain.user.model.Account

internal class AccountMapper(
    private val userTypeMapper: UserTypeMapper,
) : Mapper<AccountResponse, Account> {

    override fun map(from: AccountResponse): Account {
        return Account(
            id = from.id.toLong(),
            email = from.email,
            fullName = from.fullName,
            role = userTypeMapper.map(from.role),
        )
    }
}
