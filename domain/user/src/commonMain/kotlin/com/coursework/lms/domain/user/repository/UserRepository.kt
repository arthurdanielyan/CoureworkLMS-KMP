package com.coursework.lms.domain.user.repository

import com.coursework.lms.domain.user.model.UserType

interface UserRepository {

    suspend fun getUserType(): Result<UserType>
}
