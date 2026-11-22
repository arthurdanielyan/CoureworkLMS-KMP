package com.coursework.lms.domain.user.usecase

import com.coursework.lms.domain.user.model.CurrentUserTypeMock
import com.coursework.lms.domain.user.model.UserType

class GetUserTypeUseCase {

    suspend operator fun invoke(): UserType {
        // TODO: Not yet implemented
        return CurrentUserTypeMock.userType
    }
}