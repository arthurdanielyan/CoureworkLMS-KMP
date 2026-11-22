package com.coursework.lms.domain.user.usecase

import com.coursework.lms.domain.user.repository.UserRepository

class RefreshUserTypeUseCase(
    private val userRepository: UserRepository,
) {

    suspend operator fun invoke(): Result<Unit> {
        return userRepository.rememberUserType()
    }
}
