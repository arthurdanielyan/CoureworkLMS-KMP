package com.coursework.lms.data.user

import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.tokenStore.api.TokenPair
import com.coursework.lms.data.tokenStore.api.TokenStore
import com.coursework.lms.data.user.mapper.AccountMapper
import com.coursework.lms.data.user.mapper.UserTypeMapper
import com.coursework.lms.data.user.response.ChangePasswordRequest
import com.coursework.lms.data.user.response.RenameRequest
import com.coursework.lms.domain.user.model.Account
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.domain.user.repository.UserRepository

internal class UserRepositoryImpl(
    private val userApi: UserApi,
    private val userTypeMapper: UserTypeMapper,
    private val accountMapper: AccountMapper,
    private val tokenStore: TokenStore,
) : UserRepository {

    override suspend fun getUserType(): Result<UserType> {
        return runSuspendCatching {
            userTypeMapper(userApi.getMe().role)
        }
    }

    override suspend fun getAccount(): Result<Account> {
        return runSuspendCatching { accountMapper.map(userApi.getMe()) }
    }

    override suspend fun changeName(fullName: String): Result<Account> {
        return runSuspendCatching { accountMapper.map(userApi.rename(RenameRequest(fullName))) }
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return runSuspendCatching {
            val tokens = userApi.changePassword(ChangePasswordRequest(currentPassword, newPassword))
            tokenStore.save(TokenPair(accessToken = tokens.accessToken, refreshToken = tokens.refreshToken))
        }
    }
}
