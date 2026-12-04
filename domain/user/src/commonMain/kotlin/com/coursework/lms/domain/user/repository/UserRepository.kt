package com.coursework.lms.domain.user.repository

import com.coursework.lms.domain.user.model.Account
import com.coursework.lms.domain.user.model.UserType

interface UserRepository {

    suspend fun getUserType(): Result<UserType>

    suspend fun getAccount(): Result<Account>

    suspend fun changeName(fullName: String): Result<Account>

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit>
}
