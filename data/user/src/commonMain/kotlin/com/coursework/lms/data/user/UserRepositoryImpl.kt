package com.coursework.lms.data.user

import com.coursework.lms.data.user.mapper.UserTypeMapper
import com.coursework.lms.domain.user.repository.UserRepository
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.core.utils.runSuspendCatching

internal class UserRepositoryImpl(
    private val userApi: UserApi,
    private val userTypeMapper: UserTypeMapper,
) : UserRepository {

    override suspend fun getUserType(): Result<UserType> {
        return runSuspendCatching {
            userTypeMapper(userApi.getMe().role)
        }
    }
}
