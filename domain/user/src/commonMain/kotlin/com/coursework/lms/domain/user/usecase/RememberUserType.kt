package com.coursework.lms.domain.user.usecase

import com.coursework.lms.domain.user.model.CurrentUserTypeMock
import com.coursework.lms.domain.user.repository.UserRepository

// The screens still read the role from CurrentUserTypeMock, so a login fills it with the real one.
suspend fun UserRepository.rememberUserType(): Result<Unit> {
    return getUserType().map { userType ->
        CurrentUserTypeMock.userType = userType
    }
}
